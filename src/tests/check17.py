import subprocess,sys,pathlib
root=pathlib.Path(sys.argv[1]);errors=[]
def check(lib,t,m,yes,no=()):
 s=subprocess.check_output(['mono','scan.exe',str(root/(lib+'.dll')),t,m],text=True)
 if not all(x in s for x in yes) or any(x in s for x in no):errors.append(t+'.'+m)
b='BridgeRuntime';u='MobileMusiRuntime';a='UnityEngine.Il2CppAssetBundleManager';l='Il2CppInterop.Runtime'
check(b,'PCGameApi','PatchAll',['Drama25::Install','CreateClassProcessor','FrameworkFaturyCompat::Install'])
check(u,'Drama25','Install',['UIDramaBigTexture','UIDramaDialogue','UIDramaSutraLetter','HarmonyLib.Harmony::Patch','Fatury.Casino.JcK'])
check(b,'FrameworkFaturyCompat','Install',['RegisterFatury','SelectingPortrait'],['ldstr "SelectingPortrait"']);
# M Framework 4.00 adds FrameworkNpcCreationBoundaryPatch to InitNpc.
install=subprocess.check_output(['mono','scan.exe',str(root/(b+'.dll')),'NpcCreationScheduling','Install'],text=True)
segment=install.split('ldstr "InitNpc"',1)[-1].split('ldstr "BeforeFirstWorldRun"',1)[0]
if 'ldstr "InitNpc"' not in install or 'ldstr "WaitForBaseNpcs"' not in segment or 'HarmonyLib.Harmony::Patch(' not in segment or 'Npc549::Install' in install:
 errors.append('InitNpc is not shared with FrameworkNpcCreationBoundaryPatch')
check(b,'NpcCreationScheduling','WaitForBaseNpcs',['System.Boolean GGBH.ModBridge.NpcCreationScheduling::WaitForBaseNpcs()','Npc549::WaitForBaseNpcs()'])
check(u,'Npc549','WaitForBaseNpcs',['get_world','get_Pointer'],['Get<Il2Cpp.WorldSpecialModNpcAddWorld>'])
check(b,'NpcCreationScheduling','BeforeFirstWorldRun',['Npc549::Finish'],['pending']);check(u,'Npc549','Finish',['get_specialModule','get_modNpcAddWorld','InitNpc']);check(u,'PortraitBody549','CheckBody',['Get<Il2Cpp.PortraitModelData>','DynamicExistsPrefix','PortraitRule'],['Get<Il2Cpp.PortraitModel>']);
for m,c in [('GraphicsFormat','Texture::get_graphicsFormat'),('MipmapCount','Texture::get_mipmapCount'),('Format','RenderTexture::get_format'),('RawSize','Texture2D::GetRawImageDataSize'),('UseMipMap','RenderTexture::get_useMipMap'),('FlipX','SpriteRenderer::get_flipX'),('FlipY','SpriteRenderer::get_flipY'),('Legacy','AnimationClip::set_legacy'),('PlayAutomatically','Animation::set_playAutomatically'),('AddClip','Animation::AddClip'),('PresentSoftwarePreview','RenderTexture::IsCreated')]:check(u,'MobileMusiRuntime' if m in ('GraphicsFormat','MipmapCount') else 'MobileUnityV4',m,[c+'('],['ldstr "UnityEngine.'+c+'"'])
check(a,'Il2CppAssetBundleRequest','.cctor',['AssetBundleRequest::GetResult'],['::get_asset"']);check(a,'Il2CppAssetBundleManager','UnloadAllAssetBundles',['System.Void UnityEngine.Il2CppAssetBundleManager/UnloadAllAssetBundlesDelegate::Invoke'],['pop']);
for k in ['begin','end']:check(l,'IL2CPP','il2cpp_unity_liveness_calculation_'+k,['Live549::'+k.title()])
check(b,'CodeMods','Record',['Startup19::Stage','DetailedDiagnostics::Stage','PortableModRuntime::OnRecord'])
for lib,cls,method,call in [(b,'DobbyDetour','.ctor','DobbyDetour::Apply('),(u,'MobileMusiLoop','Update','MobileMusiRuntime::Tick('),(u,'MobileMusiLoop','LateUpdate','MobileJuhaoRuntime::Present(')]:
 il=subprocess.check_output(['mono','scan.exe',str(root/(lib+'.dll')),cls,method],text=True)
 before,after=('Before','After') if lib==b else ('Frame','Frame')
 if il.count(call)!=1 or 'Startup19::'+before not in il.split(call)[0] or 'Startup19::'+after not in il.split(call)[-1]:errors.append(cls+'.'+method)
check(u,'MobileMusiRuntime','Tick',['MobileDlcStory::Tick()', 'Startup19::Frame'])
for name in ['Exists','ReadAllBytes','ReadAllText','ReadAllTextEncoded']:
 check('PortableMods','PortableFileApi',name,['Portable20::Fallback','PortableFileApi::LogReadFallback'])
check('PortableMods','PortableFileOverlay','ReadPath',['Portable20::Select'])
check('PortableMods','PortableFileOverlay','NoLinks',['Portable20::Check'])
check('ManagedStudyCompat','ModLoadOrderCompat','Ordered',['Order21::Arrange','ModDependencyOrderPlan::Apply','::set_isLoad','order_applied'])
if __import__("os").getenv("STORY22")=="1":
 check("ManagedStudyCompat","ConfigurationRowIsolationCompat","Preparing",["StoryRelay22::Input","ConfigurationRowIsolationPlan::Prepare"])
 check(b,"StoryRelay22","Input",["Story22::Input"])
 check(u,"Startup19","Stage",["Story22::Start"])
 check(u,"StoryClock22","Update",["Story22::Poll"])
 check(u,"MobileDlcStory","Tick",["Story22::Fallback","MobileDlcStory::Configuration"])
 for name in ["DramaPrefix","DialoguePrefix"]:check(u,"MobileDlcStory",name,["Story22::Dialogue","MobileDlcStory::Record"])
if __import__("os").getenv("STORY23")=="1":
 for name in ["Preparing","Merged"]:check("ManagedStudyCompat","ConfigurationRowIsolationCompat",name,["StoryRelay22::Observe"])
 check(b,"StoryRelay22","Observe",["Story22::Observe"])
 check(u,"Story22","Poll",["Story22::Observe"])
check('ManagedStudyCompat','PrivateModLoadDiagnostics','Loaded',['ModDetails26::Capture','::get_soleID','engine_load_result'])
if errors:print('FAIL',len(errors),errors);sys.exit(1)
print('PASS 22 runtime checks including shared InitNpc + 5 startup instrumentation checks + 6 overlay checks')
