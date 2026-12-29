package ink.jade;

import android.view.View;
import java.lang.reflect.*;

// Bound only on Android's main looper. Visibility and layout still belong to the mod.
final class Launch {
    final String id,title,owner;
    final Field button,flag,extra;
    final Method toggle,hold;
    View source;
    private float original;
    private boolean moved;
    private static final float PARK=-65536f;
    static Field field(Class<?> c,String key)throws Exception {
        Field f=c.getDeclaredField(key);f.setAccessible(true);return f;
    }
    static Method method(Class<?> c,String key,Class<?>... args)throws Exception {
        Method m=c.getDeclaredMethod(key,args);m.setAccessible(true);return m;
    }
    Launch(int index,Class<?> c)throws Exception {
        id=new String[]{"tts","keys","editor"}[index];
        title=new String[]{"Đọc hội thoại","PC Keys","UI Editor"}[index];
        owner=new String[]{"com.pika.tts.TtsOverlay","com.pika.pckeys.PcKeysOverlay","com.pika.uieditor.UiEditorOverlay"}[index];
        if(!owner.equals(c.getName()))throw new IllegalArgumentException();
        button=field(c,index==0?"btn":"floatBtn");
        flag=field(c,index==0?"root":"panelOpen");
        toggle=index==0?null:index==1?method(c,"setPanelOpen",boolean.class):method(c,"togglePanel");
        extra=index==1?field(c,"keysHidden"):null;
        hold=index==1?method(c,"setKeysHidden",boolean.class):null;
    }
    boolean ready(View decor)throws Exception {
        View current=(View)button.get(null);
        if(current!=source){park(false);source=current;}
        boolean ok=current!=null && current.isEnabled() && current.isAttachedToWindow() && current.getRootView()==decor && current.isShown();
        if(ok && toggle==null){View panel=(View)flag.get(null);ok=current.hasOnClickListeners() && panel!=null && panel.getRootView()==decor;}
        if(!ok)park(false);
        return ok;
    }
    void park(boolean value){
        if(source==null)return;
        if(value && !moved){original=source.getTranslationX();source.setTranslationX(PARK);moved=true;}
        else if(!value && moved){if(source.getTranslationX()==PARK)source.setTranslationX(original);moved=false;}
    }
    void invoke(View decor,boolean longPress)throws Exception {
        if(!ready(decor))throw new IllegalStateException();
        if(longPress && hold!=null){hold.invoke(null,!extra.getBoolean(null));return;}
        if(toggle==null){
            View panel=(View)flag.get(null);int before=panel.getVisibility();
            if(!source.performClick() || panel.getVisibility()==before)throw new IllegalStateException();
        }else{
            boolean open=flag.getBoolean(null);
            if(hold!=null)toggle.invoke(null,!open);else toggle.invoke(null);
            if(flag.getBoolean(null)==open)throw new IllegalStateException();
        }
    }
}
