import zipfile,copy,subprocess,sys
with zipfile.ZipFile('patched/runtime.zip') as z,zipfile.ZipFile('test-update.zip','w') as out:
 for x in z.infolist():
  b=z.read(x)
  if x.filename in ['BundlePreparation.runtimeconfig.json','BridgeRuntime.runtimeconfig.json']:b+=b'  '
  out.writestr(copy.copy(x),b)
subprocess.run([sys.executable,'module.py','test-update.zip','test-update.toirt','18'],check=True)
