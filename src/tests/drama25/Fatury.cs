using System;using System.Reflection;using HarmonyLib;using Il2Cpp;
namespace Fatury.Casino {
 class JcK {
  public static UIDramaBase actual;public static int calls;
  static void Postfix(UIDramaBase __instance){actual=__instance;calls++;if(actual.item==null)throw new Exception("empty dialogue");}
 }
}
class Regression {
 static void Check(bool b,string why){if(!b)throw new Exception(why);}
 static void Main(){
  var t=Assembly.LoadFrom("MobileMusiRuntime.dll").GetType("Drama25");
  Check(t!=null,"UIDramaBase.UpdateUI is still reached via the desktop patch");
  var install=t.GetMethod("Install");var h=new Harmony();
  Check(!(bool)install.Invoke(null,new object[]{h,typeof(Regression)}),"unrelated patch taken");
  for(int n=0;n<2;n++)Check((bool)install.Invoke(null,new object[]{h,typeof(Fatury.Casino.JcK)}),"Fatury class missed");
  Check(Harmony.routes.Count==9,"wrong concrete target count");
  int count=0;
  foreach(var target in Harmony.routes.Keys){
   Check(target.DeclaringType.IsSubclassOf(typeof(UIDramaBase))&&target.Name=="UpdateUI","unsafe base hook");
   var ui=(UIDramaBase)Activator.CreateInstance(target.DeclaringType);
   var after=Harmony.routes[target].Postfixes[0].PatchMethod;
   Check(after.GetParameters()[0].Name=="__instance","Harmony needs __instance");
   after.Invoke(null,new object[]{null});after.Invoke(null,new object[]{ui});
   ui.item=new ConfDramaDialogueItem{id=42};after.Invoke(null,new object[]{ui});
   Check(Fatury.Casino.JcK.actual==ui&&Fatury.Casino.JcK.calls==++count,"lost or repeated event");
  }
  Console.WriteLine("PASS Fatury callbacks on nine concrete UIs, no base patch, reload, null and missing dialogue");
 }
}
