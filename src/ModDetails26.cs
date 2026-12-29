using System;
using System.IO;
using Il2Cpp;

// A short, local record next to entry.json, never inside the exported payload.
internal static class ModDetails26 {
    static string Clip(string value,int limit){
        if(value==null)return "";
        if(value.Length<=limit)return value;
        int n=limit-1;
        if(Char.IsHighSurrogate(value[n-1]))n--;
        return String.Format("{0}…",value.Substring(0,n));
    }
    static string Line(string value){return Clip(value,512).Replace('\r',' ').Replace('\n',' ').Trim();}
    public static void Capture(string source,ModExportData.Data data,string error){
        try {
            if(!String.IsNullOrEmpty(error) || ReferenceEquals(data,null) || new FileInfo(source).Name!="ModExportData.cache")return;
            string folder=new FileInfo(source).Directory.Name;
            if(folder==null || folder.Length!=67 || !folder.StartsWith("MB_",StringComparison.Ordinal))return;
            for(int i=3;i<folder.Length;i++)if("0123456789abcdef".IndexOf(folder[i])<0)return;
            string root=Environment.GetEnvironmentVariable("GGBH_RUNTIME_ROOT");
            if(String.IsNullOrEmpty(root) || !root.StartsWith("/",StringComparison.Ordinal))return;
            var parent=new DirectoryInfo(root).Parent;
            if(parent==null)return;
            string dir=Path.Combine(parent.FullName,"repository",folder.Substring(3));
            if(!Directory.Exists(dir) || (File.GetAttributes(dir)&FileAttributes.ReparsePoint)!=0)return;
            var p=data.projectData;
            if(ReferenceEquals(p,null))return;
            string text=String.Join("\n",new string[]{"Ink1",Line(p.name),Line(p.author),Line(p.ver),Line(p.soleID),Clip(p.desc,24000)});
            string file=Path.Combine(dir,"project-v1.txt");
            if(File.Exists(file) && new FileInfo(file).Length<=131072 && File.ReadAllText(file)==text)return;
            string temp=Path.Combine(dir,Path.GetRandomFileName());
            try {File.WriteAllText(temp,text);File.Move(temp,file,true);}
            finally {if(File.Exists(temp))File.Delete(temp);}
        }catch(Exception){ /* Optional display data must never interrupt game loading. */ }
    }
}
