from rest_framework import serializers
from .models import Patient, MachineDetail, OptimizationResult, XrayUnit, CalibrationReport

class PatientSerializer(serializers.ModelSerializer):
    class Meta:
        model = Patient
        fields = '__all__'
        read_only_fields = ('created_by', 'created_at')

class MachineDetailSerializer(serializers.ModelSerializer):
    class Meta:
        model = MachineDetail
        fields = '__all__'
        read_only_fields = ('created_at',)
        extra_kwargs = {
            'patient': {'validators': []}
        }

class OptimizationResultSerializer(serializers.ModelSerializer):
    class Meta:
        model = OptimizationResult
        fields = '__all__'
        read_only_fields = ('created_at',)

class XrayUnitSerializer(serializers.ModelSerializer):
    last_qa_check = serializers.DateTimeField(required=False, allow_null=True)
    class Meta:
        model = XrayUnit
        fields = '__all__'
        read_only_fields = ('created_at', 'updated_at', 'created_by')

class CalibrationReportSerializer(serializers.ModelSerializer):
    class Meta:
        model = CalibrationReport
        fields = '__all__'
        read_only_fields = ('created_at', 'user')
