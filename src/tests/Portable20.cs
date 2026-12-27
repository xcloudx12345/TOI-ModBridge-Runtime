using System;
using System.IO;
using System.Reflection;
class PortableTest {
 const BindingFlags Flags=BindingFlags.Public|BindingFlags.NonPublic|BindingFlags.Static|BindingFlags.Instance;
 static Type type;
 static object overlay;
 static object Call(string name,params object[] args){return type.GetMethod(name,Flags).Invoke(overlay,args);}
 static void Check(bool ok,string label){if(!ok)throw new Exception(label);}
 static void Block(string name,params object[] args){
  try{Call(name,args);}catch(TargetInvocationException e){
   if(e.InnerException is IOException && e.InnerException.Message.Contains("linked path"))return;
   throw;
  }
  throw new Exception("unsafe "+name);
 }
 static void Main(string[] args){
  var asm=Assembly.LoadFrom(Path.GetFullPath(args[0]));
  type=asm.GetType("GGBH.ModBridge.Portable.PortableFileOverlay",true);
  string root=Path.GetFullPath(args[1]),s=root+"/source",w=root+"/storage";
  overlay=Activator.CreateInstance(type,Flags,null,new object[]{s,w},null);
  var normal=overlay;
  overlay=Activator.CreateInstance(type,Flags,null,new object[]{s,root+"/linked-store"},null);
  Check((string)Call("ReadPath",s+"/missing")==s+"/missing","unused private tree");
  Block("WriteAllBytes",s+"/config",new byte[]{1});
  Directory.CreateDirectory(root+"/other/data");File.WriteAllText(root+"/other/data/config","bad");
  Block("ReadPath",s+"/config");overlay=normal;
  string f=s+"/config", song=s+"/ModAssets/Fatury/Sounds/BG/test/1.wav";
  File.WriteAllText(f,"base");
  Check((string)Call("ReadPath",f)==f,"source");
  Check((string)Call("ReadPath",f+"2")==f+"2","missing");
  Check((string)Call("ReadPath",s+"/../source/config")==f,"normalized");
  Check((string)Call("ReadPath",s+"2/test")==s+"2/test","boundary");
  Call("WriteAllBytes",f,new byte[]{42});
  Check(File.ReadAllBytes((string)Call("ReadPath",f))[0]==42 && File.ReadAllText(f)=="base","overlay");
  Call("Delete",f);Check(!File.Exists((string)Call("ReadPath",f)) && File.Exists(f),"removed");
  Call("WriteAllBytes",f,new byte[]{13});Check(File.ReadAllBytes((string)Call("ReadPath",f))[0]==13 && !File.Exists(w+"/removed/config"),"rewrite");
  Block("ReadPath",s+"/outside/test");Block("ReadPath",s+"/dangling");
  Block("WriteAllBytes",s+"/outside/test",new byte[]{0});Block("Delete",s+"/outside/test");
  foreach(var leaf in new[]{"bad-data","bad-marker"}){
   Block("ReadPath",s+"/"+leaf);Block("Delete",s+"/"+leaf);Block("WriteAllBytes",s+"/"+leaf,new byte[]{0});
  }
  Check((string)Call("ReadPath",song)==song,"no fabricated audio");
  Block("ReadPath",song.Replace("1.wav","2.wav"));
  File.WriteAllText(song+".wav","wrong");File.WriteAllText(song.Replace("wav","WAV"),"base");
  Check((string)Call("ReadPath",song)==song.Replace("wav","WAV"),"single case");
  File.WriteAllText(song.Replace("wav","Wav"),"second");Check((string)Call("ReadPath",song)==song,"ambiguous");
  File.Delete(song.Replace("wav","Wav"));Call("Delete",song);
  Check(!File.Exists((string)Call("ReadPath",song)),"no resurrection");
  var fallback=asm.GetType("Portable20",true).GetMethod("Fallback",Flags);
  try{Call("ReadPath",s+"/outside/test");throw new Exception("missing rejection");}
  catch(TargetInvocationException e){
   var err=e.InnerException;
   Check(err.Message.Contains("component="+s+"/outside"),"link detail");
   Check(fallback.Invoke(null,new object[]{f,err,true})==null,"probe");
   try{fallback.Invoke(null,new object[]{f,err,false});throw new Exception("unsafe fallback");}
   catch(TargetInvocationException blocked){Check(blocked.InnerException==err,"block raw read");}
  }
  var alias=asm.GetType("Portable20",true).GetMethod("SystemAlias",Flags);
  foreach(var dest in new[]{"/data/user/0","/data/user/01","/other","/data/user/0/sub"})
   Check((bool)alias.Invoke(null,new object[]{"/data/data",dest})==(dest=="/data/user/0"),"alias");
  Check(!(bool)alias.Invoke(null,new object[]{s,"/data/user/0"}),"non system link");
  Console.WriteLine("PASS .NET 8 PortableMods.dll overlay read/write/delete, symlinks, audio and aliases");
 }
}
