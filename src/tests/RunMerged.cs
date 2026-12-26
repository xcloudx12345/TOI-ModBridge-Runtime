using System;using System.IO;using System.Linq;using Mono.Cecil;using Mono.Cecil.Cil;
class RunMerged{
 static void Main(){var resolver=new DefaultAssemblyResolver();foreach(var path in new[]{"dotnet/shared/Microsoft.NETCore.App/8.0.6","current","interop","."})resolver.AddSearchDirectory(path);
 using(var m=ModuleDefinition.ReadModule("patched/MobileMusiRuntime.dll",new ReaderParameters{AssemblyResolver=resolver})){
 var root=m.GetType("PortraitBody549");var del=m.GetType("PortraitBodyCheck549");
 var host=System.Reflection.Assembly.GetExecutingAssembly();var sys=typeof(object).Assembly.GetName();
 var bridge=AssemblyNameReference.Parse(host.FullName);m.AssemblyReferences.Add(bridge);
 foreach(var r in m.GetTypeReferences()){
 if(r.Namespace.StartsWith("Il2Cpp")||r.Name=="MFrameworkAndroidRewrite")r.Scope=bridge;}
 foreach(var r in m.AssemblyReferences.Where(r=>r.Name=="System.Private.CoreLib")){r.Name=sys.Name;r.Version=sys.Version;r.PublicKeyToken=sys.GetPublicKeyToken();}
 var check=root.Methods.Single(x=>x.Name=="CheckBody");check.Body.Instructions.Single(i=>i.ToString().Contains("MobilePortraitLoading::DynamicExistsPrefix(")).Operand=m.ImportReference(typeof(MobilePortraitLoading).GetMethod("DynamicExistsPrefix"));
 foreach(var t in m.Types.Where(t=>t!=root&&t!=del&&t.Name!="Npc549"&&t.Name!="Init549"&&t.Name!="PortraitRule"&&t.Name!="<Module>").ToArray())m.Types.Remove(t);
 m.Resources.Clear();m.CustomAttributes.Clear();m.Assembly.CustomAttributes.Clear();var stream=new MemoryStream();m.Write(stream);var asm=System.Reflection.Assembly.Load(stream.ToArray());Scenario.type=asm.GetType("PortraitBody549");Scenario.npc=asm.GetType("Npc549");Scenario.Main();
 }}}
