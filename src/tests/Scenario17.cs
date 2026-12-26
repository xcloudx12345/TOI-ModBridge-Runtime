using System;using System.Reflection;using System.Runtime.InteropServices;using System.Collections.Generic;
namespace Il2Cpp{public class PortraitModelData{} public class PortraitModel{public bool CheckDynBodyExists(PortraitModelData data){return false;}}}
namespace Il2CppInterop.Runtime.Runtime{public static class Il2CppObjectPool{public static int count;public static T Get<T>(IntPtr p) where T:new(){count++;if(p!=(IntPtr)33)throw new Exception("bad object slot");return new T();}}}
namespace Il2CppInterop.Common{public static class Il2CppInteropUtils{public static IntPtr info;public static FieldInfo GetIl2CppMethodInfoPointerFieldForGeneratedMethod(MethodBase method){return typeof(Il2CppInteropUtils).GetField("info");}}}
namespace Il2CppInterop.Runtime.Startup{public class Il2CppInteropRuntime{public static Il2CppInteropRuntime Instance{get;private set;}=new Il2CppInteropRuntime();public Injection.IDetourProvider DetourProvider{get;private set;}=new Injection.Provider();}}
namespace Il2CppInterop.Runtime.Injection{public interface IDetourProvider{IDetour Create<T>(IntPtr ptr,T cb);}public interface IDetour:IDisposable{void Apply();T GenerateTrampoline<T>();}
 public class Provider:IDetourProvider,IDetour{public static Delegate callback;public static int installs;public IDetour Create<T>(IntPtr p,T cb){installs++;callback=(Delegate)(object)cb;return this;} public void Apply(){} public void Dispose(){} public T GenerateTrampoline<T>(){return (T)(object)Delegate.CreateDelegate(typeof(T),typeof(Scenario).GetMethod(typeof(T).Name=="Init549"?"NpcGame":"Game"));}}}
public static class MFrameworkAndroidRewrite{public static List<string> log=new List<string>();public static void Log(string s){log.Add(s);}}
public static class MobilePortraitLoading{public static bool DynamicExistsPrefix(Il2Cpp.PortraitModelData data,ref bool exists){if(Scenario.route==3)throw new Exception();exists=Scenario.route==2;return Scenario.route==0;}}
namespace Il2Cpp {
 public class WorldMgr : Il2CppInterop.Runtime.InteropTypes.Il2CppObjectBase { public WorldSpecialModuleMgr specialModule{get;set;}}
 public class WorldSpecialModuleMgr {public WorldSpecialModNpcAddWorld modNpcAddWorld{get;set;}}
 public class WorldSpecialModNpcAddWorld {public void InitNpc(){Scenario.NpcCall();}}
 public static class g {public static WorldMgr world{get;set;}}
}
public class Scenario{
 public static Type type,npc;
 static int countNpc,rule;
 public static void NpcGame(IntPtr p,IntPtr info){countNpc++;}
 public static void NpcCall(){Il2CppInterop.Runtime.Injection.Provider.callback.DynamicInvoke((IntPtr)66,(IntPtr)77);}
 static bool Select(Il2Cpp.PortraitModelData data,ref bool exists){if(rule==3)throw new Exception();exists=rule==2;return rule==0;}
 static void Npcs(){
  var world=new Il2Cpp.WorldMgr{Pointer=(IntPtr)44,specialModule=new Il2Cpp.WorldSpecialModuleMgr{modNpcAddWorld=new Il2Cpp.WorldSpecialModNpcAddWorld()}};
  var other=new Il2Cpp.WorldMgr{Pointer=(IntPtr)99};Il2Cpp.g.world=world;
  var install=npc.GetMethod("Install");var init=typeof(Il2Cpp.WorldSpecialModNpcAddWorld).GetMethod("InitNpc");
  for(int i=0;i<2;i++)install.Invoke(null,new object[]{init});
  if(Il2CppInterop.Runtime.Injection.Provider.installs!=2)throw new Exception();
  Action begin=()=>npc.GetMethod("Begin").Invoke(null,new object[]{world});
  Action finish=()=>npc.GetMethod("Finish").Invoke(null,null);
  Action<int> expect=x=>{if(countNpc!=x)throw new Exception("npc count");};
  NpcCall();expect(1);begin();NpcCall();NpcCall();expect(1);npc.GetMethod("Cancel").Invoke(null,new object[]{other});finish();finish();expect(2);
  begin();NpcCall();npc.GetMethod("Cancel").Invoke(null,new object[]{world});finish();expect(2);
  begin();NpcCall();Il2Cpp.g.world=other;finish();expect(2);Il2Cpp.g.world=world;
  begin();NpcCall();world.specialModule=null;finish();expect(2);NpcCall();expect(3);
  Console.WriteLine("PASS NPC direct, defer once, cancel, stale world, missing module, re-entry");
 }

 public static int route,calls;static byte answer;static IntPtr receiver,data;
 public static byte Game(IntPtr r,IntPtr p,IntPtr m){if(r!=receiver||p!=data||m!=(IntPtr)55)throw new Exception();calls++;return answer;}
 static void Run(int mode,int ptr,int arg,byte game,byte expected,int count){route=mode;calls=0;receiver=(IntPtr)ptr;data=(IntPtr)arg;answer=game;Il2CppInterop.Runtime.Runtime.Il2CppObjectPool.count=0;MFrameworkAndroidRewrite.log.Clear();var callback=Il2CppInterop.Runtime.Injection.Provider.callback;var value=(byte)callback.DynamicInvoke(receiver,data,(IntPtr)55);if(value!=expected||count!=calls||Il2CppInterop.Runtime.Runtime.Il2CppObjectPool.count!=(arg==0?0:1)||MFrameworkAndroidRewrite.log.Exists(s=>s.Contains("game.error")))throw new Exception("route "+mode);}
 public static void Main(){var info=Marshal.AllocHGlobal(8);Marshal.WriteIntPtr(info,(IntPtr)123);Il2CppInterop.Common.Il2CppInteropUtils.info=info;var method=typeof(Il2Cpp.PortraitModel).GetMethod("CheckDynBodyExists");var reg=type.GetMethod("RegisterFatury");var cb=Delegate.CreateDelegate(reg.GetParameters()[1].ParameterType,typeof(Scenario).GetMethod("Select",BindingFlags.NonPublic|BindingFlags.Static));
 Action add=()=>reg.Invoke(null,new object[]{method,cb});
 if(Environment.GetEnvironmentVariable("FIRST")=="F"){add();rule=1;Run(0,-1,33,1,0,0);rule=0;Run(2,-1,33,1,1,1);}
 for(int i=0;i<2;i++)type.GetMethod("Register").Invoke(null,new object[]{method});add();add();rule=1;Run(2,-1,33,1,0,0);rule=2;Run(1,-1,33,0,1,0);rule=3;Run(2,-1,33,0,1,0);rule=0;if(Il2CppInterop.Runtime.Injection.Provider.installs!=1)throw new Exception();GC.Collect();GC.WaitForPendingFinalizers();foreach(int p in new[]{0,1,32,-1,1234321}){Run(0,p,33,1,1,1);Run(0,p,33,0,0,1);Run(1,p,33,1,0,0);Run(2,p,33,0,1,0);Run(3,p,33,1,1,1);Run(2,p,0,1,1,1);}Npcs();Marshal.FreeHGlobal(info);Console.WriteLine("PASS 30 simulated calls: game, mod, null, failed index, opaque slots, one registration");}}
namespace Il2CppInterop.Runtime.InteropTypes {public class Il2CppObjectBase {public IntPtr Pointer{get;set;}}}
