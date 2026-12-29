package com.guigugame.modbridge;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
// Serialize our own project only, with the same metadata format as the Ink panel.
class Export {
    static byte[] format(String name)throws Exception{
        Field f=PanelReader43.class.getDeclaredField(name);f.setAccessible(true);return (byte[])f.get(null);
    }
    public static void main(String[] args)throws Exception{
        byte[] json=Files.readAllBytes(Paths.get(args[0])),header=format("OBF_PREFIX"),offsets=format("OBF_KEY");
        byte[] data=Arrays.copyOf(header,header.length+json.length);
        for(int i=0;i<json.length;i++)data[header.length+i]=(byte)(json[i]+offsets[i%offsets.length]);
        if(!Arrays.equals(json,new PanelReader43().deobfuscate(data)))throw new IllegalStateException();
        Files.write(Paths.get(args[1]),data);
    }
}
