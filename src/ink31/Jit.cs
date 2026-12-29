using System;using System.IO;using System.Reflection;class Test {
static void Main(string[] a){string rt=Path.GetFullPath(a[0]);Environment.SetEnvironmentVariable("GGBH_RUNTIME_ROOT",rt);AppDomain.CurrentDomain.AssemblyResolve+=(s,b)=>{var name=new AssemblyName(b.Name).Name+".dll";foreach(string root in new[]{rt,rt+"/interop"})if(File.Exists(root+"/"+name))return Assembly.LoadFrom(root+"/"+name);return null;};var asm=Assembly.LoadFrom(Path.GetFullPath(a[1]));
var flags=(BindingFlags)62;int ok=0,errors=0;
var own=asm.GetType("Viet28",true);int count=0;
foreach(string table in new[]{"First","Last","Herd","Skill","Local","Role","Aliases"}){
 var raw=File.ReadAllBytes(table+".bin");using(var data=asm.GetManifestResourceStream("Viet28."+table))using(var mem=new MemoryStream()){data.CopyTo(mem);if(!System.Linq.Enumerable.SequenceEqual(raw,mem.ToArray()))throw new Exception(table);}
 var f=own.GetMethod(table=="Aliases"?"OnMap":table);
 var par=f.GetParameters()[0];
 if(table=="Aliases"){
 var t=Assembly.LoadFrom(rt+"/interop/Assembly-CSharp.dll").GetType("Il2Cpp.WorldInitNPCTool",true);
 var map=t.GetMethod("Method_Internal_Static_Dictionary_2_String_String_IReadOnlyList_1_ConfNpcNameFirstItem_PDM_0",(BindingFlags)58);
 if(map==null||!map.IsStatic||map.GetParameters().Length!=1||map.ReturnType!=par.ParameterType||par.Name!="__result")throw new Exception("map");
 }else{
 var init=par.ParameterType.GetMethod("Init",(BindingFlags)54,null,Type.EmptyTypes,null);
 if(init==null||!init.IsVirtual||init.ReturnType!=typeof(void)||par.Name!="__instance")throw new Exception(table);
 }
 count++;
}
Console.WriteLine("Targets + resources="+count);
foreach(var type in asm.GetTypes())if(type.FullName.StartsWith("Viet28")||type.FullName.StartsWith("InkLayout"))foreach(var m in type.GetMethods(flags))if(!m.ContainsGenericParameters&&!m.IsAbstract){try{System.Runtime.CompilerServices.RuntimeHelpers.PrepareMethod(m.MethodHandle);ok++;}catch(Exception ex){Console.WriteLine(type.Name+"."+m.Name+" "+ex.GetType().Name+" "+ex.Message.Split('\n')[0]);errors++;}}
Console.WriteLine("Prepared="+ok+" errors="+errors);if(errors!=0||ok<42)Environment.Exit(1);
}}
