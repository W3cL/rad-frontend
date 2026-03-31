import os
import django
import json
import sys

# Add the project root to sys.path
sys.path.append(os.path.dirname(os.path.abspath(__file__)))

# Setup Django first
os.environ.setdefault('DJANGO_SETTINGS_MODULE', 'radisafe_backend.settings')
django.setup()

from django.test import RequestFactory
from django.contrib.auth import get_user_model
from rest_framework.test import APIRequestFactory, force_authenticate
from patients.views import DoseOptimizationView
from patients.models import Patient

def test_view():
    factory = APIRequestFactory()
    user = get_user_model().objects.first()
    patient = Patient.objects.all().order_by('-id').first()
    
    if not user:
        print("Error: No user found in DB to test.")
        return
    if not patient:
        print("Error: No patient found in DB to test.")
        return
        
    print(f"Testing with User: {user.username}, Patient ID: {patient.id}")

    data = {
        "patient": patient.id,
        "kvp": 120,
        "mas": 200,
        "rotation_time": "0.5s",
        "slice_thickness": "5.0 mm",
        "pitch": "1.5",
        "scan_length": "35 cm",
        "optimized_dose": "0.45",
        "message": "test"
    }

    request = factory.post('/api/patients/optimize/', data=data, format='json')
    force_authenticate(request, user=user)

    view = DoseOptimizationView.as_view()
    try:
        response = view(request)
        print(f"Status Code: {response.status_code}")
        print(f"Response Data: {response.data}")
    except Exception as e:
        import traceback
        import sys
        print("\n" + "!"*50)
        print("VIEW CRASHED WITH TRACEBACK:")
        traceback.print_exc(file=sys.stdout)
        print("!"*50 + "\n")

if __name__ == "__main__":
    test_view()
