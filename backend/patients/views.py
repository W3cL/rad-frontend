from rest_framework import generics, permissions, status
from rest_framework.response import Response
from .models import Patient, MachineDetail, OptimizationResult, XrayUnit, CalibrationReport
from .serializers import PatientSerializer, MachineDetailSerializer, OptimizationResultSerializer, XrayUnitSerializer, CalibrationReportSerializer
import logging
import os
from tempfile import NamedTemporaryFile
from ct_module.ml_model import validate_scanned_region, predict_quality_score, get_label_from_score

logger = logging.getLogger(__name__)

class MachineDetailCreateView(generics.CreateAPIView):
    serializer_class = MachineDetailSerializer
    permission_classes = [permissions.IsAuthenticated]

    def create(self, request, *args, **kwargs):
        try:
            patient_id = request.data.get('patient')
            modality = request.data.get('modality', 'CT')
            
            machine_detail, created = MachineDetail.objects.update_or_create(
                patient_id=patient_id,
                defaults={
                    'manufacturer': request.data.get('manufacturer'),
                    'model': request.data.get('model'),
                    'modality': modality,
                    'serial_number': request.data.get('serial_number'),
                    'tube_age': request.data.get('tube_age'),
                    'detector': request.data.get('detector'),
                }
            )
            
            # Determine terminal message based on modality
            if modality.upper() == 'XRAY' or modality.upper() == 'X-RAY':
                term_msg = "x-ray unit details saved"
            else:
                term_msg = "ct scan unit details saved"
                
            print("\n" + "="*40)
            print(f"STATUS: {term_msg}")
            print(f"Manufacturer: {request.data.get('manufacturer')}")
            print("="*40 + "\n")
            
            serializer = self.get_serializer(machine_detail)
            return Response({
                "message": term_msg,
                "machine": serializer.data
            }, status=status.HTTP_200_OK)
        except Exception as e:
            print(f"ERROR IN MachineDetailCreateView: {e}")
            return Response({
                "message": "Machine Setup Error: " + str(e),
                "status": "error"
            }, status=status.HTTP_500_INTERNAL_SERVER_ERROR)

class PatientCreateView(generics.CreateAPIView):
    serializer_class = PatientSerializer
    permission_classes = [permissions.IsAuthenticated]

    def perform_create(self, serializer):
        serializer.save(created_by=self.request.user)

    def create(self, request, *args, **kwargs):
        try:
            response = super().create(request, *args, **kwargs)
            if response.status_code == 201:
                patient_data = response.data
                print("\n" + "*" * 50)
                print("PATIENT DETAILS SAVED SUCCESSFULLY")
                print("*" * 50)
                print(f"  Name        : {request.data.get('name', 'N/A')}")
                print(f"  Patient ID  : {request.data.get('patient_id', 'N/A')}")
                print(f"  Age         : {request.data.get('age', 'N/A')}")
                print(f"  Weight      : {request.data.get('weight', 'N/A')} kg")
                print(f"  Gender      : {request.data.get('gender', 'N/A')}")
                print(f"  Body Region : {request.data.get('body_region', 'N/A')}")
                print(f"  DB Record ID: {patient_data.get('id', 'N/A')}")
                print("*" * 50 + "\n")
                response.data = {
                    "message": "Patient details saved successfully",
                    "id": patient_data.get("id"),
                    "patient": patient_data
                }
            return response
        except Exception as e:
            print(f"ERROR IN PatientCreateView: {e}")
            logger.exception("PatientCreateView failed")
            return Response({
                "message": "Internal Server Error: " + str(e),
                "status": "error"
            }, status=status.HTTP_500_INTERNAL_SERVER_ERROR)

