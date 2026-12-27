using System;
using System.Collections.Generic;
using System.Threading;
public static class MFrameworkAndroidRewrite {
    public static List<string> rows=new List<string>();
    public static bool fail;
    public static void Log(string msg){if(fail) throw new Exception();rows.Add(msg);}
}
class StartupTest {
    static void Example(){}
    static void Main(){
        var rows=MFrameworkAndroidRewrite.rows;
        Action patch=()=>Startup19.After(Startup19.Before((Action)Example));
        patch(); Startup19.Frame(1); Startup19.Stage("InitModMain","MOD_B98Qea","initializing");
        var other=new Thread(new ThreadStart(patch));other.Start();other.Join();
        if(rows.Count!=0)throw new Exception("outside M init");
        patch();
        if(rows.Count!=2 || rows[0]!="[W19] patch.begin 1 Example" || rows[1]!="[W19] patch.end 1")throw new Exception("pair");
        Startup19.Stage("InitModMain","MOD_B98Qea","initialized");patch();
        for(int i=0;i<1000;i++)foreach(int flag in new[]{1,2,4,8,16})Startup19.Frame(flag);
        if(rows.Count!=7)throw new Exception("repeated frame");
        Startup19.Stage("InitModMain","MOD_B98Qea","initializing");
        MFrameworkAndroidRewrite.fail=true;patch();MFrameworkAndroidRewrite.fail=false;
        for(int i=0;i<2000;i++)patch();
        if(rows.Count>199)throw new Exception("unbounded");
        Console.WriteLine("PASS isolated startup diagnostics, first frame only, bounded writes and logger failure");
    }
}
