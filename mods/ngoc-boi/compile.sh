set -eu
s=$(cd "$(dirname "$0")" && pwd)
r=$rt/dotnet/shared/Microsoft.NETCore.App/8.0.6
mkdir -p raw checked
mcs -target:library -nostdlib $(printf ' -r:%s' "$r"/{mscorlib,netstandard,System.Private.CoreLib,System.Runtime,System.Collections,System.Reflection}.dll "$rt"/{Il2CppInterop.Runtime,Il2CppInterop.Common}.dll "$rt"/interop/{Il2Cppmscorlib,UnityEngine.AndroidJNIModule,UnityEngine.CoreModule,UnityEngine.UI,UnityEngine.UIModule}.dll) -resource:dex/classes.dex,jade.dex -out:raw/MOD_NgocB1.dll "$s"/{Bridge,Manager}.cs
