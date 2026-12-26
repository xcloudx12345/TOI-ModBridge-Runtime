using System;
using System.Linq;
using Mono.Cecil;
using Mono.Cecil.Cil;
class PredicateTest {
 static void Main(string[] inputs){
 foreach(var input in inputs){
 var src=ModuleDefinition.ReadModule(input);var type=src.GetTypes().Single(u=>u.Name=="BundleConversion");var method=type.Methods.Single(m=>m.Name=="IsSupportedBundleV11");
 var tmp=ModuleDefinition.CreateModule("Fixture",ModuleKind.Dll);var t=new TypeDefinition("Test","Fixture",TypeAttributes.Public|TypeAttributes.Class,tmp.TypeSystem.Object);tmp.Types.Add(t);
 var test=new MethodDefinition("Allowed",MethodAttributes.Public|MethodAttributes.Static,tmp.TypeSystem.Boolean);test.Parameters.Add(new ParameterDefinition(tmp.TypeSystem.String));t.Methods.Add(test);
 foreach(var x in method.Body.Instructions){if(x.OpCode==OpCodes.Callvirt){if(((MethodReference)x.Operand).Name!="StartsWith")throw new Exception();x.Operand=tmp.ImportReference(typeof(string).GetMethod("StartsWith",new[]{typeof(string),typeof(StringComparison)}));}test.Body.Instructions.Add(x);}
 var stream=new System.IO.MemoryStream();tmp.Write(stream);var call=System.Reflection.Assembly.Load(stream.ToArray()).GetType("Test.Fixture").GetMethod("Allowed");
 foreach(var v in new[]{"2020.3.49f1c1","2022.3.62f2c1","2022.3.57f1c1","2022.30.0","2021.3.1f1","2023.1.0",null,""}){
 bool expected=v!=null && (v.StartsWith("2020.3.")||v.StartsWith("2022.3."));if((bool)call.Invoke(null,new object[]{v})!=expected)throw new Exception(v);
 }Console.WriteLine("PASS 8 IL predicate cases for "+input);
 }
 }
}
