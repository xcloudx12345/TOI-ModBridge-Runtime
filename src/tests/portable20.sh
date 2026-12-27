set -eu
mcs -out:PortableTest.exe tests/Portable20.cs
echo '{"runtimeOptions":{"tfm":"net8.0","framework":{"name":"Microsoft.NETCore.App","version":"8.0.6"}}}' > PortableTest.runtimeconfig.json
dir=$(mktemp -d "$PWD/files.XXXXXXXX")
mkdir -p "$dir/source/ModAssets/Fatury/Sounds/BG/test" "$dir/storage/data" "$dir/storage/removed" "$dir/other"
touch "$dir/other/test"
ln -s ../other "$dir/source/outside"
ln -s ../missing "$dir/source/dangling"
ln -s ../../other/test "$dir/storage/data/bad-data"
ln -s ../../other/test "$dir/storage/removed/bad-marker"
ln -s other "$dir/linked-store"
ln -s "$dir/other/test" "$dir/source/ModAssets/Fatury/Sounds/BG/test/2.WAV"
"$DOTNET8" PortableTest.exe "${1:-patched/PortableMods.dll}" "$dir"
