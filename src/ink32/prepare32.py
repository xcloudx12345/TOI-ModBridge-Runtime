import hashlib,zipfile,json,os
from pathlib import Path as P
sha=lambda b:hashlib.sha256(b).hexdigest()
info=json.loads(P('../ink32/build.json').read_text())
with zipfile.ZipFile(os.environ['APK']) as apk:
 assert apk.read('classes2.dex')==P('../ink32/patched/classes2.dex').read_bytes()
 assert sha(apk.read('assets/modbridge/runtime.zip'))==info['runtime']
raw=P('patched/runtime.zip').read_bytes();info['runtime']=sha(raw)
module=P('TOI_v32.toirt').read_bytes();assert module[388+int.from_bytes(module[:4],'big'):]==raw
with zipfile.ZipFile('patched/runtime.zip') as z:
 for name in info['files']:
  data=z.read(name); row=[len(data),sha(data)]
  if name not in ('BundlePreparation.dll','BridgeRuntime.dll'):assert row==info['files'][name]
  else:assert b'InkBC7' in data
  info['files'][name]=row
assert list(info['files'])[5:7]==['BundlePreparation.dll','BundlePreparation.runtimeconfig.json']
P('build.json').write_text(json.dumps(info,indent=2))
P('Payload.java').write_text('package com.guigugame.modbridge; class Payload { static final String ID="'+info['runtime']+'"; static final int PREP=7; static final String[][] FILES={'+','.join('{"%s","%s","%s"}'%(n,size,h) for n,(size,h) in info['files'].items())+'}; }')
print(info['runtime'])
