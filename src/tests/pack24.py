"""Use the checked v16 bridge in a tiny APK to test the normal release path."""
import hashlib, os, subprocess, sys, tempfile, zipfile
from pathlib import Path
src=Path(__file__).resolve().parents[1]
lib='lib/arm64-v8a/libggbhbridge.so'
with tempfile.TemporaryDirectory() as tmp, zipfile.ZipFile(os.environ['APK']) as base:
    root=Path(tmp)
    (root/'scroll').symlink_to(src/'scroll',target_is_directory=True)
    (root/'patched').mkdir()
    for name in ('classes2.dex','runtime.zip'):(root/'patched'/name).write_bytes(b'new')
    with zipfile.ZipFile(root/'input.apk','w') as z:
        for name in ('AndroidManifest.xml','assets/modbridge/runtime.zip','classes2.dex','assets/modbridge/ui/dawn.png','assets/modbridge/ui/night.png'):z.writestr(name,b'old')
        z.writestr(lib,base.read(lib))
    subprocess.run([sys.executable,str(src/'pack.py')],cwd=root,env=dict(os.environ,APK=str(root/'input.apk')),check=True)
    with zipfile.ZipFile(root/'unsigned.apk') as z:
        assert hashlib.sha256(z.read(lib)).hexdigest()=='544ad7fd8064317725bc6298189a5c77a52f438ca08df21fec1e2ff126ce66d5','v24 bridge missing from regular APK'
        assert z.read('AndroidManifest.xml')==b'old' and z.read('classes2.dex')==b'new' and z.testzip() is None
print('PASS ordinary APK pack retains verified v24 bridge')
