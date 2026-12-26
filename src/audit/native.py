import re,struct,collections,hashlib,glob,os
from pathlib import Path as P
from elftools.elf.elffile import ELFFile
rt=P('rt');base=P('base/lib/arm64-v8a');rows=lambda name:[x.split('\t') for x in P(name+'.tsv').read_text().split('\n') if x]
def exports():
 libs={};by=collections.Counter();bad=[]
 for p in sorted([*base.glob('*.so'),*rt.rglob('*.so')]):
  e=ELFFile(p.open('rb'));assert e['e_machine']=='EM_AARCH64';sym=e.get_section_by_name('.dynsym');exp={x.name for x in sym.iter_symbols() if x['st_shndx']!='SHN_UNDEF' and x['st_info']['bind']!='STB_LOCAL'}
  if p.name in libs:assert libs[p.name]==exp
  libs[p.name]=exp
 aliases={re.sub('^lib|\\.so$','',l):l for l in libs};found=[]
 for cat,d,t,m,lib,k,sig in rows('imports'):
  l=aliases.get(re.sub('^lib|\\.so$','',lib),lib);ok='external'
  if l in libs:
   by[l]+=1;ok='ok' if k in libs[l] else 'missing';
   if ok=='missing':bad.append((d,m,k))
  found.append([d,t,m,lib,k,ok])
 print('SO',len(libs),by,'missing',len(bad),bad[:10]);save('pinvoke',found)
def save(n,table):P(n+'.tsv').write_text(''.join('\t'.join(map(str,r))+'\n' for r in table))
def table(p):
 e=ELFFile(p.open('rb'));s=e.get_section_by_name('.rodata');ro=s.data();start=s['sh_addr'];addr=start+ro.index(b'UnityEngine.Graphics::Internal_DrawMeshNow2_Injected\0');a={off:add for off,inf,add in struct.iter_unpack('<QQq',e.get_section_by_name('.rela.dyn').data()) if inf==1027};k=next(k for k,v in a.items() if v==addr);lo=hi=k;rd=lambda p:ro[p-start:p-start+1024].split(bytes(1))[0] if start<=p<start+len(ro) else b''
 found={rd(v).decode('ascii',errors='ignore'):k for k,v in a.items() if b'::' in rd(v)}
 return found
if __name__=='__main__':
 exports();fn=table(base/'libunity.so');print('unity',len(fn));decl={(d,t):sig for d,t,_,sig in rows('cases')};engine={t[:-8]:sig for (d,t),sig in decl.items() if d.startswith('UnityEngine.') and t.endswith('Delegate') and not d.startswith('UnityEngine.Il2Cpp')};print('engine delegates',len(engine))
 def shape(s):return re.sub('System[.]','',s.split(' ')[0]+'('+s.split('::Invoke(')[-1]);
 def canon(sig):
  sig=re.sub(r'[\w.]+&','IntPtr',sig);return re.sub('UnityEngine[.][a-zA-Z0-9_.]+','Int32',sig)
 entries=[];keys=collections.defaultdict(list)
 for d,t,m,i,s in rows('lits'):keys[d,t,m,int(i)+5].append(s)
 for d,t,m,i,s in rows('calls'):
  match=re.search(r'::(?:Binding|ICall|ResolveICall|Call)<(.*)>\(System.String\)',s)
  if not match:continue
  typ=match[1];ks=keys[d,t,m,int(i)]
  if len(ks)!=1:print('manual',t,m,typ,ks);continue
  k=ks[0];short=k.split('(')[0];ref=engine.get(short.replace('::','/'));raw=decl.get((d,typ));got=shape(raw) if raw else '?';want=shape(ref) if ref else '?';exists=short in fn or k in fn
  status='absent' if not exists else 'review' if '?' in (want,got) else 'exact' if got==want else 'mapped' if canon(got)==canon(want) else 'different'
  entries.append([d,t,m,k,typ,got,want,status]);
 print(len(entries),len(set(x[3] for x in entries)),collections.Counter(x[-1] for x in entries));save('icalls',entries)
 for a in entries:
  if a[-1] not in ['exact','mapped']:print(a[-1],a[3],a[5],a[6]);
