using System;
using System.IO;

// Only these two exact system paths can stand in for one another.
// All package components below them are still checked on each access.
internal sealed class OverlayLink20 : IOException {
    public OverlayLink20(string part) : base(String.Format("Writable package file contains a linked path [W20] component={0}",part)) {}
}
internal static class Portable20 {
    internal static bool SystemAlias(string path,string target) {
        return (path=="/data/data" && target=="/data/user/0") ||
               (path=="/data/user/0" && target=="/data/data");
    }
    internal static void Check(string full) {
        // Map passes absolute paths already resolved by Path.GetFullPath.
        // Attributes uses lstat on Unix, including for a dangling symlink.
        for(int i=1;i<=full.Length;i++) {
            if(i!=full.Length && full[i]!='/') continue;
            string part=full.Substring(0,i);
            var info=new FileInfo(part);
            FileAttributes attrs=info.Attributes;
            if((int)attrs==-1) return;
            if((attrs & FileAttributes.ReparsePoint)==0) continue;
            if(part=="/data/data" || part=="/data/user/0") {
                var target=Directory.ResolveLinkTarget(part,false);
                if(target!=null && SystemAlias(part,target.FullName) &&
                   (File.GetAttributes(target.FullName) & (FileAttributes.Directory|FileAttributes.ReparsePoint))==FileAttributes.Directory) continue;
            }
            throw new OverlayLink20(part);
        }
    }
    internal static void Storage(string data,string removed) {
        Check(data);
        Check(removed);
    }
    // Use a private copy or deletion marker only after validating both paths.
    // With neither present the private tree is never used to open a file.
    static bool HasOverlay(string data,string removed) {
        if(!File.Exists(data) && !File.Exists(removed)) return false;
        Storage(data,removed);
        return true;
    }
    // These are absolute Android paths with a nonempty leaf.
    static string Parent(string path) { return path.Substring(0,path.LastIndexOf('/')); }
    static string Leaf(string path) { return path.Substring(path.LastIndexOf('/')+1); }
    internal static string Select(string input,string data,string removed) {
        if(HasOverlay(data,removed)) return data;
        string source=Path.GetFullPath(input);
        if(source.IndexOf("/ModAssets/Fatury/Sounds/BG/",StringComparison.Ordinal)<0 ||
           !(source.EndsWith(".wav",StringComparison.OrdinalIgnoreCase) || source.EndsWith(".mp3",StringComparison.OrdinalIgnoreCase)) ||
           File.Exists(source)) return source;
        string dir=Parent(source),name=Leaf(source),match=null;
        if(!Directory.Exists(dir)) return source;
        // Only a unique case variant in the same directory qualifies.
        try {
            foreach(string item in Directory.EnumerateFiles(dir)) {
                if(!Leaf(item).Equals(name,StringComparison.OrdinalIgnoreCase)) continue;
                if(match!=null) return source;
                match=item;
            }
        } catch(UnauthorizedAccessException) { return source; }
          catch(IOException) { return source; }
        if(match==null) return source;
        Check(match);
        string leaf=Leaf(match);
        string copy=Path.Combine(Parent(data),leaf);
        string marker=Path.Combine(Parent(removed),leaf);
        return HasOverlay(copy,marker) ? copy : match;
    }
    internal static string Fallback(string input,Exception error,bool probe) {
        if(!(error is OverlayLink20)) return input;
        if(probe) return null;
        throw error;
    }
}
