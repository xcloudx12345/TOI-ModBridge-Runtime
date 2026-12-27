using System;

// Limit registration logs to the thread running M's InitModMain.
public static class Startup19 {
    [ThreadStatic] private static bool inM;
    [ThreadStatic] private static int count;
    private static volatile bool watchFrame;
    private static int seen;

    public static void Stage(string command, string mod, string status) {
        if (command != "InitModMain") return;
        inM = mod == "MOD_B98Qea" && status == "initializing";
        if ((mod == "MOD_B98Qea" || mod == "Fatury") && status == "initialized") watchFrame = true;
    }
    public static int Before(Delegate callback) {
        if (!inM || count >= 96) return 0;
        int id = ++count;
        try {
            string name = callback.Method.Name;
            if (name.Length > 120) name = name.Substring(0,120);
            MFrameworkAndroidRewrite.Log(String.Join(" ",new string[]{"[W19] patch.begin",id.ToString(),name.Replace('\r',' ').Replace('\n',' ')}));
            return id;
        } catch (Exception) { return 0; }
    }
    public static void After(int id) {
        if (id == 0) return;
        try { MFrameworkAndroidRewrite.Log(String.Join(" ",new string[]{"[W19] patch.end",id.ToString()})); } catch (Exception) {}
    }
    // Unity Update and LateUpdate are serialized on the main thread.
    public static void Frame(int flag) {
        if (!watchFrame || (seen & flag) != 0) return;
        seen |= flag;
        try {
            string step = flag == 1 ? "tick.begin" : flag == 2 ? "dlc.return" : flag == 4 ? "tick.return" : flag == 8 ? "present.begin" : "present.return";
            MFrameworkAndroidRewrite.Log(String.Join(" ",new string[]{"[W19]",step}));
        } catch (Exception) {}
    }
}
