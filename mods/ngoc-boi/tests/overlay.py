import subprocess,sys,pathlib,tempfile
src=pathlib.Path(__file__).resolve().parents[1]
with tempfile.TemporaryDirectory() as tmp:
 d=pathlib.Path(tmp)
 def file(name,code):
  p=d/(name+'.java');p.write_text(code);return str(p)
 files=[str(src/'Launch.java'),file('View','''package android.view;
 public class View {
 public boolean enabled=true,attached=true,shown=true;public View root;public int state=8;public float x=14;public Runnable click;
 public boolean isEnabled(){return enabled;}public boolean isAttachedToWindow(){return attached;}
 public View getRootView(){return root;}public boolean isShown(){return shown;}
 public boolean hasOnClickListeners(){return click!=null;}public boolean performClick(){if(click==null)return false;click.run();return true;}
 public void setTranslationX(float v){x=v;}public float getTranslationX(){return x;}public int getVisibility(){return state;}
 }''')]
 for name,pkg,body in [('TtsOverlay','tts','private static View btn,root;'),('PcKeysOverlay','pckeys','private static boolean panelOpen,keysHidden;private static View floatBtn;private static void setPanelOpen(boolean b){panelOpen=b;}private static void setKeysHidden(boolean b){keysHidden=b;}'),('UiEditorOverlay','uieditor','private static View floatBtn;private static boolean panelOpen;private static void togglePanel(){panelOpen=!panelOpen;}')]:
  files.append(file(name,'package com.pika.'+pkg+'; import android.view.View; public class '+name+'{'+body+'}'))
 files.append(file('Test','''package ink.jade;
 import android.view.View;
 class Test {
 public static void main(String[] a)throws Exception{
 View decor=new View();
 int i=0;
 for(Class<?> c:new Class[]{com.pika.tts.TtsOverlay.class,com.pika.pckeys.PcKeysOverlay.class,com.pika.uieditor.UiEditorOverlay.class}){
 Launch l=new Launch(i,c);assert !l.ready(decor);View btn=new View();btn.root=decor;l.button.set(null,btn);
 View panel=new View();panel.root=decor;
 if(i==0){l.flag.set(null,panel);assert !l.ready(decor);btn.click=()->panel.state=8-panel.state;}
 assert l.ready(decor);l.park(true);assert btn.x<0;assert btn.shown;
 for(int j=0;j<10;j++){btn.shown=true;assert l.ready(decor);l.park(true);assert btn.x<0;}
 l.invoke(decor,false);assert (i==0?panel.state==0:l.flag.getBoolean(null));
 if(i==1){l.invoke(decor,true);assert l.extra.getBoolean(null);assert l.flag.getBoolean(null);}
 l.invoke(decor,false);assert (i==0?panel.state==8:!l.flag.getBoolean(null));
 if(i==0){btn.click=()->{};try{l.invoke(decor,false);throw new AssertionError();}catch(IllegalStateException expected){} }
 btn.shown=false;assert !l.ready(decor);assert btn.x==14;btn.shown=true;assert l.ready(decor);l.park(true);
 View fresh=new View();fresh.root=decor;fresh.click=btn.click;l.button.set(null,fresh);assert l.ready(decor);assert btn.x==14;
 l.park(true);fresh.attached=false;assert !l.ready(decor);assert fresh.x==14;
 fresh.attached=true;assert !l.ready(new View());i++;
 }
 System.out.println("Android adapter scenarios passed for "+i+" simulated overlays");
 }}'''))
 subprocess.run(['javac','-d',tmp,*files],check=True);subprocess.run(['java','-ea','-cp',tmp,'ink.jade.Test'],check=True)
