from django.urls import path
from .views import RegisterView, LoginView, UserProfileView, ForgotPasswordView, SSOLoginView

urlpatterns = [
    path('register/', RegisterView.as_view(), name='register'),
    path('login/', LoginView.as_view(), name='login'),
    path('profile/', UserProfileView.as_view(), name='profile'),
    path('forgot-password/', ForgotPasswordView.as_view(), name='forgot_password'),
    path('sso-login/', SSOLoginView.as_view(), name='sso_login'),
]
