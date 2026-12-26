import sys,struct,hashlib,zipfile,subprocess,os,json,tempfile,re
from pathlib import Path as P
sha=lambda data:hashlib.sha256(data).hexdigest()
source,out,rev=sys.argv[1:];rev=int(rev);assert 17<=rev<2147483647
keys=P(os.environ['TOI_KEYS']);pub=P('module.pub');raw=P(source).read_bytes();assert len(raw)<64*1024**2
info=json.loads(P('base.json').read_text());target='TOI17/1 1.1.549 arm64-v8a '+info['metadata']['sha256']+' 39e2afd8c55ae76f9c05f899a4f4aab3f9758d1b6676b957b82cc57150c00f55'
lines=[target,str(rev),sha(raw)]
with zipfile.ZipFile(source) as z:
 names=[i.filename for i in z.infolist() if not i.is_dir()];assert len(names)==len(set(names)) and set(info['files'])<=set(names)
 assert sum(i.file_size for i in z.infolist())<=192*1024**2 and len(names)<=1024
 manifest=json.loads(z.read('interop/interop-manifest.json'));assert [v['sha256'] for v in manifest['inputs']]==[target.split()[-1],info['metadata']['sha256']]
 for v in manifest['assemblies']:assert sha(z.read('interop/'+v['name']))==v['sha256']
 for n in names:
  assert re.fullmatch(r'[a-zA-Z0-9._/+-]+',n) and not set(n.split('/')) & {'','.','..'}
  data=z.read(n);lines.append('%s %d %s'%(sha(data),len(data),n))
meta=(chr(10).join(lines)+chr(10)).encode();assert len(meta)<262144
sig=subprocess.run(['openssl','dgst','-sha256','-sign',str(keys/'module.pem'),'-passin','file:'+str(keys/'module.pass')],input=meta,capture_output=True,check=True).stdout
assert len(sig)==384
with tempfile.NamedTemporaryFile() as f:
 f.write(sig);f.flush()
 subprocess.run(['openssl','dgst','-sha256','-verify',str(pub),'-signature',f.name],input=meta,check=True)
with open(out,'wb') as f:f.write(struct.pack('>I',len(meta))+meta+sig+raw)
print('Module',rev,sha(raw),len(names))
