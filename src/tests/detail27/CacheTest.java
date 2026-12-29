package com.guigugame.modbridge;
import java.nio.file.*;
import java.io.*;
class CacheTest {
    public static void main(String[] args) throws Exception {
        Path root=Files.createTempDirectory(Paths.get("."),"info-test-");
        String id="b".repeat(64);
        File folder=Files.createDirectories(root.resolve(id)).toFile();
        File game=Files.createDirectory(root.resolve("game")).toFile();
        Path payload=Files.createDirectory(folder.toPath().resolve("payload"));
        Path cache=payload.resolve("ModExportData.cache");
        assert ModCache.read(folder,game,id).status.equals("missing");
        Files.writeString(cache,"{\"projectData\":{\"name\":\"<b>Tru Tiên</b>\",\"desc\":\"短文\",\"author\":\"M\",\"soleID\":\"AB\",\"ver\":\"v1\"},\"items\":[1]}");
        ModDetails d=ModCache.read(folder,game,id).data;
        assert d!=null && d.name.equals("Tru Tiên") && d.description.equals("短文") && d.author.equals("M") && d.code.equals("AB") && d.version.equals("v1");
        Files.writeString(cache,"{\"projectData\":{\"desc\":null,\"description\":\"A<br>B\",\"version\":2}}");
        d=ModCache.read(folder,game,id).data;
        assert d.description.equals("A\nB") && d.version.equals("2");
        Files.writeString(cache,"{\"name\":\"Root\",\"desc\":\"\"}");
        assert ModCache.read(folder,game,id).data.description.isEmpty();
        Files.writeString(cache,"{\"items\":[]}");assert ModCache.read(folder,game,id).data==null;
        Files.writeString(cache,"{\"projectData\":{\"desc\":\"unfinished");assert ModCache.read(folder,game,id).status.equals("invalid");
        try(RandomAccessFile file=new RandomAccessFile(cache.toFile(),"rw")){file.setLength(16777217);}
        assert ModCache.read(folder,game,id).status.equals("oversize");
        Path old=folder.toPath().resolve("project-v1.txt");Files.writeString(old,"Ink1\nOld\nAuthor\n1\nAB\nFrom game");
        assert ModCache.read(folder,game,id).data.description.equals("From game");
        Path active=Files.createDirectories(game.toPath().resolve("ModExportData/MB_"+id));
        Files.writeString(active.resolve("ModExportData.cache"),"{\"projectData\":{\"description\":\"Active\"}}");
        assert ModCache.read(folder,game,id).data.description.equals("Active");
        Files.writeString(cache,"{\"projectData\":{\"desc\":\"Imported\"}}");
        assert ModCache.read(folder,game,id).data.description.equals("Imported");
        Files.delete(cache);Files.writeString(Files.createDirectory(payload.resolve("nested")).resolve("ModExportData.cache"),"{\"desc\":\"Nested\"}");
        assert ModCache.read(folder,game,id).data.description.equals("Nested");
        System.out.println("PASS cache priority, disabled mod, short/empty descriptions, aliases, damaged and large files, nested and fallback paths");
    }
}
