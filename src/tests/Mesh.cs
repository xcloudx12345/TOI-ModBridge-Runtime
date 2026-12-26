using System;using System.IO;using System.Linq;using Mono.Cecil;using Mono.Cecil.Cil;
class MeshTest {
 static void Check(bool good,string msg){if(!good)throw new Exception(msg);}
 static int Main(string[] a){int bad=0;
 using(var core=ModuleDefinition.ReadModule("interop/UnityEngine.CoreModule.dll"))using(var ward=ModuleDefinition.ReadModule("ward.dll")){
 var gfx=core.GetType("UnityEngine.Graphics");var inject=gfx.Methods.Single(m=>m.Name=="Internal_DrawMeshNow2_Injected");
 Check(inject.FullName=="System.Void UnityEngine.Graphics::Internal_DrawMeshNow2_Injected(UnityEngine.Mesh,System.Int32,UnityEngine.Matrix4x4&)","unexpected Unity signature");
 var call=ward.GetType("MOD_9CvIBH.MagnifierFullFrame").Methods.Where(x=>x.HasBody).SelectMany(m=>m.Body.Instructions).Select(i=>i.Operand).OfType<MethodReference>().Single(r=>r.Name=="DrawMeshNow");
 Console.WriteLine("Wardrobe -> "+call+" -> "+inject);
 foreach(var n in new[]{2,3})using(var lib=ModuleDefinition.ReadModule(a[n-2])){
 var t=lib.GetType(n==2?"GGBH.ModBridge.FrameworkUnityApi":"MobileUnityV4");var m=t.Methods.Single(x=>x.Name==(n==2?"DrawMeshNow":"DrawMesh"));var code=m.Body.Instructions;
 if(n==2){var keys=m.CustomAttributes.Single(x=>x.AttributeType.Name=="CompatApiAttribute").ConstructorArguments;Check((string)keys[0].Value==call.DeclaringType.FullName&&(string)keys[1].Value==call.Name&&(int)keys[2].Value==2,"mapping");}
 if(code.Any(i=>i.OpCode==OpCodes.Ldstr&&(string)i.Operand=="UnityEngine.Graphics::Internal_DrawMeshNow2_Injected")){
 var old=code.Select(i=>i.Operand).OfType<MethodReference>().Single(r=>r.Name=="Invoke");Console.WriteLine("FAIL native order "+old);bad++;continue;}
 var dest=gfx.Methods.Single(x=>x.IsPublic&&x.IsStatic&&x.Name==call.Name&&x.Parameters.Count==n&&x.Parameters[1].ParameterType.FullName=="UnityEngine.Matrix4x4");
 var c=code.Single(i=>i.OpCode==OpCodes.Call&&((MethodReference)i.Operand).FullName==dest.FullName);var target=(MethodReference)c.Operand;
 Check(target.DeclaringType.Scope.Name=="UnityEngine.CoreModule"&&!target.HasThis,"wrong scope");
 Check(m.Parameters.Select(p=>p.ParameterType.FullName).SequenceEqual(dest.Parameters.Select(p=>p.ParameterType.FullName)),"signature");
 var p0=n==2?c.Previous.Previous:c.Previous.Previous.Previous;
 Check(p0.OpCode==OpCodes.Ldarg_0&&p0.Next.OpCode==OpCodes.Ldarg_1&&(n==2||c.Previous.OpCode==OpCodes.Ldarg_2),"argument order");
 if(n==2)Check(code.Any(i=>i.Operand as string=="[W14] mesh.begin")&&code.Any(i=>i.Operand as string=="[W14] mesh.end"),"markers");
 Check(code.Last().OpCode==OpCodes.Ret,"return");Console.WriteLine("PASS "+m.Name+" -> "+target.FullName);}}
 return bad;}}
