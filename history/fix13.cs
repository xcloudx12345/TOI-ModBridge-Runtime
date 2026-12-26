using System;using System.Linq;using Mono.Cecil;using Mono.Cecil.Cil;
class Fix13 {
 static void Main(){
 using(var m=ModuleDefinition.ReadModule("current/MFrameworkAndroidRewrite.dll"))using(var game=ModuleDefinition.ReadModule("current/Assembly-CSharp.dll")){
 if(m.Mvid.ToString()!="92ed833f-1f04-47b9-8611-a1db4eb05a82"||m.Assembly.Name.HasPublicKey)throw new Exception();
 int count=0;foreach(var method in m.GetType("MFrameworkAndroidRewrite").Methods.Where(x=>x.HasBody&&new[]{"ObservePlayerPage","ObserveMapPortrait","TraceForm"}.Contains(x.Name)))foreach(var i in method.Body.Instructions){
 if(i.OpCode!=OpCodes.Ldstr)continue;var name=(string)i.Operand;
 if(i.Next.ToString().Contains("System.Reflection.Assembly::GetType(System.String)")&&new[]{"g","UIType","UIMapMain","UIMapMainPlayerInfo","UISwitchPlayerInfo"}.Contains(name)){
 if(game.GetType(name)!=null||game.GetType("Il2Cpp."+name)==null)throw new Exception(name);
 i.Operand="Il2Cpp."+name;count++;}
 // Use the controller property declared with the exact expected managed type.
 if(method.Name=="ObserveMapPortrait"&&i.Offset==0x73&&name=="playerInfo"&&i.Next.ToString().Contains("::ReadProperty(")){
 var p=game.GetType("Il2Cpp.UIMapMain").Properties.Single(x=>x.Name=="uiPlayerInfo");if(!p.GetMethod.IsPublic||p.PropertyType.FullName!="Il2Cpp.UIMapMainPlayerInfo")throw new Exception();i.Operand=p.Name;count++;}
 }
 if(count!=9)throw new Exception("unexpected reflection edit count");m.Write("patched/MFrameworkAndroidRewrite.dll");}
 using(var d=ModuleDefinition.ReadModule("DetailedDiagnostics.dll")){
 if(d.Mvid.ToString()!="fd1d6a4a-7f61-4d7a-b612-52a91da9f7fa")throw new Exception();
 var t=d.GetType("DetailedDiagnostics");var w=t.Methods.Single(x=>x.Name=="Write");var il=w.Body.GetILProcessor();var c=w.Body.Instructions;
 var starts=t.Methods.Where(x=>x.HasBody).SelectMany(x=>x.Body.Instructions).Select(i=>i.Operand).OfType<MethodReference>().First(x=>x.FullName=="System.Boolean System.String::StartsWith(System.String)");
 var emit=t.Methods.Single(x=>x.Name=="Emit");var flush=t.Methods.Single(x=>x.Name=="FlushSinks");
 var anchor=c.Single(x=>x.Offset==0x90);var leave=c.Single(x=>x.Offset==0x23f);if(leave.OpCode!=OpCodes.Leave_S)throw new Exception();
 var start=il.Create(OpCodes.Ldarg_1);foreach(var i in c)if(i.Operand==anchor)i.Operand=start;
 Action<Instruction> add=i=>il.InsertBefore(anchor,i);
 // Keep ordinary aggregation for continuous callbacks, immediately persist discrete interaction markers.
 var direct=il.Create(OpCodes.Ldloc_0);
 add(start);add(il.Create(OpCodes.Ldstr,"[W16] body."));add(il.Create(OpCodes.Callvirt,starts));add(il.Create(OpCodes.Brtrue,direct));
 add(il.Create(OpCodes.Ldarg_1));add(il.Create(OpCodes.Ldstr,"[W13] "));add(il.Create(OpCodes.Callvirt,starts));add(il.Create(OpCodes.Brfalse,anchor));
 add(il.Create(OpCodes.Ldarg_1));add(il.Create(OpCodes.Ldstr,"[W13] zoom.frame"));add(il.Create(OpCodes.Callvirt,starts));add(il.Create(OpCodes.Brtrue,anchor));
 add(il.Create(OpCodes.Ldarg_1));add(il.Create(OpCodes.Ldstr,"[W13] zoom.popup"));add(il.Create(OpCodes.Callvirt,starts));add(il.Create(OpCodes.Brtrue,anchor));
 add(direct);add(il.Create(OpCodes.Ldloc_1));add(il.Create(OpCodes.Ldloc_2));add(il.Create(OpCodes.Ldarg_1));add(il.Create(OpCodes.Ldstr,""));add(il.Create(OpCodes.Call,emit));add(il.Create(OpCodes.Call,flush));add(il.Create(OpCodes.Br,leave));
 // Flush the first per-frame marker and W11 trace events only when emitted by the deduplicator.
 var check=c.Single(x=>x.Offset==0x228);add=i=>il.InsertBefore(check,i);
 add(il.Create(OpCodes.Ldarg_1));add(il.Create(OpCodes.Ldstr,"[W1"));add(il.Create(OpCodes.Callvirt,starts));add(il.Create(OpCodes.Brfalse,check));add(il.Create(OpCodes.Call,flush));
 d.Write("patched/DetailedDiagnostics.dll");}
 }
}
