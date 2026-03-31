from django.shortcuts import render

def index(request):
    return render(request, 'frontend/index.html')

def xray_unit(request):
    return render(request, 'frontend/xray-unit.html')
