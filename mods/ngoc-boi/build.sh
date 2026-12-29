set -eu
s=$(cd "$(dirname "$0")" && pwd)
mkdir -p dex
classes=$(mktemp -d ./jade-classes.XXXXXX)
trap 'rm -rf -- "$classes"' EXIT
javac -encoding UTF-8 -d "$classes" "$s/tools/Pond.java"
java -Djava.awt.headless=true -cp "$classes" Pond pond.jpg night.jpg ornaments.png
python3 "$s/tools/embed.py" "$classes/PondArt.java" pond.jpg night.jpg ornaments.png
javac -encoding UTF-8 -source 8 -target 8 -cp "$ANDROID_JAR" -d "$classes" "$s"/*.java "$classes/PondArt.java"
java -cp "$BT/d8.jar" com.android.tools.r8.D8 --min-api 26 --lib "$ANDROID_JAR" --output dex "$classes"/ink/jade/*.class
bash "$s/compile.sh"
