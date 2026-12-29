using System;
using System.Collections.Generic;
using UnityEngine;
namespace UnityEngine {
 public class Object {public static void DontDestroyOnLoad(Object o){}public static void Destroy(Object o){}}
 public class MonoBehaviour {public MonoBehaviour(IntPtr p){}}
 public class GameObject:Object {
  public static GameObject scene;public bool activeInHierarchy=true;public Transform transform;
  public GameObject(string n){}
  public static GameObject Find(string s){return s=="Game/UIRoot/Canvas/Root/UI"?scene:null;}
  public T AddComponent<T>() where T:class{return null;}
 }
 public class Time {public static float realtimeSinceStartup;}
 public struct Vector2 {public float x,y;public Vector2(float a,float b){x=a;y=b;}}
 public class Transform {
  public string name="_";public GameObject gameObject=new GameObject("");public object label;
  public List<RectTransform> nodes=new List<RectTransform>();
  public int childCount{get{return nodes.Count;}}
  public RectTransform GetChild(int i){return nodes[i];}
  public T GetComponent<T>() where T:class{return label as T;}
  public T TryCast<T>() where T:class{return this as T;}
 }
 public class RectTransform:Transform {public Vector2 anchoredPosition,sizeDelta;}
}
namespace UnityEngine.UI {public class Text {public int fontSize; public bool resizeTextForBestFit=true,supportRichText; public string text;}}
namespace Il2CppTMPro {public class TMP_Text {public float fontSize;public bool enableAutoSizing=true,richText;public string text;}}
namespace Il2Cpp {public enum LanguageType {Other,English}public class SceneLogin {public static LanguageType languageType;}}
namespace Il2CppInterop.Runtime.Injection {public static class ClassInjector {public static void RegisterTypeInIl2Cpp<T>(){}}}
class MFrameworkAndroidRewrite {public static void Log(string s){throw new Exception(s);}}
class Reload30 {public static bool enabled;public static bool CanRun(){return enabled;}}
class Verify {
 static void Main(){
 for(int m=0;m<2;m++){
 var ui=new RectTransform();var table=new Dictionary<string,RectTransform>();var targets=new List<RectTransform>();
 foreach(string row in System.IO.File.ReadAllLines("scene.tsv")){
 var a=row.Split('\t');var path=a[0].Split('/');var panel=path[5].Split('[')[0];RectTransform t;
 if(!table.TryGetValue(panel,out t)){t=table[panel]=new RectTransform{name=panel};ui.nodes.Insert(0,t);}
 for(int i=6;i<path.Length;i++){
 var part=path[i].TrimEnd(']').Split('[');int k=int.Parse(part[1]);while(t.childCount<=k)t.nodes.Add(new RectTransform());t=t.GetChild(k);t.name=part[0];}
 targets.Add(t);t.anchoredPosition=new Vector2(float.Parse(a[1]),float.Parse(a[2]));t.sizeDelta=new Vector2(float.Parse(a[3]),float.Parse(a[4]));
 if(a[5]!="0")t.label=m==0?(object)new UnityEngine.UI.Text{fontSize=int.Parse(a[5]),text=a[6]}:new Il2CppTMPro.TMP_Text{fontSize=int.Parse(a[5]),text=a[6]};
 }
 GameObject.scene=null;Time.realtimeSinceStartup+=1;Reload30.enabled=true;Il2Cpp.SceneLogin.languageType=Il2Cpp.LanguageType.English;InkLayout31.Tick();
 GameObject.scene=ui.gameObject;ui.gameObject.transform=ui;Time.realtimeSinceStartup+=1;Reload30.enabled=false;InkLayout31.Tick();
 Reload30.enabled=true;Il2Cpp.SceneLogin.languageType=Il2Cpp.LanguageType.Other;Time.realtimeSinceStartup+=1;InkLayout31.Tick();
 if(targets[0].anchoredPosition.x!=25)throw new Exception("gate");
 Il2Cpp.SceneLogin.languageType=Il2Cpp.LanguageType.English;
 for(int pass=0;pass<2;pass++){
 Time.realtimeSinceStartup+=1;InkLayout31.Tick();int j=0;
 foreach(string row in System.IO.File.ReadAllLines("scene.tsv")){
 var a=row.Split('\t');var t=targets[j];int font=0;string txt="-";
 var text=t.label as UnityEngine.UI.Text;var tmp=t.label as Il2CppTMPro.TMP_Text;
 if(text!=null){font=text.fontSize;txt=text.text;if(font!=int.Parse(a[5])&&text.resizeTextForBestFit)throw new Exception("fit");}
 if(tmp!=null){font=(int)tmp.fontSize;txt=tmp.text;if(font!=int.Parse(a[5])&&tmp.enableAutoSizing)throw new Exception("fit");}
 if(t.anchoredPosition.x!=float.Parse(a[7])||t.anchoredPosition.y!=float.Parse(a[8])||t.sizeDelta.x!=float.Parse(a[9])||t.sizeDelta.y!=float.Parse(a[10])||font!=int.Parse(a[11])||txt!=a[12])throw new Exception("row "+j+" "+txt+" "+font+" "+row);j++;
 }
 Console.WriteLine("PASS "+j+" targets, TMP="+m+" pass="+pass);
 }
 Reload30.enabled=false;InkLayout31.Tick();
 }
 }
}
