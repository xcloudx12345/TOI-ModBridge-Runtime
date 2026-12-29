using System;using System.Linq;using System.IO;using Mono.Cecil;using Mono.Cecil.Cil;
class Merge17 {
 static DefaultAssemblyResolver resolver=new DefaultAssemblyResolver();
 static ModuleDefinition Read(string file){return ModuleDefinition.ReadModule(file,new ReaderParameters{AssemblyResolver=resolver,ReadingMode=ReadingMode.Immediate});}
 static MethodDefinition Method(TypeDefinition t,string name){return t.Methods.Single(x=>x.Name==name);}
 static void Write(ModuleDefinition m){if(m.AssemblyReferences.Any(x=>x.Name=="Portable20"||x.Name=="Routes"||x.Name=="Live"||x.Name==m.Assembly.Name.Name))throw new Exception(m.Name+" temporary reference "+string.Join(",",m.AssemblyReferences.Select(x=>x.Name)));m.Write("patched/"+m.Name);}
 static void Graft(ModuleDefinition m,ModuleDefinition a){
 var types=a.Types.Where(t=>t.Name!="<Module>").ToArray();
 Func<TypeReference,TypeReference> remap=x=> x.Module==a && x is TypeDefinition ? x : m.ImportReference(x);
 foreach(var t in types){
 t.BaseType=remap(t.BaseType);
 foreach(var attr in t.CustomAttributes){attr.Constructor=m.ImportReference(attr.Constructor);for(int k=0;k<attr.ConstructorArguments.Count;k++){var v=attr.ConstructorArguments[k];attr.ConstructorArguments[k]=new CustomAttributeArgument(remap(v.Type),v.Value);}}
 foreach(var f in t.Fields){f.FieldType=remap(f.FieldType);foreach(var ca in f.CustomAttributes)ca.Constructor=m.ImportReference(ca.Constructor);}
 foreach(var method in t.Methods){method.ReturnType=remap(method.ReturnType);foreach(var p in method.Parameters){p.ParameterType=remap(p.ParameterType);foreach(var ca in p.CustomAttributes)ca.Constructor=m.ImportReference(ca.Constructor);}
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
 static void TraceStartup(ModuleDefinition m,ModuleDefinition b){
  var trace=m.GetType("Startup19");
  var record=Method(b.GetType("GGBH.ModBridge.CodeMods"),"Record");
  var il=record.Body.GetILProcessor();var start=record.Body.Instructions.First();
  if(!record.IsStatic || string.Join(",",record.Parameters.Take(3).Select(x=>x.Name))!="command,modNamespace,status")throw new Exception(record.FullName);
  foreach(var p in record.Parameters.Take(3))il.InsertBefore(start,il.Create(OpCodes.Ldarg,p));
  il.InsertBefore(start,il.Create(OpCodes.Call,b.ImportReference(Method(trace,"Stage"))));

  var ctor=Method(b.GetType("GGBH.ModBridge.DobbyProvider/DobbyDetour"),".ctor");
  var apply=At(ctor,0x23);
  if(ctor.Parameters[1].ParameterType.FullName!="System.Delegate" || apply.Previous.OpCode!=OpCodes.Ldarg_0 || apply.Operand!=Method(ctor.DeclaringType,"Apply"))throw new Exception(ctor.FullName);
  var id=new VariableDefinition(b.TypeSystem.Int32);ctor.Body.Variables.Add(id);
  il=ctor.Body.GetILProcessor();var before=apply.Previous;var after=apply.Next;
  il.InsertBefore(before,il.Create(OpCodes.Ldarg_2));
  il.InsertBefore(before,il.Create(OpCodes.Call,b.ImportReference(Method(trace,"Before"))));
  il.InsertBefore(before,il.Create(OpCodes.Stloc,id));
  il.InsertBefore(after,il.Create(OpCodes.Ldloc,id));
  il.InsertBefore(after,il.Create(OpCodes.Call,b.ImportReference(Method(trace,"After"))));

  var loop=m.GetType("MobileMusiLoop");
  foreach(var name in new[]{"Update","LateUpdate","Tick"}){
   var f=Method(name=="Tick"?m.GetType("MobileMusiRuntime"):loop,name);
   var call=At(f,name=="Tick"?5:0);
   var expected=name=="Tick"?"MobileDlcStory::Tick()":name=="Update"?"MobileMusiRuntime::Tick()":"MobileJuhaoRuntime::Present()";
   if(call.OpCode!=OpCodes.Call || !call.Operand.ToString().EndsWith(expected))throw new Exception(f.FullName);
   il=f.Body.GetILProcessor();var next=call.Next;
   if(name!="Tick"){
    il.InsertBefore(call,il.Create(OpCodes.Ldc_I4,name=="Update"?1:8));
    il.InsertBefore(call,il.Create(OpCodes.Call,Method(trace,"Frame")));
   }
   il.InsertBefore(next,il.Create(OpCodes.Ldc_I4,name=="Tick"?2:name=="Update"?4:16));
   il.InsertBefore(next,il.Create(OpCodes.Call,Method(trace,"Frame")));
  }
 }
 // Use the existing ManagedStudyCompat -> BridgeRuntime -> MobileMusiRuntime references.
 static MethodDefinition TraceStory(ModuleDefinition m,ModuleDefinition b){
  var story=m.GetType("Story22");var dlc=m.GetType("MobileDlcStory");
  var tick=Method(dlc,"Tick");var call=At(tick,0x24);
  if(call.Operand!=Method(dlc,"Configuration") || call.Previous.OpCode!=OpCodes.Stsfld)throw new Exception("story clock layout");
  var il=tick.Body.GetILProcessor();il.InsertBefore(call,il.Create(OpCodes.Call,Method(story,"Fallback")));
  var stage=Method(m.GetType("Startup19"),"Stage");var start=stage.Body.Instructions.First();
  il=stage.Body.GetILProcessor();
  foreach(var arg in stage.Parameters)il.InsertBefore(start,il.Create(OpCodes.Ldarg,arg));
  il.InsertBefore(start,il.Create(OpCodes.Call,Method(story,"Start")));
  foreach(var name in new[]{"DramaPrefix","DialoguePrefix"}){
   var f=Method(dlc,name);var first=At(f,0);
   if(!f.IsStatic || f.Parameters.Count!=1 || f.Parameters[0].ParameterType.MetadataType!=MetadataType.Int32 ||
      first.Operand as string!=(name=="DramaPrefix"?"open-drama":"dialogue"))throw new Exception(f.FullName);
   il=f.Body.GetILProcessor();il.InsertBefore(first,il.Create(OpCodes.Ldarg_0));
   il.InsertBefore(first,il.Create(name=="DramaPrefix"?OpCodes.Ldc_I4_1:OpCodes.Ldc_I4_0));
   il.InsertBefore(first,il.Create(OpCodes.Call,Method(story,"Dialogue")));
  }
  var relay=new TypeDefinition("GGBH.ModBridge","StoryRelay22",TypeAttributes.Public|TypeAttributes.Abstract|TypeAttributes.Sealed,b.TypeSystem.Object);
  b.Types.Add(relay);
  if(Environment.GetEnvironmentVariable("STORY23")=="1"){
   var observe=new MethodDefinition("Observe",MethodAttributes.Public|MethodAttributes.Static,b.TypeSystem.Void);
   relay.Methods.Add(observe);
   observe.Parameters.Add(new ParameterDefinition(b.TypeSystem.String));
   observe.Parameters.Add(new ParameterDefinition(b.TypeSystem.String));
   Forward(observe,Method(story,"Observe"));
  }
  var input=new MethodDefinition("Input",MethodAttributes.Public|MethodAttributes.Static,b.TypeSystem.Void);
  relay.Methods.Add(input);
  foreach(var t in new[]{b.TypeSystem.String,b.TypeSystem.String,b.TypeSystem.Object})input.Parameters.Add(new ParameterDefinition(t));
  Forward(input,Method(story,"Input"));return input;
 }
 static void TraceTables(ModuleDefinition p,MethodDefinition input){
  var owner=p.GetType("GGBH.ModBridge.Portable.ConfigurationRowIsolationCompat");
  var f=Method(owner,"Preparing");var point=At(f,0x165);var key=At(f,0x14e).Operand as MethodReference;
  var load=owner.NestedTypes.Single(t=>t.Name=="Load");var locals=f.Body.Variables;
  if(point.OpCode!=OpCodes.Nop || point.Previous.OpCode!=OpCodes.Callvirt || locals[0].VariableType!=load ||
     key.Name!="get_Key" || At(f,0x14c).Operand!=locals[13] || At(f,0x159).Operand!=locals[15] ||
     locals[15].VariableType.FullName!="Il2CppSystem.Collections.Generic.Dictionary`2<System.String,System.String>[]")throw new Exception("story table layout");
  var il=f.Body.GetILProcessor();var table=new VariableDefinition(p.TypeSystem.String);f.Body.Variables.Add(table);
  var assign=At(f,0x153);if(assign.OpCode!=OpCodes.Stfld)throw new Exception("story table name");
  il.InsertBefore(assign,il.Create(OpCodes.Dup));il.InsertBefore(assign,il.Create(OpCodes.Stloc,table));
  il.InsertBefore(point,il.Create(OpCodes.Ldloc_0));
  il.InsertBefore(point,il.Create(OpCodes.Callvirt,Method(load,"get_modNamespace")));
  il.InsertBefore(point,il.Create(OpCodes.Ldloc,table));
  il.InsertBefore(point,il.Create(OpCodes.Ldloc,locals[15]));il.InsertBefore(point,il.Create(OpCodes.Call,p.ImportReference(input)));
  if(Environment.GetEnvironmentVariable("STORY23")=="1"){
   var merged=Method(owner,"Merged");var before=At(f,0x173);var after=At(merged,0x58);
   if(before.Previous.OpCode!=OpCodes.Brtrue || before.OpCode!=OpCodes.Ldloc_1 ||
      after.Operand!=Method(owner,"Publish") || merged.Body.Variables[0].VariableType!=load)
    throw new Exception("story merge layout");
   var observe=p.ImportReference(Method(input.DeclaringType,"Observe"));
   foreach(var target in new[]{before,after}){
    var edit=(target==before?f:merged).Body.GetILProcessor();
    edit.InsertBefore(target,edit.Create(OpCodes.Ldloc_0));
    edit.InsertBefore(target,edit.Create(OpCodes.Callvirt,Method(load,"get_modNamespace")));
    if(target==before)edit.InsertBefore(target,edit.Create(OpCodes.Ldstr,"before"));
    else {
     edit.InsertBefore(target,edit.Create(OpCodes.Ldloc_0));
     edit.InsertBefore(target,edit.Create(OpCodes.Callvirt,Method(load,"get_status")));
    }
    edit.InsertBefore(target,edit.Create(OpCodes.Call,observe));
   }
  }
 }
 static void PatchOrder(MethodDefinition input){
  using(var p=Read("rt/ManagedStudyCompat.dll"))using(var a=Read("Order21.dll")){
   var refs=p.AssemblyReferences.Select(r=>r.FullName).ToArray();
   Graft(p,a);
   if(input!=null)TraceTables(p,input);
   // The host already checked the export root and unpacked the engine result.
   var loaded=Method(p.GetType("GGBH.ModBridge.Portable.PrivateModLoadDiagnostics"),"Loaded");
   var capture=Method(p.GetType("ModDetails26"),"Capture");
   var entry=At(loaded,0x6b);var edit=loaded.Body.GetILProcessor();
   if(entry.Previous.OpCode!=OpCodes.Stloc_3 || entry.OpCode!=OpCodes.Ldloc_2 ||
      !loaded.Body.Variables.Skip(1).Take(3).Select(v=>v.VariableType.FullName).SequenceEqual(capture.Parameters.Select(x=>x.ParameterType.FullName)))
      throw new Exception("Unexpected project data layout");
   edit.InsertBefore(entry,edit.Create(OpCodes.Ldloc_1));
   edit.InsertBefore(entry,edit.Create(OpCodes.Ldloc_2));
   edit.InsertBefore(entry,edit.Create(OpCodes.Ldloc_3));
   edit.InsertBefore(entry,edit.Create(OpCodes.Call,capture));
   var ordered=Method(p.GetType("GGBH.ModBridge.Portable.ModLoadOrderCompat"),"Ordered");
   var il=ordered.Body.GetILProcessor();var gate=At(ordered,0x3a6);
   var roots=At(ordered,0x3c2).Operand as FieldReference;
   var names=ordered.Body.Variables[4];var arrange=Method(p.GetType("Order21"),"Arrange");
   if(roots.Name!="roots" || roots.FieldType.FullName!=arrange.Parameters[1].ParameterType.FullName ||
      names.VariableType.FullName!=arrange.Parameters[0].ParameterType.FullName ||
      At(ordered,0x3bc).Operand as string!="no_active_constraint" ||
      ((MethodReference)At(ordered,0x3ea).Operand).Name!="Apply")throw new Exception("order layout");
   il.InsertBefore(gate,il.Create(OpCodes.Ldloc,names));
   il.InsertBefore(gate,il.Create(OpCodes.Ldloc_0));
   il.InsertBefore(gate,il.Create(OpCodes.Ldfld,roots));
   il.InsertBefore(gate,il.Create(OpCodes.Call,arrange));
   il.InsertBefore(gate,il.Create(OpCodes.Brtrue,At(ordered,0x3dc)));
   if(!p.AssemblyReferences.Select(r=>r.FullName).SequenceEqual(refs))throw new Exception("Order references changed");
   p.Write("patched/"+p.Name);
  }
 }
 static void PatchPortable(){
  using(var p=Read("rt/PortableMods.dll"))using(var a=Read("Portable20.dll")){
   var refs=p.AssemblyReferences.Select(r=>r.FullName).ToArray();
   Graft(p,a);
   var helper=p.GetType("Portable20");
   var overlay=p.GetType("GGBH.ModBridge.Portable.PortableFileOverlay");
   var api=p.GetType("GGBH.ModBridge.Portable.PortableFileApi");
   Forward(Method(overlay,"NoLinks"),Method(helper,"Check"));
   // Keep original containment checks. ReadPath validates private files in
   // Select only when they affect the read. Mutations always validate both.
   var map=Method(overlay,"Map");
   if(map.Body.Instructions.Count(i=>i.Operand==Method(overlay,"NoLinks"))!=3 ||
      At(map,0xd5).OpCode!=OpCodes.Ldarg_2 || At(map,0xe5).OpCode!=OpCodes.Ldc_I4_1)throw new Exception("overlay map layout");
   var reading=new ParameterDefinition("reading",ParameterAttributes.None,p.TypeSystem.Boolean);
   map.Parameters.Add(reading);
   var il=map.Body.GetILProcessor();
   il.InsertBefore(At(map,0xd5),il.Create(OpCodes.Ldarg,reading));
   il.InsertBefore(At(map,0xd5),il.Create(OpCodes.Brtrue,At(map,0xe5)));
   foreach(var name in new[]{"ReadPath","WritePath","Delete"}){
    var f=Method(overlay,name);il=f.Body.GetILProcessor();
    var call=f.Body.Instructions.Single(i=>i.Operand==map);
    il.InsertBefore(call,il.Create(name=="ReadPath"?OpCodes.Ldc_I4_1:OpCodes.Ldc_I4_0));
   }
   var read=Method(overlay,"ReadPath");
   if(At(read,0x2b).OpCode!=OpCodes.Stloc_3)throw new Exception("overlay read layout");
   Clear(read,0x17,0x2a);
   Set(At(read,0x17),OpCodes.Ldarg_1);Set(At(read,0x18),OpCodes.Ldloc_0);
   Set(At(read,0x1d),OpCodes.Ldloc_1);Set(At(read,0x1f),OpCodes.Call,Method(helper,"Select"));
   foreach(var name in new[]{"Exists","ReadAllBytes","ReadAllText","ReadAllTextEncoded"}){
    var f=Method(api,name);il=f.Body.GetILProcessor();
    var raw=f.Body.Instructions.Single(i=>i.Operand==Method(api,"LogReadFallback")).Next;
    if(raw.OpCode!=OpCodes.Ldarg_0 || raw.Next.OpCode!=OpCodes.Stloc)throw new Exception(f.FullName);
    var store=raw.Next;
    il.InsertBefore(store,il.Create(OpCodes.Ldloc_1));
    il.InsertBefore(store,il.Create(name=="Exists"?OpCodes.Ldc_I4_1:OpCodes.Ldc_I4_0));
    il.InsertBefore(store,il.Create(OpCodes.Call,Method(helper,"Fallback")));
   }
   // The base already references PortableMods itself. Forbid any new dependency.
   if(!p.AssemblyReferences.Select(r=>r.FullName).SequenceEqual(refs))throw new Exception("PortableMods references changed");
   p.Write("patched/"+p.Name);
  }
 }
 static void Main(){foreach(var path in new[]{"dotnet/shared/Microsoft.NETCore.App/8.0.6","current","interop","."})resolver.AddSearchDirectory(path);
 PatchPortable();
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
 // Redirect only the recognized Fatury patch. Other classes keep the original processor.
 var all=Method(b.GetType("GGBH.ModBridge.PCGameApi"),"PatchAll");
 var processor=At(all,0x43);var advance=At(all,0x51);
 if(processor.OpCode!=OpCodes.Ldarg_0 || processor.Next.OpCode!=OpCodes.Ldloc_2 ||
    ((MethodReference)processor.Next.Next.Operand).Name!="CreateClassProcessor" || advance.OpCode!=OpCodes.Ldloc_1)
  throw new Exception("PatchAll layout");
 var inject=all.Body.GetILProcessor();
 inject.InsertBefore(processor,inject.Create(OpCodes.Ldarg_0));
 inject.InsertBefore(processor,inject.Create(OpCodes.Ldloc_2));
 inject.InsertBefore(processor,inject.Create(OpCodes.Call,b.ImportReference(Method(m.GetType("Drama25"),"Install"))));
 inject.InsertBefore(processor,inject.Create(OpCodes.Brtrue,advance));
 TraceStartup(m,b);
 PatchOrder(Environment.GetEnvironmentVariable("STORY22")=="1"?TraceStory(m,b):null);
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
