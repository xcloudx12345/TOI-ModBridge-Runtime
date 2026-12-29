set -eo pipefail
mkdir -p patched
observer=()
if [[ "${STORY22:-0}" == 1 ]]; then observer=(Story22.cs); fi
if [[ "${STORY23:-0}" == 1 ]]; then observer+=(-define:STORY23 Story23.cs); fi
bash compile -optimize+ -r:current/0Harmony.dll Routes.cs Startup19.cs Drama25.cs "${observer[@]}" -out:Routes.dll
bash compile -optimize+ Live.cs -out:Live.dll
bash compile -optimize+ Portable20.cs -out:Portable20.dll
bash compile -optimize+ Order21.cs ModDetails26.cs -out:Order21.dll
mcs -r:"$CECIL" fix17.cs
mono fix17.exe
python3 tests/check17.py patched
