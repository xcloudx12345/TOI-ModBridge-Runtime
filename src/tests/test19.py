import io,json,zipfile
from diagnose import analyze
b=io.BytesIO()
with zipfile.ZipFile(b,'w') as z:
 for suffix,pid in [('',20),('.previous',10),('.previous.2',5)]:
  sid=f'{pid}-test'
  z.writestr('diagnostic-session.json'+suffix,json.dumps(dict(session=sid,pid=pid)))
  rows=[dict(message='[W19] patch.begin 2 Example'),dict(message='[W19] patch.end 2',session='wrong')]
  if pid==20:rows.extend([dict(mod='Fatury',command='InitModMain',status='initialized',message='ok'),dict(mod='Fatury',message="FileNotFoundException: '/ModAssets/Fatury/Sounds/BG/a.wav'"),dict(message='[W19] patch.end 2'),dict(message='[W19] tick.begin')])
  z.writestr("events.jsonl"+suffix,chr(10).join(json.dumps(dict({"session":sid,"pid":pid,"timeUtc":"2026-12-26T04:28:16Z"},**e)) for e in rows))
 z.writestr("managed.log","System.IO.FileAccess"+chr(10)+"EACCES open()")
 z.writestr('process-exits.json',json.dumps(dict(session='20-test',history=[dict(pid=10,signalName='SIGABRT',timestampUnixMs=1798259298024,traceAvailable=False),dict(pid=5,signalName='SIGBUS',timestampUnixMs=123)],gameExitLog='12-26 11:28:18.024 10 41 F libc : unrelated')))
s=analyze(b);a,c=s.split('PID 10 |');c,d=c.split('PID 5 |')
assert 'STORAGE (1)' in s and 'SIGBUS' not in d.split('TOI v')[0],s
assert 'Fatury InitModMain=initialized' in a and 'Âm thanh Fatury thiếu (1)' in a and 'tick.begin' in a and 'chưa thấy patch.end' not in a,s
assert 'SIGABRT' in c and 'chưa thấy patch.end 2' in c and 'unrelated' not in s and 'Fatury InitModMain=initialized' not in c,s
print('PASS startup, stale PID, marker pairing, file access and Fatury audio')
