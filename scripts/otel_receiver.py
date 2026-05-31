from http.server import BaseHTTPRequestHandler, HTTPServer
import sys

class Receiver(BaseHTTPRequestHandler):
    def do_POST(self):
        length = int(self.headers.get('content-length', '0'))
        data = self.rfile.read(length) if length else b''
        print(f"RECEIVED {self.path} {self.headers.get('content-type')} {len(data)} bytes")
        sys.stdout.flush()
        self.send_response(200)
        self.end_headers()
        self.wfile.write(b'OK')

    def log_message(self, format, *args):
        return

if __name__ == '__main__':
    server = HTTPServer(('0.0.0.0', 4318), Receiver)
    print('OTLP receiver listening on http://0.0.0.0:4318')
    sys.stdout.flush()
    server.serve_forever()
