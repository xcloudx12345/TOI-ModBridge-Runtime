package com.guigugame.modbridge;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileLock;
import java.util.IdentityHashMap;

// The launcher runs in :modmanager. WorkManager, the picker and Unity all share
// the default process, so a process list cannot answer whether Unity is alive.
public final class StorageState31 implements Application.ActivityLifecycleCallbacks {
    private static final String PLAYER="com.guigugame.guigubahuangoverseas.OverrideActivity";
    private static final String ENGINE="com.unity3d.player.UnityPlayerActivity";
    private final IdentityHashMap<Activity,Boolean> players=new IdentityHashMap<>();
    private static RandomAccessFile owner;
    private static FileLock lease;

    public static void watch(Application app){
        app.registerActivityLifecycleCallbacks(new StorageState31());
    }
    private static File guard(Application app)throws IOException{
        File dir=app.getNoBackupFilesDir();
        if(dir==null || !dir.isDirectory())throw new IOException("private directory unavailable");
        return new File(dir,"ink-unity-session.lock");
    }
    private static boolean unity(Activity a){
        for(Class<?> c=a.getClass();c!=null && c!=Activity.class;c=c.getSuperclass()){
            if(PLAYER.equals(c.getName()) || ENGINE.equals(c.getName()))return true;
        }
        return false;
    }
    private static synchronized void hold(Application app){
        if(lease!=null && lease.isValid())return;
        try{
            owner=new RandomAccessFile(guard(app),"rw");
            // Only the manager's brief tryLock probe can contend here. Never
            // hold its probe during compression or other long-running work.
            lease=owner.getChannel().lock();
            V11Trace.event("storage31.1 unity.open");
        }catch(IOException|RuntimeException e){
            release();
            V11Trace.event("storage31.1 unity.error="+e.getClass().getSimpleName());
        }
    }
    private static synchronized void release(){
        try{if(owner!=null)owner.close();}catch(IOException e){V11Trace.event("storage31.1 close.error");}
        owner=null;lease=null;
    }
    private void enter(Activity a){
        if(!unity(a))return;
        players.put(a,Boolean.TRUE);
        hold(a.getApplication());
    }
    // API 29+ before native onCreate, and the ordinary callback on API 25–28.
    public void onActivityPreCreated(Activity a,Bundle state){enter(a);}
    public void onActivityCreated(Activity a,Bundle state){enter(a);}
    public void onActivityStarted(Activity a){enter(a);}
    public void onActivityResumed(Activity a){enter(a);}
    public void onActivityPaused(Activity a){}
    public void onActivityStopped(Activity a){}
    public void onActivitySaveInstanceState(Activity a,Bundle b){}
    public void onActivityDestroyed(Activity a){
        if(players.remove(a)==null || !players.isEmpty() || a.isChangingConfigurations())return;
        release();
        V11Trace.event("storage31.1 unity.closed");
    }
    // Only called on the manager worker. A stale file has no effect because
    // the kernel releases the lock when its owner dies, even without onDestroy.
    private static synchronized boolean gameOpen(Application app)throws IOException{
        if(lease!=null && lease.isValid())return true;
        try(RandomAccessFile probe=new RandomAccessFile(guard(app),"rw");
            FileLock check=probe.getChannel().tryLock()){
            return check==null;
        }
    }
    public static void requireIdle(Activity a)throws IOException{
        boolean active;
        try{active=gameOpen(a.getApplication());}
        catch(IOException|RuntimeException e){
            V11Trace.event("storage31.1 check.error="+e.getClass().getSimpleName());
            throw new IOException("Không kiểm tra được phiên game. Hãy thử lại sau.",e);
        }
        V11Trace.event(active?"storage31.1 blocked=unity":"storage31.1 allowed");
        if(active)throw new IOException("Game vẫn đang mở, có thể ở chế độ nền. Hãy lưu và thoát game trước khi bảo trì.");
    }
}
