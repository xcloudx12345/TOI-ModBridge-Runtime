set -eo pipefail
python3 -m zipfile -e patched/runtime.zip audit/rt
mcs -r:"$CECIL" audit/inventory.cs
cd audit
mono inventory.exe
python3 native.py
python3 check.py
