#!/usr/bin/env bash
set -euo pipefail
umask 077
cd "$(dirname "$0")"
: "${TOI_KEYS:?Private signing directory}" "${CECIL:?Path to Mono.Cecil 0.11}"
mode=$1
export MODE="$mode"
if [[ "$mode" == apk || -z "${TOI_BASE_RUNTIME:-}" ]]; then : "${APK:?Absolute path to v16 APK}"; fi
if [[ -n "${PYTHONOPTIMIZE:-}" ]]; then echo 'Python assertions required'; exit 1; fi
case "$mode" in module|apk) ;; *) echo 'Usage: bash build.sh module|apk' >&2;exit 2;; esac
mkdir -p out
work=$(mktemp -d "$PWD/out/build.XXXXXXXX")
echo "Work directory $work"
cp -R src/. "$work/";cp module.pub "$work/"
cd "$work"
export PYTHONPATH=.:${PYTHONPATH:-}
python3 prepare.py
mcs -r:"$CECIL" scan.cs
bash managed.sh
python3 runtime.py
python3 module.py patched/runtime.zip TOI_v17.toirt 17
mcs -r:"$CECIL" -main:RunMerged -out:RunMerged.exe tests/RunMerged.cs tests/Scenario17.cs
FIRST=F mono RunMerged.exe
FIRST=M mono RunMerged.exe
mcs -out:LiveTest.exe Live.cs tests/LiveTest.cs
mono LiveTest.exe
for test in Route Flush Interop DrawPath; do mcs -r:"$CECIL" -out:"$test.exe" "tests/$test.cs"; done
mono Route.exe patched/MobileMusiRuntime.dll
mono Flush.exe rt/DetailedDiagnostics.dll
mono Interop.exe interop/Assembly-CSharp.dll rt/MFrameworkAndroidRewrite.dll
python3 tests/analyzer.py
python3 tests/test17.py
if [ "$mode" = apk ]; then
 export BASE_SMALI=$PWD/base-smali
 java org.jf.baksmali.Main disassemble base.dex -o "$BASE_SMALI"
 bash dex.sh
 bash module-test.sh
 mono DrawPath.exe
 bash release.sh
else
 python3 keygen.py
 javac -d jclasses tests/android/*/*.java Payload.java ModuleKey.java V11Trace.java RuntimeModule.java
 bash module-test.sh
fi
if [[ "$mode" == module && -n "${2:-}" && "$2" != 17 ]]; then
 [[ "$2" =~ ^[1-9][0-9]{1,8}$ ]] || exit 2
 python3 module.py patched/runtime.zip "TOI_v$2.toirt" "$2"
 rm TOI_v17.toirt
fi
sha256sum TOI_*.toirt
echo "Verified outputs in $work"
