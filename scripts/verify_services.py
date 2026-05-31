import json
import urllib.error
import urllib.request


def post(url, payload, headers=None):
    data = json.dumps(payload).encode('utf-8')
    request = urllib.request.Request(url, data=data, headers=headers or {'Content-Type': 'application/json'}, method='POST')
    with urllib.request.urlopen(request, timeout=30) as response:
        return json.load(response)


def get(url, headers=None):
    request = urllib.request.Request(url, headers=headers or {}, method='GET')
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            return json.load(response)
    except urllib.error.HTTPError as e:
        body = e.read().decode('utf-8', errors='replace')
        print('HTTP', e.code, e.reason)
        print('BODY:', body)
        raise


def main():
    patient = {
        'fullName': 'Test Patient',
        'email': 'patient1@example.com',
        'password': 'Password123!',
        'role': 'PATIENT'
    }
    doctor = {
        'fullName': 'Dr. One',
        'email': 'doctor1@example.com',
        'password': 'Password123!',
        'role': 'DOCTOR'
    }

    for user, label in ((patient, 'PATIENT'), (doctor, 'DOCTOR')):
        print(f'REGISTER {label}')
        try:
            print(json.dumps(post('http://localhost:8085/register', user), indent=2))
        except urllib.error.HTTPError as e:
            if e.code == 409:
                print(f'Already registered: {user["email"]}')
            else:
                raise

    print('LOGIN PATIENT')
    login = post('http://localhost:8085/login', {'email': 'patient1@example.com', 'password': 'Password123!'})
    print(json.dumps(login, indent=2))

    print('REPORTS FOR PATIENT')
    token = login['token']
    patient_id = login['userId']
    headers = {'Authorization': f'Bearer {token}'}
    print(json.dumps(get(f'http://localhost:8082/reports/{patient_id}', headers=headers), indent=2))


if __name__ == '__main__':
    main()
