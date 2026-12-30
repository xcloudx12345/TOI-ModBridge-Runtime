using System;
using System.IO;
using System.Linq;
using Mono.Cecil;
using Mono.Cecil.Cil;

class Patch {
    // Embed in both assemblies. The preparation loader extracts only a fixed file list.
    static MethodDefinition Embed(ModuleDefinition target) {
        var source = ModuleDefinition.ReadModule("InkBC7.dll");
        var type = source.GetType("InkBC7");
        type.BaseType = target.ImportReference(type.BaseType);
        foreach (var f in type.Fields) f.FieldType = target.ImportReference(f.FieldType);
        foreach (var m in type.Methods) {
            m.ReturnType = target.ImportReference(m.ReturnType);
            foreach(var p in m.Parameters) p.ParameterType = target.ImportReference(p.ParameterType);
            foreach(var v in m.Body.Variables) v.VariableType = target.ImportReference(v.VariableType);
            foreach(var ins in m.Body.Instructions) {
                var t = ins.Operand as TypeReference;
                var call = ins.Operand as MethodReference;
                if (t != null) ins.Operand = target.ImportReference(t);
                else if (call != null && call.DeclaringType != type) ins.Operand = target.ImportReference(call);
            }
        }
        source.Types.Remove(type);
        target.Types.Add(type);
        return type.Methods.Single(m => m.Name == "Decode");
    }

    static void Main(string[] paths) {
        foreach(string path in paths) {
            var assembly = ModuleDefinition.ReadModule(path);
            var decode = Embed(assembly);
            var method = assembly.GetType("GGBH.ModBridge.BundleConversion").Methods.Single(m=>m.Name=="ConvertTexture");
            var code = method.Body.Instructions;
            var il = method.Body.GetILProcessor();
            var ten = code.Single(i=>i.OpCode==OpCodes.Ldc_I4_S && (sbyte)i.Operand==10);
            var bc = code.Single(i=>i.OpCode==OpCodes.Call && ((MethodReference)i.Operand).Name=="DecodeBC");
            var twelve = bc.Previous.Previous;
            var fmt = ten.Previous.OpCode;
            if ((fmt!=OpCodes.Ldloc_0 && fmt!=OpCodes.Ldloc_1) || twelve.Previous.OpCode!=fmt ||
                (ten.Next.OpCode!=OpCodes.Beq && ten.Next.OpCode!=OpCodes.Beq_S) ||
                twelve.OpCode!=OpCodes.Ldc_I4_S || (sbyte)twelve.Operand!=12 || bc.Previous.OpCode!=OpCodes.Ceq)
                throw new InvalidDataException("Unexpected texture conversion IL");
            // Join BC1/3's existing resource lookup, size/range checks and output handling.
            il.InsertBefore(ten,il.Create(OpCodes.Ldc_I4_S,(sbyte)25));
            il.InsertBefore(ten,il.Create(OpCodes.Beq,(Instruction)ten.Next.Operand));
            il.InsertBefore(ten,il.Create(fmt));
            // Leave (data, width, height, mip count) on the stack for Decode.
            var legacy = il.Create(fmt);
            il.InsertBefore(twelve,il.Create(OpCodes.Ldc_I4_S,(sbyte)25));
            il.InsertBefore(twelve,il.Create(OpCodes.Bne_Un,legacy));
            il.InsertBefore(twelve,il.Create(OpCodes.Call,decode));
            il.InsertBefore(twelve,il.Create(OpCodes.Br,bc.Next));
            il.InsertBefore(twelve,legacy);
            if (assembly.AssemblyReferences.Any(a=>a.Name=="InkBC7")) throw new InvalidDataException("External BC7 reference");
            assembly.Write(Path.Combine("patched",Path.GetFileName(path)));
        }
    }
}
