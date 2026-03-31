import os
import django

os.environ.setdefault('DJANGO_SETTINGS_MODULE', 'radisafe_backend.settings')
django.setup()

from accounts.models import CustomUser
from rest_framework.authtoken.models import Token

def create_dummy_data():
    # Create a superuser if it doesn't exist
    if not CustomUser.objects.filter(email='admin@radisafe.com').exists():
        admin = CustomUser.objects.create_superuser(
            email='admin@radisafe.com',
            username='admin',
            password='password123',
            full_name='Admin User'
        )
        Token.objects.get_or_create(user=admin)
        print("Superuser created: admin@radisafe.com / password123")

    # Create a dummy hospital user
    if not CustomUser.objects.filter(email='test@hospital.com').exists():
        user = CustomUser.objects.create_user(
            email='test@hospital.com',
            username='test@hospital.com',
            password='password123',
            full_name='Test Doctor',
            hospital='City Hospital',
            specialty='Radiology',
            role='Doctor',
            license_number='LIC12345',
            experience='10 years',
            gender='Male',
            phone='1234567890'
        )
        Token.objects.get_or_create(user=user)
        print("Dummy user created: test@hospital.com / password123")
    else:
        print("Dummy user already exists.")

if __name__ == '__main__':
    create_dummy_data()
