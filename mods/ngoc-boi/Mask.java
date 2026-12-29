package ink.jade;

import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;

final class Mask extends FrameLayout {
    static final class Box {
        final RectF rect;
        final boolean known;
        final String id;
        final int index;
        Box(RectF r,boolean k,String local,int i){rect=r;known=k;id=local;index=i;}
    }
    final Jade host;
    final String token;
    final TextView cancel;
    final ArrayList<Box> boxes=new ArrayList<>();
    final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
    boolean loaded;
    Mask(Jade j,String token){
        super(j.a);host=j;this.token=token;setWillNotDraw(false);
        cancel=j.label("Đang tìm nút…    ·    Hủy ×",13,j.tea);
        cancel.setBackground(j.tile(j.paper,0x887fae9c,20));cancel.setPadding(j.dp(16),0,j.dp(16),0);
        LayoutParams lp=new LayoutParams(-2,j.dp(40),Gravity.TOP|Gravity.CENTER_HORIZONTAL);
        lp.topMargin=j.top;addView(cancel,lp);
    }
    void display(String data){
        if(loaded || host.page!=this)return;
        if(getWidth()==0 || getHeight()==0){postOnAnimation(()->display(data));return;}
        String[] rows=data.split(";");if(!token.equals(rows[0]))return;
        loaded=true;int w=getWidth(),h=getHeight();
        for(int i=1;i<rows.length;i++){
            String[] a=rows[i].split(",");if(a.length!=5)continue;
            try{
                RectF r=new RectF(Integer.parseInt(a[0])*w/10000f,Integer.parseInt(a[1])*h/10000f,
                    Integer.parseInt(a[2])*w/10000f,Integer.parseInt(a[3])*h/10000f);
                if(r.intersect(0,0,w,h))boxes.add(new Box(r,"1".equals(a[4]),null,i-1));
            }catch(NumberFormatException ignored){}
        }
        int[] origin=new int[2];getLocationOnScreen(origin);
        for(Launch l:host.nativeActions.values()){
            View source=l.source;if(source==null || host.mode(l.id)!=Jade.KEEP || !source.isShown())continue;
            int[] location=new int[2];source.getLocationOnScreen(location);
            int x=location[0]-origin[0],y=location[1]-origin[1];
            RectF r=new RectF(x,y,x+source.getWidth(),y+source.getHeight());
            if(r.intersect(0,0,w,h))boxes.add(new Box(r,true,l.id,-1));
        }
        cancel.setText(boxes.isEmpty()?"Chưa thấy nút phù hợp   ·   Hủy ×":"Xanh · Thêm     Vàng · Đã có     Hủy ×");
        // Keep the hint out of the way of top-centre launchers.
        int pad=host.dp(5),height=host.dp(40),half=Math.min(w/2,host.dp(150));
        for(int i=0;i<7;i++){
            int y=host.top+Math.max(0,host.bottom+host.dp(48)-host.top-height)*i/6;
            boolean free=true;
            for(Box b:boxes)if(b.rect.intersects(w/2-half,y-pad,w/2+half,y+height+pad)){free=false;break;}
            if(free){cancel.setTranslationY(y-host.top);break;}
        }
        invalidate();
    }
    String point(float x,float y){
        if(!loaded)return null;
        Box found=null;
        for(Box b:boxes)if(b.rect.contains(x,y)){
            if(found!=null){cancel.setText("Nút bị chồng, hãy tách ra   ·   Hủy ×");return null;}
            found=b;
        }
        // A badge straddles the edge. A tap on its outer half targets the same box.
        if(found==null){
            float radius=host.dp(9);
            for(Box b:boxes){
                float cx=Math.min(getWidth()-radius,Math.max(radius,b.rect.right)),cy=Math.max(radius,b.rect.top);
                if(Math.hypot(cx-x,cy-y)>radius)continue;
                if(found!=null)return null;
                found=b;
            }
            if(found==null)return null;
            x=found.rect.centerX();y=found.rect.centerY();
            for(Box b:boxes)if(b!=found && b.rect.contains(x,y))return null;
        }
        if(found.id!=null)return "+"+found.id;
        return "@"+Math.round(10000*x/getWidth())+","+Math.round(10000*(1-y/getHeight()))+","+token+","+found.index;
    }
    protected void onDraw(Canvas c){
        super.onDraw(c);float d=getResources().getDisplayMetrics().density;
        c.save();for(Box box:boxes)c.clipOutRect(box.rect);c.drawColor(0x87324340);c.restore();
        for(Box box:boxes){
            RectF r=box.rect;int color=box.known?0xffffda94:0xff98efd0;
            pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(4*d);pen.setColor(0xcc0a302b);
            c.drawRoundRect(r,5*d,5*d,pen);pen.setStrokeWidth(1.6f*d);pen.setColor(color);c.drawRoundRect(r,5*d,5*d,pen);
            float cx=Math.min(getWidth()-9*d,Math.max(9*d,r.right)),cy=Math.max(9*d,r.top);
            pen.setStyle(Paint.Style.FILL);c.drawCircle(cx,cy,7*d,pen);
            pen.setColor(Jade.INK);pen.setStrokeWidth(1.5f*d);pen.setStrokeCap(Paint.Cap.ROUND);
            if(box.known){c.drawLine(cx-3*d,cy,cx-d,cy+2*d,pen);c.drawLine(cx-d,cy+2*d,cx+3*d,cy-2*d,pen);}
            else{c.drawLine(cx-3*d,cy,cx+3*d,cy,pen);c.drawLine(cx,cy-3*d,cx,cy+3*d,pen);}
        }
    }
}
