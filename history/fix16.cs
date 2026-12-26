using System;using System.Linq;using System.IO;using Mono.Cecil;using Mono.Cecil.Cil;
class Merge {
 static void Main(){var resolver=new DefaultAssemblyResolver();foreach(var path in new[]{"dotnet/shared/Microsoft.NETCore.App/8.0.6","current","interop","."})resolver.AddSearchDirectory(path);
 var options=new ReaderParameters{AssemblyResolver=resolver,ReadingMode=ReadingMode.Immediate};
 using(var m=ModuleDefinition.ReadModule(new MemoryStream(File.ReadAllBytes("patched/MobileMusiRuntime.dll")),options))
 using(var a=ModuleDefinition.ReadModule("Adapter.dll",options)){
 if(m.Mvid.ToString()!="0af16245-6247-422a-b933-a4112fb3e440")throw new Exception();
 var loading=m.GetType("MobilePortraitLoading");var prefix=loading.Methods.Single(x=>x.Name=="DynamicExistsPrefix");
 var root=a.GetType("PortraitBody549");var del=a.GetType("PortraitBodyCheck549");var types=new[]{root,del};
 Func<TypeReference,TypeReference> remap=x=> x==root||x==del?x:m.ImportReference(x);
 foreach(var t in types){
 t.BaseType=remap(t.BaseType);
 foreach(var attr in t.CustomAttributes){attr.Constructor=m.ImportReference(attr.Constructor);for(int k=0;k<attr.ConstructorArguments.Count;k++){var v=attr.ConstructorArguments[k];attr.ConstructorArguments[k]=new CustomAttributeArgument(remap(v.Type),v.Value);}}
 foreach(var f in t.Fields){f.FieldType=remap(f.FieldType);foreach(var ca in f.CustomAttributes)ca.Constructor=m.ImportReference(ca.Constructor);}
 foreach(var method in t.Methods){method.ReturnType=remap(method.ReturnType);foreach(var p in method.Parameters)p.ParameterType=remap(p.ParameterType);
 if(!method.HasBody)continue;
 foreach(var v in method.Body.Variables)v.VariableType=remap(v.VariableType);
 foreach(var eh in method.Body.ExceptionHandlers)if(eh.CatchType!=null)eh.CatchType=remap(eh.CatchType);
 foreach(var op in method.Body.Instructions){
 var member=op.Operand as MemberReference;if(member==null)continue;
 if(member is TypeReference){op.Operand=remap((TypeReference)member);continue;}
 if(member.DeclaringType==del||member.DeclaringType==root)continue;
 if(member is GenericInstanceMethod){var g=(GenericInstanceMethod)member;var replacement=new GenericInstanceMethod(m.ImportReference(g.ElementMethod));foreach(var arg in g.GenericArguments)replacement.GenericArguments.Add(remap(arg));op.Operand=replacement;}
 else if(member.FullName==prefix.FullName)op.Operand=prefix;
 else if(member is FieldReference)op.Operand=m.ImportReference((FieldReference)member);
 else op.Operand=m.ImportReference((MethodReference)member);
 }
 }}
 a.Types.Remove(del);a.Types.Remove(root);m.Types.Add(root);m.Types.Add(del);
 var install=loading.Methods.Single(x=>x.Name=="Install");var code=install.Body.Instructions;var il=install.Body.GetILProcessor();
 var old=code.Single(i=>i.Offset==0xbf);var label=code.Single(i=>i.Offset==0xd6);var call=label.Next;
 if(old.OpCode!=OpCodes.Ldloc_0||label.Operand as string!="DynamicExistsPrefix"||!call.ToString().Contains("MobilePortraitLoading::Patch("))throw new Exception();
 // Store the resolved method. Install only after the rest of the setup has succeeded.
 var local=new VariableDefinition(((MethodReference)label.Previous.Operand).ReturnType);install.Body.Variables.Add(local);
 old.OpCode=OpCodes.Nop;label.OpCode=OpCodes.Stloc;label.Operand=local;call.OpCode=OpCodes.Nop;call.Operand=null;
 var ready=code.Single(i=>i.Offset==0x138);if(ready.OpCode!=OpCodes.Ldc_I4_1)throw new Exception();
 ready.OpCode=OpCodes.Ldloc;ready.Operand=local;var reg=il.Create(OpCodes.Call,root.Methods.Single(x=>x.Name=="Register"));il.InsertAfter(ready,reg);il.InsertAfter(reg,il.Create(OpCodes.Ldc_I4_1));
 m.Write("patched/MobileMusiRuntime.dll");}}
}
