import requests
import sys
try:
    url = 'https://dissociable-sportier-chuck.ngrok-free.dev/api/accounts/sso-login/'
    r = requests.post(url, json={'domain':'dbr.com'})
    print(f"URL: {url}")
    print(f"Status: {r.status_code}")
    print(f"Response: {r.text}")
except Exception as e:
    print(f"Exception: {e}")
