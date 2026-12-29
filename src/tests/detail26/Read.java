package com.guigugame.modbridge;
import java.io.*;
import java.nio.file.*;
class Read {
    public static void main(String[] args)throws Exception {
        File folder=new File("modbridge/repository/"+"a".repeat(64));
        ModDetails d=ModDetails.read(folder);
        assert d!=null && d.name.equals("Tru Tiên") && d.author.equals("Đạo Hữu") && d.version.equals("1.2") && d.code.equals("FMQkR0");
        assert d.description.equals("Chương 一\n2 < 3\n\nKết"):d.description;
        Path f=new File(folder,"project-v1.txt").toPath();
        Files.copy(Paths.get("empty.txt"),f,StandardCopyOption.REPLACE_EXISTING);
        assert ModDetails.read(folder).description.isEmpty();
        Files.write(f,new byte[131073]);assert ModDetails.read(folder)==null;
        Files.writeString(f,"incomplete");assert ModDetails.read(folder)==null;
        Files.delete(f);assert ModDetails.read(folder)==null;
        System.out.println("PASS mod details, Unicode, rich text, multiline, empty, invalid, oversized and missing metadata");
    }
}