class DoseOptimizationView(generics.CreateAPIView):
    serializer_class = OptimizationResultSerializer
    permission_classes = [permissions.IsAuthenticated]

    def create(self, request, *args, **kwargs):
        # Secure terminal logging
        print("\n" + "="*40)
        print("DOSE OPTIMIZATION REQUEST RECEIVED")
        print("Parameters:")
        try:
            for key, value in request.data.items():
                 print(f"  {key}: {value}")
        except Exception:
            print("  Error printing parameters")
        
        try:
            response = super().create(request, *args, **kwargs)
            
            if response.status_code == 201:
                print("STATUS: Dose Optimized Successfully")
                print("="*40 + "\n")
                
                # Set initial message
                opt_id = response.data.get('id')
                if opt_id:
                    OptimizationResult.objects.filter(id=opt_id).update(message="dose optimized successfuly")

                if isinstance(response.data, dict):
                    response.data = {
                        "message": "dose optimized successfuly",
                        "optimization": response.data
                    }
            else:
                print(f"STATUS: Validation Issue ({response.status_code})")
                print("="*40 + "\n")
            return response
        except Exception as e:
            print(f"CRITICAL ERROR IN VIEW: {e}")
            logger.exception("DoseOptimizationView failed")
            return Response({
                "message": "Server Error: " + str(e),
                "status": "error"
            }, status=status.HTTP_500_INTERNAL_SERVER_ERROR)

class ApplyRecommendationView(generics.GenericAPIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, *args, **kwargs):
        try:
            patient_id = request.data.get('patient_id')
            modality = request.data.get('modality', 'CT')
            
            msg = "reccommendation is applied in the backend"
            # Persistence Logic
            latest_opt = OptimizationResult.objects.filter(patient_id=patient_id).order_by('-created_at').first()
            if latest_opt:
                latest_opt.message = msg
                latest_opt.save()

            print("\n" + "*" * 50)
            print(msg)
            print(f"Patient ID: {patient_id}")
            print(f"Modality: {modality}")
            print(f"STATUS: {msg}")
            print("*" * 50 + "\n")
            
            return Response({
                "message": msg,
                "status": "success"
            }, status=status.HTTP_200_OK)
        except Exception as e:
            return Response({"message": "Apply Error: " + str(e), "status": "error"}, status=500)

class ProceedToScanView(generics.GenericAPIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, *args, **kwargs):
        try:
            patient_id = request.data.get('patient_id')
            modality = request.data.get('modality', 'CT')

            msg = "proceed to scan"
            latest_opt = OptimizationResult.objects.filter(patient_id=patient_id).order_by('-created_at').first()
            if latest_opt:
                latest_opt.message = msg
                latest_opt.save()

            print("\n" + "#" * 50)
            print(msg)
            print(f"Patient ID: {patient_id}")
            print(f"Modality: {modality}")
            print(f"STATUS: {msg}")
            print("#" * 50 + "\n")

            return Response({
                "message": msg,
                "status": "success"
            }, status=status.HTTP_200_OK)
        except Exception as e:
            return Response({"message": "Proceed Error: " + str(e), "status": "error"}, status=500)

class ConfirmScanView(generics.GenericAPIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, *args, **kwargs):
        try:
            patient_id = request.data.get('patient_id')
            modality = request.data.get('modality', 'CT')

            msg = "proceed to scan"
            latest_opt = OptimizationResult.objects.filter(patient_id=patient_id).order_by('-created_at').first()
            if latest_opt:
                latest_opt.message = msg
                latest_opt.save()

            print("\n" + "@" * 50)
            print(msg)
            print(f"Patient ID: {patient_id}")
            print(f"Modality: {modality}")
            print(f"STATUS: {msg}")
            print("@" * 50 + "\n")

            return Response({
                "message": msg,
                "status": "success"
            }, status=status.HTTP_200_OK)
        except Exception as e:
            return Response({"message": "Confirm Error: " + str(e), "status": "error"}, status=500)

class StartScanView(generics.GenericAPIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, *args, **kwargs):
        try:
            patient_id = request.data.get('patient_id')
            modality = request.data.get('modality', 'CT')

            msg = "start the scan"
            latest_opt = OptimizationResult.objects.filter(patient_id=patient_id).order_by('-created_at').first()
            if latest_opt:
                latest_opt.message = msg
                latest_opt.save()

            print("\n" + "!" * 50)
            print(msg)
            print(f"Patient ID: {patient_id}")
            print(f"Modality: {modality}")
            print(f"STATUS: {msg}")
            print("!" * 50 + "\n")

            return Response({
                "message": msg,
                "status": "success"
            }, status=status.HTTP_200_OK)
        except Exception as e:
            return Response({"message": "Scan Error: " + str(e), "status": "error"}, status=500)
