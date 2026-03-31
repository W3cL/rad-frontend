from django.shortcuts import render, redirect, get_object_or_404
from .forms import CTScanForm
from .models import CTScan
from .ml_model import predict_quality_score, get_label_from_score, validate_scanned_region
from .utils import process_ct_image, generate_dynamic_feedback, calculate_dose
import os
from django.conf import settings

def upload_ct_scan(request):
    if request.method == 'POST':
        form = CTScanForm(request.POST, request.FILES)
        if form.is_valid():
            # Save the scan (validated by Form)
            scan = form.save()
            img_path = scan.image.path
            
            # Secondary check (just for logging/double validation)
            is_valid, detected, error_msg = validate_scanned_region(img_path, scan.region)
            
            if not is_valid:
                # This should theoretically not happen if form.is_valid() passed,
                # but we handle it as a safety layer.
                print(f"\n[CRITICAL SAFETY] ❌ Validation Bypass Attempt! Detection: {detected}")
                scan.result_score = 0.0
                scan.result_label = "Invalid"
                scan.feedback = f"⚠️ REJECTION: {error_msg}"
                scan.save()
                return redirect('ct_module:results', pk=scan.pk)

            # CALIBRATION & PROCESSING
            print(f"\n[SCAN ACCEPTED] ✅ Image verified as clinical {scan.region} CT scan.")
            
            # OpenCV Processing (Resize, Blur)
            process_ct_image(img_path)
            
            # ML Prediction (Region-Aware)
            score = predict_quality_score(scan.kvp, scan.mas, scan.pitch, scan.region)
            label = get_label_from_score(score)
            feedback = generate_dynamic_feedback(score)
            dose = calculate_dose(scan.kvp, scan.mas, scan.pitch, scan.region)
            
            # Store results
            scan.result_score = round(score, 1)
            scan.result_label = label
            scan.result_dose = dose
            scan.feedback = feedback
            scan.save()
            
            return redirect('ct_module:results', pk=scan.pk)
    else:
        form = CTScanForm()
    
    return render(request, 'ct_module/upload.html', {'form': form})

def ct_results(request, pk):
    scan = get_object_or_404(CTScan, pk=pk)
    context = {
        'scan': scan,
        'pacs_status': "Imported Successfully"
    }
    return render(request, 'ct_module/results.html', context)
