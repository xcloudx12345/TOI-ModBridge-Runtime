from diagnose import timeline
import json,io,zipfile
b=io.BytesIO()
with zipfile.ZipFile(b,'w') as z:
 z.writestr('diagnostic-session.json',json.dumps(dict(session='12-a',pid=12)))
 z.writestr('process-exits.json',json.dumps(dict(session='12-a',sessionExit=dict(pid=12,signalName='SIGABRT',traceAvailable=False),gameExitLog=chr(10).join(['12-26 07:18:24.650 12 55 F libc : test']*2+['12-26 07:18:24.650 13 56 F libc : unrelated']))))
 z.writestr('events.jsonl',chr(10).join(json.dumps(dict(pid=12,session=s,message='[W13] '+m)) for s,m in [('12-b','wrong-event'),('12-a','zoom.popup'),('12-a','card.select')]))
 z.writestr('v11-game.log',chr(10).join(['1 pid=12 stage=bootstrap.return [W12] threads 55=UnityMain','1 pid=13 stage=bootstrap.return [W12] threads 55=WrongThread']))
s=timeline(b);assert 'UnityMain' in s and 'WrongThread' not in s and 'wrong-event' not in s and 'unrelated' not in s and s.count('libc : test')==1 and s.index('zoom.popup')<s.rindex('card.select'),s
s=timeline('/sdcard/Download/Horus/guigu-diagnostics-20261226-074510.zip');assert s.count('SIGABRT')==3 and s.count('avatar-frame')==2 and 'PortraitModel.CreateModel' in s and 'Không có dòng fatal' in s
print('PASS PID + session isolation, repeated fatal lines, thread mapping, W13 order and three real processes')
