import os
from rest_framework import status
from rest_framework.decorators import api_view, permission_classes
from rest_framework.permissions import AllowAny, IsAuthenticated
from rest_framework.response import Response

from .models import XRayScan
from .forms import XRayScanForm
from .utils import validate_and_convert_grayscale
from .ml_model import predict_xray_quality

@api_view(['POST'])
@permission_classes([AllowAny])
def process_xray_image(request):
    form = XRayScanForm(request.POST, request.FILES)
    if form.is_valid():
        scan = form.save()

        image_path = scan.image.path
        
        # 1. Image Validation (Modality & Region awareness)
        validation_result = validate_and_convert_grayscale(image_path, scan.region)
        
        if not validation_result["success"]:
            # Delete the uploaded file from server immediately to protect data integrity
            if os.path.exists(image_path):
                os.remove(image_path)
            scan.delete()
            return Response({
                "success": False, 
                "message": validation_result["message"],
                "pacs_status": "Import Failed"
            }, status=status.HTTP_400_BAD_REQUEST)

        # 2. ML Prediction (Only for valid grayscale images)
        kvp = scan.kvp
        mas = scan.mas
        
        score, label, feedback = predict_xray_quality(kvp, mas)
        
        # 3. Update Record
        scan.result_score = score
        scan.result_label = label
        scan.feedback = feedback
        scan.save()
        
        response_data = {
            "success": True,
            "message": validation_result["message"],
            "scan_id": scan.id,
            "diagnostic_score": score,
            "diagnostic_label": label,
            "feedback": feedback,
            "pacs_status": "Imported Successfully"
        }
        return Response(response_data, status=status.HTTP_201_CREATED)
    else:
        return Response(form.errors, status=status.HTTP_400_BAD_REQUEST)
