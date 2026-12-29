from pathlib import Path as P
import json,shutil,os
old=json.loads(P('base.json').read_text());new=json.loads(P('build.json').read_text());root=P('edit/com/guigugame/modbridge');shutil.copytree(os.environ.get('BASE_SMALI','../v16/reread'),'edit',dirs_exist_ok=True)
for n in ['BuildInfo','BundlePreparer','RuntimeInstaller']:
 p=root/(n+'.smali');s=p.read_text();assert old['runtime'] in s;p.write_text(s.replace(old['runtime'],new['runtime']))
for name in ['InkPanel','Payload','V11Trace','RuntimeModule','ModuleUi','ModuleKey']:
 for f in root.glob(name+'*.smali'):f.unlink()
shutil.copytree('trace','edit',dirs_exist_ok=True)
def before(file,target,body):
 p=root/(file+'.smali');s=p.read_text();assert s.count(target)==1,(file,target);p.write_text(s.replace(target,body+'\n'+target))
before('RuntimeInstaller','    .line 11\n    new-instance v0, Ljava/io/File;', '''    invoke-static {p0}, Lcom/guigugame/modbridge/RuntimeModule;->game(Landroid/content/Context;)Z
    move-result v0
    if-eqz v0, :builtin17
    return-void
    :builtin17''')
before('CleanApplication','    const-string v0, "bootstrap.return"','    invoke-static {p1}, Lcom/guigugame/modbridge/RuntimeModule;->ready(Landroid/content/Context;)V')
before('BundlePreparer','    :try_start_7\n    new-instance v0, Ljava/io/File;', '''    :try_start_mod17
    iget-object v1, p0, Lcom/guigugame/modbridge/BundlePreparer;->context:Landroid/content/Context;
    invoke-static {v1}, Lcom/guigugame/modbridge/RuntimeModule;->preparation(Landroid/content/Context;)Ljava/io/File;
    move-result-object v1
    :try_end_mod17
    .catchall {:try_start_mod17 .. :try_end_mod17} :catchall_129
    if-nez v1, :cond_116''')
before('ModManagerActivity','    iget-object v0, p0, Lcom/guigugame/modbridge/ModManagerActivity;->gameRoot:Ljava/io/File;\n\n    invoke-static {p0, v0, p1, p2, p3}, Lcom/guigugame/modbridge/DetailedLogUi;', '''    invoke-static {p0, p1, p2, p3}, Lcom/guigugame/modbridge/ModuleUi;->handle(Landroid/app/Activity;IILandroid/content/Intent;)Z
    move-result v0
    if-eqz v0, :other17
    return-void
    :other17''')
# Bind each card before the status label. v11-v13 are scratch here.
before('ModManagerActivity','    iget-boolean v11, v8, Lcom/guigugame/modbridge/ModRepository$Entry;->hasCode:Z', '''    iget-object v12, v8, Lcom/guigugame/modbridge/ModRepository$Entry;->id:Ljava/lang/String;
    iget-object v13, v8, Lcom/guigugame/modbridge/ModRepository$Entry;->title:Ljava/lang/String;
    iget-object v11, v8, Lcom/guigugame/modbridge/ModRepository$Entry;->directory:Ljava/io/File;
    invoke-static {v15, v12, v13, v11}, Lcom/guigugame/modbridge/OrderUi;->attach(Landroid/view/View;Ljava/lang/String;Ljava/lang/String;Ljava/io/File;)V''')
before('CleanApplication','    invoke-static {p1}, Lcom/guigugame/modbridge/V11Trace;->game(Landroid/content/Context;)V','    invoke-static {p0}, Lcom/guigugame/modbridge/StorageState31;->watch(Landroid/app/Application;)V')
p=root/'StorageMaintenance.smali';s=p.read_text();a=s.index('.method private static requireIdle(');b=s.index('.end method',a)
p.write_text(s[:a]+'''.method private static requireIdle(Landroid/app/Activity;)V
    .registers 1
    invoke-static {p0}, Lcom/guigugame/modbridge/StorageState31;->requireIdle(Landroid/app/Activity;)V
    return-void
'''+s[b:])
p=root/'StorageMaintenance$InspectJob$1.smali';s=p.read_text();old=next(t for t in s.splitlines() if r'const-string v1, "\n\nD' in t);assert 'game' in old
p.write_text(s.replace(old,old.split('. H\\u00e3y')[0]+'."'))
