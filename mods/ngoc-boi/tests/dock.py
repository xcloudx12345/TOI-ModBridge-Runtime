from pathlib import Path
import subprocess, tempfile
root=Path(__file__).resolve().parents[1]
code=(root/'Jade.java').read_text()
methods=code[code.index('    boolean touching;'):code.index('    Jade(Activity')]+code[code.index('    void bind('):code.index('    int mode(')]
panel=(root/'DockWindow.java').read_text()
panel=panel[panel.index('final class DockWindow'):]
art=(root/'Pendant.java').read_text()
assert 'c.translate(right?24f:-24f,0)' in art and 'c.clipRect(0,0,48,48)' in art
assert 'setClipBounds' not in code and 'gem.animate()' not in code
with tempfile.TemporaryDirectory() as tmp:
    f=Path(tmp)/'Jade.java'
    f.write_text('''class Jade {
    boolean docked,right;Object page,picker;int left,top,bottom,end;float fraction;
    int dp(int n){return n;}
    Jade live=this;void open(boolean flag){page=this;}
    static class Rect{int left,top,right,bottom;boolean isEmpty(){return right<=left||bottom<=top;}}
    static class Build {static class VERSION {static int SDK_INT=26;}}
    static class DisplayCutout{
        int getSafeInsetLeft(){return 76;}int getSafeInsetRight(){return 84;}
        int getSafeInsetTop(){return 12;}int getSafeInsetBottom(){return 15;}
    }
    static class WindowInsets{
        DisplayCutout getDisplayCutout(){assert Build.VERSION.SDK_INT>=28;return new DisplayCutout();}
        int getSystemWindowInsetLeft(){return 32;}int getSystemWindowInsetRight(){return 44;}
        int getSystemWindowInsetTop(){return 10;}int getSystemWindowInsetBottom(){return 20;}
    }
    static class MotionEvent{int a;float x,y;int getActionMasked(){return a;}float getRawX(){return x;}float getRawY(){return y;}}
    static class Prefs{boolean right;float y;Prefs edit(){return this;}Prefs putBoolean(String k,boolean b){right=b;return this;}
        Prefs putFloat(String k,float n){y=n;return this;}void apply(){}}
    static class View{
        static final int VISIBLE=0,INVISIBLE=4,GONE=8;
        Object getWindowToken(){return this;}void getLocationInWindow(int[] a){a[0]=7;a[1]=9;}
        void setContentDescription(String s){}void setClickable(boolean b){}
        void setOnClickListener(java.util.function.Consumer<View> c){}void setOnLongClickListener(java.util.function.Predicate<View> c){}int visibility=0;float x,y,alpha;Runnable timer;int clicks;
        int getVisibility(){return visibility;}void setVisibility(int v){visibility=v;}
        float getX(){return x;}float getY(){return y;}float getAlpha(){return alpha;}
        void setScaleX(float s){}void setScaleY(float s){}
        void setX(float v){x=v;}void setY(float v){y=v;}void setAlpha(float v){alpha=v;}

        void removeCallbacks(Runnable r){if(r==timer)timer=null;}void postDelayed(Runnable r,long ms){assert ms==2400||ms==480;timer=r;}
        interface OnTouchListener{boolean onTouch(View v,MotionEvent e);} OnTouchListener listener;
        void setOnTouchListener(OnTouchListener v){listener=v;}void performLongClick(){}void performClick(){clicks++;}
        void send(int a,float x,float y){MotionEvent e=new MotionEvent();e.a=a;e.x=x;e.y=y;listener.onTouch(this,e);}
    }
    static class Layer extends View{
        int w=800,h=400;int getWidth(){return w;}int getHeight(){return h;}
        WindowInsets getRootWindowInsets(){return new WindowInsets();}
        void getWindowVisibleDisplayFrame(Rect b){b.left=150;b.top=55;b.right=100+w-50;b.bottom=50+h-30;}
        void getLocationOnScreen(int[] a){a[0]=100;a[1]=50;}
    }
    static class SystemClock{static long now;static long uptimeMillis(){return now;}}
    static class Pendant extends View{
        int frames;void postInvalidateOnAnimation(){frames++;}void invalidate(){}
        '''+art[art.index('    private boolean docked'):art.index('    Pendant(Context')]+'''
    }
    static class Gravity{static int TOP=48,LEFT=3;}
    static class PixelFormat{static int TRANSLUCENT=-3;}
    static final int TYPE_APPLICATION_SUB_PANEL=1002,FLAG_NOT_FOCUSABLE=1,FLAG_NOT_TOUCH_MODAL=2,FLAG_SPLIT_TOUCH=4,FLAG_LAYOUT_ATTACHED_IN_DECOR=8;
    static class WindowManager{
        static class LayoutParams{int x,y,gravity;Object token;
            LayoutParams(int w,int h,int type,int flags,int format){assert w==48&&h==48&&type==1002&&flags==15&&format==-3;}
            void setTitle(String name){}
        }
        int adds,moves,removes;boolean fail;View current;
        void addView(View v,LayoutParams p){assert p.token!=null&&current==null;if(fail)throw new RuntimeException();current=v;adds++;}
        void updateViewLayout(View v,LayoutParams p){assert current==v;if(fail)throw new RuntimeException();moves++;}
        void removeView(View v){assert v==current;current=null;removes++;}
    }
    static int errors;static void log(Throwable t){errors++;}
    int fanPage;
    final Layer layer=new Layer();final Pendant gem=new Pendant();final Prefs prefs=new Prefs();
    final WindowManager wm=new WindowManager();final DockWindow dock=new DockWindow(wm,new Pendant(),48);
    '''+panel+methods+'''
    Jade(){bind(gem);bind(dock.icon);}
    void check(){assert gem.x>=50 && gem.x+48<=layer.w-50 && gem.y>=10 && gem.y+48<=layer.h-30;
        if(Build.VERSION.SDK_INT>=28)assert gem.x>=76 && gem.x+48<=layer.w-84;
        assert gem.alpha==1 && layer.alpha==1 && gem.visibility==4 && layer.visibility==0;
        assert dock.icon.visibility==0 && dock.icon==wm.current && dock.params.token==layer;
        assert dock.params.x==Math.round(gem.x)+7 && dock.params.y==Math.round(gem.y)+9;}
    public static void main(String[] args){
        Jade d=new Jade();d.fraction=Float.NaN;d.position();d.check();Pendant g=d.gem,icon=d.dock.icon;
        for(int i=0;i<1000;i++){
            Build.VERSION.SDK_INT=i%4<2?26:34;
            boolean right=i%2==0;
            icon.send(0,g.x+24,g.y+24);assert !g.docked && !icon.docked;
            icon.send(2,right?1200:-400,(i%3)*200-20);d.check();
            icon.send(i%5==0?3:1,g.x,g.y);d.check();assert right==d.prefs.right && d.prefs.y>=0 && d.prefs.y<=1;
            float x=g.x,py=g.y;g.timer.run();d.check();assert icon.docked && icon.right==right && g.docked && g.right==right && g.x==x && g.y==py;
            assert icon.opacity()==255 && g.opacity()==255;
            SystemClock.now+=160;int mid=icon.opacity();assert mid>=177 && mid<=179 && mid==g.opacity();
            d.position();assert icon.opacity()==mid;
            if(i%2==0){
                SystemClock.now+=160;int before=icon.frames;
                assert icon.opacity()==102 && g.opacity()==102 && before==icon.frames;
                SystemClock.now+=2000;d.position();assert icon.opacity()==102;
            }
            d.layer.w=0;d.position();assert g.x==x && g.y==py;
            d.layer.w=600+i%400;d.layer.h=300+i%150;g.x=-65536;g.visibility=4;d.layer.alpha=0;d.position();d.check();
            Jade reload=new Jade();reload.right=d.prefs.right;reload.fraction=d.prefs.y;reload.layer.w=d.layer.w;reload.layer.h=d.layer.h;
            reload.position();assert reload.gem.x==g.x && reload.gem.y==g.y;
            icon.send(0,g.x,g.y);assert icon.opacity()==255 && g.opacity()==255;SystemClock.now+=400;assert icon.opacity()==255;icon.send(1,g.x,g.y);assert icon.clicks==i+1;
        }
        d.idle();d.page=d;g.timer.run();assert !d.docked;
        assert d.wm.adds==1 && d.wm.moves>=1000;d.dock.hide();assert icon.visibility==8;d.page=null;d.position();d.check();
        d.wm.fail=true;d.moveGem(210,60);assert g.visibility==0 && icon.visibility==8 && d.wm.removes==1;
        d.dock.dispose();assert d.wm.removes==1;
        Jade fallback=new Jade();fallback.wm.fail=true;fallback.position();assert fallback.gem.visibility==0 && errors==2;
        fallback.gem.send(0,10,10);fallback.gem.send(2,500,200);fallback.gem.send(1,500,200);
        assert fallback.gem.visibility==0 && fallback.right;
        fallback.gem.timer.run();SystemClock.now+=320;assert fallback.gem.opacity()==102;
        fallback.gem.send(0,10,10);assert fallback.gem.opacity()==255;
        System.out.println("Dock OK: fade to 40%, no restart, instant wake, interrupted fade, separate app panel, half ring, one attachment, fallback, 1000 drags, cancel, tap, safe edges, cutouts, transient zero, resize, persisted position and visibility recovery");
    }
}''')
    subprocess.run(['javac',str(f)],check=True)
    subprocess.run(['java','-ea','-cp',tmp,'Jade'],check=True)
