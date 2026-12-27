import os,zipfile as Z,struct,copy,pathlib,shutil
from native24 import LIB,adapt
P=pathlib.Path
src=Z.ZipFile(os.environ['APK']);tail=src.getinfo('assets/modbridge/runtime.zip').header_offset;updated={'assets/modbridge/runtime.zip':'patched/runtime.zip','classes2.dex':'patched/classes2.dex'}
for name in ('dawn.png','night.png'):updated['assets/modbridge/ui/'+name]='scroll/'+name
if src.getinfo(LIB).header_offset<tail:raise ValueError('Bridge outside APK rewrite range')
P('patched/bridge.so').write_bytes(adapt(src.read(LIB)))
updated[LIB]='patched/bridge.so'
with open(os.environ['APK'],'rb') as inp,open('unsigned.apk','wb') as out:
 remain=tail
 while remain:
  chunk=inp.read(min(4194304,remain));assert chunk;out.write(chunk);remain-=len(chunk)
 with Z.ZipFile(out,'w') as w:
  for item in sorted(src.infolist(),key=lambda x:x.header_offset):
   n=item.filename;i=copy.copy(item)
   if i.header_offset<tail:
    w.filelist.append(i);w.NameToInfo[n]=i;continue
   if n in ('META-INF/GRAFT.SF','META-INF/GRAFT.RSA','META-INF/MANIFEST.MF'):continue
   b=P(updated[n]).read_bytes() if n in updated else src.read(item)
   if i.compress_type==0:
    align=16384 if n.endswith('.so') else 4;pad=(-(out.tell()+30+len(n.encode())+6))%align;i.extra=struct.pack('<HHH',0xd935,pad+2,align)+bytes(pad)
   w.writestr(i,b)
  for name in ('river.jpg','moon.jpg','rod.png','stroke.png'):
   w.writestr('assets/modbridge/ui/'+name,P('scroll',name).read_bytes(),compress_type=Z.ZIP_DEFLATED)
print('Packed',P('unsigned.apk').stat().st_size,flush=True)
