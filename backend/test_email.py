import requests
import json

url_base = "https://dissociable-sportier-chuck.ngrok-free.dev/api/accounts/"

print("=== Testing Real Email OTP Delivery ===")
forgot_data = {
    "email": "test2@test.com"
}
try:
    r_forgot = requests.post(url_base + "forgot-password/", json=forgot_data)
    print(f"Status: {r_forgot.status_code}")
    print(f"Response: {r_forgot.text}")
except Exception as e:
    print(f"Exception: {e}")
