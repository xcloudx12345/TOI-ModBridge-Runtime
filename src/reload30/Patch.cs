using System;
using System.Linq;
using Mono.Cecil;
using Mono.Cecil.Cil;
class Patch {
    static MethodDefinition Find(TypeDefinition t,string name) {return t.Methods.Single(f=>f.Name==name);}
    static Instruction Anchor(MethodDefinition f,int offset,OpCode code) {
        return f.Body.Instructions.Single(i=>i.Offset==offset && i.OpCode==code);
    }
    // Only the standalone static helper is moved, with no new external DLL.
    static TypeDefinition Attach(ModuleDefinition m,ModuleDefinition add) {
        var gate=add.GetType("Reload30");
        gate.BaseType=m.TypeSystem.Object;
        foreach(var field in gate.Fields)field.FieldType=m.ImportReference(field.FieldType);
        foreach(var f in gate.Methods){
            f.ReturnType=m.ImportReference(f.ReturnType);
            foreach(var p in f.Parameters)p.ParameterType=m.ImportReference(p.ParameterType);
            foreach(var v in f.Body.Variables)v.VariableType=m.ImportReference(v.VariableType);
            foreach(var e in f.Body.ExceptionHandlers)if(e.CatchType!=null)e.CatchType=m.ImportReference(e.CatchType);
            foreach(var i in f.Body.Instructions){
                var member=i.Operand as MemberReference;
                if(member==null||member.DeclaringType==gate)continue;
                if(member is MethodReference)i.Operand=m.ImportReference((MethodReference)member);
                else if(member is TypeReference)i.Operand=m.ImportReference((TypeReference)member);
else if(member is FieldReference)i.Operand=m.ImportReference((FieldReference)member);
                else throw new Exception(i.ToString());
            }
        }
        add.Types.Remove(gate);m.Types.Add(gate);return gate;
    }
    static void Guard(MethodDefinition f,MethodDefinition canRun){
        var il=f.Body.GetILProcessor();var first=f.Body.Instructions.First();
        var pass=il.Create(OpCodes.Nop); // Fall through into any original try region.
        il.InsertBefore(first,il.Create(OpCodes.Call,canRun));
        il.InsertBefore(first,il.Create(OpCodes.Brtrue_S,pass));
        il.InsertBefore(first,il.Create(OpCodes.Ret));il.InsertBefore(first,pass);
    }
    static void Main(string[] args){
        var r=new DefaultAssemblyResolver();
        foreach(var d in new[]{args[0],args[0]+"/interop",args[0]+"/dotnet/shared/Microsoft.NETCore.App/8.0.6"})r.AddSearchDirectory(d);
        var opt=new ReaderParameters{AssemblyResolver=r,ReadingMode=ReadingMode.Immediate};
        var m=ModuleDefinition.ReadModule("base29/MobileMusiRuntime.dll",opt);
        var b=ModuleDefinition.ReadModule("base29/BridgeRuntime.dll",opt);
        var gate=Attach(m,ModuleDefinition.ReadModule("Helper.dll",opt));
        var ready=Find(gate,"CanRun");
        foreach(string name in new[]{"Update","LateUpdate"})Guard(Find(m.GetType("MobileMusiLoop"),name),ready);
        foreach(string name in new[]{"BeforeRender","AfterRender"})Guard(Find(m.GetType("MobileJuhaoRuntime"),name),ready);
        var cmd=Find(b.GetType("GGBH.ModBridge.CodeMods"),"Command");var il=cmd.Body.GetILProcessor();
        var start=Anchor(cmd,0x3f6,OpCodes.Nop);var end=Anchor(cmd,0x672,OpCodes.Nop);var destroy=Anchor(cmd,0x68c,OpCodes.Nop);
        if((string)Anchor(cmd,0x3e3,OpCodes.Ldstr).Operand!="InitModMain" || (string)Anchor(cmd,0x679,OpCodes.Ldstr).Operand!="DestroyModMain" || Anchor(cmd,0x65e,OpCodes.Leave).Operand!=end)throw new Exception("command layout");
        var epoch=new VariableDefinition(b.TypeSystem.Int32);cmd.Body.Variables.Add(epoch);
        il.InsertBefore(start.Next,il.Create(OpCodes.Call,b.ImportReference(Find(gate,"BeginInit"))));
        il.InsertBefore(start.Next.Next,il.Create(OpCodes.Stloc,epoch));
        il.InsertBefore(end.Next,il.Create(OpCodes.Ldloc,epoch));
        il.InsertBefore(end.Next.Next,il.Create(OpCodes.Call,b.ImportReference(Find(gate,"EndInit"))));
        il.InsertBefore(destroy.Next,il.Create(OpCodes.Call,b.ImportReference(Find(gate,"Destroy"))));
        var vh=b.GetType("Viet28");var local=Find(vh,"Local");il=local.Body.GetILProcessor();
        var first=local.Body.Instructions.First();
        il.InsertBefore(first,il.Create(OpCodes.Ldstr,"Local enter [W30]"));
        il.InsertBefore(first,il.Create(OpCodes.Call,Find(vh,"Log")));
        var row=Anchor(local,0xbe,OpCodes.Ldloc_S);var index=Anchor(local,0x24f,OpCodes.Ldloc_S);
        if(((VariableDefinition)index.Operand).Index!=9 || index.Next.Next.Operand!=row)throw new Exception("Local layout");
        // Use the loop test as the anchor so back-edges and exception boundaries stay valid.
        il.InsertBefore(index.Next,il.Create(OpCodes.Dup));
        il.InsertBefore(index.Next.Next,il.Create(OpCodes.Call,b.ImportReference(Find(gate,"LocalProgress"))));
        foreach(var lib in new[]{m,b}){
            if(lib.AssemblyReferences.Any(a=>a.Name=="Helper"||a.Name==lib.Assembly.Name.Name))throw new Exception("unexpected dependency");
            lib.Write("patched/"+lib.Name);
        }
    }
}
