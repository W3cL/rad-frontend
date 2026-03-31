from django.db import models
from django.conf import settings

class Patient(models.Model):
    name = models.CharField(max_length=255)
    patient_id = models.CharField(max_length=100, blank=True, null=True)
    age = models.IntegerField()
    weight = models.DecimalField(max_digits=5, decimal_places=2)
    gender = models.CharField(max_length=20)
    body_region = models.CharField(max_length=255)
    special_considerations = models.TextField(blank=True, null=True)
    created_by = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE)
    created_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return f"{self.name} ({self.patient_id})"

class MachineDetail(models.Model):
    patient = models.OneToOneField(Patient, on_delete=models.CASCADE, related_name='machine_details')
    manufacturer = models.CharField(max_length=255)
    model = models.CharField(max_length=255)
    modality = models.CharField(max_length=50, default='CT')
    serial_number = models.CharField(max_length=255)
    tube_age = models.CharField(max_length=100, blank=True, null=True)
    detector = models.CharField(max_length=100, blank=True, null=True)
    created_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return f"{self.modality} {self.manufacturer} {self.model} - {self.serial_number}"

class OptimizationResult(models.Model):
    patient = models.ForeignKey(Patient, on_delete=models.CASCADE)
    modality = models.CharField(max_length=50, default='CT')
    kvp = models.IntegerField()
    mas = models.IntegerField()
    rotation_time = models.CharField(max_length=50)
    slice_thickness = models.CharField(max_length=50)
    pitch = models.CharField(max_length=50, blank=True, null=True)
    scan_length = models.CharField(max_length=50, blank=True, null=True)
    optimized_dose = models.DecimalField(max_digits=10, decimal_places=4)
    message = models.TextField()
    created_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return f"Optimization ({self.modality}) for {self.patient.name}"

class XrayUnit(models.Model):
    TUBE_TYPE_CHOICES = [
        ('Rotating', 'Rotating'),
        ('Fixed', 'Fixed'),
    ]
    manufacturer = models.CharField(max_length=255)
    model = models.CharField(max_length=255)
    tube_type = models.CharField(max_length=50, choices=TUBE_TYPE_CHOICES, default='Rotating')
    grid_available = models.BooleanField(default=True)
    qa_passed = models.BooleanField(default=False)
    last_qa_check = models.DateTimeField(blank=True, null=True)
    created_by = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, null=True, blank=True)
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    def __str__(self):
        return f"{self.manufacturer} {self.model} ({self.tube_type})"

class CalibrationReport(models.Model):
    """Stores a record for every finalized calibration session per user."""
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='calibration_reports')
    patient_id = models.CharField(max_length=100, blank=True, default='')
    modality = models.CharField(max_length=50, default='CT')
    body_region = models.CharField(max_length=100, blank=True, default='')
    kvp = models.IntegerField(default=0)
    mas = models.IntegerField(default=0)
    original_dose = models.DecimalField(max_digits=10, decimal_places=2, default=0)
    optimized_dose = models.DecimalField(max_digits=10, decimal_places=2, default=0)
    reduction_pct = models.IntegerField(default=0)
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        ordering = ['-created_at']

    def __str__(self):
        return f"{self.modality} | {self.patient_id} | {self.user} | {self.created_at.strftime('%d %b %Y')}"
