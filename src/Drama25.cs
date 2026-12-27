using System;
using System.Reflection;
using HarmonyLib;
using Il2Cpp;

// 1.1.549 inlines away the receiver at two direct calls to UIDramaBase.UpdateUI.
// Observe the concrete virtual calls, whose receivers are live in all nine UIs.
public static class Drama25 {
    static Action<UIDramaBase> original;
    static int budget;
    static void Log(string s) {
        try { MFrameworkAndroidRewrite.Log(String.Join("",new string[]{"[W25] drama.",s})); } catch(Exception) {}
    }
    public static bool Install(Harmony harmony,Type patch) {
        if(patch.FullName!="Fatury.Casino.JcK" || patch.Assembly.GetName().Name!="Fatury") return false;
        const BindingFlags stat=BindingFlags.Public|BindingFlags.NonPublic|BindingFlags.Static|BindingFlags.DeclaredOnly;
        var method=patch.GetMethod("Postfix",stat,null,new Type[]{typeof(UIDramaBase)},null);
        if(method==null || method.ReturnType!=typeof(void) || method.GetParameters()[0].Name!="__instance")
            throw new InvalidOperationException("Fatury.Casino.JcK.Postfix signature changed");
        var post=typeof(Drama25).GetMethod("After",stat);
        var types=new Type[]{typeof(UIDramaBigTexture),typeof(UIDramaDialogue),typeof(UIDramaDialogueBigTexture),
            typeof(UIDramaFortuitous),typeof(UIDramaLetter),typeof(UIDramaPotmon),typeof(UIDramaSprite),
            typeof(UIDramaSpriteSub),typeof(UIDramaSutraLetter)};
        var targets=new MethodInfo[types.Length];
        for(int i=0;i<types.Length;i++) {
            var t=types[i];
            var m=t.GetMethod("UpdateUI",BindingFlags.Public|BindingFlags.Instance|BindingFlags.DeclaredOnly,null,Type.EmptyTypes,null);
            if(m==null || !typeof(UIDramaBase).IsAssignableFrom(t) || !m.IsVirtual || m.ReturnType!=typeof(void))
                throw new InvalidOperationException("Concrete drama UpdateUI signature changed");
            targets[i]=m;
        }
        original=(Action<UIDramaBase>)method.CreateDelegate(typeof(Action<UIDramaBase>));
        budget=48;
        foreach(var target in targets) {
            var info=Harmony.GetPatchInfo(target);bool present=false;
            if(info!=null)foreach(var entry in info.Postfixes)if(entry.PatchMethod==post)present=true;
            if(!present)harmony.Patch(target,null,new HarmonyMethod(post),null,null,null);
        }
        Log("ready targets=9");return true;
    }
    static void After(UIDramaBase __instance) {
        bool trace=budget>0;
        if(trace)budget--;
        if(ReferenceEquals(__instance,null)) { if(trace)Log("empty");return; }
        string name=__instance.GetType().Name;
        try {
            if(ReferenceEquals(__instance.item,null)) { if(trace)Log(String.Join(" ",new string[]{"no_item",name}));return; }
            if(trace)Log(String.Join(" ",new string[]{"begin",name}));
            original(__instance);
            if(trace)Log(String.Join(" ",new string[]{"return",name}));
        } catch(Exception e) { if(trace)Log(String.Join(" ",new string[]{"error",name,e.GetType().Name}));throw; }
    }
}
