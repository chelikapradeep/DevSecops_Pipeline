import json
import urllib.request
import urllib.error


def get(url, headers=None):
    request = urllib.request.Request(url, headers=headers or {}, method='GET')
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            return json.load(response)
    except urllib.error.HTTPError as e:
        print('HTTP', e.code, e.reason)
        print('BODY:')
        print(e.read().decode('utf-8', errors='replace'))
        raise


def main():
    headers = {'Authorization': 'Bearer eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJwYXRpZW50MUBleGFtcGxlLmNvbSIsInJvbGUiOiJQQVRJRU5UIiwidXNlcklkIjo1LCJpYXQiOjE3ODAwMzgwMTEsImV4cCI6MTc4MDA0NTIxMX0.qxJAbkxxjTygpxBNAOJCQbectV1h6rA7MBbz9XYyBDGoap6p9vmSagW6CQ8VdhG3'}
    print(get('http://localhost:8082/reports/5', headers=headers))


if __name__ == '__main__':
    main()
