import os,zipfile as Z,io,pathlib,hashlib,struct,collections,json,re,zlib
LIB='lib/arm64-v8a/libggbhbridge.so'
rev=int(os.environ['REV'])
apk=os.environ['OUTPUT']
P=pathlib.Path;sha=lambda b:hashlib.sha256(b).hexdigest();z=Z.ZipFile(apk);orig=Z.ZipFile(os.environ['APK']);print(len(z.infolist()),'items',flush=True);assert len(z.filelist)==len(set(z.namelist()));assert set(orig.namelist())-set(z.namelist())==set();added=('crane0.png','crane1.png','lake0.jpg','lake1.jpg')
assert set(z.namelist())==set(orig.namelist())
changed={n for n in orig.namelist() if (z.getinfo(n).CRC,z.getinfo(n).file_size)!=(orig.getinfo(n).CRC,orig.getinfo(n).file_size)}
assert changed=={'classes2.dex','assets/modbridge/runtime.zip'}
assert P('patched/runtime.zip').read_bytes()==z.read('assets/modbridge/runtime.zip')
print('Updated',changed,flush=True)
assert z.read(LIB)==orig.read(LIB) and z.read('AndroidManifest.xml')==orig.read('AndroidManifest.xml')
for i in z.filelist:
 if i.compress_type==0 and (i.filename.endswith('.so') or i.filename in ('resources.arsc','assets/modbridge/runtime.zip')):
  z.fp.seek(i.header_offset+26);a,b=struct.unpack('<HH',z.fp.read(4));assert (i.header_offset+30+a+b)%(16384 if i.filename.endswith('.so') else 4)==0
r=Z.ZipFile(io.BytesIO(z.read('assets/modbridge/runtime.zip')));src=Z.ZipFile('runtime.zip');assert r.namelist()==src.namelist();assert {n for n in r.namelist() if r.read(n)!=src.read(n)}=={'BundlePreparation.dll','PortableMods.dll','ManagedStudyCompat.dll','BridgeRuntime.dll','UnityEngine.Il2CppAssetBundleManager.dll','Il2CppInterop.Runtime.dll','MobileMusiRuntime.dll'}
assert r.testzip() is None
manifest=json.loads(r.read('interop/interop-manifest.json'));assert len(manifest['assemblies'])==117
for v in manifest['assemblies']+manifest['inputs']:
 n=v['name'];b=z.read('lib/arm64-v8a/'+n) if n.endswith('.so') else z.read('assets/bin/Data/Managed/Metadata/'+n) if n.endswith('.dat') else r.read('interop/'+n);assert len(b)==v['size'] and sha(b)==v['sha256']
info=json.load(open('build.json'));dex=z.read('classes2.dex');assert dex==P('patched/classes2.dex').read_bytes();assert hashlib.sha1(dex[32:]).digest()==dex[12:32] and zlib.adler32(dex[12:])==int.from_bytes(dex[8:12],'little');assert info['runtime']==sha(z.read('assets/modbridge/runtime.zip'));assert info['runtime'].encode() in dex and info['metadata']['sha256'].encode() in dex;assert b'3b98fd7b4b18ba9ef4fc6756803cdf6cc299c279f00e97b7136d4c1054fd5411' not in dex
root=P('reread/com/guigugame/modbridge');files={p.name:p.read_text() for p in root.glob('*.smali')};alltext=chr(10).join(files.values());called=set(re.findall(r'invoke-static .*?, Lcom/guigugame/modbridge/V11Trace;->([a-zA-Z]+[(][^)]*[)][ZV])',alltext));assert len(called)>13;assert all((' '+k+chr(10)) in files['V11Trace.smali'] for k in called);assert 'v11-game.log' in files['DiagnosticFiles.smali'];assert hex(info['metadata']['size']) in files['CleanMetadataCache.smali'];assert '9be37624' in files['CleanMetadataCache.smali'].split('static stale(')[1];print('PASS 117 assemblies, 2 inputs, payload/DEX, trace methods, alignment',flush=True)
assert r.read('BridgeRuntime.dll')==P('patched/BridgeRuntime.dll').read_bytes()
assert 'f44147751d4ab1fb3e3930a148dbabfec4a82990f85c752b854109db6bb0e3d0' in P('signature.txt').read_text()
assert '64edff96e60a5f6d6c2f81324dae5ce0a4d5fbdc2d0e82cf90eda1c54afc2825' not in alltext
for n in ['BuildInfo','BundlePreparer','Payload','RuntimeInstaller','V11Trace']: assert info['runtime'] in files[n+'.smali']
assert '[W12] threads' in alltext and 'InkPanel;->render' in alltext
for n in ['BundlePreparation.dll','PortableMods.dll','ManagedStudyCompat.dll','BridgeRuntime.dll','Il2CppInterop.Runtime.dll','MobileMusiRuntime.dll','UnityEngine.Il2CppAssetBundleManager.dll']:
 b=r.read(n);assert b==(P('patched')/n).read_bytes() and info['files'][n]==[len(b),sha(b)] and sha(b).encode() in dex
