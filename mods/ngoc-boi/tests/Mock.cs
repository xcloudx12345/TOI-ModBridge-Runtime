using System;
using System.Reflection;
using System.Collections.Generic;
using UnityEngine;
using UnityEngine.UI;
using MOD_NgocB1;
namespace Il2CppInterop.Runtime {class Il2CppType {public static Type Of<T>(){return typeof(T);}}}
namespace Il2CppInterop.Runtime.Injection {class ClassInjector{public static bool IsTypeRegisteredInIl2Cpp(Type t){return false;}public static void RegisterTypeInIl2Cpp<T>(){}}}
namespace Il2CppSystem {public class Object{public static implicit operator Object(string a){return new Object();}}}
namespace UnityEngine {
 public static class Debug{public static void LogWarning(Il2CppSystem.Object o){}}
 public static class Screen{public static int width=1200,height=600;}
 public static class Time{public static float realtimeSinceStartup;}
 public class Object {public string name;public T Cast<T>() where T:class{return this as T;}public static void Destroy(Object o){}public static void DontDestroyOnLoad(Object o){}public static Object[] all;public static Object[] FindObjectsOfType(Type type){return all;}}
 public class MonoBehaviour:Object{public MonoBehaviour(IntPtr p){}}
 public struct Scene {public string name;} public class GameObject:Object {public Scene scene=new Scene{name="DontDestroyOnLoad"};public bool activeInHierarchy=true;public Transform transform;public Object component;public GameObject(string n){name=n;transform=new RectTransform{gameObject=this,name=n};}public Object GetComponent(Type t){return component;}public T AddComponent<T>()where T:class{return null;}}
 public class Transform:Object{public GameObject gameObject;public Transform parent,child;public Transform root{get{return parent==null?this:parent.root;}}public int childCount{get{return child==null?0:1;}}public Transform GetChild(int i){return child;}public Vector3 localScale=new Vector3(2,3,1);}
 public struct Rect {public float xMin,xMax,yMin,yMax;}
 public class RectTransform:Transform{public Rect rect=new Rect{xMin=120,xMax=240,yMin=60,yMax=180};public Vector3 TransformPoint(Vector3 p){return p;}}
 public struct Vector2{public Vector2(float x,float y){}}
 public struct Vector3{public float x,y,z;public Vector3(float x,float y,float z){this.x=x;this.y=y;this.z=z;}public static Vector3 zero; public static bool operator==(Vector3 a,Vector3 b){return a.Equals(b);}public static bool operator!=(Vector3 a,Vector3 b){return !a.Equals(b);}public override int GetHashCode(){return (int)(x+y+z);}public override bool Equals(object o){return base.Equals(o);}}
 public class RectTransformUtility{public static bool RectangleContainsScreenPoint(RectTransform r,Vector2 p,object c){return true;}}
 public enum RenderMode{ScreenSpaceOverlay}
 public class Canvas:Object{public RenderMode renderMode;public int sortingOrder=30000;public bool isActiveAndEnabled=true;}
}
namespace UnityEngine.UI {public class Button:UnityEngine.Object{public GameObject gameObject;public Action onClick;public Transform transform{get{return gameObject.transform;}}public bool isActiveAndEnabled=true;public bool interactable=true;public bool IsInteractable(){return interactable;}}}
namespace MOD_NgocB1 {internal class Bridge{internal void Close(){}internal string Tick(string s,IntPtr a,IntPtr b,IntPtr c){return "";}}}
class FakeCmp{public static GameObject opener;public static int count;static void Press(){count++;}}
namespace MOD_9CvIBH {
 internal static class MenuWindow {internal static bool open; static bool IsOpen{get{return open;}}}
}
class FakeWardrobe {
 public static GameObject button,ownerObject,canvasRoot;
 public static bool visible;
 public static long generation;
}
class Test {
 static int n;static void Check(bool b){if(!b)throw new Exception("case "+(n+1));n++;}
 const BindingFlags priv=BindingFlags.NonPublic|BindingFlags.Static;
 static object Run(string name,params object[] args){return typeof(Manager).GetMethod(name,priv).Invoke(null,args);}
 static Button Make(string id,string label){GameObject p=new GameObject(id);p.component=new Canvas();var o=new GameObject(label);p.transform.child=o.transform;o.transform.parent=p.transform;var b=new Button{name=label,gameObject=o};o.component=b;return b;}
 static void Main(){
 var types=(Dictionary<string,Type>)typeof(Manager).GetField("types",priv).GetValue(null);types["InkCmpUI"]=typeof(FakeCmp);
 var cmp=Make("CMP touch","CMP");FakeCmp.opener=cmp.transform.root.gameObject;Run("Sync");Check(((string)Run("Snapshot")).Contains("cmp\tCheat Menu Plus"));
 Run("Command","cmp\ncmp");Check(FakeCmp.count==1&&cmp.transform.localScale.x==0&&FakeCmp.opener.transform.localScale.x==2);
 var cmp2=Make("CMP touch","CMP");FakeCmp.opener=cmp2.transform.root.gameObject;Run("Sync");Check(cmp.transform.localScale.y==3);
 var custom=Make("test","X");int calls=0;JadeApi.Register("test","Test",custom.gameObject,()=>calls++);Run("Command","api.test\napi.test");Check(calls==1&&custom.transform.localScale.x==0);JadeApi.Unregister("test");Check(custom.transform.localScale.x==2);
 JadeApi.Register("test","Test",custom.gameObject,()=>{throw new Exception();});Run("Command","api.test\napi.test");Check(custom.transform.localScale.x==2&&((string)Run("Snapshot")).StartsWith("api.test\t"));
 var a=Make("plugin","A");a.onClick=()=>calls++;UnityEngine.Object.all=new Button[]{a,Make("pluginB","B")};Run("Command","\n@200,10");Check(!((string)Run("Snapshot")).Contains("pick."));
 UnityEngine.Object.all=new Button[]{Make("guide","TJ_GuideButton")};Run("Command","\n@200,10");Check(!((string)Run("Snapshot")).Contains("pick."));
 UnityEngine.Object.all=new Button[]{a};Run("Command","\n@200,10");string pick=((string)Run("Snapshot")).Split('\n')[0].Split('\t')[1];Check(pick.StartsWith("pick."));Run("Command","\n"+pick);Check(calls==2);Run("Command",pick+"\n");Check(a.transform.localScale.x==0);Run("Command","\n-"+pick);Check(a.transform.localScale.x==2);
 UnityEngine.Object.all=new Button[]{a,Make("plugin","A")};Run("Command","\n~"+pick);Check(!((string)Run("Snapshot")).Contains("\n"+pick));
 UnityEngine.Object.all=new Button[]{a};Run("Command","\n~"+pick);Check(((string)Run("Snapshot")).Contains("\n"+pick)&&calls==2);Run("Command",pick+"\n");a.transform.name="changed";Run("Snapshot");Check(a.transform.localScale.x==2);
 Run("Command","cmp\n");cmp2.gameObject.activeInHierarchy=false;Check(!((string)Run("Snapshot")).Contains("cmp\t")&&cmp2.transform.localScale.x==2);cmp2.gameObject.activeInHierarchy=true;Run("Command","cmp\n");Manager.Stop();Check(cmp2.transform.localScale.y==3);
 types["MOD_vPvldb"]=typeof(FakeWardrobe);
 var w=Make("MusiWardrobeMenuEntryCanvas","MusiWardrobeMenuEntry");
 var npc=Make("Player","MusiWardrobePlayerEntry");
 FakeWardrobe.ownerObject=new GameObject("login");FakeWardrobe.canvasRoot=w.transform.root.gameObject;
 FakeWardrobe.button=w.gameObject;FakeWardrobe.visible=true;int opened=0;
 w.onClick=()=>{opened++;MOD_9CvIBH.MenuWindow.open=true;};
 Run("Sync");Check(((string)Run("Snapshot")).Contains("wardrobe\tTủ đồ · Wardrobe"));
 UnityEngine.Object.all=new Button[]{w};Run("Command","\n@5000,5000");
 Check(((string)Run("Snapshot")).Split('\n')[0].Contains("\t+wardrobe\t")&&!((string)Run("Snapshot")).Contains("pick.")&&opened==0);
 Run("Command","wardrobe\nwardrobe");Check(opened==1&&w.transform.localScale.x==0&&npc.transform.localScale.x==2&&FakeWardrobe.canvasRoot.transform.localScale.x==2);
 Run("Command","wardrobe\nwardrobe");Check(opened==1);
 MOD_9CvIBH.MenuWindow.open=false;FakeWardrobe.generation++;Run("Command","wardrobe\nwardrobe");Check(opened==1&&w.transform.localScale.y==3);
 Run("Sync");Run("Command","wardrobe\n");FakeWardrobe.visible=false;Run("Sync");Check(w.transform.localScale.y==3&&!((string)Run("Snapshot")).Contains("\nwardrobe\t"));
 FakeWardrobe.visible=true;Run("Sync");FakeWardrobe.ownerObject=new GameObject("new login");Run("Command","wardrobe\nwardrobe");Check(opened==1&&w.transform.localScale.x==2);
 Run("Sync");w.interactable=false;Run("Command","wardrobe\nwardrobe");Check(opened==1&&w.transform.localScale.x==2);
 w.interactable=true;w.onClick=()=>{};Run("Sync");Run("Command","wardrobe\nwardrobe");Check(w.transform.localScale.x==2&&((string)Run("Snapshot")).StartsWith("wardrobe\t"));
 Run("Command","wardrobe\n");FakeWardrobe.button=npc.gameObject;Run("Sync");Check(w.transform.localScale.y==3&&!((string)Run("Snapshot")).Contains("\nwardrobe\t"));
 FakeWardrobe.button=w.gameObject;w.onClick=()=>{opened++;MOD_9CvIBH.MenuWindow.open=true;};Run("Sync");Run("Command","wardrobe\nwardrobe");Check(opened==2);Manager.Stop();Check(w.transform.localScale.y==3);
 Run("Command","\n%10");Check(((string)Run("Snapshot")).Contains("\t10;1000,7000,2000,9000,1\n"));
 Run("Command","\n@1500,2000,10,0");Check(((string)Run("Snapshot")).Contains("\t+wardrobe\t")&&opened==2);
 var scan=Make("scan","Hello");scan.onClick=()=>calls++;UnityEngine.Object.all=new Button[]{scan};
 Run("Command","\n%11");Check(((string)Run("Snapshot")).Contains("\t11;1000,7000,2000,9000,0\n"));
 Run("Command","\n@1500,2000,10,0");Check(((string)Run("Snapshot")).Contains("\t?\t"));
 Run("Command","\n%12");UnityEngine.Object.all=new Button[]{Make("scan","Hello")};
 Run("Command","\n@1500,2000,12,0");Check(((string)Run("Snapshot")).Contains("\t?\t"));
 UnityEngine.Object.all=new Button[]{scan,Make("scan","Hello")};Run("Command","\n%13");Check(((string)Run("Snapshot")).Contains("\t13\n"));
 UnityEngine.Object.all=new Button[]{scan};Run("Command","\n%14");Run("Command","\n!14");Run("Command","\n@1500,2000,14,0");Check(((string)Run("Snapshot")).Contains("\t?\t"));
 Run("Command","\n%15");Run("Command","\n@1500,2000,15,0");Check(((string)Run("Snapshot")).Contains("\tpick.")&&calls==2);
 Run("Command","\n%16");Check(((string)Run("Snapshot")).Contains("\t16;1000,7000,2000,9000,1\n"));
 Run("Command","\n@1500,2000,16,0");Check(((string)Run("Snapshot")).Contains("\t+pick.")&&calls==2);
 scan.interactable=false;Run("Command","\n%17");Check(((string)Run("Snapshot")).Contains("\t17\n"));
 scan.interactable=true;((RectTransform)scan.transform).rect=new Rect{xMin=1200,xMax=1260,yMin=10,yMax=50};Run("Command","\n%18");Check(((string)Run("Snapshot")).Contains("\t18\n"));
 Console.WriteLine("Unity scenarios passed: "+n);
 }
}
