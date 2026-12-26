using System;using System.Linq;using System.IO;using Mono.Cecil;using Mono.Cecil.Cil;using System.Collections.Generic;using System.Text.RegularExpressions;
class Inventory {
static StreamWriter FileOut(string name){return new StreamWriter(name+".tsv");}
static StreamWriter pin=FileOut("imports"),calls=FileOut("calls"),lits=FileOut("lits"),api=FileOut("api"),refs=FileOut("refs"),fail=FileOut("failures"),hooks=FileOut("attrs"),body=FileOut("body"),meta=FileOut("meta"),cases=FileOut("cases"),modules=FileOut("modules");
static string Strip(string x){return x.Replace("\n"," ").Replace("\r"," ").Replace("\t"," ");}
static void Main(){var resolve=new DefaultAssemblyResolver();string[] dirs={"rt","rt/interop","rt/dotnet/shared/Microsoft.NETCore.App/8.0.6"};foreach(var d in dirs)resolve.AddSearchDirectory(d);var files=Directory.GetFiles("rt","*.dll",SearchOption.AllDirectories).OrderBy(x=>x.Length);var local=new HashSet<string>(Directory.GetFiles("rt/interop","*.dll").Select(Path.GetFileName));
foreach(var f in files){try{using(var m=ModuleDefinition.ReadModule(f,new ReaderParameters{AssemblyResolver=resolve})){
 var name=Path.GetFileNameWithoutExtension(f);bool core=f.StartsWith("rt/dotnet/"),wr=f.StartsWith("rt/interop/");string cat=core?"net":wr?"interop":"root";int count=0,len=0,decl=0,callbacks=0;
 foreach(var r in m.AssemblyReferences)refs.WriteLine(cat+"\t"+name+"\t"+r.Name+"\t"+r.Version);
 if(!core)foreach(var r in m.GetMemberReferences()){
 var owner=r.DeclaringType.Scope==null?"":r.DeclaringType.Scope.Name; if(!local.Contains(owner+".dll")&&!owner.StartsWith("Il2CppInterop")&&!owner.StartsWith("UnityEngine")&&owner!="Assembly-CSharp")continue;
 string res="OK";try{if(r.Resolve()==null)res="MISS";}catch(Exception ex){res=ex.GetType().Name;}
 api.WriteLine(cat+"\t"+name+"\t"+owner+"\t"+res+"\t"+r.FullName);
 }
 foreach(var t in m.GetTypes()){
 if(!core)foreach(var a in t.CustomAttributes.Where(x=>x.AttributeType.Name.Contains("Harmony")))hooks.WriteLine(name+"\t"+t.FullName+"\t"+a.AttributeType.Name+"\t"+string.Join(";",a.ConstructorArguments.Select(v=>v.Value)));
 foreach(var method in t.Methods){decl++;string key=name+"\t"+t.FullName+"\t"+method.Name;
 if(method.IsPInvokeImpl&&method.HasPInvokeInfo)pin.WriteLine(cat+"\t"+key+"\t"+method.PInvokeInfo.Module.Name+"\t"+method.PInvokeInfo.EntryPoint+"\t"+method.FullName);
 if(!core&&method.Name=="Invoke"&&t.BaseType!=null&&t.BaseType.FullName=="System.MulticastDelegate")cases.WriteLine(key+"\t"+method.FullName);
 if(!method.HasBody)continue;count++;if(core)continue;
 try{var ins=method.Body.Instructions;len+=ins.Count;
 if(wr){if(t.FullName.StartsWith("UnityEngine.")||name=="Assembly-CSharp")meta.WriteLine(name+"\t"+t.FullName+"\t"+method.Name+"\t"+(method.IsStatic?"S":"I")+"\t"+method.ReturnType.FullName+"\t"+string.Join(",",method.Parameters.Select(x=>x.ParameterType.FullName))+"\t"+string.Join(",",method.Parameters.Select(x=>x.Name)));
 if(method.Name==".cctor")foreach(var i in ins){if(i.OpCode==OpCodes.Stsfld&&i.Operand.ToString().Contains("NativeMethodInfoPtr_")&&i.Previous!=null&&i.Previous.Previous!=null)body.WriteLine(key+"\t"+((FieldReference)i.Operand).Name+"\t"+i.Previous.Previous.Operand);}
 continue;}
 bool dump=Regex.IsMatch(name,"BridgeRuntime|MobileMusiRuntime|MFrameworkAndroidRewrite|PortraitUiCompat|ManagedStudyCompat|PortableMods|KaolaAndroidCompat|NativeModules|MelonLoader|VideoUrlAlpha|UnityEngine.Il2Cpp|DesktopToolboxPlatform|BundlePreparation");
 bool target=false;foreach(var i in ins){var s=i.Operand as string;var mr=i.Operand as MethodReference;
 if(s!=null&&(dump||s.Contains("UnityEngine.")||s.Contains("::"))&&s.Length<650)lits.WriteLine(key+"\t"+i.Offset+"\t"+Strip(s));
 if(mr!=null&&(dump||Regex.IsMatch(mr.FullName,"(ResolveICall|resolve_icall|::Patch\\(|::GetDelegateForFunctionPointer|::Create<.*Detour|Il2CppInterop|UnityEngine\\.)"))){calls.WriteLine(key+"\t"+i.Offset+"\t"+mr.FullName);if(Regex.IsMatch(mr.FullName,"ResolveICall|resolve_icall|Harmony|GetDelegateForFunctionPointer|Patch|Detour|GetMethod\\(|::Method\\(|::GetType\\(|::Invoke\\("))target=true;}
 if(i.OpCode==OpCodes.Calli)calls.WriteLine(key+"\t"+i.Offset+"\tcalli "+i.Operand);}
 if(dump&&(target||ins.Any(x=>x.OpCode==OpCodes.Ldstr&&x.Operand.ToString().Contains("::")))){Directory.CreateDirectory("il/"+name);File.WriteAllLines("il/"+name+"/"+t.FullName.Replace('/','+')+"@"+method.Name+"@"+method.MetadataToken.RID,new[]{method.FullName}.Concat(ins.Select(x=>Strip(x.ToString()))));}
 }catch(Exception ex){fail.WriteLine(key+"\t"+ex.Message);}
 }}modules.WriteLine(cat+"\t"+name+"\t"+decl+"\t"+count+"\t"+len);}}catch(Exception ex){fail.WriteLine(f+"\t"+ex);}}
 foreach(var o in new[]{pin,calls,lits,api,refs,fail,hooks,body,meta,cases,modules})o.Dispose();}}