exit=files['WardrobeExitLog.smali'];assert '->readErrors(' in exit and '"*:E"' in exit and '"main,crash"' in exit and exit.count('"--pid="')==2 and '"*:W"' in exit
print('PASS patched runtime identities, PID-scoped error collection, Ink panel',flush=True)
for n,target in [('RuntimeInstaller','RuntimeModule;->game('),('BundlePreparer','RuntimeModule;->preparation('),('CleanApplication','RuntimeModule;->ready('),('ModManagerActivity','ModuleUi;->handle(')]:assert files[n+'.smali'].count(target)==1
assert 'ModuleUi;->show(' in alltext and 'SHA256withRSA' in alltext
assert json.load(open('base.json'))['runtime'] not in alltext
assert 'Verified using v3 scheme (APK Signature Scheme v3): true' in P('signature.txt').read_text()
assert 'Verified using v2 scheme (APK Signature Scheme v2): true' in P('signature.txt').read_text()
assert 'assets/assetpack/game_portraitdynamic_woman_body_101.ab' in z.namelist()
module=P(f'TOI_v{rev}.toirt').read_bytes();n=int.from_bytes(module[:4],'big');assert module[4+n+384:]==z.read('assets/modbridge/runtime.zip')
import subprocess,tempfile
with tempfile.NamedTemporaryFile() as tmp:
 tmp.write(module[4+n:4+n+384]);tmp.flush();subprocess.run(['openssl','dgst','-sha256','-verify','module.pub','-signature',tmp.name],input=module[4:n+4],check=True)
assert subprocess.check_output(['openssl','pkey','-pubin','-in','module.pub','-outform','DER']).hex().encode() in dex
print('PASS module signature, pinned public key, identical fallback, game and manager call sites',flush=True)
assert z.testzip() is None;print('PASS all APK CRCs',flush=True)
with open(apk,'rb') as f:print(hashlib.file_digest(f,'sha256').hexdigest(),flush=True)

assert files['ModManagerActivity.smali'].count('OrderUi;->attach(')==1
assert 'OrderUi;->header(' in files['InkPanel.smali'] and 'OrderUi;->arrange(' in files['InkPanel.smali']
assert 'load-order-v1.txt' in files['OrderUi.smali'] and 'load-order-v1.txt'.encode('utf-16le') in r.read('ManagedStudyCompat.dll')
print('PASS order UI card binding and managed plan reader')
for marker in ['Landroid/widget/ListView;', '->setFastScrollEnabled(', '->setSelectionFromTop(', 'LoadPlan$Editor;->relative(', 'LoadPlan$Editor;->place(', 'LoadPlan$Editor;->undo(', 'LoadPlan$Editor;->filter(']:
 assert marker in alltext,marker
print('PASS Ink 21.3 long list controls and movement call sites')

for name in ('dawn.png','night.png','river.jpg','moon.jpg','rod.png','stroke.png')+added:
 assert z.read('assets/modbridge/ui/'+name)==P('scroll',name).read_bytes()
 assert 'modbridge/ui/'+name in files['InkPanel.smali']
