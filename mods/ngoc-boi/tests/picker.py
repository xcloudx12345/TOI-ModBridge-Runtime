"""Exercise the production picker and Jade close/pick methods with a reentrant touch target."""
import pathlib, subprocess, tempfile
src=pathlib.Path(__file__).resolve().parents[1]
jade=(src/'Jade.java').read_text()
methods=jade[jade.index('    void close(){'):jade.index('    GradientDrawable tile')]
mask=(src/'Mask.java').read_text()
boxes=mask[mask.index('    static final class Box'):mask.index('    final Paint')]
logic=mask[mask.index('    void display'):mask.index('    protected void onDraw')]
with tempfile.TemporaryDirectory() as tmp:
    files=[str(src/'Picker.java')]
    def stub(name,code):
        p=pathlib.Path(tmp)/(name+'.java');p.write_text(code);files.append(str(p))
    stub('Handler','''package android.os;
import java.util.ArrayList;
public class Handler {
 public ArrayList<Runnable> queue=new ArrayList<>(); public Runnable timer;
 public boolean post(Runnable r){return queue.add(r);}
 public boolean postDelayed(Runnable r,long ms){assert ms==15000;timer=r;return true;}
 public void removeCallbacks(Runnable r){if(timer==r)timer=null;queue.remove(r);}
 public void drain(){while(!queue.isEmpty())queue.remove(0).run();}
}''')
    stub('MotionEvent','''package android.view;
public class MotionEvent {
 public static final int ACTION_UP=1,ACTION_CANCEL=3,ACTION_POINTER_DOWN=5;
 public int action;public float x=300,y=150;
 public MotionEvent(int a){action=a;}public int getActionMasked(){return action;}
 public float getX(){return x;}public float getY(){return y;}
}''')
    stub('View','''package android.view;
public class View {
 public static final int VISIBLE=0,INVISIBLE=4;
 public interface OnTouchListener{boolean onTouch(View v,MotionEvent e);}
 public interface OnClickListener{void onClick(View v);}
 public OnTouchListener listener;public OnClickListener click;public View parent;
 public boolean attached=true;public int visibility;
 public void setOnTouchListener(OnTouchListener l){listener=l;}
 public void setOnClickListener(OnClickListener l){click=l;}
 public int getWidth(){return 1200;}public int getHeight(){return 600;}
 public View getParent(){return parent;}public boolean isAttachedToWindow(){return attached;}
 public void setVisibility(int i){visibility=i;}public void getLocationOnScreen(int[] a){} public boolean isShown(){return true;}
}''')
    stub('Jade','''package ink.jade;
import android.view.*;
import android.os.Handler;
class Jade {
 static final Handler ui=new Handler();static Jade live;
 static class Activity{boolean isFinishing(){return false;}boolean isDestroyed(){return false;}}
 static class Gravity{static int TOP,CENTER_HORIZONTAL;}
 static class TextView extends View {void setText(String s){} void setTranslationY(float y){}void setBackground(int b){} void setPadding(int a,int b,int c,int d){}}
 static class FrameLayout extends View {
    static class LayoutParams{LayoutParams(int... a){}}
    int removed;View child;boolean removing;
    FrameLayout(Activity a){} void bringToFront(){}
    void addView(View v,LayoutParams p){assert child==null;child=v;v.parent=this;}
    void removeView(View v){
        assert v==child && v.parent==this;
        if(removing)throw new AssertionError("recursive removeView during CANCEL");
        removing=true;
        if(v.listener!=null)v.listener.onTouch(v,new MotionEvent(3));
        removing=false;
        assert child==v && v.listener==null;
        child=null;v.parent=null;removed++;
    }
 }
 static class DockWindow{void hide(){}} final DockWindow dock=new DockWindow();
 static class Launch{String id;View source;}
 static class RectF {
    float left,top,right,bottom;
    RectF(float l,float t,float r,float b){left=l;top=t;right=r;bottom=b;}
    boolean intersects(float l,float t,float r,float b){return left<r && top<b && right>l && bottom>t;}
    boolean intersect(float l,float t,float r,float b){return intersects(l,t,r,b);}
    float centerX(){return (left+right)/2;}float centerY(){return (top+bottom)/2;}
    boolean contains(float x,float y){return left<=x&&x<right&&top<=y&&y<bottom;}
 }
 java.util.Map<String,Launch> nativeActions=new java.util.HashMap<>();
 int top=0,bottom=552,sequence;static int KEEP;String focusId;int mode(String id){return KEEP;}
 final Activity a=new Activity();final FrameLayout layer=new FrameLayout(a);final View gem=new View();
 View page,scroll;Picker picker;int TEA,PAPER,INK,settings,commands;String last;
 int dp(int n){return n;}int tile(int a,int b,int c){return 0;}void idle(){}
 TextView label(String s,int a,int b){return new TextView();}
 void apply(String point){
    if(point.startsWith("%")){
        Mask m=(Mask)page;
        m.display("stale;2000,2000,3000,3000,0");assert !m.loaded && m.point(300,150)==null;
        m.display(point.substring(1)+";2000,2000,3000,3000,0;6500,1000,7500,2500,1;6800,1100,7100,2000,0");
        assert m.boxes.size()==3 && m.point(100,10)==null && m.point(830,90)==null;
        assert m.point(790,75).endsWith(",1");assert m.point(364,116).startsWith("@2500,7500,");return;
    }
    if(point.startsWith("!"))return;
    assert page==null && layer.child==null;commands++;last=point;}
 void open(boolean value){assert value && page==null;settings++;}
'''+methods+'''
 public static void main(String[] args){
    Jade j=live=new Jade();
    for(int i=0;i<1000;i++){
        j.pick();View v=j.page;Picker current=j.picker;Runnable timeout=ui.timer;
        MotionEvent up=new MotionEvent(1);assert v.listener.onTouch(v,new MotionEvent(0));
        assert v.listener.onTouch(v,up);up.x=up.y=0;
        current.onTouch(v,up);current.onTouch(v,new MotionEvent(3));timeout.run();
        assert j.page==v && j.commands==i && ui.queue.size()==1;
        ui.drain();j.close();current.cancel();ui.drain();
        assert j.layer.removed==i+1 && j.commands==i+1 && ("@2500,7500,"+(i+1)+",0").equals(j.last);
        assert ui.timer==null && j.picker==null && j.gem.visibility==View.VISIBLE;
    }
    j.pick();View v=j.page;v.listener.onTouch(v,new MotionEvent(3));assert j.page==v;ui.drain();assert j.page==null;
    j.pick();((FrameLayout)j.page).child.click.onClick(null);ui.drain();assert j.settings==1;
    j.pick();ui.timer.run();ui.drain();assert j.page==null;
    j.pick();v=j.page;v.listener.onTouch(v,new MotionEvent(5));v.listener.onTouch(v,new MotionEvent(1));ui.drain();
    j.pick();v=j.page;MotionEvent outside=new MotionEvent(1);outside.x=-1;v.listener.onTouch(v,outside);ui.drain();
    j.pick();v=j.page;Runnable oldTimer=ui.timer;v.listener.onTouch(v,new MotionEvent(1));Runnable stale=ui.queue.get(0);
    j.pick();View fresh=j.page;oldTimer.run();stale.run();ui.drain();assert j.page==fresh;
    fresh.attached=false;fresh.listener.onTouch(fresh,new MotionEvent(1));ui.drain();assert j.page==null;
    j.pick();v=j.page;v.listener.onTouch(v,new MotionEvent(1));live=null;j.close();ui.drain();
    assert j.commands==1000 && j.settings==1 && ui.timer==null && j.page==null;
    live=j;j.pick();Mask nativeMask=(Mask)j.page;
    Launch nativeLaunch=new Launch();nativeLaunch.id="keys";nativeLaunch.source=new View();j.nativeActions.put("keys",nativeLaunch);
    nativeMask.loaded=false;nativeMask.boxes.clear();nativeMask.display(nativeMask.token);
    assert nativeMask.point(300,150).equals("+keys");
    nativeMask.listener.onTouch(nativeMask,new MotionEvent(1));ui.drain();
    assert j.commands==1000 && j.settings==2 && j.focusId.equals("keys");
    System.out.println("Picker OK: 1000 taps, reentrant removal, cancellation, timeout, multitouch, bounds, replacement, detach");
 }
}''')
    stub('Mask','''package ink.jade;
import android.view.*;
import ink.jade.Jade.*;
import java.util.*;
class Mask extends Jade.FrameLayout {
    boolean loaded;
    void postOnAnimation(Runnable r){throw new AssertionError();}void invalidate(){}
    Mask(Jade j,String t){super(j.a);host=j;token=t;cancel=new TextView();child=cancel;}
'''+boxes+logic+'''}''')
    subprocess.run(['javac','-encoding','UTF-8','-d',tmp,*files],check=True)
    subprocess.run(['java','-ea','-cp',tmp,'ink.jade.Jade'],check=True)
