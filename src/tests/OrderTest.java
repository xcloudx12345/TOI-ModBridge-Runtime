package com.guigugame.modbridge;
import java.io.*;
import java.util.*;
public class OrderTest {
 static String id(int i){return String.format("%064x",i);}
 static LoadPlan.Row row(int i,String name){return new LoadPlan.Row(id(i),name,null);}
 public static void main(String[] args)throws Exception{
  File file=new File("order-test/plan");file.getParentFile().mkdirs();
  LoadPlan.Row story=row(2,"2931062538_Tru_Tien"),plain=row(1,"Other"),m=row(3,"3793092786_M"),f=row(4,"Fatury"),extra=row(5,"Support");
  List<LoadPlan.Row> a=new ArrayList<>(Arrays.asList(story,plain,m,f,extra));
  LoadPlan.sort(a,Collections.<String>emptyList());assert a.equals(Arrays.asList(f,m,plain,extra,story));
  assert !LoadPlan.move(a,2,-1);assert LoadPlan.move(a,4,-1);
  LoadPlan.toggle(a,extra);assert a.equals(Arrays.asList(f,m,extra,plain,story));
  assert LoadPlan.move(a,4,-1);assert !LoadPlan.move(a,0,-1);assert !LoadPlan.move(a,2,1);
  LoadPlan.write(file,a);List<String> lines=LoadPlan.read(file);assert lines.size()==5;
  Collections.reverse(a);extra.framework=false;LoadPlan.sort(a,lines);assert a.equals(Arrays.asList(f,m,extra,story,plain)) && extra.framework;
  a.remove(plain);a.add(row(8,"Other2"));LoadPlan.sort(a,lines);assert a.get(3)==story && a.get(4).id.equals(id(8));
  File dir=new File("order-test/library"),dll=new File(dir,"payload/ModCode/dll/MOD_ModExt.dll");
  dll.getParentFile().mkdirs();dll.createNewFile();
  LoadPlan.Row lib=new LoadPlan.Row(id(6),"Ext",dir);a.add(lib);
  LoadPlan.sort(a,Arrays.asList("M "+id(6)));LoadPlan.toggle(a,lib);assert lib.locked && lib.framework;
  LoadPlan.Row inferred=row(7,"Dàn khung mới");assert inferred.framework && !inferred.locked;
  try(FileWriter w=new FileWriter(file)){w.write("F ../bad");}assert LoadPlan.read(file).isEmpty();
  LoadPlan.write(file,Arrays.asList(f,m,extra,story,plain));
  System.out.println("PASS order groups, moves, additions, removal, malformed input, saved cross-runtime plan");
 }
}
