package ink.jade;

import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;

// One main-looper session. Do not remove an Android touch target during dispatch.
final class Picker implements View.OnTouchListener {
    interface Result { void finish(String point,boolean settings); }
    private final Handler ui;
    private final Mask capture;
    private final Result result;
    private final Runnable timeout=()->finish(null,false);
    private Runnable pending;
    private boolean disposed;

    Picker(Handler ui,Mask capture,Result result){
        this.ui=ui;this.capture=capture;this.result=result;
        capture.setOnTouchListener(this);
        ui.postDelayed(timeout,15000);
    }
    public boolean onTouch(View v,MotionEvent e){
        if(disposed || pending!=null)return true;
        int action=e.getActionMasked();
        if(action==MotionEvent.ACTION_CANCEL || action==MotionEvent.ACTION_POINTER_DOWN)finish(null,false);
        else if(action==MotionEvent.ACTION_UP){
            int w=v.getWidth(),h=v.getHeight();
            float x=e.getX(),y=e.getY();
            if(x>=0 && y>=0 && x<w && y<h){
                String point=capture.point(x,y);
                if(point!=null)finish(point,false);
            }
            else finish(null,false);
        }
        return true;
    }
    void cancel(){finish(null,true);}
    private void finish(String point,boolean settings){
        if(disposed || pending!=null)return;
        ui.removeCallbacks(timeout);
        pending=()->{
            if(disposed)return;
            dispose();
            result.finish(point,settings);
        };
        ui.post(pending);
    }
    void dispose(){
        if(disposed)return;
        disposed=true;
        capture.setOnTouchListener(null);
        ui.removeCallbacks(timeout);
        if(pending!=null)ui.removeCallbacks(pending);
        pending=null;
    }
}
