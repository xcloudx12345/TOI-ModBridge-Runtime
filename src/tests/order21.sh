#!/usr/bin/env bash
# Isolate IL2CPP stand-ins from the actual runtime and package tree.
set -eu
testdir=$(mktemp -d "$PWD/test-ordered.XXXXXXXX")
cp patched/ManagedStudyCompat.dll tests/order21/*.cs "$testdir/"
cp order-test/plan "$testdir/load-order-v1.txt"
cp OrderTest.runtimeconfig.json "$testdir/Ordered.runtimeconfig.json"
cd "$testdir"
mcs -target:library -out:Il2Cppmscorlib.dll List.cs
mcs -target:library -r:Il2Cppmscorlib.dll -out:Assembly-CSharp.dll Game.cs
mcs -target:library -out:BridgeRuntime.dll Report.cs
mcs -r:Il2Cppmscorlib.dll -r:Assembly-CSharp.dll Ordered.cs
"$DOTNET8" Ordered.exe
