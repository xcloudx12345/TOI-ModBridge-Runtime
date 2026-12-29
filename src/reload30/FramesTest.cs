using System;
using System.Reflection;
class FramesTest {
 static Assembly asm=Assembly.LoadFrom("frames.dll");
 static Type frames=asm.GetType("Frames"), gate=asm.GetType("Reload30");
 static object Call(string name,params object[] args){return gate==null?0:gate.GetMethod(name).Invoke(null,args);}
 static void Frame(bool live){
  foreach(string n in new[]{"Update","LateUpdate","BeforeRender","AfterRender"}){
   var field=frames.GetField("Calls");field.SetValue(null,0);frames.GetMethod(n).Invoke(null,null);
   if((int)field.GetValue(null)!=(live?1:0))throw new Exception(n+" unexpected engine access count="+field.GetValue(null)+" live="+live);
  }
 }
 static void Main(){
  Frame(true);
  for(int i=0;i<100;i++){
   Call("Destroy");Frame(false);Frame(false);
   var old=Call("BeginInit");Frame(false);Call("Destroy");Call("EndInit",old);Frame(false);
   var next=Call("BeginInit");Frame(false);Call("EndInit",next);Frame(true);
  }
  Console.WriteLine("PASS 100 reload cycles, stale init, frame and camera callbacks");
 }
}
