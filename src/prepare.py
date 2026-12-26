import os,hashlib,zipfile,io
from pathlib import Path as P
if os.getenv('TOI_BASE_RUNTIME') and os.environ['MODE']=='module':
 src=P(os.environ['TOI_BASE_RUNTIME']);data=src.read_bytes()
 if hashlib.sha256(data).hexdigest()!='302f41f7bf9da8143e99fcdafd0aa3ef7b97dee5733f7d4b091cffe9e879350d':raise ValueError('Expected v16 runtime.zip')
 P('runtime.zip').write_bytes(data)
else:
 apk=P(os.environ['APK'])
 with apk.open('rb') as f:
  if hashlib.file_digest(f,'sha256').hexdigest()!='c1d4a52da63252f439eb5b8b624a6555af2ec0122f3881a6b84f5b348d412f09':raise ValueError('Expected international v16 Ink Dynamic')
 with zipfile.ZipFile(apk) as z:
  P('runtime.zip').write_bytes(z.read('assets/modbridge/runtime.zip'))
  P('base.dex').write_bytes(z.read('classes2.dex'))
  for name in z.namelist():
   if name.startswith('lib/arm64-v8a/') and name.endswith('.so'):z.extract(name,'audit/base')
with zipfile.ZipFile('runtime.zip') as z:z.extractall('rt')
for name in ['interop','dotnet','Il2CppInterop.Common.dll']:P(name).symlink_to('rt/'+name)
P('current').symlink_to('rt')
