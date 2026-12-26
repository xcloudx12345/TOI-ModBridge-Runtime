using System;using System.Linq;using System.IO;using Mono.Cecil;using Mono.Cecil.Cil;
class DynamicPreview {
 static void Main(){using(var g=ModuleDefinition.ReadModule("current/Assembly-CSharp.dll"))using(var b=ModuleDefinition.ReadModule(new MemoryStream(File.ReadAllBytes("patched/BridgeRuntime.dll")))){
 if(g.Mvid.ToString()!="0ee73bf6-47ea-4c6e-9ac7-7a4f12cb06ca")throw new Exception("unexpected game");
 var entry=b.GetType("GGBH.ModBridge.Entry");var log=entry.Methods.Single(x=>x.Name=="Log"&&x.Parameters.Count==1);var il=log.Body.GetILProcessor();var code=log.Body.Instructions;
 var path=(FieldReference)code[0].Operand;var write=(MethodReference)code[2].Operand;var end=code.Last();
 if(code.Count!=4||path.Name!="logPath"||write.Name!="Write"||end.OpCode!=OpCodes.Ret)throw new Exception("unexpected log");
 // Route only the known Wardrobe trace through the game-aware logger. Bootstrap stays independent of game types.
 var original=log;
 log=new MethodDefinition("LogWardrobe",MethodAttributes.Public|MethodAttributes.Static|MethodAttributes.HideBySig,b.TypeSystem.Void);
 log.Parameters.Add(new ParameterDefinition(b.TypeSystem.String));entry.Methods.Add(log);il=log.Body.GetILProcessor();
 il.Emit(OpCodes.Ldarg_0);il.Emit(OpCodes.Call,original);end=il.Create(OpCodes.Ret);il.Append(end);
 var trace=b.GetType("InternationalModReferences").Methods.Single(m=>m.Name=="TraceWardrobe");
 trace.Body.Instructions.Single(i=>i.OpCode==OpCodes.Ldstr&&i.Operand as string=="Log").Operand=log.Name;
 var equal=b.GetMemberReferences().OfType<MethodReference>().First(m=>m.FullName=="System.Boolean System.String::op_Equality(System.String,System.String)");
 Func<string,string,MethodReference> get=(tn,n)=>b.ImportReference(g.GetType("Il2Cpp."+tn).Methods.Single(x=>x.Name=="get_"+n&&x.IsPublic&&x.Parameters.Count==0));
 var data=get("g","data");var glob=get("DataMgr","globle");var settings=get("DataGloble/Globle","gameSetting");
 var enable=get("DataGloble/GameSetting","dynPortraitEnabled");var play=get("DataGloble/GameSetting","dynPortraitPlayAnimEnabled");
 if(!(!data.HasThis&&data.ReturnType.FullName==glob.DeclaringType.FullName&&glob.ReturnType.FullName==settings.DeclaringType.FullName&&settings.ReturnType.FullName==enable.DeclaringType.FullName&&enable.ReturnType.MetadataType==MetadataType.Boolean&&play.ReturnType.MetadataType==MetadataType.Boolean))throw new Exception("settings API");
 var v=new VariableDefinition(settings.ReturnType);log.Body.Variables.Add(v);log.Body.InitLocals=true;
 Action<Instruction> emit=i=>il.InsertBefore(end,i);
 emit(il.Create(OpCodes.Ldarg_0));emit(il.Create(OpCodes.Ldstr,"[W11] begin PortraitModel.CreateModel"));emit(il.Create(OpCodes.Call,equal));emit(il.Create(OpCodes.Brfalse,end));
 var start=il.Create(OpCodes.Call,data);emit(start);emit(il.Create(OpCodes.Callvirt,glob));emit(il.Create(OpCodes.Callvirt,settings));emit(il.Create(OpCodes.Stloc,v));
 foreach(var member in new[]{enable,play}){
 var label="[W15] "+member.Name.Substring(4)+"=";var off=il.Create(OpCodes.Ldstr,label+"false");var save=il.Create(OpCodes.Call,write);
 emit(il.Create(OpCodes.Ldsfld,path));emit(il.Create(OpCodes.Ldloc,v));emit(il.Create(OpCodes.Callvirt,member));emit(il.Create(OpCodes.Brfalse,off));emit(il.Create(OpCodes.Ldstr,label+"true"));emit(il.Create(OpCodes.Br,save));emit(off);emit(save);}
 emit(il.Create(OpCodes.Leave,end));var handler=il.Create(OpCodes.Pop);emit(handler);emit(il.Create(OpCodes.Ldsfld,path));emit(il.Create(OpCodes.Ldstr,"[W15] portrait.settings.unavailable"));emit(il.Create(OpCodes.Call,write));emit(il.Create(OpCodes.Leave,end));
 log.Body.ExceptionHandlers.Add(new ExceptionHandler(ExceptionHandlerType.Catch){TryStart=start,TryEnd=handler,HandlerStart=handler,HandlerEnd=end,CatchType=b.GetTypeReferences().First(x=>x.FullName=="System.Exception")});
 b.Write("patched/BridgeRuntime.dll");}
 var resolve=new DefaultAssemblyResolver();resolve.AddSearchDirectory("dotnet/shared/Microsoft.NETCore.App/8.0.6");resolve.AddSearchDirectory("current");
 using(var mobile=ModuleDefinition.ReadModule(new MemoryStream(File.ReadAllBytes("patched/MobileMusiRuntime.dll")),new ReaderParameters{AssemblyResolver=resolve})){
 var loading=mobile.GetType("MobilePortraitLoading");var sw=mobile.GetType("MobilePortraitSwitch");var print=loading.Methods.SelectMany(x=>x.HasBody?x.Body.Instructions.AsEnumerable():Enumerable.Empty<Instruction>()).Select(i=>i.Operand).OfType<MethodReference>().First(x=>x.FullName=="System.Void MFrameworkAndroidRewrite::Log(System.String)");
 foreach(var name in new[]{"DynamicExistsPrefix","HeadAnimationPrefix","HeadMaskPrefix"}){var m=(name=="DynamicExistsPrefix"?loading:sw).Methods.Single(x=>x.Name==name);var il=m.Body.GetILProcessor();var start=m.Body.Instructions[0];il.InsertBefore(start,il.Create(OpCodes.Ldstr,"[W15] "+name));il.InsertBefore(start,il.Create(OpCodes.Call,print));}
 mobile.Write("patched/MobileMusiRuntime.dll");}
 }}
