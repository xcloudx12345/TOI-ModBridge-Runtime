from pathlib import Path as P
import json,zipfile,hashlib,copy
sha=lambda b:hashlib.sha256(b).hexdigest()
info=json.loads(P('base.json').read_text());assert sha(P('runtime.zip').read_bytes())==info['runtime']=='302f41f7bf9da8143e99fcdafd0aa3ef7b97dee5733f7d4b091cffe9e879350d'
changes=['ManagedStudyCompat.dll','PortableMods.dll','BridgeRuntime.dll','MobileMusiRuntime.dll','UnityEngine.Il2CppAssetBundleManager.dll','Il2CppInterop.Runtime.dll']
with zipfile.ZipFile('runtime.zip') as src,zipfile.ZipFile('patched/runtime.zip','w') as dst:
 for i in src.infolist():
  b=(P('patched')/i.filename).read_bytes() if i.filename in changes else src.read(i)
  if i.filename in changes:info['files'][i.filename]=[len(b),sha(b)]
  if i.filename=='BundlePreparation.dll':P('patched',i.filename).write_bytes(b)
  dst.writestr(copy.copy(i),b,compresslevel=6)
info['runtime']=sha(P('patched/runtime.zip').read_bytes());P('build.json').write_text(json.dumps(info,indent=2));P('Payload.java').write_text('package com.guigugame.modbridge; class Payload { static final String ID="'+info['runtime']+'"; static final int PREP=7; static final String[][] FILES={'+','.join('{"%s","%s","%s"}'%(n,size,h) for n,(size,h) in info['files'].items())+'}; }')
print(info['runtime'])
