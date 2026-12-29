using System;
using System.Collections.Generic;
using System.Reflection;
using System.Text;
using UnityEngine;
using UnityEngine.UI;
using Il2CppInterop.Runtime;
using Il2CppInterop.Runtime.Injection;
using Obj=UnityEngine.Object;

namespace MOD_NgocB1 {
    public sealed class ModMain {
        static GameObject root;
        bool owner;
        public void Init() {
            if(root!=null)return;
            if(!ClassInjector.IsTypeRegisteredInIl2Cpp(typeof(JadePump)))ClassInjector.RegisterTypeInIl2Cpp<JadePump>();
            var go=new GameObject("Ngoc Boi • Ink");
            try {
                Obj.DontDestroyOnLoad(go);
                if(go.AddComponent<JadePump>()==null)throw new InvalidOperationException("JadePump");
                root=go;owner=true;
            }catch{Obj.Destroy(go);throw;}
        }
        public void Destroy() {
            if(!owner)return;
            owner=false;Manager.Stop();if(root!=null)Obj.Destroy(root);root=null;
        }
    }
    public sealed class JadePump:MonoBehaviour {
        public JadePump(IntPtr ptr):base(ptr){}
        public void Update(){Manager.Tick();}
        public void OnDestroy(){Manager.Stop();}
    }
    // Call from the Unity main thread. The launcher must be a dedicated mod control.
    public static class JadeApi {
        public static void Register(string id,string title,GameObject launcher,Action click) {
            if(String.IsNullOrWhiteSpace(id)||id.Length>64||launcher==null||click==null)throw new ArgumentException();
            foreach(char c in id)if(!Char.IsLetterOrDigit(c)&&c!='.'&&c!='_'&&c!='-')throw new ArgumentException();
            Manager.Put(String.Format("api.{0}",id),title,launcher,click);
        }
        public static void Unregister(string id){Manager.Remove(String.Format("api.{0}",id));}
    }
    internal sealed class Slot {
        internal GameObject go;
        internal Action click;
        internal string label;
        internal bool hidden;
        Vector3 scale;
        internal void Hide(bool value){
            if(go==null)return;
            var t=go.transform;
            if(value){
                if(!hidden){scale=t.localScale;if(scale.x==0||scale.y==0)return;}
                if(t.localScale!=Vector3.zero)t.localScale=Vector3.zero;
                hidden=true;
            } else if(hidden){
                if(t.localScale==Vector3.zero)t.localScale=scale;
                hidden=false;
            }
        }
    }
    internal static class Manager {
        const BindingFlags Fields=BindingFlags.Public|BindingFlags.NonPublic|BindingFlags.Instance|BindingFlags.Static;
        static readonly Dictionary<string,Slot> slots=new Dictionary<string,Slot>();
        static readonly Dictionary<string,Type> types=new Dictionary<string,Type>();
        static readonly Bridge bridge=new Bridge();
        static float next,refresh,discover;
        static int errors;
        static string failure="",picked="";
        static IntPtr tts,keys,editor;
        static void Log(Exception e){if(errors++<6)Debug.LogWarning((Il2CppSystem.Object)String.Format("[NgocBoi] {0} {1}",e.GetType().Name,e.Message));}
        internal static void Remove(string id){Slot s;if(slots.TryGetValue(id,out s)){s.Hide(false);slots.Remove(id);}}
        internal static void Put(string id,string title,GameObject go,Action action){
            if(go==null){Remove(id);return;}
            Slot s;
            if(!slots.TryGetValue(id,out s)||s.go!=go){Remove(id);slots[id]=s=new Slot{go=go};}
            s.label=(title??id).Replace('\t',' ').Replace('\n',' ').Replace('\r',' ');
            s.click=action;
        }
        static void Discover(){
            foreach(var a in AppDomain.CurrentDomain.GetAssemblies()){
                if(a.IsDynamic)continue;
                string name=a.GetName().Name;
                if(types.ContainsKey(name))continue;
                string path=null,version=null;
                switch(name){
                    case "InkCmpUI":path="InkCmp.UI.UniversalUI";break;
                    case "MOD_vPvldb":path="MOD_9CvIBH.MenuEntry";version="d6fc47b4-d3d6-4466-bd5b-c139e3f31ad1";break;
                    // Only borrow class handles from builds checked for JNI global reference lifetime.
                    case "MOD_TtsVn1":path="MOD_TtsVn1.Runtime";version="77c3ba17-d5c4-40ee-a2df-1816e12ab029";break;
                    case "MOD_PcKeys":path="MOD_PcKeys.PcKeys";version="3b84b7d7-2fb7-4619-b37a-5a178bb024af";break;
                    case "MOD_UiEditor":path="MOD_UiEditor.Editor";version="00acc5ee-938b-43bb-84c9-b7e8f1298be7";break;
                }
                if(path==null || (version!=null && a.ManifestModule.ModuleVersionId.ToString()!=version))continue;
                var t=a.GetType(path,false);if(t!=null)types[name]=t;
            }
        }
        static object Field(Type type,string name,object instance=null){return type.GetField(name,Fields).GetValue(instance);}
        static IntPtr Overlay(string name){
            Type type;try{if(types.TryGetValue(name,out type))return (IntPtr)Field(type,"_cls");}catch(Exception e){Log(e);}return IntPtr.Zero;
        }
        const string WardrobeCanvas="MusiWardrobeMenuEntryCanvas";
        const string WardrobeButton="MusiWardrobeMenuEntry";
        static Button CurrentWardrobe(Type type,GameObject owner,GameObject go,long generation){
            if(owner==null || !owner.activeInHierarchy || go==null || !go.activeInHierarchy ||
                !(bool)Field(type,"visible") || (long)Field(type,"generation")!=generation ||
                (GameObject)Field(type,"ownerObject")!=owner || (GameObject)Field(type,"button")!=go)return null;
            var canvas=(GameObject)Field(type,"canvasRoot");
            if(canvas==null || canvas.name!=WardrobeCanvas || go.name!=WardrobeButton || go.transform.parent!=canvas.transform)return null;
            var component=go.GetComponent(Il2CppType.Of<Button>());
            if(component==null)return null;
            var button=component.Cast<Button>();
            return button.isActiveAndEnabled && button.IsInteractable()?button:null;
        }
        static void SyncWardrobe(Type type){
            var go=(GameObject)Field(type,"button");
            var owner=(GameObject)Field(type,"ownerObject");
            long generation=(long)Field(type,"generation");
            if(CurrentWardrobe(type,owner,go,generation)==null){Remove("wardrobe");return;}
            var window=type.Assembly.GetType("MOD_9CvIBH.MenuWindow",true);
            var isOpen=window.GetMethod("get_IsOpen",Fields);
            if(isOpen==null || !isOpen.IsStatic || isOpen.ReturnType!=typeof(bool)){Remove("wardrobe");return;}
            // Invoke the actual login button so Wardrobe owns its drag, focus and menu checks.
            Put("wardrobe","Tủ đồ · Wardrobe",go,()=>{
                var button=CurrentWardrobe(type,owner,go,generation);
                if(button==null)throw new InvalidOperationException("Wardrobe menu changed");
                if((bool)isOpen.Invoke(null,null))return;
                button.onClick.Invoke();
                if(!(bool)isOpen.Invoke(null,null))throw new InvalidOperationException("Wardrobe did not open");
            });
        }
        static void Sync(){
            Type type;
            keys=Overlay("MOD_PcKeys");editor=Overlay("MOD_UiEditor");tts=IntPtr.Zero;
            try{
                if(types.TryGetValue("InkCmpUI",out type)){
                    GameObject o=(GameObject)Field(type,"opener");
                    var press=type.GetMethod("Press",Fields);
                    if(o!=null && o.name=="CMP touch" && o.transform.childCount==1 && press!=null && press.IsStatic){
                        var btn=o.transform.GetChild(0).gameObject;
                        if(btn.name=="CMP"&&btn.GetComponent(Il2CppType.Of<Button>())!=null)
                            Put("cmp","Cheat Menu Plus",btn,()=>press.Invoke(null,null));
                        else Remove("cmp");
                    }else Remove("cmp");
                }
            }catch(Exception e){Remove("cmp");Log(e);}
            try{
                if(types.TryGetValue("MOD_vPvldb",out type))SyncWardrobe(type);
            }catch(Exception e){Remove("wardrobe");Log(e);}
            try{
                object ui=types.TryGetValue("MOD_TtsVn1",out type)?Field(type,"Ui"):null;
                if(ui!=null){
                    var u=ui.GetType();
                    if((bool)Field(u,"_javaMode",ui))tts=(IntPtr)Field(u,"_ttsClassPtr",ui);
                    else {
                        var open=u.GetMethod("Open",Fields);
                        var button=(GameObject)Field(u,"_openBtnGo",ui);
                        if(button!=null && open!=null){Put("voice","Đọc hội thoại",button,()=>open.Invoke(ui,null));return;}
                    }
                }
            }catch(Exception e){Log(e);}
            Remove("voice");
        }
        // Only explicit selections can be saved. Never replay clicks on discovery.
        static string Selector(Button b){
            var t=b.transform;var root=t.root;
            if(root==t || root.name=="CMP touch" || b.name=="TJ_GuideButton")return null;
            if(root.name==WardrobeCanvas && b.name==WardrobeButton && types.ContainsKey("MOD_vPvldb"))return null;
            var c=root.gameObject.GetComponent(Il2CppType.Of<Canvas>());
            if(c==null)return null;
            Canvas canvas=c.Cast<Canvas>();
            if(canvas.renderMode!=RenderMode.ScreenSpaceOverlay || canvas.sortingOrder<=0 || !canvas.isActiveAndEnabled)return null;
            string path=String.Format("{0}|{1}|",root.gameObject.scene.name,canvas.sortingOrder);
            for(int i=0;i<16;i++){
                if(String.IsNullOrWhiteSpace(t.name))return null;
                path=String.Format("{0}{1}:{2}",path,t.name.Length,t.name);
                if(path.Length>240)return null;
                if(t==root){
                    byte[] raw=Encoding.UTF8.GetBytes(path);
                    return String.Format("pick.{0}",Convert.ToBase64String(raw,0,raw.Length));
                }
                t=t.parent;
            }
            return null;
        }
        static void Bind(string id,Button b){
            Put(id,b.name,b.gameObject,()=>{
                if(!b.isActiveAndEnabled || !b.IsInteractable() || Selector(b)!=id)throw new InvalidOperationException("Button inactive");
                b.onClick.Invoke();
            });
        }
        // Preview is requested only by the active picker. Never fire a button during discovery.
        sealed class Target {
            internal Button button;
            internal string id;
            internal bool known;
        }
        static readonly List<Target> preview=new List<Target>();
        static string serial="",mask="";
        static float expires;
        static void ClearPreview(){preview.Clear();serial=mask="";}
        static Target Inspect(Button b){
            if(b==null || !b.isActiveAndEnabled || !b.IsInteractable() || !b.gameObject.activeInHierarchy)return null;
            foreach(var pair in slots)if(pair.Value.go==b.gameObject){
                if(pair.Value.hidden)return null;
                var root=b.transform.root.gameObject.GetComponent(Il2CppType.Of<Canvas>());
                if(root==null || root.Cast<Canvas>().renderMode!=RenderMode.ScreenSpaceOverlay || !root.Cast<Canvas>().isActiveAndEnabled)return null;
                return new Target{button=b,id=pair.Key,known=true};
            }
            string id=Selector(b);
            if(id==null || slots.ContainsKey(id))return null;
            return new Target{button=b,id=id};
        }
        static int Unit(float value,int span){return (int)(Math.Max(0f,Math.Min(1f,value/span))*10000f+.5f);}
        static string Box(Target item,int width,int height){
            // Screen Space Overlay world corners are pixels with a bottom-left origin.
            var t=item.button.transform.Cast<RectTransform>();var rect=t.rect;
            float l=width,r=0,b=height,u=0;
            for(int i=0;i<4;i++){
                var pt=t.TransformPoint(new Vector3((i&1)==0?rect.xMin:rect.xMax,(i&2)==0?rect.yMin:rect.yMax,0));
                l=Math.Min(l,pt.x);r=Math.Max(r,pt.x);b=Math.Min(b,pt.y);u=Math.Max(u,pt.y);
            }
            if(!(r-l>=2 && u-b>=2) || (r-l)*(u-b)>width*height*.5f)return null;
            int x1=Unit(l,width),x2=Unit(r,width),y1=Unit(height-u,height),y2=Unit(height-b,height);
            if(x1>=x2 || y1>=y2)return null;
            return String.Format("{0},{1},{2},{3},{4}",x1,y1,x2,y2,item.known?1:0);
        }
        static void Preview(string token){
            ClearPreview();serial=mask=token;expires=Time.realtimeSinceStartup+18;
            var boxes=new List<string>();boxes.Add(token);
            var unique=new Dictionary<string,Target>();
            int w=Screen.width,h=Screen.height;if(w<=0||h<=0)return;
            foreach(var obj in Obj.FindObjectsOfType(Il2CppType.Of<Button>())){
                try{
                    var item=Inspect(obj.Cast<Button>());if(item==null)continue;
                    unique[item.id]=unique.ContainsKey(item.id)?null:item;
                }catch(Exception e){Log(e);}
            }
            foreach(var item in unique.Values){
                if(item==null)continue;
                try{
                    string box=Box(item,w,h);if(box==null)continue;
                    preview.Add(item);boxes.Add(box);if(preview.Count>=128)break;
                }catch(Exception e){Log(e);}
            }
            mask=String.Join(";",boxes.ToArray());
        }
        static void Pick(int x,int y,Target expected){
            var pt=new Vector2(Screen.width*x/10000f,Screen.height*y/10000f);
            Target match=null;
            foreach(var obj in Obj.FindObjectsOfType(Il2CppType.Of<Button>())){
                var b=obj.Cast<Button>();
                if(b==null || !b.isActiveAndEnabled || !b.IsInteractable())continue;
                if(!RectTransformUtility.RectangleContainsScreenPoint(b.transform.Cast<RectTransform>(),pt,null))continue;
                var item=Inspect(b);if(item==null)continue;
                if(match!=null)return;
                match=item;
            }
            if(match==null || (expected!=null && (expected.button==null || expected.button!=match.button ||
                expected.id!=match.id || expected.known!=match.known)))return;
            if(!match.known)Bind(match.id,match.button);
            picked=match.known?String.Format("+{0}",match.id):match.id;
        }
        // Bounded startup retries for a previously tested, explicitly saved launcher.
        // Only persistent overlay canvases qualify for reattachment across sessions.
        static void Restore(string[] saved){
            var requested=new HashSet<string>(saved);
            var matches=new Dictionary<string,Button>();
            foreach(var obj in Obj.FindObjectsOfType(Il2CppType.Of<Button>())){
                var b=obj.Cast<Button>();
                if(!b.isActiveAndEnabled || !b.IsInteractable() || b.gameObject.scene.name!="DontDestroyOnLoad")continue;
                var key=Selector(b);if(key==null || !requested.Contains(key)||slots.ContainsKey(key))continue;
                matches[key]=matches.ContainsKey(key)?null:b;
            }
            foreach(var kv in matches)if(kv.Value!=null){
                bool exists=false;foreach(var entry in slots.Values)if(entry.go==kv.Value.gameObject)exists=true;
                if(!exists)Bind(kv.Key,kv.Value);
            }
        }
        static string Snapshot(){
            var b=new List<string>();b.Add(String.Format("{0}\t{1}\t{2}\n",failure,picked,mask));
            foreach(var id in new List<string>(slots.Keys)){
                Slot s=slots[id];if(s.go==null){Remove(id);continue;}
                if(id.StartsWith("pick.")){
                    var c=s.go.GetComponent(Il2CppType.Of<Button>());
                    if(c==null || Selector(c.Cast<Button>())!=id){Remove(id);continue;}
                }
                if(!s.go.activeInHierarchy){s.Hide(false);continue;}
                b.Add(String.Format("{0}\t{1}\n",id,s.label));
            }
            return String.Join("",b.ToArray());
        }
        static void Command(string cmd){
            if(String.IsNullOrEmpty(cmd))return;
            var parts=cmd.Split('\n');
            var hide=new HashSet<string>(parts[0].Split('\t'));
            foreach(var kv in slots)kv.Value.Hide(hide.Contains(kv.Key)&&kv.Value.go!=null&&kv.Value.go.activeInHierarchy);
            if(parts.Length<2||parts[1]=="")return;
            var key=parts[1];
            if(key.StartsWith("~")){
                try{Restore(key.Substring(1).Split('\t'));}catch(Exception e){Log(e);}
            }else if(key.StartsWith("%")){
                try{Preview(key.Substring(1));}catch(Exception e){Log(e);}
            }else if(key.StartsWith("!")){
                if(serial==key.Substring(1))ClearPreview();
            }else if(key.StartsWith("@")){
                picked="?";
                try{
                    var xy=key.Substring(1).Split(',');
                    int x=Convert.ToInt32(xy[0]),y=Convert.ToInt32(xy[1]);
                    if(xy.Length==4 && xy[2]==serial){
                        int index=Convert.ToInt32(xy[3]);
                        if(index>=0 && index<preview.Count)Pick(x,y,preview[index]);
                    }else if(xy.Length==2)Pick(x,y,null);
                }catch(Exception e){Log(e);}finally{ClearPreview();}
            }else if(key.StartsWith("-pick."))Remove(key.Substring(1));
            else {
                Slot s;slots.TryGetValue(key,out s);
                try{if(s==null||s.go==null||!s.go.activeInHierarchy)throw new InvalidOperationException("Stale button");s.click();}
                catch(Exception e){if(s!=null)s.Hide(false);failure=key;Log(e);}
            }
            refresh=0;
        }
        internal static void Tick(){
            float now=Time.realtimeSinceStartup;if(now<next)return;next=now+.085f;
            try {
                if(serial!="" && now>=expires)ClearPreview();
                if(now>=discover){discover=now+5;Discover();}
                string state=null;
                if(now>=refresh){refresh=now+.65f;Sync();state=Snapshot();}
                string result=bridge.Tick(state,tts,keys,editor);
                if(state!=null)failure=picked=mask="";
                Command(result);
            }catch(Exception e){Stop();next=now+4;Log(e);}
        }
        internal static void Stop(){
            foreach(var v in slots.Values)try{v.Hide(false);}catch(Exception e){Log(e);}
            try{bridge.Close();}catch(Exception e){Log(e);}
            next=discover=refresh=0;failure=picked="";ClearPreview();
        }
    }
}
