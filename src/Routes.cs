using System;
using System.Reflection;
using System.Runtime.InteropServices;
using Il2Cpp;
using Il2CppInterop.Runtime.Startup;
using Il2CppInterop.Runtime.Injection;
using Il2CppInterop.Runtime.Runtime;
using Il2CppInterop.Common;

// Only for the 1.1.549 IL2CPP build verified in tests/abi16.py.
// The optimized caller does not set the first register to a managed object.
// Carry the slot unchanged to the game. Only the model data is an object here.
    [UnmanagedFunctionPointer(CallingConvention.Cdecl)]
    internal delegate byte PortraitBodyCheck549(IntPtr unused, IntPtr data, IntPtr metadata);
public delegate bool PortraitRule(PortraitModelData data, ref bool exists);
public static class PortraitBody549 {
    private static PortraitRule fatury;
    private static volatile bool musi;
    public static void RegisterFatury(MethodInfo method, PortraitRule rule) {
        if (rule==null) throw new ArgumentNullException("rule");
        Ensure(method); fatury=rule; Mark("[W17] body.fatury.ready");
    }
    private static IDetour registered;
    private static PortraitBodyCheck549 original;
    private static readonly PortraitBodyCheck549 callback = CheckBody;
    private static void Mark(string message) {
        try { MFrameworkAndroidRewrite.Log(message); } catch (Exception) { }
    }
    public static void Register(MethodInfo method) {
        Ensure(method); musi=true;
    }
    [System.Runtime.CompilerServices.MethodImpl(System.Runtime.CompilerServices.MethodImplOptions.Synchronized)]
    private static void Ensure(MethodInfo method) {
        if (registered != null) return;
        IDetour pending = null;
        try {
            if (IntPtr.Size != 8 || method == null || method.DeclaringType != typeof(PortraitModel) ||
                !object.Equals(method.Name, "CheckDynBodyExists") || method.IsStatic || method.ReturnType != typeof(bool) ||
                method.GetParameters().Length != 1 || method.GetParameters()[0].ParameterType != typeof(PortraitModelData))
                throw new InvalidOperationException("portrait signature");
            var field = Il2CppInteropUtils.GetIl2CppMethodInfoPointerFieldForGeneratedMethod(method);
            var info = (IntPtr)field.GetValue(null);
            if (info == IntPtr.Zero) throw new InvalidOperationException("portrait metadata");
            var target = Marshal.ReadIntPtr(info);
            if (target == IntPtr.Zero) throw new InvalidOperationException("portrait entry");
            pending = Il2CppInteropRuntime.Instance.DetourProvider.Create<PortraitBodyCheck549>(target, callback);
            pending.Apply();
            original = pending.GenerateTrampoline<PortraitBodyCheck549>();
            if (original == null) throw new InvalidOperationException("portrait callback");
            registered = pending;
            Mark("[W16] body.ready");
        } catch (Exception ex) {
            if (pending != null) pending.Dispose();
            Mark("[W16] body.registration.error"); Mark(ex.GetType().Name);
            throw;
        }
    }
    private static byte CheckBody(IntPtr unused, IntPtr data, IntPtr metadata) {
        Mark("[W16] body.enter");
        try {
            if (data != IntPtr.Zero) {
                bool exists = false;
                var modelData = Il2CppObjectPool.Get<PortraitModelData>(data);
                var rule=fatury;
                if (rule!=null) {
                    try {
                        if (!rule(modelData,ref exists)) {
                            Mark("[W17] body.fatury.handled"); return exists ? (byte)1 : (byte)0;
                        }
                    } catch (Exception err) { Mark("[W17] body.fatury.error");Mark(err.GetType().Name); }
                    exists=false;
                }
                if (musi && !MobilePortraitLoading.DynamicExistsPrefix(modelData, ref exists)) {
                    Mark(exists ? "[W16] body.mod.hit" : "[W16] body.mod.miss");
                    return exists ? (byte)1 : (byte)0;
                }
            }
        } catch (Exception ex) { Mark("[W16] body.index.error"); Mark(ex.GetType().Name); }
        try {
            Mark("[W16] body.game.begin");
            byte result = original(unused, data, metadata);
            Mark(result != 0 ? "[W16] body.game.hit" : "[W16] body.game.miss");
            return result;
        } catch (Exception ex) {
            Mark("[W16] body.game.error"); Mark(ex.GetType().Name);
            return 0;
        }
    }
}
[UnmanagedFunctionPointer(CallingConvention.Cdecl)]
internal delegate void Init549(IntPtr opaque, IntPtr metadata);
public static class Npc549 {
    private static readonly Init549 callback = Intercept;
    private static IDetour installed;
    private static Init549 original;
    private static IntPtr creating;
    private static bool deferred;
    private static void Log(string s){try {MFrameworkAndroidRewrite.Log(s);} catch(Exception){}}
    [System.Runtime.CompilerServices.MethodImpl(System.Runtime.CompilerServices.MethodImplOptions.Synchronized)]
    public static void Install(MethodInfo method){
        if(installed!=null)return;
        if(IntPtr.Size!=8 || method==null || method.DeclaringType!=typeof(WorldSpecialModNpcAddWorld) || !object.Equals(method.Name,"InitNpc") || method.IsStatic || method.ReturnType!=typeof(void) || method.GetParameters().Length!=0)throw new InvalidOperationException("InitNpc signature");
        var field=Il2CppInteropUtils.GetIl2CppMethodInfoPointerFieldForGeneratedMethod(method);
        var info=(IntPtr)field.GetValue(null);
        var target=info==IntPtr.Zero?IntPtr.Zero:Marshal.ReadIntPtr(info);
        if(target==IntPtr.Zero)throw new InvalidOperationException("InitNpc metadata");
        var detour=Il2CppInteropRuntime.Instance.DetourProvider.Create<Init549>(target,callback);
        try {detour.Apply();original=detour.GenerateTrampoline<Init549>();
            if(original==null)throw new InvalidOperationException("InitNpc trampoline");
            installed=detour;Log("[W17] npc.ready");
        }catch{detour.Dispose();throw;}
    }
    public static void Begin(WorldMgr world){creating=world.Pointer;deferred=false;Log("[W17] npc.begin");}
    public static void Cancel(WorldMgr world){if(world.Pointer==creating){creating=IntPtr.Zero;deferred=false;Log("[W17] npc.cancel");}}
    private static void Intercept(IntPtr opaque, IntPtr metadata){
        try {
            if(creating!=IntPtr.Zero){var world=g.world;
                if(world!=null && world.Pointer==creating){deferred=true;Log("[W17] npc.defer");return;}}
        } catch(Exception e){Log("[W17] npc.check.error");Log(e.GetType().Name);}
        try {original(opaque,metadata);} catch(Exception e){Log("[W17] npc.original.error");Log(e.GetType().Name);}
    }
    public static void Finish(){
        var id=creating;var run=deferred;
        creating=IntPtr.Zero;deferred=false;
        if(!run || id==IntPtr.Zero)return;
        var world=g.world;
        if(world==null || world.Pointer!=id){Log("[W17] npc.stale");return;}
        var modules=world.specialModule;
        var npc=modules==null?null:modules.modNpcAddWorld;
        if(npc==null){Log("[W17] npc.module.missing");return;}
        Log("[W17] npc.resume");npc.InitNpc();Log("[W17] npc.done");
    }
}
