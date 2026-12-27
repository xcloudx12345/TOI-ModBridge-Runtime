namespace Il2CppSystem.Collections.Generic {
 public class List<T> {
  readonly System.Collections.Generic.List<T> values=new System.Collections.Generic.List<T>();
  public void Add(T item){values.Add(item);}
  public int Count {get{return values.Count;}}
  public T this[int index]{get{return values[index];}}
 }
}
