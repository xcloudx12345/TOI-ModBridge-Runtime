import json,re,collections
from pathlib import Path as P
v=json.load(open('params.json'))['elements'];assert len(v)==128 and len({e['pathIdx'] for e in v})==128
panels={}; ids=set(); multi=collections.defaultdict(set);style={49:1,57:2,71:3,72:3}
for i,e in enumerate(v):
 assert (i in style)==(e['currentText']!=e['originalText']) and e['delta']['rot']==0
 if e['original']==e['current'] and not i in style:continue
 path=e['pathIdx'].split('/');assert e['path'].startswith('Game/UIRoot/Canvas/Root/UI/')
 p=path[5].split('[')[0];tree=panels.setdefault(p,{})
 if 105<=i<=113:
  assert e['current']['font']==17 and e['delta']['size']==[0,0] and e['delta']['pos']==[0,0]
  ids.add(int(path[-4].split('[')[0]));path=path[:-5]
 for j,part in enumerate(path[6:],6):
  name,k=re.fullmatch(r'(.+)\[(\d+)\]',part).groups();key=('/'.join(path[:j]),name);multi[key].add(k);tree=tree.setdefault((key,k),{})
 tree[None]=i
out=['public static partial class InkLayout31 {','static bool KnownItem(string id){return '+'||'.join('id=="'+str(i)+'"' for i in sorted(ids))+';}','static void Dispatch(UnityEngine.Transform p,string name){']
for p in panels:out.append('if(name=="%s"){Panel%s(p);return;}'%(p,p))
out.append('}')
def emit(tree,prev):
 for key,branch in tree.items():
  if key is None:
   i=branch
   if 105<=i<=113:out.append('Bag('+prev+');');continue
   e=v[i];c=e['current'];d=e['delta'];mask=sum(1<<j for j,q in enumerate(d['pos']+d['size']) if q)
   args=[prev,mask]+[str(x)+'f' for x in c['pos']+c['size']]+[int(c['font']) if d['font'] else 0,style.get(i,0)]
   out.append('Set('+','.join(map(str,args))+'); // '+str(i));continue
  k,idx=key;name=k[1];strict=len(multi[k])>1 or name=='Item' or name.endswith('(Clone)');cur='v'+str(len(out));out.append('var %s=Child(%s,"%s",%s,%s);'%(cur,prev,name,idx,str(strict).lower()));emit(branch,cur)
for p,tree in panels.items():
 out.append('static void Panel'+p+'(UnityEngine.Transform p){');emit(tree,'p');out.append('}')
out.append('}');assert len(panels)==25 and sum(x.startswith('Set(') for x in out)==117
P('Rules.cs').write_text('\n'.join(out));print(len(panels),'panels, 117 fixed + 9 inventory targets',sorted(ids))
