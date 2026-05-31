import json
import urllib.request
import urllib.error


def request(method, url, payload=None, headers=None):
    data = None
    if payload is not None:
        data = json.dumps(payload).encode('utf-8')
    req = urllib.request.Request(url, data=data, headers=headers or {}, method=method)
    if payload is not None:
        req.add_header('Content-Type', 'application/json')
    try:
        with urllib.request.urlopen(req, timeout=30) as response:
            return json.load(response)
    except urllib.error.HTTPError as e:
        body = e.read().decode('utf-8', errors='replace')
        print('HTTP', e.code, e.reason)
        print(body)
        raise


def main():
    patient = {
        'fullName': 'E2E Patient',
        'email': 'e2e-patient@example.com',
        'password': 'Password123!',
        'role': 'PATIENT'
    }
    doctor = {
        'fullName': 'E2E Doctor',
        'email': 'e2e-doctor@example.com',
        'password': 'Password123!',
        'role': 'DOCTOR'
    }

    for user in (patient, doctor):
        try:
            request('POST', 'http://localhost:8085/register', user)
            print('Registered', user['email'])
        except urllib.error.HTTPError as e:
            if e.code == 409:
                print('Already registered', user['email'])
            else:
                raise

    login = request('POST', 'http://localhost:8085/login', {
        'email': patient['email'],
        'password': patient['password']
    })
    token = login['token']
    patient_id = login['userId']
    headers = {'Authorization': f'Bearer {token}'}

    doctor_login = request('POST', 'http://localhost:8085/login', {
        'email': doctor['email'],
        'password': doctor['password']
    })
    doctor_id = doctor_login['userId']

    print('BOOK APPOINTMENT')
    appointment = request(
        'POST',
        'http://localhost:8081/appointments',
        {
            'patientId': patient_id,
            'doctorId': doctor_id,
            'appointmentDate': '2026-06-15',
            'time': '14:00:00',
            'reason': 'Test consult'
        },
        headers=headers
    )
    print(json.dumps(appointment, indent=2))

    print('LIST PATIENT APPOINTMENTS')
    history = request('GET', f'http://localhost:8081/appointments/{patient_id}', headers=headers)
    print(json.dumps(history, indent=2))

    print('REPORTS FOR PATIENT')
    reports = request('GET', f'http://localhost:8082/reports/{patient_id}', headers=headers)
    print(json.dumps(reports, indent=2))

    print('E2E verification completed successfully')


if __name__ == '__main__':
    main()
