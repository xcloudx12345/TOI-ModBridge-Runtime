using System;
using Mono.Cecil;
using Mono.Cecil.Cil;
using System.Linq;
class Scan {
 static void Main(string[] a) {
 var mod=ModuleDefinition.ReadModule(a[0]);
Console.WriteLine(mod.Mvid); if(a.Length==1){foreach(var t in mod.GetTypes()) foreach(var m in t.Methods) if(t.Name.Contains("Preview")||m.Name.Contains("Preview")||m.Name.Contains("CreateModel")) Console.WriteLine(m.FullName);return;}
 foreach(var t in mod.GetTypes())foreach(var m in t.Methods){
 if(!m.HasBody)continue;
 if(a.Length==1) { if(m.Body.Instructions.Any(x=>x.OpCode==OpCodes.Ldstr && (((string)x.Operand).Contains("2020.") || ((string)x.Operand).Contains(".log"))) || t.Name=="Entry" || t.Name.Contains("Diagnos")) Console.WriteLine(m.FullName);continue; }
 if(t.Name==a[1] && (a.Length==2 || m.Name==a[2])){Console.WriteLine(m.FullName);foreach(var i in m.Body.Instructions) Console.WriteLine(i);}
 }
 }
}
