set -eu
python3 - <<'PY'
import zipfile,json
z=zipfile.ZipFile('patched/runtime.zip');z.extractall('testroot',json.load(open('build.json'))['files'])
PY
javac -cp jclasses -d testclasses tests/android/*/*.java tests/Test.java
java -ea -cp testclasses:jclasses com.guigugame.modbridge.Test
for lib in BridgeRuntime BundlePreparation; do
 mono scan.exe patched/$lib.dll BundleConversion IsSupportedBundleV11 > $lib.predicate
 mono scan.exe patched/$lib.dll BundleConversion Convert > $lib.convert
 grep -q 'call System.Boolean GGBH.ModBridge.BundleConversion::IsSupportedBundleV11' $lib.convert
 grep -q 'get_TypeTreeEnabled' $lib.convert
 grep -q 'get_TargetPlatform' $lib.convert
done
cat BridgeRuntime.predicate
mcs -r:"$CECIL" -out:Predicate.exe tests/Predicate.cs
mono Predicate.exe patched/BridgeRuntime.dll patched/BundlePreparation.dll
