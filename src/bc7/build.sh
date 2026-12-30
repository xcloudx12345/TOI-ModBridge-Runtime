set -eu
src=$(cd "$(dirname "$0")" && pwd)
v31=../ink31/patched
r=$(dirname "$DOTNET8")/shared/Microsoft.NETCore.App/8.0.6
mkdir -p patched
mcs -nostdlib -r:"$r/System.Private.CoreLib.dll" -target:library -optimize+ -out:InkBC7.dll "$src/InkBC7.cs"
mcs -r:"$CECIL" -out:Patch.exe "$src/Patch.cs"
mono Patch.exe "$v31/BundlePreparation.dll" "$v31/BridgeRuntime.dll"
