using System;
using System.Collections.Generic;
using Il2Cpp;
using Row23 = Il2CppSystem.Collections.Generic.Dictionary<string,string>;

// Read existing collections only. All persistent keys are integers, never IL2CPP objects.
public static partial class Story22 {
    static string currentPhase;
    static bool firstFrame;
    static readonly Dictionary<int,int> dungeonBase=new Dictionary<int,int>();
    static readonly Dictionary<long,int> signatures=new Dictionary<long,int>();
    static readonly Dictionary<long,bool> ambiguous=new Dictionary<long,bool>();

    // Session-local hints for remapping. Exclude empty/short tuples and repeated input signatures.
    static long Signature(string trigger,string condition,string function) {
        trigger=trigger??""; condition=condition??""; function=function??"";
        if((long)trigger.Length+condition.Length+function.Length<8) return 0;
        return ((long)trigger.GetHashCode()<<32) ^ ((long)(uint)condition.GetHashCode()<<16) ^ (uint)function.GetHashCode();
    }
    static void Capture(Row23[] rows,int n) {
        signatures.Clear(); ambiguous.Clear();
        int negative=0, unknown=0;
        var types=new Dictionary<int,int>();
        foreach(var pair in events) {
            int type=pair.Value, count;
            if(pair.Key<0) negative++;
            if(type==-1) unknown++;
            types.TryGetValue(type,out count); types[type]=count+1;
        }
        for(int i=0;i<n;i++) {
            var row=rows[i]; int id;
            if(!Number(Field(row,"id")??Field(row,"ID"),out id)) continue;
            long key=Signature(Field(row,"trigger"),Field(row,"condition"),Field(row,"function"));
            if(key==0) continue;
            if(signatures.ContainsKey(key)) ambiguous[key]=true;
            signatures[key]=id;
        }
        string counts="";
        foreach(var pair in types) {
            if(counts.Length>160) break;
            counts=Join(counts,counts.Length==0?"":",",pair.Key,"/",pair.Value);
        }
        Log(Join("source negative=",negative," zero=",events.ContainsKey(0)?1:0," unknownType=",unknown,
            " uniqueSignatures=",signatures.Count-ambiguous.Count," type/count=",counts));
    }
    static void Lookup(string name,ConfBase table,Dictionary<int,int> ids) {
        if(ids.Count==0) return;
        var dic=table?.allConfDic;
        if(dic==null) { Log(Join("lookup ",name," unavailable")); return; }
        int keys=0, same=0, extended=0, empty=0;
        foreach(int id in ids.Keys) {
            if(!dic.ContainsKey(id)) continue;
            keys++; var item=dic[id];
            if(item==null) { empty++; continue; }
            if(item.id==id) same++;
            if(item.isModExtend) extended++;
        }
        Log(Join("lookup ",name," total=",dic.Count," keys=",keys,"/",ids.Count," sameId=",same," extendedHits=",extended," null=",empty));
    }
    static void BaseList(ConfFortuitousEvent table) {
        var list=table?.allConfBase;
        if(list==null) { Log("base unavailable"); return; }
        var found=new Dictionary<int,int>(); int n=list.Count, extended=0, negative=0;
        for(int i=0;i<Math.Min(n,MaxScan);i++) {
            var row=list[i]; if(row==null) continue;
            int id=row.id; if(row.isModExtend) extended++; if(id<0) negative++;
            if(events.ContainsKey(id)) found[id]=0;
        }
        Log(Join("base",Hits(events,found,n)," extended=",extended," negative=",negative));
    }
    static void Typed(ConfFortuitousEvent table, Dictionary<int,int> types) {
        var list=table?._allConfList;
        if(list==null) { Log("typed unavailable"); return; }
        int n=list.Count, extended=0, duplicates=0, changed=0;
        var found=new Dictionary<int,int>(); var candidates=new Dictionary<int,int>();
        var repeated=new Dictionary<int,bool>();
        for(int i=0;i<Math.Min(n,MaxScan);i++) {
            var row=list[i]; if(row==null) continue;
            int id=row.id, type=row.type, expected; types[type]=0;
            if(row.isModExtend) extended++;
            if(events.TryGetValue(id,out expected)) {
                if(found.ContainsKey(id)) duplicates++;
                else if(expected!=-1 && expected!=type) changed++;
                found[id]=type;
            }
            if(signatures.Count==0) continue;
            long key=Signature(row.trigger,row.condition,row.function); int original;
            if(!signatures.TryGetValue(key,out original) || ambiguous.ContainsKey(key)) continue;
            if(candidates.ContainsKey(original)) repeated[original]=true;
            candidates[original]=id;
        }
        int other=0; string sample="";
        foreach(var pair in candidates) {
            if(repeated.ContainsKey(pair.Key) || pair.Value==pair.Key) continue;
            if(++other<=4) sample=Join(sample,other==1?"":",",pair.Key,"/",pair.Value);
        }
        Log(Join("typed",Hits(events,found,n)," duplicates=",duplicates," typeChanges=",changed," extended=",extended));
        Log(Join("signatures uniqueMatches=",candidates.Count-repeated.Count," differentId=",other," pairs=",sample));
    }
    static void Buckets(ConfFortuitousEvent table,Dictionary<int,int> types) {
        var index=table?.itemsInType;
        if(index==null) { Log("buckets unavailable"); return; }
        var hits=new Dictionary<int,int>(); var correct=new Dictionary<int,int>();
        int scanned=0, seen=0, partial=0, checkedKeys=0, extended=0;
        foreach(int type in types.Keys) {
            if(++checkedKeys>128 || scanned>=MaxScan) { partial=1; break; }
            if(!index.ContainsKey(type)) continue;
            var bucket=index[type]; seen++;
            if(bucket==null) { partial=1; continue; }
            int size=bucket.Count, limit=Math.Min(size,MaxScan-scanned);
            if(limit!=size) partial=1;
            for(int i=0;i<limit;i++) {
                var row=bucket[i]; if(row==null) continue;
                int id=row.id; if(row.isModExtend) extended++;
                if(!events.ContainsKey(id)) continue;
                hits[id]=type; if(type==row.type) correct[id]=type;
            }
            scanned+=limit;
        }
        Log(Join("buckets seen=",seen,"/",index.Count," scanned=",scanned," partial=",seen!=index.Count?1:partial,
            " matched=",hits.Count,"/",events.Count," correctType=",correct.Count," extended=",extended," sample=",Sample(hits)));
    }
    static void Failed(string name,Exception e) { Log(Join(name,"_error kind=",e.GetType().Name)); }
    public static void Observe(string ns,string phase) {
        if(!active || ns!="MOD_FMQkR0") return;
        lock(gate) {
            try {
                Log(Join("phase ",phase));
                currentPhase=phase;
                var conf=g.conf;
                if(conf==null) { Log("conf unavailable"); return; }
                var types=new Dictionary<int,int>();
                foreach(int type in events.Values) if(type!=-1) types[type]=0;
                types[6]=types[10]=types[11]=0;
                try { Lookup("FortuitousEvent",conf.fortuitousEvent,events); } catch(Exception e) { Failed("lookup",e); }
                try { BaseList(conf.fortuitousEvent); } catch(Exception e) { Failed("base",e); }
                try { Typed(conf.fortuitousEvent,types); } catch(Exception e) { Failed("typed",e); }
                try { Buckets(conf.fortuitousEvent,types); } catch(Exception e) { Failed("buckets",e); }
                try { if(dialogue.Count>0) Lookup("DramaDialogue",conf.dramaDialogue,dialogue); } catch(Exception e) { Failed("dialogueLookup",e); }
                try { if(dungeonBase.Count>0) Lookup("DungeonBase",conf.dungeonBase,dungeonBase); } catch(Exception e) { Failed("dungeonLookup",e); }
            } catch(Exception e) { Failed("phase",e); }
            finally { currentPhase=null; }
        }
    }
}
