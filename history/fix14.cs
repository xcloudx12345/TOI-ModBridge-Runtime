using System;using System.IO;using System.Linq;using Mono.Cecil;using Mono.Cecil.Cil;
class Fix14 {
 static void Main(){using(var core=ModuleDefinition.ReadModule("current/UnityEngine.CoreModule.dll")){
 if(core.Mvid.ToString()!="d336bdbf-63a5-4a5f-929e-c5db2f778cf3")throw new Exception("unexpected CoreModule");
 foreach(bool bridge in new[]{true,false}){
 string path=bridge?"patched/BridgeRuntime.dll":"current/MobileMusiRuntime.dll";
 var resolver=new DefaultAssemblyResolver(); resolver.AddSearchDirectory("dotnet/shared/Microsoft.NETCore.App/8.0.6");resolver.AddSearchDirectory("current");using(var lib=ModuleDefinition.ReadModule(new MemoryStream(File.ReadAllBytes(path)),new ReaderParameters{AssemblyResolver=resolver})){
 if(lib.Assembly.Name.HasPublicKey||lib.Mvid.ToString()!=(bridge?"9e96d126-a945-477b-8935-67e073f73685":"0af16245-6247-422a-b933-a4112fb3e440"))throw new Exception("unexpected assembly");
 var t=lib.GetType(bridge?"GGBH.ModBridge.FrameworkUnityApi":"MobileUnityV4");var m=t.Methods.Single(x=>x.Name==(bridge?"DrawMeshNow":"DrawMesh"));
 if(!m.Body.Instructions.Any(i=>i.Operand as string=="UnityEngine.Graphics::Internal_DrawMeshNow2_Injected")||m.Body.HasExceptionHandlers)throw new Exception("unexpected method");
 var unity=core.GetType("UnityEngine.Graphics").Methods.Single(x=>x.Name=="DrawMeshNow"&&x.IsStatic&&x.IsPublic&&x.Parameters.Select(p=>p.ParameterType.FullName).SequenceEqual(m.Parameters.Select(p=>p.ParameterType.FullName)));
 var target=new MethodReference(unity.Name,m.ReturnType,lib.ImportReference(unity.DeclaringType)){HasThis=false};
 foreach(var arg in m.Parameters)target.Parameters.Add(new ParameterDefinition(arg.ParameterType));
 if(target.FullName!=unity.FullName)throw new Exception("Unity binding mismatch");
 // Preserve the public overload. Unity owns the private injected ABI and default material index.
 m.Body=new MethodBody(m);var il=m.Body.GetILProcessor();var first=il.Create(OpCodes.Ldarg_0);var end=il.Create(OpCodes.Ret);
 FieldDefinition done=null;MethodDefinition log=null;
 if(bridge){done=new FieldDefinition("firstMeshCompletedW14",FieldAttributes.Static|FieldAttributes.Private,lib.TypeSystem.Boolean);t.Fields.Add(done);
 log=lib.GetType("GGBH.ModBridge.Entry").Methods.Single(x=>x.Name=="Log"&&x.IsStatic&&x.Parameters.Count==1&&x.Parameters[0].ParameterType.FullName=="System.String");
 if(log.IsPrivate)throw new Exception("log inaccessible");
 il.Emit(OpCodes.Ldsfld,done);il.Emit(OpCodes.Brtrue,first);il.Emit(OpCodes.Ldstr,"[W14] mesh.begin");il.Emit(OpCodes.Call,log);}
 il.Append(first);il.Emit(OpCodes.Ldarg_1);if(!bridge)il.Emit(OpCodes.Ldarg_2);il.Emit(OpCodes.Call,target);
 if(bridge){il.Emit(OpCodes.Ldsfld,done);il.Emit(OpCodes.Brtrue,end);il.Emit(OpCodes.Ldc_I4_1);il.Emit(OpCodes.Stsfld,done);il.Emit(OpCodes.Ldstr,"[W14] mesh.end");il.Emit(OpCodes.Call,log);}
 il.Append(end);lib.Write("patched/"+Path.GetFileName(path));
 }}}}
}
