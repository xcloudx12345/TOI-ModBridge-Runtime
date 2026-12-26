using System;using System.Reflection;using System.Runtime.InteropServices;
// Mock only the five native exports and callback pointers. No engine threads are touched.
static class NativeLibrary {
    public static IntPtr Load(string s,Assembly a,DllImportSearchPath? path){return (IntPtr)5;}
    static AllocateLive allocate=(f,n,c,u,fn)=>{
        Event("alloc");var r=Marshal.GetDelegateForFunctionPointer<ResizeLive>(fn);
        var p=r(IntPtr.Zero,(UIntPtr)32,u);p=r(p,(UIntPtr)64,u);r(p,UIntPtr.Zero,u);return (IntPtr)42;};
    static WorldChange start=()=>Event("start"),stop=()=>Event("stop"),pause=()=>Event("pause"),resume=()=>Event("resume");
    static LiveStep free=p=>Event("free"),finish=p=>Event("finish");
    static string trace="",fault="";
    static void Event(string e){trace+=e+" ";if(e==fault)throw new ApplicationException(e);}
    public static IntPtr GetExport(IntPtr lib,string name){
        switch(name){
        case "il2cpp_unity_liveness_allocate_struct":return Marshal.GetFunctionPointerForDelegate(allocate);
        case "il2cpp_unity_liveness_finalize":return Marshal.GetFunctionPointerForDelegate(finish);
        case "il2cpp_unity_liveness_free_struct":return Marshal.GetFunctionPointerForDelegate(free);
        case "il2cpp_stop_gc_world":return Marshal.GetFunctionPointerForDelegate(stop);
        case "il2cpp_start_gc_world":return Marshal.GetFunctionPointerForDelegate(start);
        default:throw new Exception();}
    }
    static IntPtr Begin(){return Live549.Begin((IntPtr)1,8,(IntPtr)2,IntPtr.Zero,Marshal.GetFunctionPointerForDelegate(resume),Marshal.GetFunctionPointerForDelegate(pause));}
    public static void Main(){
        foreach(var e in new[]{"","alloc","pause","finish","resume","free",""}){
            trace="";fault=e;
            try{var p=Begin();try{Begin();throw new Exception();}catch(InvalidOperationException){}Live549.End(p);if(e!="")throw new Exception();}
            catch(ApplicationException x){if(x.Message!=e)throw;}
            string expected=e=="alloc"?"alloc ":e=="pause"?"alloc pause free ":e=="finish"?"alloc pause stop finish start free ":"alloc pause stop finish start resume free ";
            if(trace!=expected)throw new Exception(trace);
        }
        Console.WriteLine("PASS simulated liveness allocation, nested begin, callback failures, cleanup, GC resume");
    }
}
