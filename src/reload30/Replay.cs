using System;
using System.Linq;
using Mono.Cecil;
using Mono.Cecil.Cil;
// Exercise the actual entry paths without a live Unity player. Replace the first
// engine instruction and the remaining body with a counter in a test-only copy.
class Replay {
 static MethodDefinition Find(ModuleDefinition m,string type,string name) {
  return m.GetType(type).Methods.Single(f=>f.Name==name);
 }
 static void Main(string[] args) {
  var resolver=new DefaultAssemblyResolver();foreach(var d in new[]{args[2],args[2]+"/interop",args[2]+"/dotnet/shared/Microsoft.NETCore.App/8.0.6"})resolver.AddSearchDirectory(d);
  var opt=new ReaderParameters{AssemblyResolver=resolver,ReadingMode=ReadingMode.Immediate};
  var m=ModuleDefinition.ReadModule(args[0],opt);var b=ModuleDefinition.ReadModule(args[1],opt);
  var cmd=Find(b,"GGBH.ModBridge.CodeMods","Command").Body.Instructions;
  var gate=m.GetType("Reload30");
  var harness=new TypeDefinition("","Frames",TypeAttributes.Public|TypeAttributes.Abstract|TypeAttributes.Sealed,m.TypeSystem.Object);m.Types.Add(harness);
  var counter=new FieldDefinition("Calls",FieldAttributes.Static|FieldAttributes.Public,m.TypeSystem.Int32);harness.Fields.Add(counter);
  foreach(string name in new[]{"Update","LateUpdate","BeforeRender","AfterRender"}){
   var f=Find(m,name.EndsWith("Update")?"MobileMusiLoop":"MobileJuhaoRuntime",name);
   var first=f.Body.Instructions.First();var stop=first;
   if(first.Operand is MethodReference && ((MethodReference)first.Operand).DeclaringType==gate)stop=(Instruction)first.Next.Operand;
   f.DeclaringType.Methods.Remove(f);harness.Methods.Add(f);f.Attributes=MethodAttributes.Static|MethodAttributes.Public;f.HasThis=false;f.Parameters.Clear();
   var body=f.Body;body.ExceptionHandlers.Clear();body.Variables.Clear();var il=body.GetILProcessor();
   while(stop.Next!=null)il.Remove(stop.Next);
   stop.OpCode=OpCodes.Ldsfld;stop.Operand=counter;il.Emit(OpCodes.Ldc_I4_1);il.Emit(OpCodes.Add);il.Emit(OpCodes.Stsfld,counter);il.Emit(OpCodes.Ret);
  }
  // Omit the file logger when replaying offline.
  if(gate!=null){var log=Find(m,"Reload30","Log");log.Body=new MethodBody(log);log.Body.GetILProcessor().Emit(OpCodes.Ret);}
  m.Write("frames.dll");
  foreach(var i in cmd)if(i.Operand is MethodReference && ((MethodReference)i.Operand).DeclaringType.Name=="Reload30")Console.WriteLine(i);
 }
}
