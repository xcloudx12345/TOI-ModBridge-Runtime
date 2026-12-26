import io,zipfile,json
from diagnose import timeline
s=timeline('/sdcard/Download/Horus/guigu-diagnostics-20261226-090206.zip').split('PID 20023')[0]
assert '27504' in s and '231 ms' in s and 'chưa có mốc DynamicExistsPrefix' in s,s
for msg in ('body.mod.hit','body.game.begin','body.game.hit','body.game.miss','body.game.error'):
 b=io.BytesIO()
 with zipfile.ZipFile(b,'w') as z:
  z.writestr('diagnostic-session.json',json.dumps(dict(session='w',pid=30)))
  z.writestr('events.jsonl','\n'.join(json.dumps(dict(session=s,pid=30,message=m)) for s,m in [('w','[W16] body.enter'),('w','[W16] '+msg),('other','[W16] wrong')]))
 out=timeline(b);assert msg in out and 'wrong' not in out,out
print('PASS 090206 before prefix, game/mod decisions, session isolation')
