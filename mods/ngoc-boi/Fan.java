package ink.jade;

import android.graphics.*;
import android.text.TextUtils;
import android.view.*;
import java.util.List;

final class Fan extends View implements ViewTreeObserver.OnPreDrawListener {
    final Rect viewport=new Rect();
    final Jade host;
    final FanLayout f;
    final String[] ids,titles,marks;
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path wedge=new Path();
    final Bitmap art,atlas=PondArt.atlas();
    final Rect source=new Rect();
    final boolean night;
    final int ink;
    final int[] symbols;
    final Typeface bold=Typeface.create(Typeface.SERIF,Typeface.BOLD);
    final Shader halo;
    final Shader[] folds=new Shader[2];
    final RectF paper=new RectF();
    int pressed=FanLayout.OUT;
    boolean held,cancelled;
    final Runnable hold=()->{if(pressed>=0 && !cancelled){held=true;performLongClick();}};
    Fan(Jade j,FanLayout layout,List<String> keys){
        super(j.a);host=j;f=layout;
        night=j.night;art=PondArt.get(night);ink=night?0xfffff3cd:0xff123e3b;
        symbols=new int[f.count];
        halo=new RadialGradient(0,0,29,night?new int[]{0xea163c47,0xbd163c47,0x00163c47}:
            new int[]{0xeafff8e2,0xbdfff8e2,0x00fff8e2},new float[]{0,.48f,1},Shader.TileMode.CLAMP);
        for(int tier=0;tier<(f.outer==0?1:2);tier++){
            int i=tier==0?0:f.inner;
            float y=f.high(i)*(float)Math.sin(Math.toRadians(f.step(i)*.5f));
            folds[tier]=new LinearGradient(0,-y,0,y,new int[]{0x48583314,0x12ffeeca,0x42fffada,0x05898b54,0x34542b13},
                new float[]{0,.44f,.49f,.98f,1},Shader.TileMode.CLAMP);
        }
        ids=new String[f.count];titles=new String[f.count];marks=new String[f.count];
        for(int i=0;i<f.count;i++){
            String id=ids[i]=keys.get(f.first+i);marks[i]=j.mark(id);symbols[i]=j.symbol(id);
            String name=j.title(id);
            if(!j.prefs.contains("title."+id)){
                if(id.equals("wardrobe"))name="Tủ đồ";
                if(id.equals("cmp"))name="Cheat";
                if(id.equals("voice")||id.equals("tts"))name="TTS";
            }
            titles[i]=name;
        }
        p.setTextAlign(Paint.Align.CENTER);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeCap(Paint.Cap.ROUND);
        setContentDescription("Ngọc Bội • "+TextUtils.join(", ",titles)+" • Quản lý");
        setClickable(true);setLongClickable(true);
    }
    protected void onAttachedToWindow(){
        super.onAttachedToWindow();getViewTreeObserver().addOnPreDrawListener(this);
    }
    public boolean onPreDraw(){
        if(host.page!=this || !getLocalVisibleRect(viewport) || !host.bounds())return true;
        // Account for parent clipping, window insets and menu offsets after layout.
        if(!viewport.intersect(host.left-getLeft(),host.top-getTop(),
            host.end+host.dp(48)-getLeft(),host.bottom+host.dp(48)-getTop()))return true;
        float density=getResources().getDisplayMetrics().density;
        if(f.fit(density,viewport.left,viewport.top,viewport.right,viewport.bottom,host.anchorY()+host.dp(24)-getTop())){
            if(pressed!=FanLayout.OUT){cancelled=true;removeCallbacks(hold);pressed=FanLayout.OUT;}
            float scale=Math.min(1,f.unit/density);
            host.gem.setScaleX(scale);host.gem.setScaleY(scale);
            host.gem.setX(getLeft()+f.x-host.dp(24));host.gem.setY(getTop()+f.y-host.dp(24));
            invalidate();
        }
        return true;
    }
    void segment(float inner,float outer,float start,float sweep){
        wedge.rewind();wedge.arcTo(-outer,-outer,outer,outer,start,sweep,true);
        wedge.arcTo(-inner,-inner,inner,inner,start+sweep,-sweep,false);wedge.close();
    }
    void fill(Canvas c,int color){p.setStyle(Paint.Style.FILL);p.setColor(color);c.drawPath(wedge,p);}
    void stroke(Canvas c,int color,float width){p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);c.drawPath(wedge,p);}
    // The contour follows the same equal sectors as FanLayout.hit, including short outer tiers.
    void rim(int tier,int count,float inset,boolean first){
        for(int n=0;n<=24*count;n++){
            double a=Math.toRadians(f.start(tier)+f.step(tier)*n/24f);
            double scallop=Math.sin(Math.PI*n/24);
            double r=f.high(tier)-7-inset+5*scallop*scallop;
            float x=(float)(r*Math.cos(a)),y=(float)(r*Math.sin(a));
            if(first && n==0)wedge.moveTo(x,y);else wedge.lineTo(x,y);
        }
    }
    void outline(float inset){
        wedge.rewind();float a=f.start(0),b=f.outer==0?a:f.start(f.inner),s=f.split;
        if(a!=b)wedge.arcTo(-s,-s,s,s,a,b-a,true);
        rim(f.outer==0?0:f.inner,f.outer==0?f.inner:f.outer,inset,a==b);
        if(a!=b)wedge.arcTo(-s,-s,s,s,-b,b-a,false);
        wedge.arcTo(-f.hub,-f.hub,f.hub,f.hub,-a,2*a,false);wedge.close();
    }
    void line(Canvas c,float x,float y,float x1,float y1,int color,float w){
        p.setStyle(Paint.Style.STROKE);p.setColor(color);p.setStrokeWidth(w);c.drawLine(x,y,x1,y1,p);
    }
    // Openwork spokes only. Leave the world visible between the gilt edges.
    void rib(Canvas c,float angle,boolean main,boolean edge){
        c.save();c.rotate(angle);
        float end=f.hub;
        float w=edge?3.3f:main?2.5f:1.5f;
        line(c,23,0,end,0,main?0xee513f2c:0xb24e3e2c,w);
        line(c,23,0,end,0,main?0xffffdf97:0xfff3cf89,w*.55f);
        if(main){
            line(c,24,-.35f,end-2,-.35f,0xfffff2cd,.5f);
            p.setStyle(Paint.Style.FILL);p.setColor(0xff705030);c.drawCircle(end-3,0,1.85f,p);
            p.setColor(0xffffe7a9);c.drawCircle(end-3,0,1.18f,p);
        }
        c.restore();
    }
    void hub(Canvas c){
        for(int i=0;i<=f.inner;i++)rib(c,f.mainRib(i),true,i==0 || i==f.inner);
        for(float a:f.outerRibs)rib(c,a,false,false);
    }
    void landscape(Canvas c){
        outline(0);fill(c,night?0xff173c46:0xfff5f1e3);
        c.save();c.clipPath(wedge);
        float span=f.outer==0?159:214;paper.set(0,-span,span,span);
        p.setColor(0xffffffff);p.setFilterBitmap(true);c.drawBitmap(art,null,paper,p);
        for(int i=0;i<f.count;i++){
            float lo=f.low(i),hi=f.high(i),angle=f.angle(i),step=f.step(i);
            // Separate the wash from the ribs so the fish cross the tier boundary.
            c.save();c.rotate(angle);
            segment(lo,hi,-step/2,step);p.setShader(folds[i<f.inner?0:1]);fill(c,0xffffffff);p.setShader(null);
            c.rotate(-step/2);
            line(c,lo,0,hi,0,0x71674a2c,.47f);line(c,lo,.7f,hi,.7f,0x94fff2c2,.44f);c.restore();
            if(i==pressed){segment(lo,hi,angle-step/2,step);fill(c,night?0x55f3d597:0x657eb5a3);stroke(c,0xffb5975a,1);}
        }
        if(f.outer>0){
            float s=f.split;strokeArc(c,s,f.start(f.inner),0x9eb58a51,.6f);
            for(int side=-1;side<=1;side+=2){
                c.save();c.rotate(side*f.start(f.inner));line(c,s,0,f.extent,0,0xffc6a469,2);c.restore();
            }
        }
        c.restore();outline(0);stroke(c,0xff775637,3.8f);stroke(c,0xffe7ca8f,3);stroke(c,0xff305a53,1.7f);stroke(c,0xffffe9b3,.55f);
        outline(4);stroke(c,0xcbba925d,.63f);
        for(int i=f.outer==0?0:f.inner;i<f.count;i++){
            c.save();c.rotate(f.angle(i));float x=f.extent-6;
            wedge.rewind();wedge.moveTo(x-2,0);wedge.lineTo(x,-4);wedge.lineTo(x+2,0);wedge.lineTo(x,4);wedge.close();
            fill(c,0xffffefc5);stroke(c,0xffae7d45,.7f);c.restore();
        }
    }
    void strokeArc(Canvas c,float s,float a,int color,float width){
        p.setStyle(Paint.Style.STROKE);p.setColor(color);p.setStrokeWidth(width);c.drawArc(-s,-s,s,s,a,-2*a,false,p);
    }
    void caption(Canvas c,String text,float x,float y,float size,float width,int color,Typeface face){
        p.setStyle(Paint.Style.FILL);p.setTypeface(face);p.setColor(color);p.setTextSize(size);
        float w=p.measureText(text);
        if(w>width){p.setTextSize(Math.max(10,.975f*size*width/w));text=TextUtils.ellipsize(text,paintForText(),width,TextUtils.TruncateAt.END).toString();}
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setColor(night?0xe2193b43:0xeafdf8e8);c.drawText(text,x,y,p);
        p.setStyle(Paint.Style.FILL);p.setColor(color);c.drawText(text,x,y,p);
    }
    android.text.TextPaint paintForText(){return new android.text.TextPaint(p);}
    void legend(Canvas c,int i){
        double theta=Math.toRadians(f.angle(i));
        boolean outer=i>=f.inner;
        float r=outer?179:f.outer>0?92:123;
        float x=f.sign*r*(float)Math.cos(theta),y=r*(float)Math.sin(theta);
        float width=outer?Math.min(50,f.step(i)*2.55f):47;
        if(Math.abs(f.angle(i))>66)width=Math.min(width,43);
        String name=titles[i];p.setTypeface(bold);p.setTextSize(11.5f);
        int cut=name.indexOf(' ');
        boolean wrap=cut>0 && cut<name.length()-1 && p.measureText(name)>width;
        if(wrap)y-=2;
        float gy=y-(wrap?10:7);
        c.save();c.translate(x,y);p.setStyle(Paint.Style.FILL);p.setColor(0xffffffff);p.setShader(halo);c.drawCircle(0,0,29,p);p.setShader(null);c.restore();
        if(symbols[i]>=0){
            int sx=symbols[i]*96,sy=night?96:0;source.set(sx,sy,sx+96,sy+96);
            paper.set(x-12,gy-12,x+12,gy+12);p.setColor(0xffffffff);c.drawBitmap(atlas,source,paper,p);
        }else caption(c,marks[i],x,gy+5,15,21,night?0xffffbc79:0xff944c39,Typeface.SERIF);
        if(wrap){
            caption(c,name.substring(0,cut),x,y+6,11,width,ink,bold);
            caption(c,name.substring(cut+1),x,y+18,11,width,ink,bold);
        }else caption(c,name,x,y+13,12,width,ink,bold);
    }
    protected void onDraw(Canvas c){
        if(f.unit<=0)return;
        c.save();c.translate(f.x,f.y);c.scale(f.unit,f.unit);
        c.save();c.scale(f.sign,1);hub(c);landscape(c);c.restore();
        for(int i=0;i<f.count;i++)legend(c,i);
        float u=f.sign*f.controlX,v=f.controlY;
        if(f.pages>1){
            p.setStyle(Paint.Style.FILL);p.setColor(0xffffdf9d);c.drawCircle(u,-v,17,p);
            p.setColor(0xff173b39);c.drawCircle(u,-v,16,p);
            caption(c,(f.page+1)+"/"+f.pages,u,-v+3,11,30,0xffffe9ad,bold);
        }
        p.setStyle(Paint.Style.FILL);p.setColor(0xffffdf9d);c.drawCircle(u,v,13.5f,p);
        p.setColor(0xff1e514a);c.drawCircle(u,v,12.5f,p);
        source.set(264,240,360,336);paper.set(u-12,v-12,u+12,v+12);p.setColor(0xffffffff);c.drawBitmap(atlas,source,paper,p);
        c.restore();
    }
    void choose(int at,boolean longPress){
        Jade.ui.post(()->{
            if(host.page!=this || Jade.live!=host)return;
            if(at==FanLayout.NEXT){host.fanPage=(f.page+1)%f.pages;host.open(false);}
            else if(at==FanLayout.MANAGE)host.open(true);
            else if(at>=0)host.launch(ids[at],longPress);
            else host.close();
        });
    }
    public boolean performClick(){super.performClick();choose(pressed,false);return true;}
    public boolean performLongClick(){if(pressed<0 || !ids[pressed].equals("keys"))return false;choose(pressed,true);return true;}
    public boolean onTouchEvent(MotionEvent e){
        int at=f.hit(e.getX(),e.getY());
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                pressed=at;held=cancelled=false;
                if(at>=0 && ids[at].equals("keys"))postDelayed(hold,480);break;
            case MotionEvent.ACTION_MOVE:
                if(pressed==at)break;
                cancelled=true;removeCallbacks(hold);break;
            case MotionEvent.ACTION_UP:
                removeCallbacks(hold);if(!held&&!cancelled&&pressed==at)performClick();pressed=FanLayout.OUT;break;
            case MotionEvent.ACTION_CANCEL:case MotionEvent.ACTION_POINTER_DOWN:
                removeCallbacks(hold);pressed=FanLayout.OUT;cancelled=true;break;
        }
        invalidate();return true;
    }
    protected void onDetachedFromWindow(){
        getViewTreeObserver().removeOnPreDrawListener(this);removeCallbacks(hold);super.onDetachedFromWindow();
    }
}
