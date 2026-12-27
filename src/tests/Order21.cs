using System;using System.IO;using System.Reflection;using System.Collections.Generic;
class OrderTest {
 static string Id(int i){return "MB_"+i.ToString("x64");}
 static void Check(bool b){if(!b)throw new Exception("order mismatch");}
 static void Main(string[] args){
  var asm=Assembly.LoadFrom(Path.GetFullPath(args[0]));var flags=BindingFlags.Static|BindingFlags.NonPublic|BindingFlags.Public;
  var plan=asm.GetType("Order21",true).GetMethod("Arrange",flags);
  var apply=asm.GetType("GGBH.ModBridge.Portable.ModDependencyOrderPlan",true).GetMethod("Apply",flags);
  var roots=new Dictionary<string,string>();string root=Path.GetFullPath("order-test");
  var names=new List<string>();
  for(int i=1;i<=5;i++){
   string d=Path.Combine(root,Id(i));Directory.CreateDirectory(d+"/ModCode/dll");roots.Add(Id(i),d);names.Add(Id(i));
   if(i==1)File.Delete(d+"/ModCode/dll/MOD_ModExt.dll");
   if(i>=3 && i<=4)File.WriteAllText(d+"/ModCode/dll/"+(i==3?"MOD_B98Qea":"Fatury")+".dll","");
  }
  Environment.SetEnvironmentVariable("GGBH_RUNTIME_ROOT",root+"/runtime");string profile=root+"/load-order-v1.txt";
  File.WriteAllText(profile,"broken");Check((bool)plan.Invoke(null,new object[]{names,roots}));Check(names[0]==Id(4)&&names[1]==Id(3));
  File.Copy(root+"/plan",profile,true);Check((bool)plan.Invoke(null,new object[]{names,roots}));
  string[] sorted=(string[])apply.Invoke(null,new object[]{names.ToArray(),new ValueTuple<string,string>[0]});
  Check(String.Join(",",sorted)==String.Join(",",new[]{Id(4),Id(3),Id(5),Id(2),Id(1)}));
  // The engine profile stores (dependent, prerequisite).
  var deps=new[]{new ValueTuple<string,string>(Id(2),Id(1))};
  sorted=(string[])apply.Invoke(null,new object[]{names.ToArray(),deps});Check(Array.IndexOf(sorted,Id(1))<Array.IndexOf(sorted,Id(2)));
  names.Remove(Id(3));names.Add("foreign");roots.Add("foreign",root);plan.Invoke(null,new object[]{names,roots});Check(names.Count==5 && !names.Contains(Id(3)) && names.Contains("foreign"));
  File.WriteAllText(roots[Id(1)]+"/ModCode/dll/MOD_ModExt.dll","");
  plan.Invoke(null,new object[]{names,roots});Check(names.IndexOf(Id(1))<names.IndexOf(Id(2)));
  Console.WriteLine("PASS Java plan -> .NET 8 runtime -> original dependency planner, stale IDs and missing profile");
 }
}
