from django.db import models
from django.contrib.auth.models import AbstractUser

class CustomUser(AbstractUser):
    # Use email as the unique identifier instead of username
    email = models.EmailField(unique=True)
    full_name = models.CharField(max_length=255)
    gender = models.CharField(max_length=20, choices=[('Male', 'Male'), ('Female', 'Female')], blank=True)
    phone = models.CharField(max_length=20, blank=True)
    license_number = models.CharField(max_length=50, blank=True)
    experience = models.CharField(max_length=50, blank=True)
    specialty = models.CharField(max_length=100, blank=True)
    hospital = models.CharField(max_length=255, blank=True)
    department = models.CharField(max_length=255, blank=True)
    hospital_address = models.TextField(blank=True)
    aerb_license = models.CharField(max_length=100, blank=True)
    ct_units = models.IntegerField(default=0)
    xray_units = models.IntegerField(default=0)
    admin_contact = models.CharField(max_length=50, blank=True)
    role = models.CharField(max_length=100, blank=True)
    email_notifications = models.BooleanField(default=True)

    USERNAME_FIELD = 'email'
    REQUIRED_FIELDS = ['username', 'full_name']

    def __str__(self):
        return self.email
