set -eu
src=$(cd "$(dirname "$0")" && pwd)
cp "$src/../base.json" "$src/../module.py" "$src/../../module.pub" .
python3 "$src/package.py" ../ink31/patched
python3 module.py patched/runtime.zip TOI_v32.toirt 32
python3 "$src/../tests/upgrade.py"
javac -cp ../ink31/jclasses -d testclasses "$src"/../tests/android/*/*.java "$src/../tests/ModuleTest.java"
java -Xmx384m -ea -cp testclasses:../ink31/jclasses com.guigugame.modbridge.ModuleTest 32
