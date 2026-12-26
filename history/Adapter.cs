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
internal static class PortraitBody549 {
    private static IDetour registered;
    private static PortraitBodyCheck549 original;
    private static readonly PortraitBodyCheck549 callback = CheckBody;
    private static void Mark(string message) {
        try { MFrameworkAndroidRewrite.Log(message); } catch (Exception) { }
    }
    public static void Register(MethodInfo method) {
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
                if (!MobilePortraitLoading.DynamicExistsPrefix(modelData, ref exists)) {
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
