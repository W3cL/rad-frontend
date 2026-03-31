from rest_framework import serializers
from .models import CustomUser

class UserSerializer(serializers.ModelSerializer):
    class Meta:
        model = CustomUser
        fields = ('id', 'email', 'full_name', 'gender', 'phone', 'license_number', 'experience', 'specialty', 'hospital', 'department', 'hospital_address', 'aerb_license', 'ct_units', 'xray_units', 'admin_contact', 'role', 'email_notifications')
        read_only_fields = ('id',)

class RegisterSerializer(serializers.ModelSerializer):
    password = serializers.CharField(write_only=True)

    class Meta:
        model = CustomUser
        fields = ('email', 'password', 'full_name', 'hospital', 'role')

    def create(self, validated_data):
        user = CustomUser.objects.create_user(
            email=validated_data['email'],
            password=validated_data['password'],
            username=validated_data['email'], # Using email as username
            full_name=validated_data['full_name'],
            hospital=validated_data.get('hospital', ''),
            role=validated_data.get('role', '')
        )
        return user
