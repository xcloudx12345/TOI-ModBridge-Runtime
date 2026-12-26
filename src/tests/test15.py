from diagnose import timeline
import json,zipfile,io
b=io.BytesIO()
with zipfile.ZipFile(b,'w') as z:
 z.writestr('diagnostic-session.json',json.dumps(dict(session='s',pid=24)))
 z.writestr('events.jsonl',chr(10).join(json.dumps(dict(pid=24,session=s,message=m)) for s,m in [('s','[W15] dynPortraitEnabled=true'),('s','[W15] dynPortraitPlayAnimEnabled=false'),('s','[W15] DynamicExistsPrefix'),('s','main-preview-step provider=native body=58001 modelKind=dynamic'),('other','main-preview-step provider=native body=21111 modelKind=static')]))
s=timeline(b);assert 'dynPortraitEnabled=true' in s and 'dynPortraitPlayAnimEnabled=false' in s and 'DynamicExistsPrefix' in s and '58001' in s and 'dynamic' in s and '21111' not in s,s
s=timeline('/sdcard/Download/Horus/guigu-diagnostics-20261226-082337.zip');assert '58001' in s and 'static' in s,s
print('PASS model selection, flags, session isolation and v13 static record')
