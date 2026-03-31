from django.db import models

class XRayScan(models.Model):
    image = models.ImageField(upload_to='uploads/xray/')
    kvp = models.FloatField()
    mas = models.FloatField()
    region = models.CharField(max_length=100)
    result_score = models.FloatField(null=True, blank=True)
    result_label = models.CharField(max_length=50, null=True, blank=True)
    feedback = models.TextField(null=True, blank=True)
    created_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return f"XRay: {self.region} - {self.result_label} ({self.created_at.strftime('%Y-%m-%d')})"