class ImageUploadView(generics.GenericAPIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, *args, **kwargs):
        try:
            patient_id = request.data.get('patient_id')
            image_file = request.FILES.get('image')
            
            if not image_file:
                return Response({"message": "No image file provided", "status": "error"}, status=400)

            # 1. Fetch patient and determine intended body region
            # Priority: Request parameter > Latest DB record for this ID > Default fallback
            region_from_req = request.data.get('region')
            patient = Patient.objects.filter(patient_id=patient_id).order_by('-created_at').first()
            region = region_from_req or (patient.body_region if patient else "Chest")

            # 2. VALIDATION: Perform strict anatomy/medical check
            # Save to temp for OpenCV check
            ext = os.path.splitext(image_file.name)[1].lower()
            modality_from_req = request.data.get('modality', 'CT')
            
            with NamedTemporaryFile(mode='wb', suffix=ext, delete=False) as tmp:
                for chunk in image_file.chunks():
                    tmp.write(chunk)
                tmp.flush()
                tmp_path = tmp.name
            
            try:
                is_valid, detected, error_msg = validate_scanned_region(tmp_path, region, modality=modality_from_req)
            finally:
                if os.path.exists(tmp_path): os.remove(tmp_path)
                
            if not is_valid:
                print(f"\n[BACKEND REJECTION] [ABORTED] Patient: {patient_id} | Region: {region} | Modality: {modality_from_req}")
                print(f"[REJECTED BECAUSE] {error_msg}")
                return Response({
                    "message": f"Clinical Safety Rejection: {error_msg}",
                    "status": "rejected"
                }, status=400) # BAD REQUEST - REJECTED

            # 3. PREDICTION: Calculate diagnostic score based on project datasets
            kvp = float(request.data.get('kvp', 120))
            mas = float(request.data.get('mas', 200))
            pitch = float(request.data.get('pitch', 1.0))
            
            score = predict_quality_score(kvp, mas, pitch, detected)
            label = get_label_from_score(score)

            # 4. Success Log & Persistence
            msg = f"Clinical Scan Verified: {detected} region match confirmed. Dataset calibration ready."
            latest_opt = OptimizationResult.objects.filter(patient_id=patient_id).order_by('-created_at').first()
            if latest_opt:
                latest_opt.message = msg
                latest_opt.save()

            print("\n" + "^" * 50)
            print(f"STATUS: {msg}")
            print(f"Patient ID: {patient_id} | Verified Region: {detected}")
            print(f"Predicted Score: {score:.1f} ({label})")
            print("^" * 50 + "\n")

            return Response({
                "message": msg,
                "status": "success",
                "detected_region": detected,
                "diagnostic_score": score,
                "diagnostic_label": label
            }, status=status.HTTP_200_OK)
        except Exception as e:
            print(f"UPLOAD ERROR: {e}")
            return Response({"message": "Upload Error: " + str(e), "status": "error"}, status=500)

class FinalizeCalibrationView(generics.GenericAPIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, *args, **kwargs):
        try:
            patient_id = request.data.get('patient_id')
            modality = request.data.get('modality', 'CT')
            region = request.data.get('body_region') or request.data.get('region', 'Chest')
            kvp = request.data.get('kvp', 120)
            mas = request.data.get('mas', 200)
            original_dose = request.data.get('original_dose', 0)
            optimized_dose = request.data.get('optimized_dose', 0)
            reduction_pct = request.data.get('reduction_pct', 0)
            
            msg = "calibration success"
            
            # Create the actual report record
            report = CalibrationReport.objects.create(
                user=request.user,
                patient_id=patient_id,
                modality=modality,
                body_region=region,
                kvp=kvp,
                mas=mas,
                original_dose=original_dose,
                optimized_dose=optimized_dose,
                reduction_pct=reduction_pct
            )

            # Update the latest optimization message
            latest_opt = OptimizationResult.objects.filter(patient_id=patient_id).order_by('-created_at').first()
            if latest_opt:
                latest_opt.message = msg
                latest_opt.save()

            print("\n" + "~" * 50)
            print(f"STATUS: {msg}")
            print(f"Patient ID: {patient_id} | Modality: {modality} | Reduction: {reduction_pct}%")
            print(f"Record Saved (ID={report.id})")
            print("~" * 50 + "\n")

            return Response({
                "message": msg,
                "status": "success",
                "report_id": report.id
            }, status=status.HTTP_200_OK)
        except Exception as e:
            logger.exception("Finalize Error")
            return Response({"message": "Finalize Error: " + str(e), "status": "error"}, status=500)

