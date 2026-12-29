set -eu
key=$TOI_KEYS
java -Xmx512m -jar "$BT/apksigner.jar" sign --ks "$key/test.p12" --ks-pass "file:$key/pass" --ks-key-alias toiv11 --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled true --v4-signing-enabled false --out "$OUTPUT" unsigned.apk
java -Xmx512m -jar "$BT/apksigner.jar" verify --verbose --print-certs "$OUTPUT" >signature.txt
head -12 signature.txt
