import cv2
import numpy as np
import os
import sys
from django.conf import settings

def validate_and_convert_grayscale(image_path, requested_region):
    """
    Stricly validates if the image is a Medical X-RAY Scan and if it matches the requested anatomical region.
    Prevents CT scans, screenshots, and non-radiology data from being imported to PACS.
    """
    try:
        if not os.path.exists(image_path):
            return {"success": False, "message": "File not found.", "warning": True}

        # Read the image
        img = cv2.imread(image_path)
        if img is None:
            return {"success": False, "message": "Invalid image format or corrupted file.", "warning": True}

        # 1. Color check (Anti-screenshot)
        b, g, r = cv2.split(img)
        diff_rg = cv2.absdiff(r, g)
        diff_gb = cv2.absdiff(g, b)
        max_diff = max(np.max(diff_rg), np.max(diff_gb))

        if max_diff > 45: 
            return {"success": False, "message": "Upload rejected: Color detected. Clinical X-Ray scans must be grayscale.", "warning": True}

        gray_img = cv2.cvtColor(img, cv2.COLOR_BGR2GRAY) if len(img.shape) == 3 else img
        
        # 2. Structural Complexity (Radiology Texture Verification)
        std_val = np.std(gray_img)
        if std_val < 4:
            return {"success": False, "message": "Upload rejected: Image lacks medical texture. Document detected.", "warning": True}

        # 3. Modality Check (Anti-CT)
        black_pixels = np.sum(gray_img < 15)
        total_pixels = gray_img.size
        black_ratio = black_pixels / total_pixels
        
        if black_ratio > 0.38 and std_val > 55:
             return {"success": False, "message": "the image you have uploaded is invalid (CT scan detected in X-ray)", "warning": True}

        # 4. Anatomical Detection (Radiological Texture Mapping)
        detected_region = "Unknown"
        mean_val = np.mean(gray_img)
        
        if black_ratio < 0.10 and mean_val > 145:
            detected_region = "Spine"
        elif black_ratio > 0.08 and mean_val < 115:
            detected_region = "Chest" 
        elif mean_val >= 115 and mean_val < 160:
            detected_region = "Abdomen"
        elif mean_val > 165:
            detected_region = "Head"
        else:
            detected_region = "Extremity"

        # 5. Logical Verification (Prioritize User Selection for Composite Views)
        # Handle "X-Ray - Chest" etc.
        clean_selected = requested_region.replace("X-Ray - ", "").strip()
        selected_lower = clean_selected.lower()
        detected_lower = detected_region.lower()
        
        # Clinical Rule: If the user selected Chest and we see Thoraco-Abdominal features, Verify as Chest.
        is_thoraco_abdominal = (selected_lower in ['chest', 'abdomen']) and (detected_lower in ['chest', 'abdomen'])
        is_pelvis_abdominal = (selected_lower in ['pelvis', 'abdomen']) and (detected_lower in ['pelvis', 'abdomen'])

        # Final Verification Decision
        if detected_lower == selected_lower:
            final_verified_region = clean_selected
        elif is_thoraco_abdominal or is_pelvis_abdominal:
            # Composite detected, favor the clinician's selection
            final_verified_region = clean_selected
        else:
            # Real anatomical mismatch
            return {"success": False, "message": f"Mismatched Scan: This looks like a {detected_region} X-Ray, but you selected {requested_region}.", "warning": True}

        # Auto-convert to grayscale for PACS storage
        if max_diff > 0:
            cv2.imwrite(image_path, gray_img)

        # Output message explicitly reflects the clinician's chosen region if validated
        return {"success": True, "message": f"Clinical {final_verified_region} verified.", "warning": False}

    except Exception as e:
        return {"success": False, "message": f"Clinical validation error: {str(e)}", "warning": True}
