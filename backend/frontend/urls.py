from django.urls import path
from .views import index, xray_unit

urlpatterns = [
    path('', index, name='index'),
    path('xray-unit/', xray_unit, name='xray_unit'),
]
