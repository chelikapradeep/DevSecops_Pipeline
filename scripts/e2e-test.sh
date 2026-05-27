#!/usr/bin/env bash
# Simple E2E test for report upload/download (expects services on localhost:8082)
set -e
BASE=http://localhost:8082
EMAIL=patient@example.com
PASS=password123
FILE_PATH=${1:-./sample-report.pdf}
if [ ! -f "$FILE_PATH" ]; then
  echo "Provide a file path to upload, or place 'sample-report.pdf' in the repo root." >&2
  exit 2
fi
TOKEN=$(curl -s -X POST "$BASE/login" -H 'Content-Type: application/json' -d '{"email":"'$EMAIL'","password":"'$PASS'"}' | jq -r .token)
if [ -z "$TOKEN" ] || [ "$TOKEN" == "null" ]; then
  echo "Failed to obtain token" >&2
  exit 3
fi
echo "Token obtained"
UPLOAD_RESPONSE=$(curl -s -X POST "$BASE/reports/upload" -H "Authorization: Bearer $TOKEN" -F "file=@$FILE_PATH")
echo "Upload response: $UPLOAD_RESPONSE"
REPORT_ID=$(echo "$UPLOAD_RESPONSE" | jq -r .id)
if [ -z "$REPORT_ID" ] || [ "$REPORT_ID" == "null" ]; then
  echo "Upload failed" >&2
  exit 4
fi
echo "Report created with id=$REPORT_ID"
DOWNLOAD=$(curl -s -H "Authorization: Bearer $TOKEN" "$BASE/reports/download/$REPORT_ID")
echo "Download meta: $DOWNLOAD"
DOWNLOAD_URL=$(echo "$DOWNLOAD" | jq -r .downloadUrl)
if [[ "$DOWNLOAD_URL" == http* ]]; then
  echo "Fetching file from presigned URL: $DOWNLOAD_URL"
  curl -s -o downloaded-file "$DOWNLOAD_URL"
  echo "Downloaded to ./downloaded-file (size=$(stat -c%s downloaded-file) bytes)"
else
  echo "Download URL not returned or invalid: $DOWNLOAD_URL" >&2
  exit 5
fi

echo "E2E test completed successfully"
