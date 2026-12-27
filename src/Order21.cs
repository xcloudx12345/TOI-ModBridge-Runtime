using System;
using System.IO;
using System.Collections.Generic;

// Runs on the original list of folder names. A saved plan is never a source
// of paths, enabled flags, or mod identities. The host dependency pass follows.
internal static class Order21 {
    static string[] Read(){
        string root=Environment.GetEnvironmentVariable("GGBH_RUNTIME_ROOT");
        if(String.IsNullOrEmpty(root) || !root.StartsWith("/",StringComparison.Ordinal))return null;
        var parent=new DirectoryInfo(root).Parent;
        if(parent==null)return null;
        var file=new FileInfo(Path.Combine(parent.FullName,"load-order-v1.txt"));
        if(!file.Exists || file.Length>2048*67 || (file.Attributes & FileAttributes.ReparsePoint)!=0)return null;
        var lines=File.ReadAllLines(file.FullName);
        if(lines.Length>2048)return null;
        var ids=new HashSet<string>();
        foreach(var line in lines){
            if(line.Length!=66 || (line[0]!='F' && line[0]!='M') || line[1]!=' ' || !ids.Add(line.Substring(2)))return null;
            for(int j=2;j<66;j++)if("0123456789abcdef".IndexOf(line[j])<0)return null;
        }
        return lines;
    }
    static int Group(string folder,string path){
        string dir=Path.Combine(path,"ModCode","dll");
        if(folder=="MB_ebea1752ff7839999ec6f1f564dbcbd8733f90fdf161bd336a528bef75e8855e" || File.Exists(Path.Combine(dir,"Fatury.dll")))return 0;
        if(folder=="MB_8e92fbb4f08faff0b3376e04f868291728fa00343501eb8dad0e85bfdb6866a1" || File.Exists(Path.Combine(dir,"MOD_B98Qea.dll")))return 1;
        if(File.Exists(Path.Combine(dir,"MOD_ModExt.dll")) || File.Exists(Path.Combine(dir,"MOD_Tc85Yz.dll")))return 2;
        if(folder=="MB_6082dfb3ef6e37a497369ccb8b608394eaca2a37334870d338f0d96bdc9c0afd")return 4;
        return 3;
    }
    internal static bool Arrange(List<string> names,Dictionary<string,string> roots){
        string[] lines=null;
        try{lines=Read();}catch(IOException){}catch(UnauthorizedAccessException){}
        var rank=new Dictionary<string,int>();
        if(lines!=null)for(int i=0;i<lines.Length;i++)rank.Add(String.Format("MB_{0}",lines[i].Substring(2)),i);
        int[] scores=new int[names.Count];string[] result=names.ToArray();bool active=false;
        for(int i=0;i<names.Count;i++){
            string name=names[i];int group=Group(name,roots[name]);int index;
            bool known=rank.TryGetValue(name,out index);
            bool framework=group<3 || (known && lines[index][0]=='F');
            active|=known || framework || group==4;
            // Sort within each group by saved position. Keep the incoming
            // relative order for unranked siblings of the same priority.
            int pos=known?1+index:(group==0?0:3000+group);
            scores[i]=((framework?0:5000)+pos)*4096+i;
        }
        if(!active)return false;
        Array.Sort(scores,result);names.Clear();names.AddRange(result);return true;
    }
}
