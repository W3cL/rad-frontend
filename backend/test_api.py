import requests

# Test using Ngrok URL
url_base = "https://dissociable-sportier-chuck.ngrok-free.dev/api/accounts/"

print("=== Testing Registration ===")
reg_data = {
    "email": "test2@test.com",
    "password": "password123",
    "full_name": "Test User 2",
    "hospital": "Test Hospital",
    "role": "Clinician"
}
try:
    r_reg = requests.post(url_base + "register/", json=reg_data)
    print(f"Status: {r_reg.status_code}")
    print(f"Response: {r_reg.text}")
except Exception as e:
    print(f"Exception: {e}")

print("\n=== Testing Login ===")
login_data = {
    "username": "test2@test.com",
    "password": "password123"
}
try:
    r_login = requests.post(url_base + "login/", json=login_data)
    print(f"Status: {r_login.status_code}")
    print(f"Response: {r_login.text}")
except Exception as e:
    print(f"Exception: {e}")
