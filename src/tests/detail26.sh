set -eu
d=$(mktemp -d "$PWD/test-details.XXXXXXXX")
cp patched/ManagedStudyCompat.dll tests/detail26/* "$d/"
cp PortableTest.runtimeconfig.json "$d/Write.runtimeconfig.json"
cd "$d"
mcs -target:library -out:Assembly-CSharp.dll Game.cs
mcs -r:Assembly-CSharp.dll Write.cs
"$DOTNET8" Write.exe
javac -d . ../ModDetails.java Read.java
java -ea -cp . com.guigugame.modbridge.Read
