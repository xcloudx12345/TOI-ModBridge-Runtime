package com.guigugame.modbridge;
import java.nio.file.*;
import java.util.*;
public class ThreadTest {
 public static void main(String[] args)throws Exception{
  Path tasks=Files.createTempDirectory("sample");Map<String,String> last=new HashMap<>();
  Path name=Files.createDirectory(tasks.resolve("19896")).resolve("comm");Files.writeString(name,"UnityGfxDeviceW\n");
  Files.createDirectory(tasks.resolve("19782"));
  java.lang.reflect.Method f=V11Trace.class.getDeclaredMethod("threadDelta",java.io.File.class,Map.class);
  assert f.invoke(null,tasks.toFile(),last).equals(" 19896=UnityGfxDeviceW");
  assert f.invoke(null,tasks.toFile(),last).equals("");
  Files.writeString(name,"Other\n");assert f.invoke(null,tasks.toFile(),last).equals(" 19896=Other");
  Files.delete(name);Files.delete(tasks.resolve("19782"));Files.delete(tasks.resolve("19896"));Files.delete(tasks);
  assert f.invoke(null,tasks.toFile(),last).equals("");
  System.out.println("PASS thread ID snapshots, missing files, deduplication and renaming");
 }
}
