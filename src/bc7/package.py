import copy, hashlib, sys, zipfile
from pathlib import Path

base=Path(sys.argv[1])/'runtime.zip'
assert hashlib.sha256(base.read_bytes()).hexdigest()=='ab81c352795ced62fadfc26a662ff498fe3ee03b079159b184a9139c512195bd'
changes={'BundlePreparation.dll','BridgeRuntime.dll'}
out=Path('patched/runtime.zip')
with zipfile.ZipFile(base) as src:
    with zipfile.ZipFile(out,'w') as dst:
        for entry in src.infolist():
            n=entry.filename
            data=src.read(entry)
            if n in changes:
                assert data==(base.parent/n).read_bytes()
                data=(out.parent/n).read_bytes()
            dst.writestr(copy.copy(entry),data,compresslevel=6)
    with zipfile.ZipFile(out) as test:
        assert src.namelist()==test.namelist()
        assert {n for n in src.namelist() if src.read(n)!=test.read(n)}==changes
print('PASS only BundlePreparation.dll and BridgeRuntime.dll changed')
