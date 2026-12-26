using System;using System.Linq;using Mono.Cecil;using Mono.Cecil.Cil;
class Interop {
 static int Main(string[] args){using(var game=ModuleDefinition.ReadModule(args[0]))using(var mf=ModuleDefinition.ReadModule(args[1])){
 int ok=0,missing=0;foreach(var m in mf.GetType("MFrameworkAndroidRewrite").Methods.Where(m=>new[]{"ObservePlayerPage","ObserveMapPortrait","TraceForm"}.Contains(m.Name)&&m.HasBody))foreach(var i in m.Body.Instructions){
 if(i.OpCode!=OpCodes.Ldstr||i.Next==null||!i.Next.ToString().Contains("System.Reflection.Assembly::GetType(System.String)"))continue;
 string name=(string)i.Operand;if(name.StartsWith("MOD_"))continue;var t=game.GetType(name);
 if(t==null){Console.WriteLine("unresolved "+m.Name+" -> "+name);missing++;continue;}
 var q=i.Next.Next;
 if(q.OpCode==OpCodes.Ldstr&&q.Next.ToString().Contains("::GetProperty(")){
 var p=t.Properties.Single(p0=>p0.Name==(string)q.Operand);if(!p.GetMethod.IsPublic||!p.GetMethod.IsStatic)throw new Exception(p.Name);}
 ok++;}
 if(missing>0)return 2;if(ok!=8)throw new Exception("unexpected lookup count "+ok);
 var mgr=game.GetTypes().Single(t=>t.Name=="UIMgr");var ui=mgr.Methods.Single(m=>m.Name=="GetUI"&&m.IsPublic&&m.GenericParameters.Count==1&&m.Parameters.Count==1);if(ui.Parameters[0].ParameterType.Name!="UITypeBase")throw new Exception();
 foreach(string p in new[]{"UISwitchPlayerInfo.uiProperty","UIMapMainBase.playerInfo","UIMapMain.uiPlayerInfo"}){var a=p.Split('.');var t=game.GetTypes().Single(x=>x.Name==a[0]);if(!t.Properties.Any(y=>y.Name==a[1]&&y.GetMethod.IsPublic))throw new Exception(p);}
 Console.WriteLine("PASS 8 runtime reflection lookups, property accessors and GetUI<T> in "+args[0]);return 0;
 }}
}
