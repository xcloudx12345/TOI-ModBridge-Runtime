package com.guigugame.modbridge;
import com.guigugame.guigubahuangoverseas.OverrideActivity;
import android.app.Activity;
import java.io.*;
public class Session {
 public static void main(String[] args)throws Exception{
  StorageState31.watch(Activity.app);
  StorageState31 watcher=(StorageState31)Activity.app.callbacks;
  Activity player=new OverrideActivity(),second=new OverrideActivity();
  Activity picker=new com.guigugame.modhost.PortableFilePicker();
  Activity manager=new Activity();
  BufferedReader in=new BufferedReader(new InputStreamReader(System.in));
  for(String line;(line=in.readLine())!=null;){
   String result="ok";
   switch(line){
    case "picker":watcher.onActivityCreated(picker,null);break;
    case "privacy":watcher.onActivityCreated(new com.unity3d.player.PrivacyActivity(),null);break;
    case "pickerDone":watcher.onActivityDestroyed(picker);break;
    case "pre":watcher.onActivityPreCreated(player,null);break;
    case "open":watcher.onActivityCreated(player,null);watcher.onActivityStarted(player);watcher.onActivityResumed(player);break;
    case "second":watcher.onActivityCreated(second,null);break;
    case "secondDone":watcher.onActivityDestroyed(second);break;
    case "background":watcher.onActivityPaused(player);watcher.onActivityStopped(player);break;
    case "rotate":player.rotating=true;watcher.onActivityDestroyed(player);player=new OverrideActivity();break;
    case "close":watcher.onActivityDestroyed(player);player=new OverrideActivity();break;
    case "probe":
     try{StorageState31.requireIdle(manager);result="allowed";}
     catch(IOException e){result=e.getMessage().startsWith("Game vẫn đang mở")?"game":"unknown";}
     break;
    default:throw new IllegalArgumentException(line);
   }
   System.out.println(result);
  }
 }
}
