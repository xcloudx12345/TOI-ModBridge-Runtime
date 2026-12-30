using System;
using System.IO;
using System.Linq;
using System.Reflection;
using AssetsTools.NET;
using AssetsTools.NET.Extra;
class Test {
    static void Scan(string name, string dump) {
        var manager = new AssetsManager();
        try {
            var bundle = manager.LoadBundleFile(name, true);
            for (int i=0; i<bundle.file.BlockAndDirInfo.DirectoryInfos.Count; ++i) {
                if (!bundle.file.IsAssetsFile(i)) continue;
                var file = manager.LoadAssetsFileFromBundle(bundle,i,false);
                foreach(var info in file.file.GetAssetsOfType(AssetClassID.Texture2D)) {
                    var t=manager.GetBaseField(file,info);
                    if (dump!=null) {
                        var data=t["image data"].AsByteArray;
                        var stream=t["m_StreamData"];
                        if(data.Length==0) {
                            long offset, length;
                            bundle.file.GetFileRange(bundle.file.GetFileIndex(stream["path"].AsString.Substring(stream["path"].AsString.LastIndexOf((char)47)+1)),out offset,out length);
                            bundle.file.DataReader.Position=offset+(long)stream["offset"].AsULong;
                            data=bundle.file.DataReader.ReadBytes((int)stream["size"].AsUInt);
                        }
                        if (data.Length!=t["m_CompleteImageSize"].AsInt) throw new InvalidDataException("Incomplete texture");
                        File.WriteAllBytes(Path.Combine(dump,info.PathId.ToString()),data);
                    }
                    Console.WriteLine(string.Join("\t",name,info.PathId,t["m_Name"].AsString,t["m_TextureFormat"].AsInt,t["m_Width"].AsInt,t["m_Height"].AsInt,t["m_MipCount"].AsInt,t["image data"].AsByteArray.Length,t["m_StreamData"]["size"].AsUInt));
                }
            }
        } finally {manager.UnloadAll(true);}
    }
    static int Main(string[] args) {
        var method=args[0]=="scan"?null:Assembly.LoadFrom(args[0]).GetType("GGBH.ModBridge.BundleConversion").GetMethod("Convert",BindingFlags.Static|BindingFlags.Public|BindingFlags.NonPublic);
        int count=0, failures=0;
        foreach(string name in Directory.GetFiles(args[1],"*",SearchOption.AllDirectories)) {
            try {
                if(method==null) Scan(name,args.Length>2 ? args[2] : null);
                else method.Invoke(null,new object[]{name,Path.Combine(args[2],name.Substring(args[1].Length+1))});
                count++;
            } catch(Exception e) {Console.WriteLine(name);Console.WriteLine(e.InnerException??e);failures++;}
        }
        Console.WriteLine("Passed {0}, failed {1}",count,failures);
        return failures==0?0:1;
    }
}
