package android.app;
public class Activity {
 public static final Application app=new Application();
 public boolean rotating;
 public Application getApplication(){return app;}
 public boolean isChangingConfigurations(){return rotating;}
}
