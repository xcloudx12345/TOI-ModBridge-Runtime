namespace GGBH.ModBridge {
 public class Entry {
  static void PublishReport(string path,string data){System.IO.File.WriteAllText(path,data);}
 }
}
