set -eu
src=$(cd "$(dirname "$0")" && pwd)
r=$(dirname "$DOTNET8")/shared/Microsoft.NETCore.App/8.0.6
cp ../ink31/Jit.runtimeconfig.json Test.runtimeconfig.json
cp Test.runtimeconfig.json Vectors.runtimeconfig.json
mcs -optimize+ -out:Vectors.exe "$src/Vectors.cs" "$src/InkBC7.cs"
python3 "$src/vectors.py"
python3 - <<'PY'
from pathlib import Path
import zipfile
with zipfile.ZipFile('patched/runtime.zip') as z:
    for n in z.namelist():
        if n.endswith('.dll') and not n.startswith('dotnet/'):
            f=Path('patched',Path(n).name)
            if f.exists(): assert f.read_bytes()==z.read(n),n
            else: f.write_bytes(z.read(n))
PY
cp patched/AssetsTools.NET.dll .
mcs -nostdlib -r:$r/netstandard.dll,$r/mscorlib.dll,$r/System.Private.CoreLib.dll,$r/System.Runtime.dll,$r/System.Collections.dll,$r/System.Linq.dll,$r/System.Console.dll,$r/System.IO.FileSystem.dll,AssetsTools.NET.dll -out:Test.exe "$src/Test.cs"
python3 "$src/unpack_test.py" "$1"
if "$DOTNET8" Test.exe ../ink31/patched/BundlePreparation.dll expanded old31all > baseline.log; then exit 1; fi
grep 'Passed 462, failed 5' baseline.log
test "$(grep -c 'decoder: 25;' baseline.log)" = 5
for lib in BundlePreparation BridgeRuntime; do
    "$DOTNET8" Test.exe patched/$lib.dll expanded result$lib > "$lib.log"
    grep 'Passed 467, failed 0' "$lib.log"
done
for d in expanded resultBundlePreparation resultBridgeRuntime; do
    mkdir -p "$d-pixels"
    "$DOTNET8" Test.exe scan "$d"/*/ModRes/AssetBundle/assets/firelotus/maps "$d-pixels" > "$d-pixels.tsv"
done
python3 "$src/check.py"
