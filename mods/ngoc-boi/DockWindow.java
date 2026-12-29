package ink.jade;

import android.graphics.PixelFormat;
import android.view.*;
import static android.view.WindowManager.LayoutParams.*;

// A child of this game's window. Only the 48dp pendant receives touch events.
final class DockWindow {
    final WindowManager wm;
    final WindowManager.LayoutParams params;
    final Pendant icon;
    final int[] offset=new int[2];
    boolean added,disabled;
    DockWindow(WindowManager wm,Pendant icon,int size){
        this.wm=wm;this.icon=icon;
        params=new WindowManager.LayoutParams(size,size,TYPE_APPLICATION_SUB_PANEL,
            FLAG_NOT_FOCUSABLE|FLAG_NOT_TOUCH_MODAL|FLAG_SPLIT_TOUCH|FLAG_LAYOUT_ATTACHED_IN_DECOR,
            PixelFormat.TRANSLUCENT);
        params.gravity=Gravity.TOP|Gravity.LEFT;
        params.setTitle("Ink Ngoc Boi");
    }
    boolean place(View layer,float x,float y,boolean docked,boolean right){
        if(disabled || layer.getWindowToken()==null)return false;
        try{
            layer.getLocationInWindow(offset);
            int tx=offset[0]+Math.round(x),ty=offset[1]+Math.round(y);
            boolean moved=params.x!=tx || params.y!=ty;
            params.x=tx;params.y=ty;
            icon.rest(docked,right);
            icon.setVisibility(View.VISIBLE);
            if(!added){
                params.token=layer.getWindowToken();
                wm.addView(icon,params);added=true;
            }else if(moved)wm.updateViewLayout(icon,params);
            return true;
        }catch(RuntimeException e){
            Jade.log(e);dispose();return false;
        }
    }
    void hide(){if(added)icon.setVisibility(View.GONE);}
    void dispose(){
        disabled=true;
        if(!added)return;
        added=false;icon.setVisibility(View.GONE);
        try{wm.removeView(icon);}catch(IllegalArgumentException e){Jade.log(e);}
    }
}
