using System;
using System.Collections.Generic;
using Il2Cpp;
using Row22 = Il2CppSystem.Collections.Generic.Dictionary<string,string>;
using Events22 = Il2CppSystem.Collections.Generic.List<Il2Cpp.ConfFortuitousEventItem>;

// A session-local probe for FMQkR0. Never retain IL2CPP handles, text or scripts.
public static partial class Story22 {
    const int MaxRows=8192, MaxScan=16384;
    static readonly object gate=new object();
    static readonly Dictionary<int,int> events=new Dictionary<int,int>();
    static readonly Dictionary<int,int> drama=new Dictionary<int,int>();
    static readonly Dictionary<int,int> dialogue=new Dictionary<int,int>();
    static readonly Dictionary<int,int> dungeon=new Dictionary<int,int>();
    static volatile bool active;
    static int budget=96, tick, matches;

    static string Join(params object[] fields) { return String.Join("",fields); }
    static void Log(string s) {
#if STORY23
        const string tag="[W23] FMQkR0 ";
        if(currentPhase!=null) s=Join(s," phase=",currentPhase);
#else
        const string tag="[W22] FMQkR0 ";
#endif
        try { if (budget>0) { budget--; MFrameworkAndroidRewrite.Log(Join(tag,s)); } } catch(Exception) {}
    }
    // The Android build compiler cannot import the .NET 8 span overloads of TryParse.
    static bool Number(string raw,out int id) {
        id=0;
        if(String.IsNullOrEmpty(raw) || raw.Length>11) return false;
        bool negative=raw[0]=='-'; int start=negative?1:0;
        if(start==raw.Length) return false;
        long value=0;
        for(int i=start;i<raw.Length;i++) {
            int digit=raw[i]-'0'; if(digit<0 || digit>9) return false;
            value=value*10+digit;
        }
        if(negative) value=-value;
        if(value<Int32.MinValue || value>Int32.MaxValue) return false;
        id=(int)value; return true;
    }
    static string Field(Row22 row,string key) {
        return row!=null && row.ContainsKey(key) ? row[key] : null;
    }
    // Called on the existing managed snapshot, immediately before row validation.
    public static void Input(string ns,string table,object snapshot) {
        if(ns!="MOD_FMQkR0") return;
        lock(gate) {
            try {
                var rows=(Row22[])snapshot;
                if(!active) { active=true; Log("begin"); }
                Dictionary<int,int> ids;
                switch(table) {
                    case "FortuitousEvent": ids=events; break;
                    case "DramaTrigger": ids=drama; break;
                    case "DramaDialogue": ids=dialogue; break;
                    case "DungeonTrigger": ids=dungeon; break;
#if STORY23
                    case "DungeonBase": ids=dungeonBase; break;
                    default: return;
#else
                    default: Log(Join("other rows=",rows.Length)); return;
#endif
                    case "LocalText": ids=null; break;
                }
                ids?.Clear();
                int n=Math.Min(rows.Length,MaxRows), invalid=0, keys=0;
                for(int i=0;i<n;i++) {
                    var row=rows[i]; int id;
                    if(!Number(Field(row,"id") ?? Field(row,"ID"),out id)) invalid++;
                    else if(ids!=null) {
                        int type;
                        if(ids==events && Number(Field(row,"type"),out type)) ids[id]=type;
                        else ids[id]=-1;
                    }
                    if(ids==null && !String.IsNullOrEmpty(Field(row,"key"))) keys++;
                }
                Log(Join("input table=",table," rows=",rows.Length," read=",n," nonNumeric=",invalid,
ids==null?Join(" keys=",keys):Join(" distinct=",ids.Count," sample=",Sample(ids))));
#if STORY23
                if(ids==events) Capture(rows,n);
#endif
            } catch(Exception e) { Log(Join("input_error kind=",e.GetType().Name)); }
        }
    }
    static string Sample(Dictionary<int,int> ids) {
        string result=""; int n=0;
        foreach(int id in ids.Keys) { if(n++>=12) break; result=Join(result,result.Length>0?",":"",id); }
        return result.Length==0?"-":result;
    }
    static string Hits(Dictionary<int,int> source,Dictionary<int,int> found,int count) {
        var missing=new Dictionary<int,int>();
        foreach(int id in source.Keys) if(!found.ContainsKey(id)) missing[id]=0;
        return Join(" total=",count," scanned=",Math.Min(count,MaxScan)," matched=",found.Count,"/",source.Count," unseen=",Sample(missing));
    }
    static string RuntimeList(Events22 list) {
        if(list==null) return "?";
        int n=list.Count; string ids=""; int hit=0;
        for(int i=0;i<Math.Min(n,MaxScan);i++) {
            var row=list[i]; if(row==null) continue;
            int id=row.id;
            if(events.ContainsKey(id) && ++hit<=12) ids=Join(ids,",",id);
        }
        return Join(hit,"/",n,ids,n>MaxScan?"+":"");
    }
#if !STORY23
    static void Fortuity(ConfMgr conf) {
        var table=conf.fortuitousEvent;
        var list=table==null?null:table._allConfList;
        if(list==null) { Log("fort unavailable"); return; }
        int n=list.Count, changed=0, duplicates=0;
        var found=new Dictionary<int,int>();
        for(int i=0;i<Math.Min(n,MaxScan);i++) {
            var row=list[i]; if(row==null) continue;
            int id=row.id, expected;
            if(!events.TryGetValue(id,out expected)) continue;
            int type=row.type;
            if(found.ContainsKey(id)) { duplicates++; continue; }
            found[id]=type;
            if(expected!=-1 && type!=expected) changed++;
        }
        Log(Join("fort",Hits(events,found,n)," duplicates=",duplicates," typeChanges=",changed));
        if(found.Count==0) return;
        var index=table.itemsInType;
        if(index==null) { Log("index unavailable"); return; }
        var indexed=new Dictionary<int,int>(); var types=new Dictionary<int,int>();
        int checkedRows=0, skipped=0;
        foreach(int type in found.Values) {
            if(types.ContainsKey(type)) continue;
            if(types.Count>=64 || checkedRows>=MaxScan) { skipped++; break; }
            types[type]=0;
            if(!index.ContainsKey(type)) continue;
            var bucket=index[type]; if(bucket==null) continue;
            int size=bucket.Count; int limit=Math.Min(size,MaxScan-checkedRows);
            if(size>limit) skipped++;
            for(int i=0;i<limit;i++) {
                var row=bucket[i]; if(row==null) continue;
                int id=row.id, expected;
                if(found.TryGetValue(id,out expected) && type==expected) indexed[id]=type;
            }
            checkedRows+=limit;
        }
        string paired=""; int shown=0;
        foreach(int id in found.Keys) {
            if(++shown>20) break;
            paired=Join(paired,shown==1?"":",",id,"/",found[id],"/",indexed.ContainsKey(id)?1:0);
        }
        Log(Join("types id/type/index=",paired));
        Log(Join("index buckets=",index.Count," scanned=",checkedRows," partial=",(skipped>0?1:0)," matched=",indexed.Count,"/",found.Count," sample=",Sample(indexed)));
    }
#endif
    static void OtherTables(ConfMgr conf,WorldMgr world) {
        if(drama.Count>0) {
            var list=conf.dramaTrigger?._allConfList;
            if(list==null) Log("drama unavailable");
            else {
                var found=new Dictionary<int,int>(); int n=list.Count;
                for(int i=0;i<Math.Min(n,MaxScan);i++) {
                    var row=list[i]; if(row==null) continue;
                    int id=row.id; if(drama.ContainsKey(id)) found[id]=row.type;
                }
                Log(Join("drama",Hits(drama,found,n)));
            }
            var triggers=world.dramaTrigger?.triggers;
            if(triggers==null) Log("registered unavailable");
            else {
                var found=new Dictionary<int,int>(); int n=triggers.Count;
                for(int i=0;i<Math.Min(n,MaxScan);i++) {
                    var row=triggers[i]?.dramaTriggerItem; if(row==null) continue;
                    int id=row.id; if(drama.ContainsKey(id)) found[id]=0;
                }
                Log(Join("registered",Hits(drama,found,n)));
            }
        }
        if(dungeon.Count>0) {
            var list=conf.dungeonTrigger?._allConfList;
            if(list==null) { Log("dungeon unavailable"); return; }
            var found=new Dictionary<int,int>(); int n=list.Count;
            for(int i=0;i<Math.Min(n,MaxScan);i++) {
                var row=list[i]; if(row==null) continue;
                int id=row.id; if(dungeon.ContainsKey(id)) found[id]=0;
            }
            Log(Join("dungeon",Hits(dungeon,found,n)));
        }
    }
    static bool started, registered;
    static int failures;
    static void Reset() {
        lock(gate) {
            active=false;
            events.Clear(); drama.Clear(); dialogue.Clear(); dungeon.Clear();
#if STORY23
            firstFrame=false; currentPhase=null;
            signatures.Clear(); ambiguous.Clear(); dungeonBase.Clear();
#endif
            tick=matches=failures=0; budget=96;
            StoryClock22.ResetClock();
        }
    }
    public static void Start(string command,string mod,string status) {
        if(mod!="Fatury") return;
        if(command=="DestroyModMain") { Reset(); return; }
        if(started || !active || command!="InitModMain" || status!="initialized") return;
        UnityEngine.GameObject obj=null;
        try {
            if(!registered) {
                Il2CppInterop.Runtime.Injection.ClassInjector.RegisterTypeInIl2Cpp<StoryClock22>();
                registered=true;
            }
            obj=new UnityEngine.GameObject("ModBridgeStory22");
            UnityEngine.Object.DontDestroyOnLoad(obj);
            if(ReferenceEquals(obj.AddComponent<StoryClock22>(),null)) throw new InvalidOperationException();
            started=true; if(active) Log("clock ready");
        } catch(Exception e) {
            try { if(!ReferenceEquals(obj,null)) UnityEngine.Object.Destroy(obj); } catch(Exception) {}
            Log(Join("clock_error kind=",e.GetType().Name));
        }
    }
    internal static void Stopped() { started=false; }
    public static void Fallback() { if(!started) Poll(); }
    public static bool Done() { return tick>=181 || !active; }
    // Both clocks run on the Unity thread. Only one may advance the sample counter.
    public static void Poll() {
        if(!active || tick>=181) return;
        lock(gate) {
            if(!active || tick>=181) return;
            try {
                var world=g.world;
#if STORY23
                if(!firstFrame) {
                    firstFrame=true;
                    if(world==null || !world.isIntoWorld) Observe("MOD_FMQkR0","first-frame");
                }
#endif
                if(world==null || !world.isIntoWorld) return;
                int step=++tick;
                if(step!=1 && step!=6 && step!=31 && step!=121 && step!=181) return;
                Log(Join("world tick=",step," eventIds=",events.Count," dramaIds=",drama.Count," dialogueIds=",dialogue.Count));
                var conf=g.conf;
                if(conf==null) Log("conf unavailable");
                else if(step==1 || step==31 || step==181) {
#if STORY23
                    Observe("MOD_FMQkR0",Join("world-",step));
#else
                    try { Fortuity(conf); } catch(Exception e) { Log(Join("fort_error kind=",e.GetType().Name)); }
#endif
                    try { OtherTables(conf,world); } catch(Exception e) { Log(Join("tables_error kind=",e.GetType().Name)); }
                }
                var mgr=world.fortuitousTrigger;
                if(mgr==null) Log("map unavailable");
                else Log(Join("map t6=",RuntimeList(mgr.trigger6?.items)," t10=",RuntimeList(mgr.trigger10?.items)," t11=",RuntimeList(mgr.trigger11?.items)));
            } catch(Exception e) {
                Log(Join("world_error kind=",e.GetType().Name," tick=",tick," attempt=",++failures));
                if(failures>=3) { Log("world probe stopped"); tick=181; }
            }
        }
    }
    public static void Dialogue(int id,bool opened) {
        if(!active) return;
        lock(gate) {
            if(matches<24 && dialogue.ContainsKey(id)) { matches++; Log(Join((opened?"open":"dialogue")," id=",id)); }
        }
    }
}

// The existing DLC loop only starts with M Framework. Keep the two-mod test independent.
public class StoryClock22 : UnityEngine.MonoBehaviour {
    public StoryClock22(IntPtr ptr):base(ptr) {}
    private static float next;
    internal static void ResetClock() { next=0; }
    public void Update() {
        float now=UnityEngine.Time.realtimeSinceStartup;
        if(now<next) return;
        next=now+1f;
        Story22.Poll();
        if(Story22.Done()) {
            Story22.Stopped();
            try { enabled=false; UnityEngine.Object.Destroy(gameObject); } catch(Exception) {}
        }
    }
}
