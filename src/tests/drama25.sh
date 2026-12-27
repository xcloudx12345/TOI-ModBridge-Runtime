set -eu
d=$(mktemp -d "$PWD/test-drama.XXXXXXXX")
cp patched/MobileMusiRuntime.dll tests/drama25/*.cs tests/story22/Logger.cs "$d/"
cp PortableTest.runtimeconfig.json "$d/Fatury.runtimeconfig.json"
cd "$d"
mcs -target:library -out:Assembly-CSharp.dll Game.cs
mcs -target:library -out:MFrameworkAndroidRewrite.dll Logger.cs
mcs -target:library -out:0Harmony.dll Harmony.cs
mcs -r:0Harmony.dll -r:Assembly-CSharp.dll Fatury.cs
"$DOTNET8" Fatury.exe
