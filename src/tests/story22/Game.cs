using Il2CppSystem.Collections.Generic;
namespace Il2Cpp {
 public static class g {
  public static ConfMgr conf {get;set;}
  public static bool unavailable;
  static WorldMgr current;
  public static WorldMgr world {get {if(unavailable)throw new System.InvalidOperationException();return current;} set {current=value;}}
 }
 public class ConfMgr {
  public ConfFortuitousEvent fortuitousEvent {get;set;}
  public ConfDramaTrigger dramaTrigger {get;set;}
  public ConfDungeonTrigger dungeonTrigger {get;set;}
  public ConfDramaDialogue dramaDialogue {get;set;}
  public ConfDungeonBase dungeonBase {get;set;}
 }
 public class ConfBase {
  public List<ConfBaseItem> allConfBase {get;set;}
  public Dictionary<int,ConfBaseItem> allConfDic {get;set;}
 }
 public class ConfDramaDialogue:ConfBase {}
 public class ConfDungeonBase:ConfBase {}
 public class ConfBaseItem {public int id {get;set;} public bool isModExtend {get;set;}}
 public class ConfFortuitousEventItem:ConfBaseItem {
  public int type {get;set;}
  public string trigger {get;set;}
  public string condition {get;set;}
  public string function {get;set;}
 }
 public class ConfDramaTriggerItem:ConfBaseItem {public int type {get;set;}}
 public class ConfDungeonTriggerItem:ConfBaseItem {}
 public class ConfFortuitousEventBase:ConfBase {public List<ConfFortuitousEventItem> _allConfList {get;set;}}
 public class ConfFortuitousEvent:ConfFortuitousEventBase {public Dictionary<int,List<ConfFortuitousEventItem>> itemsInType {get;set;}}
 public class ConfDramaTriggerBase {public List<ConfDramaTriggerItem> _allConfList {get;set;}}
 public class ConfDramaTrigger:ConfDramaTriggerBase {}
 public class ConfDungeonTriggerBase {public List<ConfDungeonTriggerItem> _allConfList {get;set;}}
 public class ConfDungeonTrigger:ConfDungeonTriggerBase {}
 public class WorldDramaTriggerMgr {
  public class TriggerBase {public ConfDramaTriggerItem dramaTriggerItem {get;set;}}
  public List<TriggerBase> triggers {get;set;}
 }
 public class WorldMgr {
  public bool isIntoWorld {get;set;}
  public WorldFortuitousTriggerMgr fortuitousTrigger {get;set;}
  public WorldDramaTriggerMgr dramaTrigger {get;set;}
 }
 public class WorldFortuitousTriggerMgr {
  public FortuitousTrigger6 trigger6 {get;set;}
  public FortuitousTrigger10 trigger10 {get;set;}
  public FortuitousTrigger11 trigger11 {get;set;}
 }
 public class FortuitousTrigger6 {public List<ConfFortuitousEventItem> items {get;set;}}
 public class FortuitousTrigger10 {public List<ConfFortuitousEventItem> items {get;set;}}
 public class FortuitousTrigger11 {public List<ConfFortuitousEventItem> items {get;set;}}
}