assert 'InkPanel;->scrollPaper()' in files['OrderUi.smali'] and 'InkPanel;->scrollPaper()' in files['ModuleUi.smali']
print('PASS 10 silk assets and main, load-order and runtime panels')
assert 'ModCache;->read(' in files['InkPanel.smali'] and 'mod.details id=' in files['InkPanel.smali']
assert 'PanelReader43;->deobfuscate([B)[B' in files['ModCache.smali']
assert 'projectData' in files['ModCache.smali'] and 'ModExportData.cache' in files['ModCache.smali']
assert '.method public deobfuscate([B)[B' in files['PanelReader43.smali']
assert 'Missing Stage3d43 reader' not in alltext and 'PanelOverlay;' not in alltext
print('PASS Ink detail view linked to Stage3d43 cache reader and project fields')

assert 'Bản tích hợp · v32'.encode() in dex and 'Đổi tranh'.encode() in dex
assert 'StorageState31;->watch(' in files['CleanApplication.smali']
assert 'StorageState31;->requireIdle(' in files['StorageMaintenance.smali']
for j in ('Clean','Compact'):assert 'StorageMaintenance;->access$100(' in files['StorageMaintenance$'+j+'Job.smali']
assert 'game' not in files['StorageMaintenance$InspectJob$1.smali'].replace('guigugame','')
assert b'InkLayoutClock31' in r.read('BridgeRuntime.dll')
assert 'onActivityDestroyed(' in files['StorageState31.smali']
print('PASS storage gate and both tools, v32 label, UI clock')

guard=files['StorageState31.smali']
for name in ('getRunningAppProcesses','ink31-idle-pid','->busy('):assert name not in guard
for name in ('->tryLock()', '->lock()', 'OverrideActivity','unity.open','unity.closed','ink-unity-session.lock','->isChangingConfigurations()', '->onActivityPreCreated('):assert name.replace('->onActivityPreCreated','onActivityPreCreated') in guard,name
for kind in ('Clean','Compact'):
 job=files['StorageMaintenance$'+kind+'Job.smali'];assert job.index('->access$100(')<job.index('->access$200(')
print('PASS v31.1 Unity session lock, BC7 runtime, both jobs check before touching storage')
for n in ('BundlePreparation.dll','BridgeRuntime.dll'):
 assert b'InkBC7' in r.read(n) and r.read(n)==P('../bc7/patched',n).read_bytes()
for marker in ['Disclosure;->toggle(', 'Disclosure;->fit(', '->setImageBitmap(', '->FIT_CENTER:', '->getBitmap()', '->removeViewAt(', '->addOnLayoutChangeListener(']:
 assert marker in files['InkPanel.smali'],marker
assert '->run()V' in files['Disclosure.smali']
assert 'meta=32 android=' in files['V11Trace.smali']
assert 'Bản tích hợp · v31'.encode() not in dex
assert 'v31 ' not in files['OrderUi.smali']
prior=json.load(open('../ink32/build.json'))
for s in [prior['runtime'],prior['files']['BundlePreparation.dll'][1],prior['files']['BridgeRuntime.dll'][1]]:assert s.encode() not in dex
for n in ['BuildInfo','BundlePreparer','RuntimeInstaller','RuntimeModule','V11Trace','Payload','OrderUi']:
 assert n+'.smali' in files
previous={i.name:i.read_bytes() for i in P('../ink32/reread/com/guigugame/modbridge').glob('*.smali')}
assert not set(previous)-set(files)
for n in files:
 if n.startswith('InkPanel') or n in ('BuildInfo.smali','BundlePreparer.smali','RuntimeInstaller.smali','RuntimeModule.smali','V11Trace.smali','Payload.smali','OrderUi.smali','Disclosure.smali'):continue
 assert files[n].encode()==previous[n],n
print('PASS v32 BC7 preparation/game, cover fit, single disclosure, version and preserved classes')
