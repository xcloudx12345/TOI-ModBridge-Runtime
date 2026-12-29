set -eo pipefail
bash java.sh
javac -cp jclasses:"$ANDROID_JAR" -d testclasses tests/InkHeaderTest.java tests/LongOrderTest.java
java -ea -cp testclasses:jclasses com.guigugame.modbridge.InkHeaderTest
java -ea -cp testclasses:jclasses com.guigugame.modbridge.LongOrderTest
bash tests.sh >tests.log
javac -cp jclasses -d testclasses tests/ThreadTest.java
java -ea -cp testclasses:jclasses com.guigugame.modbridge.ThreadTest
grep PASS tests.log
python3 edit.py
java org.jf.smali.Main assemble -a 25 edit -o patched/classes2.dex
java org.jf.baksmali.Main disassemble patched/classes2.dex -o reread
javac -cp jclasses:"$ANDROID_JAR" -d testclasses tests/IdleTest.java
java -ea -cp testclasses:jclasses:"$ANDROID_JAR" com.guigugame.modbridge.IdleTest
