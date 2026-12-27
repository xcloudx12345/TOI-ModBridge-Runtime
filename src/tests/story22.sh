set -eu
d=$(mktemp -d "$PWD/test-story.XXXXXXXX")
cp patched/BridgeRuntime.dll patched/MobileMusiRuntime.dll tests/story22/*.cs tests/order21/List.cs "$d/"
cp PortableTest.runtimeconfig.json "$d/Story.runtimeconfig.json"
cd "$d"
echo 'namespace Il2CppSystem.Collections.Generic { public class Dictionary<K,V>:System.Collections.Generic.Dictionary<K,V> {} }' >> List.cs
mcs -target:library -out:Il2Cppmscorlib.dll List.cs
mcs -target:library -r:Il2Cppmscorlib.dll -out:Assembly-CSharp.dll Game.cs
mcs -target:library -out:MFrameworkAndroidRewrite.dll Logger.cs
mcs -target:library -out:UnityEngine.CoreModule.dll Unity.cs
mcs -target:library -out:Il2CppInterop.Runtime.dll Interop.cs
mcs -r:UnityEngine.CoreModule.dll -r:Il2Cppmscorlib.dll -r:Assembly-CSharp.dll -r:MFrameworkAndroidRewrite.dll Story.cs
"$DOTNET8" Story.exe
