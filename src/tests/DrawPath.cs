using System;using System.Linq;using Mono.Cecil;using Mono.Cecil.Cil;
class DrawPath {
 // Follow the non-null mesh through the shipped IL, up to the boundary with the game engine.
 static string[] Follow(MethodDefinition method,TypeDefinition graphics,params string[] args){
 var code=method.Body.Instructions;var call=code.Single(i=>i.OpCode==OpCodes.Call&&((MethodReference)i.Operand).DeclaringType.FullName==graphics.FullName);var target=(MethodReference)call.Operand;
 var slots=new string[target.Parameters.Count];var p=call.Previous;
 for(int i=slots.Length-1;i>=0;i--,p=p.Previous){switch(p.OpCode.Code){
 case Code.Ldarg_0:slots[i]=args[0];break;case Code.Ldarg_1:slots[i]=args[1];break;case Code.Ldarg_2:slots[i]=args[2];break;
 case Code.Ldc_I4_M1:slots[i]="-1";break;case Code.Ldarga_S:slots[i]="&"+args[((ParameterDefinition)p.Operand).Index];break;default:throw new Exception(p.ToString());}}
 var def=graphics.Methods.Single(x=>x.FullName==target.FullName);
 if(def.Name=="Internal_DrawMeshNow2_Injected")return slots;
 return Follow(def,graphics,slots);}
 static void Main(){using(var core=ModuleDefinition.ReadModule("testroot/interop/UnityEngine.CoreModule.dll")){
 foreach(bool b in new[]{true,false})using(var lib=ModuleDefinition.ReadModule(b?"testroot/BridgeRuntime.dll":"testroot/MobileMusiRuntime.dll")){
 var m=lib.GetType(b?"GGBH.ModBridge.FrameworkUnityApi":"MobileUnityV4").Methods.Single(x=>x.Name==(b?"DrawMeshNow":"DrawMesh"));
 foreach(var index in new[]{"0","7","-1"}){var result=Follow(m,core.GetType("UnityEngine.Graphics"),"mesh","matrix",index);if(!result.SequenceEqual(new[]{"mesh",b?"-1":index,"&matrix"}))throw new Exception();Console.WriteLine("PASS "+m.Name+" -> "+string.Join(", ",result));if(b)break;}}}}
}
