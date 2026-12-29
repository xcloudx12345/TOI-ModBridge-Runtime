package com.guigugame.modbridge;
import android.app.*;
import android.os.Bundle;
import android.os.Process;
import java.io.*;
import java.util.List;

// Only the default game process registers these callbacks. A background game
// still owns its activity. A process cached after the last destroy does not.
public final class StorageState31 implements Application.ActivityLifecycleCallbacks {
    private int count;
    private static File marker(Application a) {
        return new File(a.getNoBackupFilesDir(),"ink31-idle-pid");
    }
    public static void watch(Application a){
        marker(a).delete();
        a.registerActivityLifecycleCallbacks(new StorageState31());
    }
    public void onActivityCreated(Activity a,Bundle b){
        if(count++==0)marker(a.getApplication()).delete();
    }
    public void onActivityDestroyed(Activity a){
        if(--count!=0 || a.isChangingConfigurations())return;
        try(DataOutputStream o=new DataOutputStream(new FileOutputStream(marker(a.getApplication())))){
            o.writeInt(Process.myPid());
        }catch(IOException ignored){}
    }
    public void onActivityStarted(Activity a){}
    public void onActivityStopped(Activity a){}
    public void onActivityPaused(Activity a){}
    public void onActivityResumed(Activity a){}
    public void onActivitySaveInstanceState(Activity a,Bundle b){}
    static boolean busy(int uid,int me,String pkg,int owner,int pid,String name,int idle){
        return uid==owner && me!=pid && pkg.equals(name) && pid!=idle;
    }
    public static void requireIdle(Activity a)throws IOException{
        ActivityManager am=(ActivityManager)a.getSystemService(Activity.ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> all=am==null?null:am.getRunningAppProcesses();
        if(all==null || all.isEmpty())throw new IOException("Chưa xác định được trạng thái game. Hãy thử lại sau.");
        int idle=-1;
        try(DataInputStream in=new DataInputStream(new FileInputStream(marker(a.getApplication())))){
            idle=in.readInt();
        }catch(IOException ignored){}
        for(ActivityManager.RunningAppProcessInfo p:all){
            if(busy(Process.myUid(),Process.myPid(),a.getPackageName(),p.uid,p.pid,p.processName,idle))
                throw new IOException("Game vẫn đang chạy. Hãy lưu và thoát game trước khi dọn dẹp.");
        }
    }
}
