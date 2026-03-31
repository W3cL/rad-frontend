from django.urls import path
from . import views

app_name = 'ct_module'

urlpatterns = [
    path('upload/', views.upload_ct_scan, name='upload'),
    path('results/<int:pk>/', views.ct_results, name='results'),
]
