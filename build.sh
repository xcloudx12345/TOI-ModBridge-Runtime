#!/usr/bin/env bash
set -euo pipefail
umask 077
cd "$(dirname "$0")"
: "${TOI_KEYS:?Private signing directory}" "${CECIL:?Path to Mono.Cecil 0.11}"
mode=$1
export MODE="$mode"
export STORY22=0 STORY23=0
if [[ "$mode" == module ]]; then
 rev=${2:-21}
 [[ "$rev" =~ ^[1-9][0-9]{1,8}$ ]] && ((rev>=17)) || { echo 'Invalid module revision' >&2; exit 2; }
 if ((rev>=22)); then export STORY22=1; fi
 if ((rev>=23)); then export STORY23=1; fi
fi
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
python3 module.py patched/runtime.zip TOI_v21.toirt 21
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
python3 tests/test19.py
python3 tests/test20.py
python3 tests/test21.py
python3 tests/test22.py
if [[ -n "${DOTNET8:-}" ]]; then bash tests/portable20.sh; fi
javac -d orderclasses LoadPlan.java tests/OrderTest.java
java -ea -cp orderclasses com.guigugame.modbridge.OrderTest
if [[ -n "${DOTNET8:-}" ]]; then
 mcs -out:OrderTest.exe tests/Order21.cs
 cp PortableTest.runtimeconfig.json OrderTest.runtimeconfig.json
 "$DOTNET8" OrderTest.exe patched/ManagedStudyCompat.dll
 bash tests/order21.sh
 bash tests/drama25.sh
 if [[ "$STORY22" == 1 ]]; then bash tests/story22.sh; fi
fi
mcs -out:StartupTest.exe Startup19.cs tests/Startup19.cs
mono StartupTest.exe
if [ "$mode" = apk ]; then
 python3 tests/pack24.py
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
if [[ "$mode" == module && -n "${2:-}" && "$2" != 21 ]]; then
 python3 module.py patched/runtime.zip "TOI_v$2.toirt" "$2"
 java -Xmx384m -ea -cp testclasses:jclasses com.guigugame.modbridge.ModuleTest "$2"
 rm TOI_v21.toirt
fi
sha256sum TOI_*.toirt
echo "Verified outputs in $work"
