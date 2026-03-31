from django import forms
from .models import CTScan
from .ml_model import validate_scanned_region
import os
from django.core.files.temp import NamedTemporaryFile

class CTScanForm(forms.ModelForm):
    class Meta:
        model = CTScan
        fields = ['image', 'kvp', 'mas', 'pitch', 'region']
        widgets = {
            'image': forms.ClearableFileInput(attrs={'class': 'form-control', 'accept': 'image/*'}),
            'kvp': forms.NumberInput(attrs={'class': 'form-control', 'placeholder': 'e.g. 120'}),
            'mas': forms.NumberInput(attrs={'class': 'form-control', 'placeholder': 'e.g. 200'}),
            'pitch': forms.NumberInput(attrs={'class': 'form-control', 'placeholder': 'e.g. 1.0'}),
            'region': forms.Select(choices=[
                ('Head', 'Head'),
                ('Chest', 'Chest'),
                ('Abdomen', 'Abdomen'),
                ('Pelvis', 'Pelvis'),
                ('Spine', 'Spine'),
                ('Extremity', 'Extremity')
            ], attrs={'class': 'form-select'}),
        }

    def clean(self):
        cleaned_data = super().clean()
        image = cleaned_data.get('image')
        region = cleaned_data.get('region')

        if image and region:
            # Check extension first
            ext = os.path.splitext(image.name)[1].lower()
            if ext not in ['.jpg', '.jpeg', '.png', '.webp']:
                self.add_error('image', "Unsupported file format. Please upload a valid CT image file (JPG, PNG).")
                return cleaned_data

            # Save to temp file for OpenCV check BEFORE saving to DB
            with NamedTemporaryFile(suffix=ext, delete=True) as temp_file:
                for chunk in image.chunks():
                    temp_file.write(chunk)
                temp_file.flush()

                # Strictly validate image content
                is_valid, detected, error_msg = validate_scanned_region(temp_file.name, region)
                if not is_valid:
                    self.add_error('image', error_msg)
        
        return cleaned_data
