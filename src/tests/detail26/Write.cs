using System;
using System.IO;
using System.Reflection;
using Il2Cpp;
class Write {
    static void Main(){
        string root=Path.GetFullPath("modbridge"),id=new string('a',64);
        string folder=Path.Combine(root,"repository",id),path="/game/ModExportData/MB_"+id+"/ModExportData.cache";
        Directory.CreateDirectory(folder);
        Environment.SetEnvironmentVariable("GGBH_RUNTIME_ROOT",root+"/runtime");
        var assembly=Assembly.LoadFrom(Path.GetFullPath("ManagedStudyCompat.dll"));
        var t=assembly.GetType("ModDetails26");
        if(t==null)throw new Exception("No project metadata exported by runtime");
        var capture=t.GetMethod("Capture");
        var p=new ModProject.ProjectData {name="<color=red>Tru Tiên</color>",ver="1.2",author="Đạo\nHữu",desc="<size=20>Chương 一</size><br>2 < 3\r\n\r\nKết",soleID="FMQkR0"};
        var data=new ModExportData.Data{projectData=p};
        Action<string,string> write=(source,error)=>capture.Invoke(null,new object[]{source,data,error});
        write(path,"failed");write(path+".bak",null);write(path.Replace("MB_","xy_"),null);
        if(Directory.GetFiles(folder).Length!=0)throw new Exception("Invalid result saved");
        write(path,null);p.desc="";write(path,"");
        File.Copy(Path.Combine(folder,"project-v1.txt"),"empty.txt");
        p.desc="<size=20>Chương 一</size><br>2 < 3\r\n\r\nKết";write(path,"");
        Console.WriteLine("PASS runtime exports only successful mod metadata and replaces old records");
    }
}
