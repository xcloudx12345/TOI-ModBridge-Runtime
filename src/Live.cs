using System;
using System.Threading;
using System.Runtime.InteropServices;
[UnmanagedFunctionPointer(CallingConvention.Cdecl)] internal delegate void WorldChange();
[UnmanagedFunctionPointer(CallingConvention.Cdecl)] internal delegate void LiveStep(IntPtr state);
[UnmanagedFunctionPointer(CallingConvention.Cdecl)] internal delegate IntPtr AllocateLive(IntPtr filter,int n,IntPtr cb,IntPtr user,IntPtr allocator);
[UnmanagedFunctionPointer(CallingConvention.Cdecl)] internal delegate IntPtr ResizeLive(IntPtr address,UIntPtr length,IntPtr user);
internal static class Live549 {
    // Resolve all exports before suspending the Unity heap. CoreCLR has its own heap.
    private static readonly IntPtr lib=NativeLibrary.Load("libil2cpp.so",typeof(Live549).Assembly,null);
    private static readonly AllocateLive allocate=Marshal.GetDelegateForFunctionPointer<AllocateLive>(NativeLibrary.GetExport(lib,"il2cpp_unity_liveness_allocate_struct"));
    private static readonly LiveStep finish=Marshal.GetDelegateForFunctionPointer<LiveStep>(NativeLibrary.GetExport(lib,"il2cpp_unity_liveness_finalize"));
    private static readonly LiveStep free=Marshal.GetDelegateForFunctionPointer<LiveStep>(NativeLibrary.GetExport(lib,"il2cpp_unity_liveness_free_struct"));
    private static readonly WorldChange stop=Marshal.GetDelegateForFunctionPointer<WorldChange>(NativeLibrary.GetExport(lib,"il2cpp_stop_gc_world"));
    private static readonly WorldChange start=Marshal.GetDelegateForFunctionPointer<WorldChange>(NativeLibrary.GetExport(lib,"il2cpp_start_gc_world"));
    private static readonly ResizeLive resize=Resize;
    private static readonly IntPtr allocFn=Marshal.GetFunctionPointerForDelegate<ResizeLive>(resize);
    private static int busy;
    [ThreadStatic] private static IntPtr active;
    [ThreadStatic] private static WorldChange resume;
    static Live549(){}
    static IntPtr Resize(IntPtr p,UIntPtr size,IntPtr user){
        if(size==UIntPtr.Zero){Marshal.FreeHGlobal(p);return IntPtr.Zero;}
        var n=(IntPtr)checked((long)size.ToUInt64());
        return p==IntPtr.Zero?Marshal.AllocHGlobal(n):Marshal.ReAllocHGlobal(p,n);
    }
    public static IntPtr Begin(IntPtr filter,int n,IntPtr cb,IntPtr user,IntPtr started,IntPtr stopped){
        if(filter==IntPtr.Zero || cb==IntPtr.Zero)throw new ArgumentException("liveness filter/callback");
        if(Interlocked.CompareExchange(ref busy,1,0)!=0)throw new InvalidOperationException("nested liveness");
        try {
            resume=started==IntPtr.Zero?null:Marshal.GetDelegateForFunctionPointer<WorldChange>(started);
            var pause=stopped==IntPtr.Zero?null:Marshal.GetDelegateForFunctionPointer<WorldChange>(stopped);
            active=allocate(filter,n,cb,user,allocFn);
            if(active==IntPtr.Zero)throw new OutOfMemoryException();
            if(pause!=null)pause();
            stop();
            return active;
        } catch {
            try {if(active!=IntPtr.Zero)free(active);} finally {Reset();}
            throw;
        }
    }
    static void Reset(){active=IntPtr.Zero;resume=null;Interlocked.Exchange(ref busy,0);}
    public static void End(IntPtr state){
        var p=active;
        if(p==IntPtr.Zero)throw new InvalidOperationException("no liveness on this thread");
        active=IntPtr.Zero;
        try {
            try {finish(p);} finally {start();}
            if(resume!=null)resume();
            if(p!=state)throw new ArgumentException("liveness state");
        } finally {
            try {free(p);} finally {Reset();}
        }
    }
}
