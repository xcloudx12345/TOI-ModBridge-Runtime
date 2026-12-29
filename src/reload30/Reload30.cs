using System;
using System.Threading;

// Odd while the game is rebuilding its managers. Only the matching InitModMain
// completion may reopen the persistent Unity callbacks. Never query g.* here.
public static class Reload30 {
    static int state;
    static void Log(string phase, int id) {
        try { MFrameworkAndroidRewrite.Log(String.Join("",new string[]{"[W30] ",phase," epoch=",id.ToString()})); }
        catch (Exception) { }
    }
    static int Pause(string phase) {
        int old, next;
        do {
            old = Volatile.Read(ref state);
            next = unchecked((old + 2) | 1);
        } while (Interlocked.CompareExchange(ref state, next, old) != old);
        Log(phase, next);
        return next;
    }
    public static void Destroy() { Pause("destroy.pause"); }
    public static int BeginInit() { return Pause("init.begin"); }
    public static void EndInit(int id) {
        bool resumed = Interlocked.CompareExchange(ref state, unchecked(id + 1), id) == id;
        Log(resumed ? "init.resume" : "init.stale", id);
    }
    public static bool CanRun() { return (Volatile.Read(ref state) & 1) == 0; }
    public static void LocalProgress(int row) {
        if ((row & 2047) != 0) return;
        try { MFrameworkAndroidRewrite.Log(String.Join("",new string[]{"[W30] Local row=",row.ToString()," epoch=",Volatile.Read(ref state).ToString()})); }
        catch (Exception) { }
    }
}
