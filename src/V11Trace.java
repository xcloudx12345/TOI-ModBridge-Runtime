package com.guigugame.modbridge;
import android.content.Context;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class V11Trace {
    private static volatile File log;
    private static volatile String stage="start";
    private static long start;
    private static final ThreadLocal<String> mod=new ThreadLocal<>();
    private V11Trace() {}
    public static void game(Context ctx){ init(ctx,"game"); }
    public static void manager(Context ctx){ init(ctx,"manager"); }
    private static synchronized void init(Context ctx, String role){
        if(log!=null)return;
        try {
            File root=ctx.getExternalFilesDir(null);
            if(root==null) root=ctx.getFilesDir();
            File dir=new File(root,"ModBridge");
            if(!dir.isDirectory() && !dir.mkdirs() && !dir.isDirectory())return;
            start=System.nanoTime();log=new File(dir,"v11-"+role+".log");
            event("session version=1.1.549 unity=2022.3.62f2c1 meta=31 android="+android.os.Build.VERSION.SDK_INT+" abi="+android.os.Build.SUPPORTED_ABIS[0]+" builtin="+Payload.ID);
            final Thread.UncaughtExceptionHandler old=Thread.getDefaultUncaughtExceptionHandler();
            if(old!=null)Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler(){
                public void uncaughtException(Thread th,Throwable error){
                    try{report("UNCAUGHT",error);}finally{old.uncaughtException(th,error);}
                }
            });
        }catch(Throwable ignored){}
    }
    public static synchronized void event(String message){
        try {
            File f=log;if(f==null)return;
            if(f.length()>=262144){
                File prev=new File(f+".previous"),prev2=new File(f+".previous.2");
                if(prev.exists() && !prev.renameTo(prev2))return;
                if(!f.renameTo(prev))return;
            }
            String id=mod.get();String line=System.currentTimeMillis()+" pid="+android.os.Process.myPid()+" t="+Thread.currentThread().getId()+" ms="+((System.nanoTime()-start)/1000000)+" stage="+stage+(id==null?"":" mod="+id)+" "+message+"\n";
            try(FileOutputStream out=new FileOutputStream(f,true)){out.write(line.getBytes(StandardCharsets.UTF_8));}
        }catch(Throwable ignored){}
    }
    private static boolean started;
    static String threadDelta(File tasks,java.util.Map<String,String> last){
        String[] ids=tasks.list();if(ids==null)return "";
        StringBuilder changes=new StringBuilder();
        for(String id:ids){
            if(changes.length()>8000||last.size()>=1024)break;
            try(BufferedReader r=new BufferedReader(new FileReader(new File(new File(tasks,id),"comm")))){
                String name=r.readLine();if(name==null)continue;
                name=name.substring(0,Math.min(name.length(),15)).replaceAll("[^A-Za-z0-9._+#-]","_");
                if(!name.equals(last.put(id,name)))changes.append(' ').append(id).append('=').append(name);
            }catch(IOException|SecurityException gone){}
        }
        return changes.toString();
    }
    private static synchronized void threadTrace(){
        if(started||log==null)return;
        started=true;
        try{
            Thread worker=new Thread(new Runnable(){public void run(){
                try{
                    File tasks=new File("/proc/self/task");
                    java.util.Map<String,String> last=new java.util.HashMap<>();
                    for(int attempt=0;attempt<100;attempt++){
                        Thread.sleep(attempt==0?3000L:6000L);
                        String delta=threadDelta(tasks,last);
                        if(!delta.isEmpty())event("[W12] threads"+delta);
                        if(last.isEmpty()){event("[W12] thread names unavailable");return;}
                    }
                }catch(InterruptedException e){Thread.currentThread().interrupt();}
                catch(RuntimeException unavailable){event("[W12] thread snapshot stopped");}
            }},"TOI-Trace");
            worker.setDaemon(true);worker.setPriority(Thread.MIN_PRIORITY);worker.start();
        }catch(RuntimeException unavailable){event("[W12] no thread sampler");}
    }
    public static void enter(String name){stage=name;event("begin");if("bootstrap.return".equals(name))threadTrace();}

    public static void unknown(String hash){try{event("WARN METADATA_UNKNOWN retained sha="+hash.substring(0,12));}catch(Throwable ignored){}}
    public static void beginMod(String id){
        try{mod.set(id!=null&&id.matches("[A-Za-z0-9_-]{1,64}")?id:"unknown");event("mod.prepare.begin");}catch(Throwable ignored){}
    }
    public static void endMod(){try{event("mod.prepare.ok");mod.remove();}catch(Throwable ignored){}}
    public static void modFail(Throwable x){try{report("MOD_PREPARE",x);mod.remove();}catch(Throwable ignored){}}
    public static void bootFail(Throwable x){report("BOOT",x);}
    public static void conversion(int rc){try{if(rc!=0)event("ERROR NATIVE_CONVERT rc="+rc);}catch(Throwable ignored){}}
    static String category(String s){
        if(s.endsWith(" unfinished bootstrap"))return "BOOT_INTERRUPTED";
        if(s.endsWith(" signature")||s.contains("SignatureException"))return "BAD_SIGNATURE";
        if(s.endsWith(" target")||s.endsWith(" version"))return "WRONG_TARGET";
        if(s.endsWith(" hash"))return "BAD_HASH";
        if(s.endsWith(" header")||s.endsWith(" incomplete")||s.contains("EOFException"))return "BAD_PACKAGE";
        if(s.contains("BUNDLE_VERSION")||s.contains("Bundle Unity version"))return "BUNDLE_VERSION";
        if(s.contains("no type tree"))return "TYPE_TREE";
        if(s.contains("Bundle platform"))return "PLATFORM";
        if(s.contains("ENOSPC")||s.contains("No space left"))return "DISK_FULL";
        if(s.contains("EACCES")||s.contains("Permission denied"))return "ACCESS";
        if(s.contains("metadata"))return "METADATA";
        if(s.contains("UnsatisfiedLinkError")||s.contains("dlopen"))return "NATIVE_LOAD";
        if(s.contains("OutOfMemory"))return "OOM";
        if(s.contains("ZipException"))return "ARCHIVE";
        return "OTHER";
    }
    static void report(String kind,Throwable x){
        try{
            StringBuilder s=new StringBuilder("ERROR ").append(kind);
            for(int i=0;i<4 && x!=null;i++,x=x.getCause()){
                s.append(" cause=").append(x.getClass().getName()).append(" code=").append(category(x.getClass().getName()+" "+x.getMessage()));
                StackTraceElement[] frames=x.getStackTrace();
                for(int j=0;j<Math.min(frames.length,10);j++){
                    StackTraceElement a=frames[j];s.append(" at ").append(a.getClassName()).append('.').append(a.getMethodName()).append('#').append(a.getLineNumber());
                }
            }
            event(s.toString());
        }catch(Throwable ignored){}
    }
    static String digest(File f)throws Exception{
        MessageDigest md=MessageDigest.getInstance("SHA-256");byte[] buf=new byte[65536];
        try(InputStream in=new FileInputStream(f)){int n;while((n=in.read(buf))!=-1)md.update(buf,0,n);}
        StringBuilder hex=new StringBuilder();for(byte x:md.digest())hex.append(Character.forDigit((x>>4)&15,16)).append(Character.forDigit(x&15,16));return hex.toString();
    }
    static boolean valid(File dir,boolean prep,boolean fresh){
        try{
            for(int i=0;i<(prep?Payload.PREP:Payload.FILES.length);i++){
                String[] v=Payload.FILES[i]; File f=new File(dir,v[0]);
                if(!f.isFile()||f.length()!=Long.parseLong(v[1])){event("WARN CACHE_SIZE "+v[0]);return false;}
                // Embedded localization can push BridgeRuntime above the small-file threshold.
                if((fresh||f.length()<=1048576||"BridgeRuntime.dll".equals(v[0])) && !v[2].equals(digest(f))){event("WARN CACHE_HASH "+v[0]);return false;}
            }
            return true;
        }catch(Exception e){report("CACHE_IO",e);return false;}
    }
    public static boolean cached(File dir){return valid(dir,false,false);}
    public static boolean prepared(File dir){return valid(dir,true,false);}
    public static void check(File dir)throws IOException{if(!valid(dir,false,true))throw new IOException("V11 runtime integrity");}
    public static void checkPrep(File dir)throws IOException{if(!valid(dir,true,true))throw new IOException("V11 preparation integrity");}
}
