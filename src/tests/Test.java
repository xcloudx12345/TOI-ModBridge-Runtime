package com.guigugame.modbridge;
import java.io.*;
import java.nio.file.*;
public class Test{
 public static void main(String[] args)throws Exception{
  File dir=new File("testroot"); final boolean[] forwarded={false};
  Thread.setDefaultUncaughtExceptionHandler((t,e)->forwarded[0]=true);
  V11Trace.game(new android.content.Context());V11Trace.enter("metadata");
  V11Trace.check(dir);V11Trace.checkPrep(dir);assert V11Trace.cached(dir);assert V11Trace.prepared(dir);
  Path game=dir.toPath().resolve("BridgeRuntime.dll"),prep=dir.toPath().resolve("BundlePreparation.dll");byte[] b=Files.readAllBytes(game);b[1]^=1;Files.write(game,b);assert !V11Trace.cached(dir);assert V11Trace.prepared(dir);
  try{V11Trace.check(dir);throw new AssertionError();}catch(IOException ok){}
  b[1]^=1;Files.write(game,b);assert V11Trace.cached(dir);Files.delete(prep);assert !V11Trace.prepared(dir);assert !V11Trace.cached(dir);
  V11Trace.unknown("0123456789abcdef");V11Trace.beginMod("mod_42");V11Trace.conversion(13);V11Trace.modFail(new IOException("BUNDLE_VERSION bad /private/data",new IOException("No space left")));
  Thread.getDefaultUncaughtExceptionHandler().uncaughtException(Thread.currentThread(),new UnsatisfiedLinkError("test"));assert forwarded[0];
  Path log=dir.toPath().resolve("ModBridge/v11-game.log");String s=Files.readString(log);for(String value:new String[]{"CACHE_HASH", "CACHE_SIZE","mod=mod_42","NATIVE_CONVERT rc=13","BUNDLE_VERSION","DISK_FULL","UNCAUGHT","NATIVE_LOAD","METADATA_UNKNOWN"})assert s.contains(value):value;assert !s.contains("private/data");
  for(int i=0;i<3;i++){Files.write(log,new byte[262150]);V11Trace.event("rotate");}assert Files.size(log)<200;assert Files.exists(Paths.get(log+".previous.2"));
  System.out.println("PASS Java cache (valid, damaged, missing, repair), logging, error categories, rotation, exception forwarding");
 }
}
