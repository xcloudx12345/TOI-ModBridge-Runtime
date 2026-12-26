set -eo pipefail
mkdir -p patched
for t in Routes Live;do bash compile -optimize+ "$t.cs" -out:"$t.dll";done
mcs -r:"$CECIL" fix17.cs
mono fix17.exe
python3 tests/check17.py patched
