package com.guigugame.modbridge;

import android.util.JsonReader;
import android.util.JsonToken;
import java.io.*;
import java.nio.charset.StandardCharsets;

// Only read project metadata on the panel worker. Never load mod code or expand item tables.
final class ModCache {
    private static final int LIMIT=16*1024*1024;
    final ModDetails data;
    final String status;
    private ModCache(ModDetails data,String status){this.data=data;this.status=status;}

    static ModCache read(File folder,File game,String id){
        ModCache result=new ModCache(null,"missing");
        if(folder==null)return result;
        try{folder=folder.getCanonicalFile();}catch(IOException ex){return new ModCache(null,"invalid");}
        File active=game!=null && id!=null && id.matches("[0-9a-f]{64}")?new File(game,"ModExportData/MB_"+id):null;
        for(File root:new File[]{new File(folder,"payload"),folder,active}){
            if(root==null)continue;
            try{
                File f=find(root==active?new File(game.getCanonicalFile(),"ModExportData/MB_"+id):root,root!=folder);
                if(f==null)continue;
                long size=f.length();
                if(size>LIMIT){result=new ModCache(null,"oversize");continue;}
                byte[] bytes=new byte[(int)size];
                try(DataInputStream in=new DataInputStream(new FileInputStream(f))){
                    in.readFully(bytes);if(in.read()!=-1)throw new IOException();
                }
                byte[] json=new PanelReader43().deobfuscate(bytes);
                try(JsonReader in=new JsonReader(new InputStreamReader(new ByteArrayInputStream(json),StandardCharsets.UTF_8))){
                    ModDetails d=project(in,true);
                    if(d!=null)return new ModCache(d,root==active?"active":"import");
                    result=new ModCache(null,"no_project");
                }
            }catch(IOException|RuntimeException ex){result=new ModCache(null,"invalid");}
        }
        ModDetails saved=ModDetails.read(folder);
        return saved==null?result:new ModCache(saved,"runtime_"+result.status);
    }
    private static File find(File root,boolean nested)throws IOException{
        File file=new File(root,"ModExportData.cache");
        if(file.isFile() && file.getCanonicalFile().equals(file))return file;
        if(!nested)return null;
        File[] dirs=root.listFiles();
        if(dirs==null)return null;
        File match=null;
        for(File dir:dirs){
            if(!dir.isDirectory())continue;
            File candidate=new File(dir,"ModExportData.cache");
            if(candidate.isFile() && candidate.getCanonicalFile().equals(candidate)){
                if(match!=null)return null;
                match=candidate;
            }
        }
        return match;
    }
    private static ModDetails project(JsonReader in,boolean outer)throws IOException{
        String[] fields={"","","","","",""};boolean found=false;
        in.beginObject();
        while(in.hasNext()){
            String key=in.nextName();JsonToken kind=in.peek();
            if(outer && key.equals("projectData") && kind==JsonToken.BEGIN_OBJECT){
                ModDetails nested=project(in,false);
                if(nested!=null)return nested;
                continue;
            }
            int slot;
            switch(key){
                case "name":slot=1;break;
                case "author":slot=2;break;
                case "ver":case "version":slot=3;break;
                case "soleID":slot=4;break;
                case "desc":case "description":slot=5;break;
                default:in.skipValue();continue;
            }
            if(kind!=JsonToken.STRING && kind!=JsonToken.NUMBER){in.skipValue();continue;}
            String value=in.nextString().trim();found=true;
            if(!fields[slot].isEmpty() && (value.isEmpty() || key.equals("description") || key.equals("version")))continue;
            int limit=slot==5?24000:512;
            if(value.length()>limit){
                int cut=limit-1;if(Character.isHighSurrogate(value.charAt(cut-1)))cut--;
                value=value.substring(0,cut)+"…";
            }
            fields[slot]=value;
        }
        in.endObject();
        return found?new ModDetails(fields):null;
    }
}
