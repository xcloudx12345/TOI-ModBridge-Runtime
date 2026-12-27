using System;using System.IO;using System.Reflection;using System.Collections.Generic;
using Data=Il2Cpp.ModMgr.ModLoadData;
class OrderedTest {
 static void Main(){
  Environment.SetEnvironmentVariable("GGBH_RUNTIME_ROOT",Path.GetFullPath("runtime"));
  Environment.SetEnvironmentVariable("GGBH_MOD_ROOT",Path.GetFullPath("game"));
  Directory.CreateDirectory("game/ModBridge");
  var data=new Data{mods=new Il2CppSystem.Collections.Generic.List<Data.Item>()};
  var ids=new Dictionary<string,string>();
  for(int i=1;i<=5;i++){
   var folder="MB_"+i.ToString("x64");ids.Add(folder,i.ToString());
   string dir="game/ModExportData/"+folder+"/ModCode/dll";Directory.CreateDirectory(dir);
   if(i==3||i==4)File.WriteAllText(dir+(i==3?"/MOD_B98Qea.dll":"/Fatury.dll"),"");
   data.mods.Add(new Data.Item{modFolderName=folder,isLoad=i!=1});
  }
  var asm=Assembly.LoadFrom(Path.GetFullPath("ManagedStudyCompat.dll"));var flags=BindingFlags.Static|BindingFlags.NonPublic|BindingFlags.Public;
  var type=asm.GetType("GGBH.ModBridge.Portable.ModLoadOrderCompat",true);
  var rules=type.GetField("rules",flags);rules.SetValue(null,Array.CreateInstance(rules.FieldType.GetElementType(),0));
  var args=new object[]{null,data};type.GetMethod("Ordered",flags).Invoke(null,args);
  var result=((Data)args[1]).mods;var actual=new List<string>();
  for(int i=0;i<result.Count;i++){
   var item=result[i];var id=ids[item.modFolderName];if(item.isLoad!=(id!="1"))throw new Exception("flag "+id);actual.Add(id);
  }
  var events=(List<object>)type.GetField("events",flags).GetValue(null);
  Console.WriteLine(String.Join(" ",actual));Console.WriteLine(events[0]);
  if(String.Join(" ",actual)!="4 3 5 2 1" || !events[0].ToString().Contains("order_applied"))throw new Exception("order");
  Console.WriteLine("PASS merged Ordered callback with IL2CPP test doubles, saved manual order, disabled flag");
 }
}
