from django.urls import path
from .views import process_xray_image

urlpatterns = [
    path('process-xray/', process_xray_image, name='process_xray'),
]
