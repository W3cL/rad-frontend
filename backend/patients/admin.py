from django.contrib import admin
from .models import Patient, MachineDetail

@admin.register(Patient)
class PatientAdmin(admin.ModelAdmin):
    list_display = ('name', 'patient_id', 'age', 'gender', 'body_region', 'created_by', 'created_at')
    list_filter = ('gender', 'body_region', 'created_by')
    search_fields = ('name', 'patient_id')

@admin.register(MachineDetail)
class MachineDetailAdmin(admin.ModelAdmin):
    list_display = ('manufacturer', 'model', 'serial_number', 'patient', 'created_at')
    list_filter = ('manufacturer', 'model')
    search_fields = ('serial_number',)
