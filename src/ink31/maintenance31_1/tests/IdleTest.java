package com.guigugame.modbridge;
import android.app.Activity;
import java.lang.reflect.Method;
class IdleTest {
 public static void main(String[] args)throws Exception{
  Method test=StorageState31.class.getDeclaredMethod("unity",Activity.class);
  assert test.getReturnType()==boolean.class;
  assert StorageState31.class.getDeclaredMethod("requireIdle",Activity.class)!=null;
  System.out.println("PASS storage API. Run tests/lifecycle.sh for cross-process checks.");
 }
}
