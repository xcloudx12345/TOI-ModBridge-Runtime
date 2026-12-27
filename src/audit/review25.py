"""Review calls without interop delegates against wrapper signatures, not native behavior."""
from native import rows
if not __debug__:raise RuntimeError('Python assertions required')
def abi(t):
    if t in ('UnityEngine.TextureFormat','UnityEngine.Rendering.ShaderPropertyFlags'):return 'Int32'
    if t in ('System.Void','System.Boolean','System.Int32','System.UInt32','System.UInt64'):return t.split('.')[1]
    if t in ('System.String','Il2CppSystem.Type','UnityEngine.Object','UnityEngine.Texture2D','UnityEngine.AssetBundle','UnityEngine.AssetBundleCreateRequest','Il2CppInterop.Runtime.InteropTypes.Arrays.Il2CppStringArray','Il2CppInterop.Runtime.InteropTypes.Arrays.Il2CppStructArray' + chr(96) + '1<System.Byte>'):return 'IntPtr'
    raise ValueError(t)
review=[r for r in rows('icalls') if r[-1]=='review'];assert len(review)==12
meta=rows('meta')
for _,_,_,call,_,actual,_,_ in review:
    key=call.split('(')[0].split('::');found=[]
    for row in meta:
        if row[1:3]!=key:continue
        args=(['IntPtr'] if row[3]=='I' else [])+[abi(t) for t in row[5].split(',') if t]
        found.append(abi(row[4])+'('+','.join(args)+')')
    assert found.count(actual)==1,(call,actual,found)
api=rows('api');warnings={r[-1] for r in api if r[0]=='interop' and r[3]!='OK'}
hits=warnings.intersection(r[-1] for r in rows('calls'))
print('Root resolutions',sum(r[0]=='root' and r[3]=='OK' for r in api),'unique unresolved wrapper signatures',len(warnings),'direct exact matches in calls.tsv',len(hits))
assert not hits,sorted(hits)[:5]
print('PASS 12 manual Unity ABI shapes match wrapper metadata')
