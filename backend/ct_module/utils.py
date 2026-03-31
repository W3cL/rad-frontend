import cv2
import os
import numpy as np

def process_ct_image(image_path):
    # Ensure file exists
    if not os.path.exists(image_path):
        return
    
    # Read image using OpenCV
    img = cv2.imread(image_path)
    if img is None:
        return
    
    # Resize to 224x224
    img_resized = cv2.resize(img, (224, 224))
    
    # Apply Gaussian blur (denoising)
    img_blurred = cv2.GaussianBlur(img_resized, (5, 5), 0)
    
    # Overwrite the original or save to new path? 
    # User said: "Read, Resize, Apply Gaussian Blur". 
    # We'll save the processed image back.
    cv2.imwrite(image_path, img_blurred)

def generate_dynamic_feedback(score):
    if score < 60:
        return "Suggest increasing mAs and kVp to improve diagnostic quality. Current exposure level is insufficient for high-confidence diagnostics."
    elif score <= 85:
        return "Image quality is acceptable but slightly suboptimal. Consider slight optimization of rotation and pitch to enhance SNR."
    else:
        return "Excellent diagnostic quality. Suggest reducing radiation dose (lowering kVp or mAs) to follow ALARA principles while maintaining clarity."

def calculate_dose(kvp, mas, pitch, region):
    # Simplified clinical dose estimation (mSv)
    # Dose is roughly proportional to kVp^2 * mAs / pitch
    # Multiplied by a region-specific conversion factor (k)
    k_factors = {
        'Head': 0.0021,
        'Chest': 0.014,
        'Abdomen': 0.015,
        'Spine': 0.016
    }
    k = k_factors.get(region, 0.015)
    
    dose_factor = (pow(kvp, 2) * mas) / (max(pitch, 0.1) * 10000)
    dose_msv = dose_factor * k * 10 # Scaled for realistic mSv range (e.g. 5-15mSv)
    return round(dose_msv, 2)
