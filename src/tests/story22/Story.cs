using System;
using System.Reflection;
using Il2Cpp;
using Il2CppSystem.Collections.Generic;
using Row=Il2CppSystem.Collections.Generic.Dictionary<string,string>;
class Story {
 static void Check(bool ok){if(!ok) throw new Exception(MFrameworkAndroidRewrite.log);}
 static Row Id(string id){var row=new Row();row["id"]=id;row["type"]="6";return row;}
 static void Main(){
  var input=Assembly.LoadFrom("BridgeRuntime.dll").GetType("GGBH.ModBridge.StoryRelay22",true).GetMethod("Input");
  var story=Assembly.LoadFrom("MobileMusiRuntime.dll").GetType("Story22",true);
  var poll=story.GetMethod("Poll");var say=story.GetMethod("Dialogue");
  string ns="MOD_FMQkR0";
  input.Invoke(null,new object[]{"other","FortuitousEvent",new[]{Id("99")}});
  poll.Invoke(null,null);Check(MFrameworkAndroidRewrite.log=="");
  var one=Id("1");input.Invoke(null,new object[]{ns,"FortuitousEvent",new[]{one,Id("2"),Id("3"),Id("2147483648"),null}});
  input.Invoke(null,new object[]{ns,"DramaDialogue",new[]{Id("77")}});
  input.Invoke(null,new object[]{"other","DramaDialogue",new[]{Id("88")}});
  input.Invoke(null,new object[]{ns,"DramaTrigger",new[]{Id("55")}});
  input.Invoke(null,new object[]{ns,"DungeonTrigger",new[]{Id("4")}});
  var text=Id("bad");text["key"]="PRIVATE_KEY_TEXT";
  input.Invoke(null,new object[]{ns,"LocalText",new[]{text}});
  poll.Invoke(null,null);Check(!MFrameworkAndroidRewrite.log.Contains("world tick="));
  var table=new ConfFortuitousEvent{_allConfList=new List<ConfFortuitousEventItem>(),itemsInType=new Dictionary<int,List<ConfFortuitousEventItem>>()};
  var first=new ConfFortuitousEventItem{id=1,type=6};var second=new ConfFortuitousEventItem{id=2,type=10};
  table._allConfList.Add(first);table._allConfList.Add(second);table._allConfList.Add(second);table._allConfList.Add(null);
  var bucket=new List<ConfFortuitousEventItem>();bucket.Add(first);bucket.Add(second);table.itemsInType[6]=bucket;
  g.conf=new ConfMgr{fortuitousEvent=table,dramaTrigger=new ConfDramaTrigger{_allConfList=new List<ConfDramaTriggerItem>()},dungeonTrigger=new ConfDungeonTrigger{_allConfList=new List<ConfDungeonTriggerItem>()}};
  g.conf.dramaTrigger._allConfList.Add(new ConfDramaTriggerItem{id=55});
  g.world=new WorldMgr{isIntoWorld=true,fortuitousTrigger=new WorldFortuitousTriggerMgr{trigger6=new FortuitousTrigger6{items=bucket}},dramaTrigger=new WorldDramaTriggerMgr{triggers=new List<WorldDramaTriggerMgr.TriggerBase>()}};
  var stage=story.Assembly.GetType("Startup19").GetMethod("Stage");
  stage.Invoke(null,new object[]{"InitModMain","Fatury","initialized"});
  var clock=(UnityEngine.MonoBehaviour)UnityEngine.GameObject.last;
  Check(clock!=null);var update=clock.GetType().GetMethod("Update");
  var fallback=story.GetMethod("Fallback");
  for(int i=0;i<500;i++) {
   UnityEngine.Time.realtimeSinceStartup=i;
   fallback.Invoke(null,null);update.Invoke(clock,null);update.Invoke(clock,null);
   if(i==100) Check(clock.enabled&&!MFrameworkAndroidRewrite.log.Contains("tick=121"));
  }
  Check(!clock.enabled);
  say.Invoke(null,new object[]{88,true});say.Invoke(null,new object[]{77,true});say.Invoke(null,new object[]{77,false});
  var s=MFrameworkAndroidRewrite.log;
  var observe=input.DeclaringType.GetMethod("Observe");
  foreach(var mark in new[]{"nonNumeric=2 distinct=3","nonNumeric=1 keys=1","matched=2/3 unseen=3 duplicates=1 typeChanges=1",observe==null?"partial=0 matched=1/2":"partial=0 matched=2/3 correctType=1","map t6=2/2,1,2 t10=? t11=?","registered total=0 scanned=0 matched=0/1 unseen=55","dungeon total=0 scanned=0 matched=0/1 unseen=4","open id=77","dialogue id=77"})Check(s.Contains(mark));
  Check(!s.Contains("PRIVATE")&&!s.Contains("id=88")&&!s.Contains("_error")&&s.Split(new[]{"world tick="},StringSplitOptions.None).Length==6);
  Check(table.itemsInType.Count==1&&table._allConfList.Count==4&&one["id"]=="1");
  if(observe!=null) {
   MFrameworkAndroidRewrite.log="";
   observe.Invoke(null,new object[]{"other","before"});Check(MFrameworkAndroidRewrite.log=="");
   var target=Id("-4");target["trigger"]="PRIVATE_ARGUMENT";
   var a=Id("15");var b=Id("16");a["condition"]=b["condition"]="PRIVATE_DUPLICATE";
   input.Invoke(null,new object[]{ns,"FortuitousEvent",new[]{target,a,b}});
   input.Invoke(null,new object[]{ns,"DungeonBase",new[]{Id("0"),Id("x")}});
   table.allConfBase=new List<ConfBaseItem>();table.allConfDic=new Dictionary<int,ConfBaseItem>();
   table._allConfList=new List<ConfFortuitousEventItem>();
   table._allConfList.Add(new ConfFortuitousEventItem{id=42,trigger=target["trigger"]});
   table._allConfList.Add(new ConfFortuitousEventItem{id=80,condition=a["condition"]});
   observe.Invoke(null,new object[]{ns,"before"});
   var mapped=new ConfFortuitousEventItem{id=-4,type=6,isModExtend=true};
   table.allConfBase.Add(mapped);table.allConfDic[-4]=mapped;bucket.Add(mapped);
   g.conf.dramaDialogue=new ConfDramaDialogue{allConfDic=new Dictionary<int,ConfBaseItem>()};
   g.conf.dramaDialogue.allConfDic[77]=null;
   observe.Invoke(null,new object[]{ns,"loaded"});
   s=MFrameworkAndroidRewrite.log;
   foreach(var mark in new[]{"[W23] FMQkR0 phase before","phase loaded","uniqueSignatures=1","keys=0/3","keys=1/3 sameId=1 extendedHits=1","typed total=2 scanned=2 matched=0/3","base total=1 scanned=1 matched=1/3","uniqueMatches=1 differentId=1 pairs=-4/42","buckets seen=1/1 scanned=3 partial=0 matched=1/3 correctType=1","DramaDialogue total=1 keys=1/1 sameId=0 extendedHits=0 null=1","DungeonBase rows=2 read=2 nonNumeric=1"})Check(s.Contains(mark));
   Check(!s.Contains("PRIVATE")&&!s.Contains("_error")&&table.allConfDic.Count==1&&bucket.Count==3);
   Console.WriteLine("PASS v23 isolated collections, negative ID, ambiguous signatures, no typed hits, null lookup, missing tables");
  }
  Console.WriteLine("PASS v22 .NET relay, input isolation, missing and duplicate IDs, wrong bucket, map, dialogue, bounded polls");
  for(int round=1;round<=4;round++) {
   MFrameworkAndroidRewrite.log="";
   stage.Invoke(null,new object[]{"DestroyModMain","Fatury","destroyed"});
   g.unavailable=true;
   say.Invoke(null,new object[]{77,true});poll.Invoke(null,null);
   Check(!MFrameworkAndroidRewrite.log.Contains("open id=")&&!MFrameworkAndroidRewrite.log.Contains("world_error"));
   if(round==2) {
    stage.Invoke(null,new object[]{"InitModMain","Fatury","initialized"});
    poll.Invoke(null,null);Check(!MFrameworkAndroidRewrite.log.Contains("world_error"));continue;
   }
   input.Invoke(null,new object[]{ns,"FortuitousEvent",new[]{Id("42")}});
   stage.Invoke(null,new object[]{"InitModMain","Fatury","initialized"});
   clock=(UnityEngine.MonoBehaviour)UnityEngine.GameObject.last;
   Check(clock.enabled);
   UnityEngine.Time.realtimeSinceStartup=500+round*300;
   update.Invoke(clock,null);Check(MFrameworkAndroidRewrite.log.Contains("world_error"));
   g.unavailable=false;
   for(int j=0;j<190;j++) {UnityEngine.Time.realtimeSinceStartup+=1; if(clock.enabled)update.Invoke(clock,null);}
   s=MFrameworkAndroidRewrite.log;
   Check(s.Contains("world tick=1 eventIds=1 dramaIds=0 dialogueIds=0") && s.Contains("world tick=181 ") && !clock.enabled);
  }
  Console.WriteLine("PASS destroy, reload, disabled mod, transient world exception, renewed log budget");
 }
}
