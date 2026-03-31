from django.db import models

class CTScan(models.Model):
    image = models.ImageField(upload_to='ct_scans/')
    kvp = models.FloatField()
    mas = models.FloatField()
    pitch = models.FloatField()
    region = models.CharField(max_length=50)
    result_score = models.FloatField(null=True, blank=True)
    result_label = models.CharField(max_length=20, null=True, blank=True)
    result_dose = models.FloatField(null=True, blank=True)
    feedback = models.TextField(null=True, blank=True)
    created_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return f"Scan {self.id} - {self.region}"
