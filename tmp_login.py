import json
import urllib.request
import urllib.error
url = "http://localhost:8085/login"
data = json.dumps({"email":"patient@example.com","password":"password123"}).encode("utf-8")
req = urllib.request.Request(url, data=data, headers={"Content-Type":"application/json"})
try:
    resp = urllib.request.urlopen(req, timeout=20)
    body = resp.read().decode()
    print("OK", body)
except urllib.error.HTTPError as e:
    print("ERR", e.code)
    print(e.read().decode())
except Exception as e:
    print("EXC", e)
