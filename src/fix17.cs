using System;using System.Linq;using System.IO;using Mono.Cecil;using Mono.Cecil.Cil;
class Merge17 {
 static DefaultAssemblyResolver resolver=new DefaultAssemblyResolver();
 static ModuleDefinition Read(string file){return ModuleDefinition.ReadModule(file,new ReaderParameters{AssemblyResolver=resolver,ReadingMode=ReadingMode.Immediate});}
 static MethodDefinition Method(TypeDefinition t,string name){return t.Methods.Single(x=>x.Name==name);}
 static void Write(ModuleDefinition m){if(m.AssemblyReferences.Any(x=>x.Name=="Routes"||x.Name=="Live"||x.Name==m.Assembly.Name.Name))throw new Exception(m.Name+" temporary reference "+string.Join(",",m.AssemblyReferences.Select(x=>x.Name)));m.Write("patched/"+m.Name);}
 static void Graft(ModuleDefinition m,ModuleDefinition a){
 var types=a.Types.Where(t=>t.Name!="<Module>").ToArray();
 Func<TypeReference,TypeReference> remap=x=> x.Module==a && x is TypeDefinition ? x : m.ImportReference(x);
 foreach(var t in types){
 t.BaseType=remap(t.BaseType);
 foreach(var attr in t.CustomAttributes){attr.Constructor=m.ImportReference(attr.Constructor);for(int k=0;k<attr.ConstructorArguments.Count;k++){var v=attr.ConstructorArguments[k];attr.ConstructorArguments[k]=new CustomAttributeArgument(remap(v.Type),v.Value);}}
 foreach(var f in t.Fields){f.FieldType=remap(f.FieldType);foreach(var ca in f.CustomAttributes)ca.Constructor=m.ImportReference(ca.Constructor);}
 foreach(var method in t.Methods){method.ReturnType=remap(method.ReturnType);foreach(var p in method.Parameters)p.ParameterType=remap(p.ParameterType);
 if(!method.HasBody)continue;
 foreach(var v in method.Body.Variables)v.VariableType=remap(v.VariableType);
 foreach(var eh in method.Body.ExceptionHandlers)if(eh.CatchType!=null)eh.CatchType=remap(eh.CatchType);
 foreach(var op in method.Body.Instructions){
 var member=op.Operand as MemberReference;if(member==null)continue;
 if(member is TypeReference){op.Operand=remap((TypeReference)member);continue;}
if(member.DeclaringType is TypeDefinition && member.DeclaringType.Module==a)continue;
 if(member is GenericInstanceMethod){var g=(GenericInstanceMethod)member;var replacement=new GenericInstanceMethod(m.ImportReference(g.ElementMethod));foreach(var arg in g.GenericArguments)replacement.GenericArguments.Add(remap(arg));op.Operand=replacement;}
 else if(member.DeclaringType.Name=="MobilePortraitLoading")op.Operand=Method(m.GetType("MobilePortraitLoading"),member.Name);
 else if(member is FieldReference)op.Operand=m.ImportReference((FieldReference)member);
 else op.Operand=m.ImportReference((MethodReference)member);
 }
 }}
 foreach(var t in types){a.Types.Remove(t);m.Types.Add(t);}
 }
 static void Set(Instruction i,OpCode code,object arg=null){i.OpCode=code;i.Operand=arg;}
 static void Clear(MethodDefinition f,int start,int end){foreach(var i in f.Body.Instructions.Where(i=>i.Offset>=start&&i.Offset<=end))Set(i,OpCodes.Nop);}
 static Instruction At(MethodDefinition f,int offset){return f.Body.Instructions.Single(i=>i.Offset==offset);}
 static void Forward(MethodDefinition f,MethodDefinition target,bool instance=false){
  if(target.Parameters.Count+(instance?1:0)!=f.Parameters.Count)throw new Exception(f.FullName);
  f.Body=new MethodBody(f);var il=f.Body.GetILProcessor();
  foreach(var p in f.Parameters)il.Emit(OpCodes.Ldarg,p);
  il.Emit(instance?OpCodes.Callvirt:OpCodes.Call,f.Module.ImportReference(target));
  if(target.ReturnType.MetadataType==MetadataType.UInt64)il.Emit(OpCodes.Conv_Ovf_I8_Un);
  il.Emit(OpCodes.Ret);
 }
 static void Main(){foreach(var path in new[]{"dotnet/shared/Microsoft.NETCore.App/8.0.6","current","interop","."})resolver.AddSearchDirectory(path);
 using(var m=Read("rt/MobileMusiRuntime.dll"))using(var b=Read("rt/BridgeRuntime.dll"))using(var a=Read("Routes.dll"))using(var core=Read("interop/UnityEngine.CoreModule.dll"))using(var anim=Read("interop/UnityEngine.AnimationModule.dll")){
 var old=m.GetType("PortraitBody549");var reg=Method(m.GetType("MobilePortraitLoading"),"Install").Body.Instructions.Single(i=>i.Operand==Method(old,"Register"));
 m.Types.Remove(old);m.Types.Remove(m.GetType("PortraitBodyCheck549"));Graft(m,a);reg.Operand=Method(m.GetType("PortraitBody549"),"Register");
 var ft=b.GetType("GGBH.ModBridge.FrameworkFaturyCompat");var f=Method(ft,"Install");
 if(At(f,0x1a1).Operand as string!="SelectingPortrait")throw new Exception();
 Set(At(f,0x16e),OpCodes.Nop);Clear(f,0x197,0x1b5);
 Set(At(f,0x197),OpCodes.Ldnull);Set(At(f,0x19c),OpCodes.Ldftn,Method(ft,"SelectingPortrait"));
 Set(At(f,0x1a1),OpCodes.Newobj,b.ImportReference(Method(m.GetType("PortraitRule"),".ctor")));
 Set(At(f,0x1a6),OpCodes.Call,b.ImportReference(Method(m.GetType("PortraitBody549"),"RegisterFatury")));
 var nt=b.GetType("GGBH.ModBridge.NpcCreationScheduling");var npc=m.GetType("Npc549");var n=Method(nt,"Install");
 if(At(n,0xf3).Operand as string!="WaitForBaseNpcs")throw new Exception();
 // Keep the v16 Harmony registration so M Framework can add its prefix and finalizer.
 // Only the current world is needed. Do not request an __instance argument.
 var wait=Method(nt,"WaitForBaseNpcs");wait.Parameters.Clear();
 Forward(wait,Method(npc,"WaitForBaseNpcs"));
 At(n,0x129).Operand="[W18] npc.shared InitNpc via Harmony";
 Forward(Method(nt,"BeginCreation"),Method(npc,"Begin"));Forward(Method(nt,"CancelCreation"),Method(npc,"Cancel"));Forward(Method(nt,"BeforeFirstWorldRun"),Method(npc,"Finish"));
 foreach(var field in nt.Fields.Where(x=>x.Name=="pending"||x.Name=="creatingWorld").ToList())nt.Fields.Remove(field);
 var mu=m.GetType("MobileMusiRuntime");var v=m.GetType("MobileUnityV4");
 foreach(var pair in new[]{"GraphicsFormat get_graphicsFormat","MipmapCount get_mipmapCount","RawSize GetRawImageDataSize","Format get_format","UseMipMap get_useMipMap","FlipX get_flipX","FlipY get_flipY","Legacy set_legacy","PlayAutomatically set_playAutomatically","AddClip AddClip"}){
 var h=pair.Split(' ');var src=Method(h[0]=="GraphicsFormat"||h[0]=="MipmapCount"?mu:v,h[0]);var arg=src.Parameters[0].ParameterType;
 var dst=(arg.Name.StartsWith("Animation")?anim:core).GetType(arg.FullName).Methods.Single(x=>x.Name==h[1]&&x.Parameters.Count+1==src.Parameters.Count&&x.IsPublic);
 if(h[0]=="GraphicsFormat"||h[0]=="MipmapCount"){
 var ins=src.Body.Instructions.Single(i=>i.OpCode==OpCodes.Ldstr);Set(ins,OpCodes.Nop);Set(ins.Next,OpCodes.Nop);Set(ins.Next.Next.Next,OpCodes.Nop);Set(ins.Next.Next.Next.Next,OpCodes.Callvirt,m.ImportReference(dst));
 }else Forward(src,dst,true);
 }
 var p=Method(v,"PresentSoftwarePreview");if(At(p,0x26b).Operand as string!="UnityEngine.RenderTexture::IsCreated")throw new Exception();
 Clear(p,0x26b,0x270);Set(At(p,0x277),OpCodes.Nop);Set(At(p,0x27c),OpCodes.Callvirt,m.ImportReference(Method(core.GetType("UnityEngine.RenderTexture"),"IsCreated")));
 Write(m);Write(b);
 }
 using(var u=Read("rt/UnityEngine.Il2CppAssetBundleManager.dll")){
 var init=Method(u.GetType("UnityEngine.Il2CppAssetBundleRequest"),".cctor");init.Body.Instructions.Single(i=>i.Operand as string=="UnityEngine.AssetBundleRequest::get_asset").Operand="UnityEngine.AssetBundleRequest::GetResult";
 var t=u.GetType("UnityEngine.Il2CppAssetBundleManager");var d=t.NestedTypes.Single(x=>x.Name=="UnloadAllAssetBundlesDelegate");
 foreach(var x in d.Methods.Where(x=>x.Name=="Invoke"||x.Name=="EndInvoke"))x.ReturnType=u.TypeSystem.Void;
 var unload=Method(t,"UnloadAllAssetBundles");Set(At(unload,0x18),OpCodes.Callvirt,Method(d,"Invoke"));Set(At(unload,0x1d),OpCodes.Nop);Write(u);}
 using(var l=Read("rt/Il2CppInterop.Runtime.dll"))using(var a=Read("Live.dll")){
 Graft(l,a);foreach(var name in new[]{"Begin","End"}){
 var f=Method(l.GetType("Il2CppInterop.Runtime.IL2CPP"),"il2cpp_unity_liveness_calculation_"+name.ToLowerInvariant());
 f.PInvokeInfo=null;f.IsPInvokeImpl=false;f.ImplAttributes=MethodImplAttributes.IL;Forward(f,Method(l.GetType("Live549"),name));}Write(l);}
 }
}
