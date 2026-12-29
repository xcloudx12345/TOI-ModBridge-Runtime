using System;using System.Linq;using System.IO;using Mono.Cecil;using Mono.Cecil.Cil;
class Merge17 {
 static DefaultAssemblyResolver resolver=new DefaultAssemblyResolver();
 static ModuleDefinition Read(string file){return ModuleDefinition.ReadModule(file,new ReaderParameters{AssemblyResolver=resolver,ReadingMode=ReadingMode.Immediate});}
 static MethodDefinition Method(TypeDefinition t,string name){return t.Methods.Single(x=>x.Name==name);}
 static void Write(ModuleDefinition m){if(m.AssemblyReferences.Any(x=>x.Name=="Portable20"||x.Name=="Routes"||x.Name=="Live"||x.Name==m.Assembly.Name.Name))throw new Exception(m.Name+" temporary reference "+string.Join(",",m.AssemblyReferences.Select(x=>x.Name)));m.Write("patched/"+m.Name);}
 static void Graft(ModuleDefinition m,ModuleDefinition a){
 var types=a.Types.Where(t=>t.Name!="<Module>").ToArray();
 Func<TypeReference,TypeReference> remap=x=> x.Module==a && x is TypeDefinition ? x : m.ImportReference(x);
 foreach(var t in types){
 t.BaseType=remap(t.BaseType);
 foreach(var attr in t.CustomAttributes){attr.Constructor=m.ImportReference(attr.Constructor);for(int k=0;k<attr.ConstructorArguments.Count;k++){var v=attr.ConstructorArguments[k];attr.ConstructorArguments[k]=new CustomAttributeArgument(remap(v.Type),v.Value);}}
 foreach(var f in t.Fields){f.FieldType=remap(f.FieldType);foreach(var ca in f.CustomAttributes)ca.Constructor=m.ImportReference(ca.Constructor);}
 foreach(var method in t.Methods){method.ReturnType=remap(method.ReturnType);foreach(var p in method.Parameters){p.ParameterType=remap(p.ParameterType);foreach(var ca in p.CustomAttributes)ca.Constructor=m.ImportReference(ca.Constructor);}
 if(!method.HasBody)continue;
 foreach(var v in method.Body.Variables)v.VariableType=remap(v.VariableType);
 foreach(var eh in method.Body.ExceptionHandlers)if(eh.CatchType!=null)eh.CatchType=remap(eh.CatchType);
 foreach(var op in method.Body.Instructions){
 var member=op.Operand as MemberReference;if(member==null)continue;
 if(member is TypeReference){op.Operand=remap((TypeReference)member);continue;}
if(member.DeclaringType is TypeDefinition && member.DeclaringType.Module==a)continue;
 if(member is GenericInstanceMethod){var g=(GenericInstanceMethod)member;var replacement=new GenericInstanceMethod(m.ImportReference(g.ElementMethod));foreach(var arg in g.GenericArguments)replacement.GenericArguments.Add(remap(arg));op.Operand=replacement;}
 else if(member.DeclaringType.Name=="MobilePortraitLoading")op.Operand=Method(m.GetType("MobilePortraitLoading"),member.Name);
 else if(member is FieldReference)op.Operand=m.ImportReference((FieldReference)member);
 else op.Operand=m.ImportReference((MethodReference)member);
 }
 }}
 foreach(var t in types){a.Types.Remove(t);m.Types.Add(t);}
 }
 static void Main(string[] args){
  resolver.AddSearchDirectory(args[0]);resolver.AddSearchDirectory(args[0]+"/interop");resolver.AddSearchDirectory(args[0]+"/dotnet/shared/Microsoft.NETCore.App/8.0.6");
  var m=Read(args[0]+"/BridgeRuntime.dll");var add=Read("Layout31.dll");Graft(m,add);
  if(m.AssemblyReferences.Any(x=>x.Name=="Layout31"))throw new Exception("temporary reference");
  var cmd=Method(m.GetType("GGBH.ModBridge.CodeMods"),"Command");var il=cmd.Body.GetILProcessor();
  var end=cmd.Body.Instructions.Single(i=>i.Operand is MethodReference&&((MethodReference)i.Operand).Name=="EndInit");
  il.InsertAfter(end,il.Create(OpCodes.Call,Method(m.GetType("InkLayout31"),"Start")));Write(m);
 }
}
