using System;using System.Linq;using Mono.Cecil;using Mono.Cecil.Cil;
class Route{
 static void Check(bool ok){if(!ok)throw new Exception("invalid portrait adapter");}
 static int Main(string[] a){using(var m=ModuleDefinition.ReadModule(a[0])){
 var t=m.GetType("MobilePortraitLoading");var install=t.Methods.Single(x=>x.Name=="Install").Body.Instructions;
 var dest=install.Single(i=>i.Operand as string=="CheckDynBodyExists").Next.Next.Next.Next.Next;
 if(dest.ToString().Contains("::Patch(")){Console.WriteLine("FAIL v15 asks Harmony to convert an unused receiver into PortraitModel");return 2;}
 Check(install.Count(i=>i.ToString().Contains("PortraitBody549::Register("))==1); Check(install.Count(i=>i.ToString().Contains("MobilePortraitLoading::Patch("))==2);
 var r=m.GetType("PortraitBody549");var cb=r.Methods.Single(x=>x.Name=="CheckBody"); Check(cb.IsStatic && cb.ReturnType.MetadataType==MetadataType.Byte && cb.Parameters.Count==3 && cb.Parameters.All(p=>p.ParameterType.MetadataType==MetadataType.IntPtr));
 var code=cb.Body.Instructions;var recv=code.Single(i=>i.OpCode==OpCodes.Ldarg_0); Check(recv.Next.OpCode==OpCodes.Ldarg_1 && recv.Next.Next.OpCode==OpCodes.Ldarg_2 && recv.Next.Next.Next.ToString().Contains("::Invoke("));
 var pool=code.Single(i=>i.ToString().Contains("Il2CppObjectPool::Get<"));Check(pool.Previous.OpCode==OpCodes.Ldarg_1 && pool.ToString().Contains("Get<Il2Cpp.PortraitModelData>"));
 Check(code.Count(i=>i.ToString().Contains("MobilePortraitLoading::DynamicExistsPrefix("))==1);
 Check(!m.AssemblyReferences.Any(x=>x.Name=="MobileMusiRuntime"||x.Name=="Adapter"));
 Console.WriteLine("PASS only data converted, receiver forwarded opaque, native and mod routes preserved");return 0;}}
}
