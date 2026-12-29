#!/usr/bin/env bash
# Build the v30 update in a new staging directory from the v29 runtime ZIP.
set -euo pipefail
umask 077
p=$(cd "$(dirname "$0")" && pwd)
: "${CECIL:?Path to Mono.Cecil}" "${DOTNET8:?Path to .NET 8 runtime}" "${TOI_KEYS:?Signing directory}"
input=$(realpath "$1")
mkdir base29 patched
printf '%s  %s\n' 48403348667aff8b4897844eb615312c8ab5f2b29f085abdbde1e2298160bb5f "$input" | sha256sum -c -
python3 -m zipfile -e "$input" base29
rt=$PWD/base29
r=$rt/dotnet/shared/Microsoft.NETCore.App/8.0.6
mcs -target:library -optimize+ -nostdlib -r:$r/netstandard.dll,$r/mscorlib.dll,$r/System.Private.CoreLib.dll,$r/System.Runtime.dll,$r/System.Threading.dll,$rt/MFrameworkAndroidRewrite.dll "$p/Reload30.cs" -out:Helper.dll
mcs -r:"$CECIL" -out:Patch.exe "$p/Patch.cs"
mono Patch.exe "$rt"
mcs -r:"$CECIL" -out:Replay.exe "$p/Replay.cs"
mcs -out:FramesTest.exe "$p/FramesTest.cs"
echo '{"runtimeOptions":{"tfm":"net8.0","framework":{"name":"Microsoft.NETCore.App","version":"8.0.6"}}}' >FramesTest.runtimeconfig.json
mono Replay.exe patched/MobileMusiRuntime.dll patched/BridgeRuntime.dll "$rt"
"$DOTNET8" FramesTest.exe
python3 - "$input" <<'PY'
import zipfile,copy,sys,pathlib
changes={'BridgeRuntime.dll','MobileMusiRuntime.dll'}
with zipfile.ZipFile(sys.argv[1]) as src:
 with zipfile.ZipFile('patched/runtime.zip','w') as out:
  for i in src.infolist():
   b=(pathlib.Path('patched')/i.filename).read_bytes() if i.filename in changes else src.read(i)
   out.writestr(copy.copy(i),b,compresslevel=6)
 with zipfile.ZipFile('patched/runtime.zip') as result:
  assert src.namelist()==result.namelist()
  assert {n for n in src.namelist() if src.read(n)!=result.read(n)}==changes
PY
cp "$p/../base.json" "$p/../../module.pub" .
python3 "$p/../module.py" patched/runtime.zip TOI_v30.toirt 30
