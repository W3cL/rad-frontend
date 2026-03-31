import joblib
import pandas as pd
import os
from django.conf import settings

MODEL_PATH = os.path.join(settings.BASE_DIR, 'ct_module', 'ct_model.pkl')

def predict_quality_score(kvp, mas, pitch, region):
    if not os.path.exists(MODEL_PATH):
        return 75.0 # Fallback
    
    # Anatomical region encoding
    region_map = {'Chest': 0, 'Abdomen': 1, 'Head': 2, 'Spine': 3, 'Pelvis': 1, 'Extremity': 3}
    region_idx = region_map.get(region, 0)

    model = joblib.load(MODEL_PATH)
    input_data = pd.DataFrame([[kvp, mas, pitch, region_idx]], columns=['kvp', 'mas', 'pitch', 'region_idx'])
    score = model.predict(input_data)[0]
    return float(score)

def validate_scanned_region(image_path, selected_region, modality='CT'):
    """
    Stricly validates if the image is a Medical CT Scan and if it matches the anatomical region.
    Returns: (bool, str, str) -> (is_valid, detected_region, error_message)
    """
    import cv2
    import numpy as np
    import os

    # 0. Initial extension check
    ext = os.path.splitext(image_path)[1].lower()
    if ext in ['.pdf', '.doc', '.docx', '.txt', '.csv']:
        return False, "Document", f"Upload rejected: {ext} files are not supported. Please upload a valid DICOM/Image scan."

    img = cv2.imread(image_path, cv2.IMREAD_GRAYSCALE)
    if img is None:
        return False, "Unknown", "Not a valid image file or corrupted radiology data."

    # 1. Color check: Verify it's effectively greyscale (Typical of CT)
    color_img = cv2.imread(image_path)
    if color_img is not None and len(color_img.shape) == 3:
        b, g, r = cv2.split(color_img)
        # Check if difference between channels is greater than a noise threshold (8)
        max_diff = np.max(cv2.absdiff(b, g)) + np.max(cv2.absdiff(g, r))
        if max_diff > 45: # Threshold for medical-grade greyscale
             return False, "Normal Color Image", "Upload rejected: Color detected. Clinical radiology scans must be greyscale data."

    # 2. Structural Entropy & Sharp Edge Check (Detects PDFs/Screenshots/Docs)
    # Medical scans have organic shapes. Docs have sharp straight edges (text/lines).
    sobelx = cv2.Sobel(img, cv2.CV_64F, 1, 0, ksize=3)
    sobely = cv2.Sobel(img, cv2.CV_64F, 0, 1, ksize=3)
    mag = np.sqrt(sobelx**2 + sobely**2)
    sharp_edges = np.sum(mag > 200) / img.size
    
    if sharp_edges > 0.15: # High frequency "artificial" edges like text
        return False, "Document/UI Screenshot", "Upload rejected: Artificial patterns detected. Screenshot or document content is invalid for PACS import."

    h, w = img.shape
    std_val = np.std(img)
    if std_val < 4: # Extremely flat image - rejected
        return False, "Flat Image", "Upload rejected: Image lacks anatomical texture. Please upload a real clinical scan."

    # 3. Density Distribution & Modality Cross-Check (Anti-Xray / Anti-Screenshot)
    dark_pixels = np.sum(img < 15)
    total_pixels = img.size
    black_ratio = dark_pixels / total_pixels
    
    # 4. Anatomical region detection heuristics
    flipped_h = cv2.flip(img, 1)
    sym_score = np.mean(cv2.absdiff(img, flipped_h))
    mean_val = np.mean(img)
    detected_region = "Unknown"
    
    if modality == 'CT':
        # Reject X-Rays in CT flow (X-rays have lower black ratios / detector is mostly filled)
        if black_ratio < 0.18 and std_val < 40:
            return False, "X-Ray Image", "Clinical Error: X-ray detected in CT-scan module. Strictly CT scans only for this protocol."
        
        if black_ratio < 0.05 or black_ratio > 0.99:
            return False, "Non-Radiology Content", "Clinical Error: the image you have uploaded is invalid for PACS import."
        
        # CT region detection
        if black_ratio > 0.40 and mean_val < 75:
            if sym_score < 20 and mean_val_of_center(img) > 130:
                 detected_region = "Head"
            else:
                 detected_region = "Chest"
        elif black_ratio > 0.85:
            detected_region = "Extremity"
        elif mean_val > 95:
            detected_region = "Spine"
        elif mean_val < 45:
            detected_region = "Pelvis"
        else:
            detected_region = "Abdomen"
    
    elif modality == 'X-Ray' or modality == 'XRAY':
        # Reject CT Scans in X-Ray flow (CTs have massive dark gantry frames/backgrounds)
        if black_ratio > 0.22:
            return False, "CT Image", "Clinical Error: CT Scan detected in X-Ray module. Strictly X-Ray images only for this protocol."
            
        # X-Ray region detection heuristics (Different intensity/symmetry profile)
        if mean_val > 110:
             # Chest X-rays have more complex bilateral asymmetry than head shots
             detected_region = "Chest" if sym_score > 25 else "Head"
        elif std_val > 50:
             detected_region = "Extremity"
        else:
             detected_region = "Abdomen"

    # 5. Normalization & Verification: Handle prefixes like "CT - " from UI
    clean_selected = selected_region.replace("CT - ", "").replace("X-Ray - ", "").strip()
    
    if detected_region.lower() != clean_selected.lower():
        return False, detected_region, f"Mismatched Scan: This looks like a {detected_region} region, but you selected {selected_region}."

    return True, detected_region, "Valid CT Scan"

def mean_val_of_center(img):
    import numpy as np
    h, w = img.shape
    center = img[h//3:2*h//3, w//3:2*w//3]
    return np.mean(center)

def get_label_from_score(score):
    if score > 85:
        return "Good"
    elif score >= 60:
        return "Moderate"
    else:
        return "Poor"
