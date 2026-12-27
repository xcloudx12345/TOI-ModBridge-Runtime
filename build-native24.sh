#!/usr/bin/env bash
set -euo pipefail
umask 077
cd "$(dirname "$0")"
: "${APK:?Absolute path to Ink v21.3}" "${TOI_KEYS:?Signing directory}" "${BT:?Build tools}"
mkdir -p out
repo=$PWD
d=$(mktemp -d "$repo/out/native24.XXXXXXXX")
cd "$d"
echo "Work directory $d"
java -Xmx512m -jar "$BT/apksigner.jar" verify --print-certs "$APK" >original.cert
python3 "$repo/src/native24.py"
bash "$repo/src/sign.sh"
grep 'certificate SHA-256 digest:' original.cert >original.fingerprint
grep 'certificate SHA-256 digest:' signature.txt | cmp - original.fingerprint
mv v21.apk TOI_v24_Ink.apk
python3 "$repo/src/native24.py" TOI_v24_Ink.apk
sha256sum TOI_v24_Ink.apk | tee TOI_v24_Ink.apk.sha256