class UserDashboardStatsView(generics.GenericAPIView):
    permission_classes = [permissions.IsAuthenticated]
    
    def get(self, request, *args, **kwargs):
        try:
            reports = CalibrationReport.objects.filter(user=request.user)
            total_count = reports.count()
            
            # Use real data: aggregate average reduction
            avg_reduction = 0
            if total_count > 0:
                from django.db.models import Avg
                avg_reduction = reports.aggregate(Avg('reduction_pct'))['reduction_pct__avg']
            
            # Get last 5 recently finalized reports
            recent_reports = reports.order_by('-created_at')[:5]
            recent_data = CalibrationReportSerializer(recent_reports, many=True).data
            
            return Response({
                "total_count": total_count,
                "avg_reduction": round(avg_reduction, 1) if avg_reduction else 0,
                "recent_records": recent_data,
                "message": "Dashboard stats fetched successfully"
            }, status=status.HTTP_200_OK)
        except Exception as e:
            return Response({"error": str(e)}, status=500)


# ──────────────────── X-Ray Unit APIs ────────────────────

class XrayUnitSaveView(generics.GenericAPIView):
    """Save or update an X-Ray Unit (upserts by manufacturer + model)."""
    serializer_class = XrayUnitSerializer
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, *args, **kwargs):
        try:
            manufacturer = request.data.get('manufacturer', '').strip()
            model = request.data.get('model', '').strip()
            tube_type = request.data.get('tube_type', 'Rotating')
            grid_available = request.data.get('grid_available', True)
            qa_passed = request.data.get('qa_passed', False)

            unit, created = XrayUnit.objects.update_or_create(
                manufacturer=manufacturer,
                model=model,
                defaults={
                    'tube_type': tube_type,
                    'grid_available': grid_available,
                    'qa_passed': qa_passed,
                    'created_by': request.user,
                }
            )

            msg = "x-ray unit details saved"
            action = "created" if created else "updated"

            print("\n" + "="*50)
            print(f"STATUS: {msg}")
            print(f"  Manufacturer : {manufacturer}")
            print(f"  Model        : {model}")
            print(f"  Tube Type    : {tube_type}")
            print(f"  Grid         : {grid_available}")
            print(f"  QA Passed    : {qa_passed}")
            print(f"  Record {action} (ID={unit.id})")
            print("="*50 + "\n")

            serializer = XrayUnitSerializer(unit)
            return Response({
                "message": msg,
                "action": action,
                "unit": serializer.data
            }, status=status.HTTP_200_OK)
        except Exception as e:
            print(f"ERROR IN XrayUnitSaveView: {e}")
            return Response({"message": "X-Ray Unit Save Error: " + str(e), "status": "error"}, status=500)


class XrayUnitListView(generics.ListAPIView):
    """List all saved X-Ray units for the authenticated user."""
    serializer_class = XrayUnitSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        return XrayUnit.objects.filter(created_by=self.request.user).order_by('-updated_at')

    def list(self, request, *args, **kwargs):
        queryset = self.get_queryset()
        serializer = self.get_serializer(queryset, many=True)
        print("\n" + "-"*40)
        print(f"X-RAY UNITS LIST REQUESTED by {request.user}")
        print(f"Total units: {queryset.count()}")
        print("-"*40 + "\n")
        return Response({
            "message": "x-ray units fetched",
            "count": queryset.count(),
            "units": serializer.data
        })


class XrayUnitConfirmView(generics.GenericAPIView):
    """Confirm an X-Ray unit selection — logs backend message."""
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, *args, **kwargs):
        try:
            unit_id = request.data.get('unit_id')
            unit = XrayUnit.objects.get(id=unit_id, created_by=request.user)
            msg = "x-ray unit confirmed"
            print("\n" + "*"*50)
            print(f"STATUS: {msg}")
            print(f"  Unit : {unit.manufacturer} {unit.model}")
            print(f"  Tube : {unit.tube_type} | Grid: {unit.grid_available}")
            print("*"*50 + "\n")
            return Response({"message": msg, "unit": XrayUnitSerializer(unit).data})
        except XrayUnit.DoesNotExist:
            return Response({"message": "Unit not found", "status": "error"}, status=404)
        except Exception as e:
            return Response({"message": "Confirm Error: " + str(e), "status": "error"}, status=500)
