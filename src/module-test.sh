set -eu
python3 tests/upgrade.py
javac -cp jclasses -d testclasses tests/android/*/*.java tests/ModuleTest.java
java -Xmx384m -ea -cp testclasses:jclasses com.guigugame.modbridge.ModuleTest "$REV"
