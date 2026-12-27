using System;using System.IO;using System.Linq;using System.Reflection;using Mono.Cecil;
class FlushTest{static int Main(string[] args){
 var dir=Path.Combine(Path.GetTempPath(),"w13-"+Guid.NewGuid());string path=Path.Combine(dir,"managed.log");
 using(var d=ModuleDefinition.ReadModule(args[0])){
 foreach(var r in d.AssemblyReferences){Console.WriteLine(r.Name);var a=(r.Name=="System.Linq"?typeof(Enumerable):r.Name=="System.Diagnostics.Process"||r.Name=="System.Diagnostics.TraceSource"||r.Name=="System"?typeof(System.Diagnostics.Process):typeof(object)).Assembly.GetName();r.Name=a.Name;r.Version=a.Version;r.PublicKeyToken=a.GetPublicKeyToken();}
 var buf=new MemoryStream();d.Write(buf);var t=Assembly.Load(buf.ToArray()).GetType("DetailedDiagnostics");var write=t.GetMethod("Write",BindingFlags.Public|BindingFlags.NonPublic|BindingFlags.Static);
 Action<string> log=s=>write.Invoke(null,new object[]{path,s});log("[W13] card.click");log("[W13] card.click");
 if(!File.Exists(path)||File.ReadAllLines(path).Count(x=>x.Contains("[W13] card.click"))!=2){Console.WriteLine("FAIL missing immediate clicks");return 3;}
 for(int i=0;i<60;i++)log("[W13] zoom.frame");log("[W13] zoom.release");
 for(int i=0;i<60;i++){log("[W13] zoom.popup");log("[W14] layers.visit");}log("[W14] mesh.begin");log("[W14] mesh.end");
 for(int i=0;i<2;i++)log("[W16] body.enter");
 if(File.ReadAllLines(path).Count(x=>x.Contains("[W16] body.enter"))!=2)throw new Exception("W16 aggregation");
 log("[W19] patch.begin 1 Example");log("[W19] patch.end 1");log("[W19] tick.begin");
 var rows=File.ReadAllLines(Path.Combine(dir,"events.jsonl"));if(rows.Count(x=>x.Contains("[W19]"))!=3)throw new Exception("W19 flush");
 if(rows.Count(x=>x.Contains("zoom.popup"))!=1||rows.Count(x=>x.Contains("layers.visit"))!=1||rows.Count(x=>x.Contains("[W14] mesh."))!=2||rows.Count(x=>x.Contains("zoom.frame"))!=1||rows.Count(x=>x.Contains("zoom.release"))!=1)throw new Exception("aggregation");
 Console.WriteLine("PASS immediate interaction writes to both logs, per-frame aggregation");return 0;}}
}
