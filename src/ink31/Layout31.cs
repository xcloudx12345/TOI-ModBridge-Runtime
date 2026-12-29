using System;
using UnityEngine;
using UnityEngine.UI;
using Il2CppTMPro;
using Il2Cpp;

public class InkLayoutClock31 : MonoBehaviour {
    public InkLayoutClock31(IntPtr ptr):base(ptr){}
    public void LateUpdate(){InkLayout31.Tick();}
}
public static partial class InkLayout31 {
    static bool registered;
    static GameObject clock,root;
    static float next;
    static int errors;
    static void Log(string s){try{MFrameworkAndroidRewrite.Log(string.Join("",new string[]{"[UI31] ",s}));}catch(Exception){}}
    static void Error(Exception ex){if(errors++<5)Log(ex.ToString());}
    public static void Start(){
        try{
            if(!Reload30.CanRun() || clock!=null)return;
            if(!registered){Il2CppInterop.Runtime.Injection.ClassInjector.RegisterTypeInIl2Cpp<InkLayoutClock31>();registered=true;}
            clock=new GameObject("InkLayout31");
            UnityEngine.Object.DontDestroyOnLoad(clock);
            if(ReferenceEquals(clock.AddComponent<InkLayoutClock31>(),null))throw new InvalidOperationException();
            Log("ready");
        }catch(Exception ex){Error(ex);try{if(clock!=null)UnityEngine.Object.Destroy(clock);}catch(Exception){}clock=null;}
    }
    internal static void Tick(){
        if(!Reload30.CanRun()){root=null;return;}
        try{
            float now=Time.realtimeSinceStartup;if(now<next)return;next=now+.18f;
            if(SceneLogin.languageType!=LanguageType.English)return;
            if(root==null || !root.activeInHierarchy)root=GameObject.Find("Game/UIRoot/Canvas/Root/UI");
            if(root==null){next=now+.7f;return;}
            Apply(root.transform);
        }catch(Exception e){Error(e);root=null;}
    }
    internal static void Apply(Transform ui){
        int count=ui.childCount;
        for(int i=0;i<count;i++){
            Transform panel=ui.GetChild(i);
            if(panel!=null && panel.gameObject.activeInHierarchy){try{Dispatch(panel,panel.name);}catch(Exception ex){Error(ex);}}
        }
    }
    static Transform Child(Transform p,string name,int idx,bool strict){
        if(p==null)return null;
        int n=p.childCount;
        if(idx<n){var c=p.GetChild(idx);if(c!=null && c.name==name)return c;}
        if(strict)return null;
        Transform match=null;
        for(int j=0;j<n;j++){
            var c=p.GetChild(j);if(c==null || c.name!=name)continue;
            if(match!=null)return null;
            match=c;
        }
        return match;
    }
    static string Style(string s,int style){
        if(string.IsNullOrEmpty(s))return s;
        if(style==2)return s=="<size=20>Đan Phù</size>"?"<size=28>Đan Phù</size>":s;
        if(style==1 && !s.StartsWith("<b>"))return string.Join("",new string[]{"<b>",s,"</b>"});
        if(style==3 && !s.StartsWith("<color=#FFFFFF>"))return string.Join("",new string[]{"<color=#FFFFFF>",s,"</color>"});
        return s;
    }
    static void Set(Transform t,int mask,float x,float y,float w,float h,int font,int style){
        if(t==null)return;
        if(mask!=0){
            var rt=t.TryCast<RectTransform>();
            if(rt!=null){
                if((mask&3)!=0){var v=rt.anchoredPosition;float a=(mask&1)!=0?x:v.x,b=(mask&2)!=0?y:v.y;
                    if(v.x!=a||v.y!=b)rt.anchoredPosition=new Vector2(a,b);}
                if((mask&12)!=0){var v=rt.sizeDelta;float a=(mask&4)!=0?w:v.x,b=(mask&8)!=0?h:v.y;
                    if(v.x!=a||v.y!=b)rt.sizeDelta=new Vector2(a,b);}
            }
        }
        if(font==0 && style==0)return;
        var text=t.GetComponent<UnityEngine.UI.Text>();
        if(text!=null){
            if(font>0){if(text.resizeTextForBestFit)text.resizeTextForBestFit=false;if(text.fontSize!=font)text.fontSize=font;}
            if(style!=0){var old=text.text;var s=Style(old,style);if(old!=s){text.supportRichText=true;text.text=s;}}
            return;
        }
        var tmp=t.GetComponent<TMP_Text>();
        if(tmp!=null){
            if(font>0){if(tmp.enableAutoSizing)tmp.enableAutoSizing=false;if(tmp.fontSize!=font)tmp.fontSize=font;}
            if(style!=0){var old=tmp.text;var s=Style(old,style);if(old!=s){tmp.richText=true;tmp.text=s;}}
        }
    }
    static void Bag(Transform list){
        if(list==null)return;
        int n=list.childCount;
        for(int i=0;i<n;i++){
            var item=list.GetChild(i);
            if(item==null||item.name!="Item"||item.childCount==0||!item.gameObject.activeInHierarchy)continue;
            var content=item.GetChild(0);
            if(content==null||!KnownItem(content.name))continue;
            var label=Child(Child(Child(content,"Root",2,false),"Use",1,false),"Text",0,false);
            Set(label,0,0,0,0,0,17,0);
        }
    }
}
