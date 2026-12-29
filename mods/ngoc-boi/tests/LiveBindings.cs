using System;
using System.IO;
using System.Reflection;
using System.Collections.Generic;
class Verify {
 static void Main(string[] args){
    string rt=Path.GetFullPath(args[0]);
    Environment.SetEnvironmentVariable("GGBH_RUNTIME_ROOT",rt);
    AppDomain.CurrentDomain.AssemblyResolve+=(o,e)=>{
        string name=new AssemblyName(e.Name).Name+".dll";
        foreach(var d in new[]{rt,rt+"/interop",Path.GetFullPath("checked")})if(File.Exists(d+"/"+name))return Assembly.LoadFrom(d+"/"+name);
        return null;
    };
    foreach(string f in new[]{"MOD_NgocB1","MOD_PcKeys","MOD_UiEditor","InkCmpUI","MOD_TtsVn1","MOD_vPvldb"})Assembly.LoadFrom(Path.GetFullPath("checked/"+f+".dll"));
    var mod=Assembly.Load("MOD_NgocB1");var m=mod.GetType("MOD_NgocB1.Manager");var flags=(BindingFlags)60;
    var entry=mod.GetType("MOD_NgocB1.ModMain");if(entry.GetMethod("Init")==null||entry.GetMethod("Destroy")==null)throw new Exception();Activator.CreateInstance(entry);
    m.GetMethod("Discover",flags).Invoke(null,null);
    var types=(Dictionary<string,Type>)m.GetField("types",flags).GetValue(null);
    if(types.Count!=5)throw new Exception("discovered "+types.Count);
    foreach(var id in new[]{"MOD_PcKeys","MOD_UiEditor"})if(types[id].GetField("_cls",flags).FieldType!=typeof(IntPtr))throw new Exception();
    var t=types["MOD_TtsVn1"].GetField("Ui",flags).FieldType;
    if(t.GetField("_ttsClassPtr",flags).FieldType!=typeof(IntPtr)||t.GetField("_javaMode",flags).FieldType!=typeof(bool)||t.GetField("_openBtnGo",flags)==null||t.GetMethod("Open",flags)==null)throw new Exception();
    var wd=types["MOD_vPvldb"];
    foreach(var name in new[]{"button","ownerObject","canvasRoot","generation","visible"}){
        var field=wd.GetField(name,flags);
        var expected=name=="generation"?"System.Int64":name=="visible"?"System.Boolean":"UnityEngine.GameObject";
        if(field==null || !field.IsStatic || field.FieldType.FullName!=expected)throw new Exception("Wardrobe "+name);
    }
    var getter=wd.Assembly.GetType("MOD_9CvIBH.MenuWindow",true).GetMethod("get_IsOpen",flags);
    if(!getter.IsStatic || getter.ReturnType!=typeof(bool) || getter.GetParameters().Length!=0)throw new Exception("Wardrobe window");
    var cmp=types["InkCmpUI"];if(cmp.GetField("opener",flags)==null)throw new Exception();
    var press=cmp.GetMethod("Press",flags);var consume=cmp.GetMethod("Consume",flags);
    var inv=Assembly.LoadFrom(rt+"/PortableMods.dll").GetType("GGBH.ModBridge.Portable.PortableReflectionApi").GetMethod("Invoke",flags,null,new[]{typeof(MethodBase),typeof(object),typeof(object[])},null);
    inv.Invoke(null,new object[]{press,null,null});
    if(!(bool)consume.Invoke(null,null)||(bool)consume.Invoke(null,null))throw new Exception("press queue");
    Console.WriteLine("V29 discovery OK, 5 adapters, InkCmpUI.Press consumed exactly once");
 }
}
