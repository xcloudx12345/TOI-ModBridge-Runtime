set -eo pipefail
python3 pack.py
bash sign.sh
python3 verify.py | tee verify.log
