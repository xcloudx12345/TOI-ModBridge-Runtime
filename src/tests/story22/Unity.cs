namespace UnityEngine {
 public class Object {public static void DontDestroyOnLoad(Object obj) {} public static void Destroy(Object obj) {}}
 public class Component:Object {public GameObject gameObject {get;set;}}
 public class Behaviour:Component {public bool enabled {get;set;}}
 public class MonoBehaviour:Behaviour {public MonoBehaviour(System.IntPtr p){enabled=true;}}
 public static class Time {public static float realtimeSinceStartup {get;set;}}
 public class GameObject:Object {
  public static object last;
  public GameObject(string name){}
  public T AddComponent<T>() {last=System.Activator.CreateInstance(typeof(T),new object[]{System.IntPtr.Zero});return (T)last;}
 }
}
