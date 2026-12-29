package com.guigugame.modbridge;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

final class ModDetails {
    final String name,author,version,code,description;
    private static final Pattern TAG=Pattern.compile("(?i)</?(?:color|size|b|i|u|s|font|align|link|mark|sprite|material|voffset|alpha|sub|sup|url)(?:[= ][^<>]{0,256})? */?>");
    private static String clean(String s){
        String plain=s.replace("\r\n","\n").replace('\r','\n').replaceAll("(?i)<br */?>","\n");
        return TAG.matcher(plain).replaceAll("").replaceAll("[ \t]+"," ").replaceAll("\n{3,}","\n\n").trim();
    }
    ModDetails(String[] fields){
        name=clean(fields[1]);author=clean(fields[2]);version=clean(fields[3]);
        code=clean(fields[4]);description=clean(fields[5]);
    }
    static ModDetails read(File dir){
        if(dir==null)return null;
        File f=new File(dir,"project-v1.txt");long size=f.length();
        if(size<9 || size>131072)return null;
        try(DataInputStream in=new DataInputStream(new FileInputStream(f))){
            byte[] bytes=new byte[(int)size];in.readFully(bytes);
            if(in.read()!=-1)return null;
            String[] fields=new String(bytes,StandardCharsets.UTF_8).split("\n",6);
            return fields.length==6 && fields[0].equals("Ink1")?new ModDetails(fields):null;
        }catch(IOException ex){return null;}
    }
}
