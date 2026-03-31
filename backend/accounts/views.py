from rest_framework import generics, permissions, status
from rest_framework.response import Response
from rest_framework.authtoken.models import Token
from rest_framework.authtoken.views import ObtainAuthToken
from .serializers import UserSerializer, RegisterSerializer
from .models import CustomUser

class RegisterView(generics.CreateAPIView):
    queryset = CustomUser.objects.all()
    permission_classes = (permissions.AllowAny,)
    serializer_class = RegisterSerializer

    def post(self, request, *args, **kwargs):
        serializer = self.get_serializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        user = serializer.save()
        token, created = Token.objects.get_or_create(user=user)
        return Response({
            "user": UserSerializer(user, context=self.get_serializer_context()).data,
            "token": token.key
        }, status=status.HTTP_201_CREATED)

class LoginView(ObtainAuthToken):
    def post(self, request, *args, **kwargs):
        serializer = self.serializer_class(data=request.data,
                                           context={'request': request})
        serializer.is_valid(raise_exception=True)
        user = serializer.validated_data['user']
        token, created = Token.objects.get_or_create(user=user)
        return Response({
            "message": "Login successful",
            "token": token.key,
            "user": UserSerializer(user).data
        })

class UserProfileView(generics.RetrieveUpdateAPIView):
    serializer_class = UserSerializer
    permission_classes = (permissions.IsAuthenticated,)

    def get_object(self):
        return self.request.user

    def update(self, request, *args, **kwargs):
        response = super().update(request, *args, **kwargs)
        if response.status_code == 200:
            # Check if any hospital-specific fields are in the request to customize the message
            hospital_fields = ['hospital', 'department', 'hospital_address', 'aerb_license', 'ct_units', 'xray_units', 'admin_contact']
            if any(field in request.data for field in hospital_fields):
                response.data['message'] = "Setup saved successfully"
            else:
                response.data['message'] = "Preferences saved successfully"
        return response

from django.core.mail import send_mail
from django.conf import settings
import random

class ForgotPasswordView(generics.GenericAPIView):
    permission_classes = (permissions.AllowAny,)

    def post(self, request, *args, **kwargs):
        email = request.data.get('email')
        if not email:
            return Response({"error": "Email is required"}, status=status.HTTP_400_BAD_REQUEST)
        
        try:
            user = CustomUser.objects.get(email=email)
            
            # Generate 4-digit OTP
            otp = str(random.randint(1000, 9999))
            
            # In a real production app, you would save this OTP to the database/cache 
            # with an expiration time to verify it later. For now, we simulate the flow.
            
            subject = 'RadiSafe - Password Reset Code'
            message = f'Hello {user.full_name},\n\nYour password reset code is: {otp}\n\nPlease enter this code in the app to reset your password.'
            email_from = settings.EMAIL_HOST_USER
            recipient_list = [email]
            
            send_mail(subject, message, email_from, recipient_list, fail_silently=False)
            
            return Response({"message": "Reset code is sent"}, status=status.HTTP_200_OK)
        except CustomUser.DoesNotExist:
            return Response({"error": "User with this email not found"}, status=status.HTTP_404_NOT_FOUND)
        except Exception as e:
            return Response({"error": f"Failed to send email: {str(e)}"}, status=status.HTTP_500_INTERNAL_SERVER_ERROR)

class SSOLoginView(generics.GenericAPIView):
    permission_classes = (permissions.AllowAny,)

    def post(self, request, *args, **kwargs):
        domain = request.data.get('domain')
        if not domain:
            return Response({"error": "Hospital domain is required"}, status=status.HTTP_400_BAD_REQUEST)
        
        # Simulate SSO by finding or creating a dummy admin user structure for this domain
        email = f"admin@{domain}"
        user, created = CustomUser.objects.get_or_create(
            email=email,
            defaults={
                'username': email,
                'full_name': f"SSO Admin ({domain})",
                'hospital': domain,
                'is_active': True,
            }
        )
        if created:
            user.set_unusable_password()  # SSO users don't have local passwords
            user.save()

        # Generate local token for app session
        token, _ = Token.objects.get_or_create(user=user)
        
        return Response({
            "message": "SSO login successful",
            "token": token.key,
            "user": UserSerializer(user).data
        }, status=status.HTTP_200_OK)
