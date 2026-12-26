import io,json,zipfile
from diagnose import timeline
for ok in (True,False):
 b=io.BytesIO()
 with zipfile.ZipFile(b,'w') as z:
  z.writestr('diagnostic-session.json',json.dumps(dict(session='s',pid=50)))
  messages=['[W13] zoom.frame','[W14] layers.visit','[W14] layers.compose','[W14] mesh.begin']+(['[W14] mesh.end'] if ok else [])
  z.writestr('events.jsonl',chr(10).join(json.dumps(dict(pid=50,session=s,message=m)) for s,m in [('s',m) for m in messages]+[('x','[W14] mesh.end')]))
 s=timeline(b);assert 'layers.compose' in s and 'mesh.begin' in s and ('    mesh.end' in s)==ok and ('chưa thấy mesh.end' in s)==(not ok),s
s=timeline('/sdcard/Download/Horus/guigu-diagnostics-20261226-082337.zip');assert '29974' in s and 'zoom.frame' in s and '293 ms' in s and 'mesh.begin' not in s,s
print('PASS mesh progress, session isolation, 082337 event-to-exit gap')
