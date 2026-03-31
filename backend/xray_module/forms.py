from django import forms
from .models import XRayScan

class XRayScanForm(forms.ModelForm):
    class Meta:
        model = XRayScan
        fields = ['image', 'kvp', 'mas', 'region']
