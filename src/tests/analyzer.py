import zipfile,io
from diagnose import analyze
b=io.BytesIO()
with zipfile.ZipFile(b,'w') as z:
 z.writestr('ModBridge/v11-game.log','1 pid=10 stage=old ERROR BOOT\n2 pid=11 stage=start session version=1.1.549\n3 pid=11 stage=runtime.install WARN CACHE_HASH test.dll')
 z.writestr('v11-manager.log','4 pid=12 mod=ABC stage=manager ERROR MOD_PREPARE code=BUNDLE_VERSION')
 z.writestr('process-exits.json','[{"pid":10,"reasonName":"ANR","timestampUnixMs":1}]')
 z.writestr('managed.log','[V11] interop.begin\nMissingMethodException')
 z.writestr('runtime.log','1 ConfMgr.Init entered\n1 Mod row has no valid ID: OldTable\n2 Native bridge started before original game Activity\n2 ConfMgr.Init v24\n2 Bad ID in NewTable\n3 ConfMgr.Init returned; BattleMissile rows=1768;')
s=analyze(b);assert all(x in s for x in ['CACHE (1)','MOD (1)','BUNDLE_VERSION (1)','INTEROP (1)','mod=ABC','ANR','runtime.install']) and 'BOOT (1)' not in s;print('PASS diagnostic ZIP analysis')
assert 'ConfMgr.Init v24' in s and 'NewTable' in s and 'OldTable' not in s and 'BattleMissile rows=1768' in s
