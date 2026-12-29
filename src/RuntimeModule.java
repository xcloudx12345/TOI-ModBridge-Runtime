package com.guigugame.modbridge;
import android.content.Context;
import java.io.*;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;
import java.util.zip.*;

public final class RuntimeModule {
    static final long LIMIT=64L<<20;
    static final String TARGET="TOI17/1 1.1.549 arm64-v8a f7c9e6fad9d47918eeadfebed6c1aa57ad92067843b945eccc4e7ff8711e9666 39e2afd8c55ae76f9c05f899a4f4aab3f9758d1b6676b957b82cc57150c00f55";
    static String booting;
    static File root(Context ctx){return new File(ctx.getFilesDir(),"modbridge");}
    static File pkg(File dir){return new File(dir,"selected.toirt");}
    static void require(boolean b,String error)throws IOException{if(!b)throw new IOException(error);}
    static void mkdir(File f)throws IOException{require(f.isDirectory()||f.mkdirs()||f.isDirectory(),"mkdir");}
    static void remove(File f)throws IOException{
        if(!f.exists())return;
        if(f.isDirectory()&&f.getCanonicalFile().equals(new File(f.getParentFile().getCanonicalFile(),f.getName()))){
            File[] children=f.listFiles();require(children!=null,"list");for(File child:children)remove(child);
        }
        require(f.delete(),"delete");
    }
    static void save(File f,String s)throws IOException{
        File temp=new File(f+".part");
        try(FileOutputStream out=new FileOutputStream(temp)){out.write(s.getBytes(StandardCharsets.UTF_8));out.getFD().sync();}
        require(temp.renameTo(f),"write marker");
    }
    static boolean matches(File f,String s)throws IOException{
        if(!f.isFile()||f.length()!=s.length())return false;
        try(DataInputStream d=new DataInputStream(new FileInputStream(f))){byte[] b=new byte[s.length()];d.readFully(b);return s.equals(new String(b,StandardCharsets.UTF_8));}
    }
    static byte[] unhex(String s)throws IOException{
        require(s.matches("[a-f0-9]+")&&s.length()%2==0,"hex");byte[] b=new byte[s.length()/2];
        for(int i=0;i<b.length;i++)b[i]=(byte)Integer.parseInt(s.substring(2*i,2*i+2),16);return b;
    }
    static long copy(InputStream in,OutputStream out,long limit,MessageDigest md)throws IOException{
        byte[] buf=new byte[65536];int n;long size=0;
        while((n=in.read(buf))!=-1){size+=n;require(size<=limit,"size");if(out!=null)out.write(buf,0,n);if(md!=null)md.update(buf,0,n);}return size;
    }
    static class Index {
        final Map<String,String[]> entries=new LinkedHashMap<>();final String id;final int rev;final int offset;
        Index(FileInputStream input)throws Exception{
            DataInputStream in=new DataInputStream(input);int len=in.readInt();require(len>0&&len<=262144,"header");offset=4+len+384;
            byte[] manifest=new byte[len],signature=new byte[384];in.readFully(manifest);in.readFully(signature);
            Signature verifier=Signature.getInstance("SHA256withRSA");
            verifier.initVerify(KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(unhex(ModuleKey.DER))));
            verifier.update(manifest);require(verifier.verify(signature),"signature");
            String[] lines=new String(manifest,StandardCharsets.UTF_8).split("\n");
            require(lines.length>=4&&lines.length<=1027&&TARGET.equals(lines[0]),"target");
            rev=Integer.parseInt(lines[1]);id=lines[2];require(rev>=17&&id.matches("[a-f0-9]{64}"),"version");
            long total=0;
            for(int i=3;i<lines.length;i++){
                String[] row=lines[i].split(" ");require(row.length==3&&row[0].matches("[a-f0-9]{64}"),"entry");
                String path=row[2];require(path.matches("[A-Za-z0-9._/+-]+")&&!path.equals("enabled")&&!path.equals(".payload-sha256"),"path");
                for(String part:path.split("/",-1))require(part.length()>0&&!part.equals(".")&&!part.equals(".."),"path");
                long size=Long.parseLong(row[1]);require(size>=0&&size<=(192L<<20)-total,"expanded size");total+=size;
                require(entries.put(path,row)==null,"duplicate");
            }
            for(String[] file:Payload.FILES)require(entries.containsKey(file[0]),"missing component");
        }
        boolean prepFile(String name){return name.startsWith("dotnet/")||name.equals("BundlePreparation.dll")||name.equals("BundlePreparation.runtimeconfig.json")||name.equals("AssetsTools.NET.dll");}
        void verify(FileInputStream in)throws Exception{
            MessageDigest md=MessageDigest.getInstance("SHA-256");copy(in,null,LIMIT,md);
            require(MessageDigest.isEqual(md.digest(),unhex(id)),"payload hash");in.getChannel().position(offset);
        }
        void extract(FileInputStream in,File dir,boolean prep)throws Exception{
            Set<String> seen=new HashSet<>();mkdir(dir);MessageDigest md=MessageDigest.getInstance("SHA-256");
            try(ZipInputStream z=new ZipInputStream(new BufferedInputStream(in))){ZipEntry e;
                while((e=z.getNextEntry())!=null){
                    if(e.isDirectory()){require(z.read()==-1,"directory");continue;}
                    String n=e.getName();String[] row=entries.get(n);require(row!=null&&seen.add(n),"unexpected entry");
                    File f=new File(dir,n);boolean write=!prep||prepFile(n);if(write)mkdir(f.getParentFile());
                    long size=Long.parseLong(row[1]);md.reset();
                    try(OutputStream out=write?new FileOutputStream(f):null){require(copy(z,out,size,md)==size,"length");}
                    require(MessageDigest.isEqual(md.digest(),unhex(row[0])),"component hash");
                }
            }
            require(seen.size()==entries.size(),"incomplete");
            save(new File(dir,".payload-sha256"),id);if(!prep)save(new File(dir,"enabled"),"1");
        }
        boolean knownFiles(File dir,String prefix,boolean prep){
            File[] children=dir.listFiles();if(children==null)return false;
            for(File f:children){String name=prefix+f.getName();
                if(name.equals(".payload-sha256")||(!prep&&name.equals("enabled")))continue;
                if(f.isDirectory()){
                    boolean known=false;for(String path:entries.keySet())if(path.startsWith(name+"/")){known=true;break;}
                    if(!known||!knownFiles(f,name+"/",prep))return false;
                }else if(!entries.containsKey(name)||(prep&&!prepFile(name)))return false;
            }
            return true;
        }
        boolean valid(File dir,boolean prep)throws Exception{
            if(!matches(new File(dir,".payload-sha256"),id)||!knownFiles(dir,"",prep))return false;
            for(String[] row:entries.values()){
                if(prep&&!prepFile(row[2]))continue;
                File f=new File(dir,row[2]);if(!f.isFile()||f.length()!=Long.parseLong(row[1])||!row[0].equals(V11Trace.digest(f)))return false;
            }
            return true;
        }
    }
    static synchronized int install(Context ctx,InputStream stream)throws Exception{
        File dir=root(ctx);mkdir(dir);File temp=File.createTempFile("incoming-",".part",dir);
        try{
            try(FileOutputStream out=new FileOutputStream(temp)){copy(stream,out,LIMIT+262532,null);out.getFD().sync();}
            try(FileInputStream in=new FileInputStream(temp)){
                Index idx=new Index(in);idx.verify(in);
                File check=new File(dir,"module-check");remove(check);
                try{idx.extract(in,check,false);}finally{remove(check);}
                try(RandomAccessFile l=new RandomAccessFile(new File(dir,"module.lock"),"rw");FileLock lock=l.getChannel().lock()){
                    require(temp.renameTo(pkg(dir)),"publish");
                }
                V11Trace.event("module.selected v="+idx.rev+" sha="+idx.id);return idx.rev;
            }
        }finally{temp.delete();}
    }
    static synchronized void reset(Context ctx)throws Exception{
        File dir=root(ctx);mkdir(dir);
        try(RandomAccessFile l=new RandomAccessFile(new File(dir,"module.lock"),"rw");FileLock lock=l.getChannel().lock()){
            remove(pkg(dir));remove(new File(dir,"module.starting"));V11Trace.event("module.reset");
        }
    }
    static String status(Context ctx){
        File f=pkg(root(ctx));if(!f.isFile())return "Bản tích hợp · v27";
        try(FileInputStream in=new FileInputStream(f)){Index i=new Index(in);return "Gói v"+i.rev+" · "+i.id.substring(0,8);}
        catch(Exception e){return "Gói không hợp lệ";}
    }
    static synchronized File select(Context ctx,boolean prep){
        File dir=root(ctx),file=pkg(dir);if(!file.isFile())return null;
        File guard=new File(dir,"module.starting");
        try(RandomAccessFile l=new RandomAccessFile(new File(dir,"module.lock"),"rw");FileLock lock=l.getChannel().lock()){
            if(!file.isFile())return null;
            try(FileInputStream in=new FileInputStream(file)){
                Index idx=new Index(in);
                if(!prep&&matches(guard,idx.id))throw new IOException("unfinished bootstrap");
                idx.verify(in);
                File base=prep?new File(dir,"preparation-runtime"):dir;mkdir(base);
                File live=new File(base,prep?idx.id:"runtime"),temp=new File(base,"module.pending"),prev=new File(base,"module.previous");
                remove(temp);if(!live.exists()&&prev.exists())require(prev.renameTo(live),"recover");
                if(!idx.valid(live,prep)){
                    V11Trace.event("module.extract prep="+prep);idx.extract(in,temp,prep);
                    remove(prev);if(live.exists())require(live.renameTo(prev),"snapshot");
                    if(!temp.renameTo(live)){if(prev.exists())require(prev.renameTo(live),"recover");throw new IOException("commit");}
                }
                if(prev.exists()){try{remove(prev);}catch(IOException err){V11Trace.report("MODULE_CLEAN",err);}}
                if(!prep){save(new File(live,"enabled"),"1");save(guard,idx.id);booting=idx.id;}
                V11Trace.event("module.active v="+idx.rev+" prep="+prep+" runtime="+idx.id);return live;
            }catch(Exception ex){
                V11Trace.report("MODULE_FALLBACK",ex);remove(file);remove(guard);
                if(!prep)remove(new File(dir,"runtime/.payload-sha256"));
                return null;
            }
        }catch(Exception ex){V11Trace.report("MODULE_IO",ex);return null;}
    }
    public static boolean game(Context ctx){boolean use=select(ctx,false)!=null;if(!use)V11Trace.event("module.builtin runtime="+Payload.ID);return use;}
    public static File preparation(Context ctx){return select(ctx,true);}
    public static synchronized void ready(Context ctx){
        if(booting==null)return;
        try{File dir=root(ctx);File guard=new File(dir,"module.starting");if(matches(guard,booting))remove(guard);booting=null;V11Trace.event("module.bootstrap.ok");}
        catch(Exception ex){V11Trace.report("MODULE_MARK",ex);}
    }
}
