package com.guigugame.modbridge;
import java.nio.file.*;
import java.io.*;
import android.content.Context;
class ModuleTest {
    static Context c=new Context();
    static void bad(byte[] b)throws Exception{
        try {RuntimeModule.install(c,new ByteArrayInputStream(b));throw new AssertionError();}catch(IOException|java.security.SignatureException expected){}
    }
    public static void main(String[] args)throws Exception{
        byte[] b=Files.readAllBytes(Paths.get("TOI_v17.toirt"));V11Trace.game(c);File dir=RuntimeModule.root(c);RuntimeModule.remove(dir);
        assert !RuntimeModule.game(c);bad(new byte[5]);
        assert RuntimeModule.install(c,new ByteArrayInputStream(b))==17;
        for(int k:new int[]{30,java.nio.ByteBuffer.wrap(b).getInt()+5,b.length-50}){b[k]^=1;bad(b);b[k]^=1;}
        assert RuntimeModule.pkg(dir).isFile();assert !new File(dir,"runtime").exists();
        File prep=RuntimeModule.preparation(c);assert prep!=null&&V11Trace.prepared(prep)&&!new File(prep,"BridgeRuntime.dll").exists();
        assert RuntimeModule.game(c);RuntimeModule.ready(c);
        File live=new File(dir,"runtime");assert V11Trace.cached(live);
        File item=new File(live,"MobileMusiRuntime.dll");byte[] raw=Files.readAllBytes(item.toPath());raw[0]^=1;Files.write(item.toPath(),raw);
        assert RuntimeModule.game(c)&&V11Trace.cached(live);RuntimeModule.ready(c);
        assert RuntimeModule.game(c);assert !RuntimeModule.game(c);assert !RuntimeModule.pkg(dir).exists();
        assert RuntimeModule.install(c,new ByteArrayInputStream(b))==17;
        try(RandomAccessFile f=new RandomAccessFile(RuntimeModule.pkg(dir),"rw")){f.setLength(b.length-100);}
        assert !RuntimeModule.game(c);assert !RuntimeModule.pkg(dir).exists();
        RuntimeModule.install(c,new ByteArrayInputStream(b));RuntimeModule.reset(c);assert !RuntimeModule.game(c);
        try(FileInputStream in=new FileInputStream("test-update.toirt")){assert RuntimeModule.install(c,in)==18;}
        File newer=RuntimeModule.preparation(c);assert newer!=null&&!prep.equals(newer);
        String config="BundlePreparation.runtimeconfig.json";
        assert new File(newer,config).length()==new File(prep,config).length()+2;
        assert RuntimeModule.game(c);RuntimeModule.ready(c);
        assert new File(newer,config).length()==new File(live,config).length();
        assert RuntimeModule.matches(new File(live,".payload-sha256"),newer.getName());
        File extra=new File(live,"extra.dll");assert extra.createNewFile();assert RuntimeModule.game(c)&&!extra.exists();RuntimeModule.ready(c);
        RuntimeModule.reset(c);assert !RuntimeModule.game(c);
        System.out.println("PASS independent update changes both game and preparation files, cleans unknown DLLs");
        System.out.println("PASS module signature, modified header/payload, staging, preparation, cache repair, interrupted boot, truncated file, reset");
    }
}
