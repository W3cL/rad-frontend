from django.urls import path
from .views import (
    PatientCreateView, MachineDetailCreateView, DoseOptimizationView, 
    ApplyRecommendationView, ProceedToScanView, ConfirmScanView, StartScanView, ImageUploadView,
    FinalizeCalibrationView, UserDashboardStatsView,
    XrayUnitSaveView, XrayUnitListView, XrayUnitConfirmView,
)

urlpatterns = [
    path('setup/', PatientCreateView.as_view(), name='patient_setup'),
    path('setup-machine/', MachineDetailCreateView.as_view(), name='machine_setup'),
    path('optimize/', DoseOptimizationView.as_view(), name='dose_optimize'),
    path('apply-recommendation/', ApplyRecommendationView.as_view(), name='apply_recommendation'),
    path('proceed-to-scan/', ProceedToScanView.as_view(), name='proceed_to_scan'),
    path('confirm-scan/', ConfirmScanView.as_view(), name='confirm_scan'),
    path('start-scan/', StartScanView.as_view(), name='start_scan'),
    path('upload-image/', ImageUploadView.as_view(), name='upload_image'),
    path('finalize-calibration/', FinalizeCalibrationView.as_view(), name='finalize_calibration'),
    path('dashboard-stats/', UserDashboardStatsView.as_view(), name='dashboard_stats'),
    # X-Ray Unit endpoints
    path('xray-units/save/', XrayUnitSaveView.as_view(), name='xray_unit_save'),
    path('xray-units/list/', XrayUnitListView.as_view(), name='xray_unit_list'),
    path('xray-units/confirm/', XrayUnitConfirmView.as_view(), name='xray_unit_confirm'),
]
