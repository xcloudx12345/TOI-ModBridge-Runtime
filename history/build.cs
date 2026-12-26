using System;
using System.Linq;
using Mono.Cecil;
using Mono.Cecil.Cil;
class Build {
 static void Main(){using(var mod=ModuleDefinition.ReadModule("BridgeRuntime.dll")){
 if(mod.Mvid.ToString()!="9e96d126-a945-477b-8935-67e073f73685"||mod.Assembly.Name.HasPublicKey)throw new Exception("Wrong build");
 var type=mod.GetType("InternationalModReferences");
 var trace=type.Methods.Single(m=>m.Name=="TraceWardrobe");var body=trace.Body;var code=body.Instructions;var il=body.GetILProcessor();
 var prepare=type.Methods.Single(m=>m.Name=="Prepare");
 if(!prepare.Body.Instructions.Any(i=>i.Offset==0x97c&&(string)i.Operand=="d6fc47b4-d3d6-4466-bd5b-c139e3f31ad1"))throw new Exception("Missing original MVID gate");
 var refs=mod.GetTypes().SelectMany(t=>t.Methods).Where(m=>m.HasBody).SelectMany(m=>m.Body.Instructions).Select(i=>i.Operand).OfType<MemberReference>().ToList();
 Func<string,MethodReference> call=n=>refs.OfType<MethodReference>().First(r=>r.FullName.Contains(n));
 Func<string,FieldReference> op=n=>refs.OfType<FieldReference>().First(r=>r.FullName.EndsWith("Mono.Cecil.Cil.OpCodes::"+n));
 // The caller of TraceWardrobe has already matched both MVID and WardrobeWindow.
 // Match type, name and arity since the international game prefixes game types with Il2Cpp.
 var first=code.Single(i=>i.Offset==0x21b);
 Action<Instruction> add=i=>il.InsertBefore(first,i);
 Func<string,FieldReference> opcode=n=>new FieldReference(n,op("Call").FieldType,op("Call").DeclaringType);
 Action<string,Instruction> equals=(s,to)=>{add(il.Create(OpCodes.Ldstr,s));add(il.Create(OpCodes.Call,call("System.String::op_Equality(System.String,System.String)")));add(il.Create(OpCodes.Brfalse,to));};
 Action<string,string,int,string> mark=(owner,name,count,label)=>{
 var next=il.Create(OpCodes.Nop);
 add(il.Create(OpCodes.Ldloc,body.Variables[17]));add(il.Create(OpCodes.Callvirt,call("Mono.Cecil.MemberReference::get_FullName()")));equals("MOD_9CvIBH."+owner,next);
 add(il.Create(OpCodes.Ldloc,body.Variables[19]));add(il.Create(OpCodes.Callvirt,call("Mono.Cecil.MemberReference::get_Name()")));equals(name,next);
 add(il.Create(OpCodes.Ldloc,body.Variables[19]));add(il.Create(OpCodes.Callvirt,(MethodReference)code.Single(i=>i.Offset==0x53).Operand));add(il.Create(OpCodes.Callvirt,(MethodReference)code.Single(i=>i.Offset==0x58).Operand));add(il.Create(OpCodes.Ldc_I4,count));add(il.Create(OpCodes.Bne_Un,next));
 Action<string,Instruction,MethodReference> insert=(operation,arg,create)=>{
  add(il.Create(OpCodes.Ldloc,body.Variables[20]));add(il.Create(OpCodes.Ldloc,body.Variables[24]));add(il.Create(OpCodes.Ldloc,body.Variables[20]));add(il.Create(OpCodes.Ldsfld,opcode(operation)));if(arg!=null)add(arg);add(il.Create(OpCodes.Callvirt,create));add(il.Create(OpCodes.Callvirt,call("ILProcessor::InsertBefore(")));};
  insert("Ldstr",il.Create(OpCodes.Ldstr,(label.StartsWith("layers.")?"[W14] ":"[W13] ")+label),call("ILProcessor::Create(Mono.Cecil.Cil.OpCode,System.String)"));
  insert("Call",il.Create(OpCodes.Ldloc_0),call("ILProcessor::Create(Mono.Cecil.Cil.OpCode,Mono.Cecil.MethodReference)"));
 add(il.Create(OpCodes.Br,first));add(next);
 };
 add(il.Create(OpCodes.Ldloc,body.Variables[24]));add(il.Create(OpCodes.Callvirt,call("Instruction::get_Previous()")));add(il.Create(OpCodes.Brtrue,first));
 mark("UiHover","C",0,"hover.enter");mark("UiHover","c",0,"hover.exit");
 mark("PortraitMagnifier","a",0,"zoom.enter");mark("PortraitMagnifier","B",0,"zoom.popup.enter");
 mark("WardrobeWindow/<>c__DisplayClass289_0","<BuildMagnifier>b__0",0,"zoom.popup");
 mark("WardrobeWindow/<>c__DisplayClass290_0","<BuildMagnifierPopup>b__0",1,"zoom.frame");
 mark("UiKit/ButtonClick","Invoke",0,"button.invoke");mark("WardrobeWindow/<>c__DisplayClass214_0","<AddCardSlot>b__0",0,"card.click");
 mark("AppearanceEdit","Select",1,"card.select");mark("NativePreview","Dispose",0,"preview.dispose");
 mark("WardrobeMedia","ShowPreview",2,"preview.request");mark("WardrobeAvatar","Show",5,"avatar.request");

 mark("WardrobeMedia","EndMagnifierVisit",0,"zoom.release");

 mark("NativePreview","A",1,"layers.visit");
 mark("MagnifierFullFrame","A",0,"layers.compose");
 mod.Write("patched/BridgeRuntime.dll");
 }}
}
