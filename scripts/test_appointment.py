import json
import urllib.request
import urllib.error

url = 'http://localhost:8081/appointments'
headers = {
    'Content-Type': 'application/json',
    'Authorization': 'Bearer eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJwYXRpZW50MUBleGFtcGxlLmNvbSIsInJvbGUiOiJQQVRJRU5UIiwidXNlcklkIjo1LCJpYXQiOjE3ODAwMzgwMTEsImV4cCI6MTc4MDA0NTIxMX0.qxJAbkxxjTygpxBNAOJCQbectV1h6rA7MBbz9XYyBDGoap6p9vmSagW6CQ8VdhG3'
}
payload = {
    'patientId': 5,
    'doctorId': 6,
    'appointmentDate': '2026-06-15',
    'time': '14:00:00',
    'reason': 'Test consult'
}
request = urllib.request.Request(url, data=json.dumps(payload).encode('utf-8'), headers=headers, method='POST')
try:
    with urllib.request.urlopen(request, timeout=30) as response:
        print(response.status)
        print(response.read().decode('utf-8'))
except urllib.error.HTTPError as e:
    print('HTTP', e.code)
    print(e.read().decode('utf-8', errors='replace'))
except urllib.error.URLError as e:
    print('URL error', e)
