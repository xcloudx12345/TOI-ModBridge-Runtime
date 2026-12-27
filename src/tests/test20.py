import io,json,zipfile
from diagnose import analyze
sid='9-session'
def report(signal='SIGKILL',fatal='',delay=1254,session=sid,pid=9,reverse=False,fail=0):
 b=io.BytesIO()
 def event(msg,**extra):return dict(session=sid,pid=9,timeUtc='2026-12-26T00:00:00Z',message=msg,mod='MOD_B98Qea',**extra)
 rows=[event('[NIQIU-FIX9][PortableFile] Exists overlay failed; path=/a rawExists=True exception=System.IO.IOException: Writable package file contains a linked path'),event("System.IO.FileNotFoundException: '/ModAssets/Fatury/Sounds/BG/1.wav'")]
 rows[1]['mod']='Fatury'
 rows.extend([event('[VideoPortraits][Runtime] 收到 Unity 退出事件'),event('[VideoPortraits][RuntimeExitTiming] runtime=1 scope=process-stop status=complete totalMs=20 phase=processExit failures='+str(fail))])
 if reverse:rows.reverse()
 with zipfile.ZipFile(b,'w') as z:
  z.writestr('diagnostic-session.json',json.dumps(dict(session=sid,pid=9)))
  z.writestr('process-exits.json',json.dumps(dict(session=session,sessionPid=pid,sessionExit=dict(pid=9,status=9,signalName=signal,reasonName='SIGNALED',timestampUnixMs=1798243200000+delay),gameExitLog=fatal)))
  for name in ['events.jsonl','alerts.jsonl']:z.writestr(name,chr(10).join(map(json.dumps,rows)))
  z.writestr('managed.log',chr(10).join('[session='+sid+'][pid=9] '+x['message'] for x in rows))
 return analyze(b)
s=report();ok='Unity đã hoàn tất dọn dẹp'
assert ok in s and 'SIGKILL' in s and 'Overlay (1)' in s and 'Âm thanh Fatury thiếu (1)' in s and 'MANAGED (' not in s and 'OTHER (' not in s,s
for opts in [dict(signal='SIGSEGV'),dict(signal='SIGABRT'),dict(fatal='12-26 00:00:00.123 9 1 F libc : fatal'),dict(delay=-1),dict(delay=60000),dict(session='older'),dict(pid=1),dict(reverse=True),dict(fail=1)]:assert ok not in report(**opts),opts
print('PASS v20 shutdown evidence, PID, timing, overlay and missing audio')
