package ink.jade;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.os.SystemClock;

final class Pendant extends View {
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Rect ring=new Rect(0,192,192,384);
    final RectF face=new RectF();
    private boolean docked,right;
    private static final int REST_ALPHA=102, FADE_MS=320;
    private long dockedAt;
    int opacity(){
        if(!docked)return 255;
        long elapsed=SystemClock.uptimeMillis()-dockedAt;
        if(elapsed>=FADE_MS)return REST_ALPHA;
        postInvalidateOnAnimation();
        float t=Math.max(0,elapsed)/(float)FADE_MS;
        return 255-Math.round((255-REST_ALPHA)*t*t*(3f-2f*t));
    }
    void rest(boolean docked,boolean right){
        if(this.docked==docked && this.right==right)return;
        if(docked && !this.docked)dockedAt=SystemClock.uptimeMillis();
        this.docked=docked;this.right=right;invalidate();
    }
    Pendant(Context c){super(c);}
    protected void onDraw(Canvas c){
        // Composite all strokes once, including when this view is the window root.
        int alpha=opacity();
        if(alpha==255)c.save();else c.saveLayerAlpha(0,0,getWidth(),getHeight(),alpha);
        c.scale(getWidth()/48f,getHeight()/48f);
        // Move only the artwork towards the edge. The 48dp touch target stays inside.
        if(docked){
            c.clipRect(0,0,48,48);
            c.translate(right?24f:-24f,0);
        }
        p.setFilterBitmap(true);face.set(0,0,48,48);
        c.drawBitmap(PondArt.atlas(),ring,face,p);
        c.restore();
    }
}
final class Silk extends Drawable {
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final float unit;
    final boolean night;
    Silk(float d,boolean dark){unit=d;night=dark;}
    public void draw(Canvas c){
        RectF b=new RectF(getBounds());float w=b.width(),h=b.height(),d=unit;
        p.setStyle(Paint.Style.FILL);p.setShader(new LinearGradient(0,0,w*.24f,h,night?0xff234d54:0xfffff9e9,night?0xff102d39:0xffe4ede3,Shader.TileMode.CLAMP));
        c.drawRoundRect(b,13*d,13*d,p);p.setShader(null);
        c.save();Path mask=new Path();mask.addRoundRect(b,d*13,d*13,Path.Direction.CW);c.clipPath(mask);
        Bitmap art=PondArt.get(night);
        if(art!=null){
            p.setFilterBitmap(true);p.setAlpha(night?30:42);float span=Math.max(w,h/2);
            c.drawBitmap(art,null,new RectF(0,(h-2*span)/2,span,(h+2*span)/2),p);p.setAlpha(255);
        }
        c.restore();p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d);p.setColor(night?0xffc6aa77:0xff698879);b.inset(d,d);c.drawRoundRect(b,12*d,12*d,p);
        p.setStrokeWidth(.55f*d);p.setColor(0xaab19d70);b.inset(3*d,3*d);c.drawRoundRect(b,9*d,9*d,p);
    }
    public void setAlpha(int alpha){p.setAlpha(alpha);}
    public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
    public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
