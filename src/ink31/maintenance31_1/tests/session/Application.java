package android.app;
public class Application {
 public interface ActivityLifecycleCallbacks {}
 public ActivityLifecycleCallbacks callbacks;
 public void registerActivityLifecycleCallbacks(ActivityLifecycleCallbacks c){callbacks=c;}
 public java.io.File getNoBackupFilesDir(){return new java.io.File(System.getProperty("guard.root"));}
}
