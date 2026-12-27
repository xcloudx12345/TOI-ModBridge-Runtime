using System;
using System.Collections.Generic;
using System.Collections.ObjectModel;
using System.Reflection;
namespace HarmonyLib {
 public class HarmonyMethod {public MethodInfo method;public HarmonyMethod(MethodInfo m){method=m;}}
 public class Patch {public MethodInfo PatchMethod {get;set;}}
 public class Patches {public ReadOnlyCollection<Patch> Postfixes;}
 public class Harmony {
  public static Dictionary<MethodBase,Patches> routes=new Dictionary<MethodBase,Patches>();
  public static Patches GetPatchInfo(MethodBase target){Patches p;routes.TryGetValue(target,out p);return p;}
  public MethodInfo Patch(MethodBase target,HarmonyMethod a,HarmonyMethod b,HarmonyMethod c,HarmonyMethod d,HarmonyMethod e){
   if(a!=null||c!=null||d!=null||e!=null)throw new Exception("unexpected prefix or finalizer");
   routes.Add(target,new Patches{Postfixes=Array.AsReadOnly(new[]{new Patch{PatchMethod=b.method}})});return b.method;
  }
 }
}
