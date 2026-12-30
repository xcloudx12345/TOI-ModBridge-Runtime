set -eu
python3 keygen.py
mkdir -p jclasses jdex
javac -encoding UTF-8 -source 8 -target 8 -cp "$ANDROID_JAR" -d jclasses Disclosure.java StorageState31.java Payload.java V11Trace.java RuntimeModule.java ModuleKey.java ModuleUi.java InkPanel.java LoadPlan.java OrderUi.java ModDetails.java ModCache.java tests/detail27/PanelReader43.java
java -cp "$BT/d8.jar" com.android.tools.r8.D8 --min-api 25 --lib "$ANDROID_JAR" --output jdex jclasses/com/guigugame/modbridge/*.class
java org.jf.baksmali.Main disassemble jdex/classes.dex -o trace
python3 reader43.py
