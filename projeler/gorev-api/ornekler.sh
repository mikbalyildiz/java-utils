#!/usr/bin/env sh
# curl walkthrough of the API. Start the server first: mvn -q exec:java
set -eu
TABAN="${TABAN:-http://localhost:8080}"

echo "== create"
curl -s -X POST "$TABAN/api/gorevler" -H 'Content-Type: application/json' \
     -d '{"baslik":"Süt al","aciklama":"Market dönüşü"}'
echo

echo "== list"
curl -s "$TABAN/api/gorevler"
echo

echo "== complete"
curl -s -X PUT "$TABAN/api/gorevler/1" -H 'Content-Type: application/json' \
     -d '{"tamamlandi":true}'
echo

echo "== filter"
curl -s "$TABAN/api/gorevler?durum=tamam"
echo

echo "== validation error"
curl -s -X POST "$TABAN/api/gorevler" -H 'Content-Type: application/json' -d '{"baslik":""}'
echo

echo "== delete"
curl -s -o /dev/null -w 'HTTP %{http_code}\n' -X DELETE "$TABAN/api/gorevler/1"
