package com.guigugame.modbridge;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import android.util.Log;
import android.view.*;
import android.widget.*;
import android.widget.LinearLayout.LayoutParams;
import java.io.*;

public final class InkPanel {
    static final int FULL=-1, AUTO=-2;
    final Activity a;
    final boolean night;
    boolean crane;
    final int page, paper, text, muted, jade, border, sky, red, accent, pad, width;
    final float density;
    final Typeface serif=Typeface.create("serif", Typeface.BOLD);
    final Typeface medium=Typeface.create("serif", Typeface.NORMAL);
    InkPanel(Activity a, boolean night) {
        this.a=a; this.night=night;
        crane=a.getSharedPreferences("ink-art",0).getBoolean("crane",false);
        density=a.getResources().getDisplayMetrics().density;
        width=a.getResources().getConfiguration().screenWidthDp;
        pad=dp(width<355?29:33);
        shaft=dp(a.getResources().getConfiguration().screenHeightDp<500?20:36);
        page=sky=night?0xff192d34:0xfff5e9cd;
        paper=night?0xff213a40:0xfffbefd8;
        text=night?0xffffedc9:0xff1f302b;
        muted=night?0xffd0c8ae:0xff62523c;
        jade=night?0xffafdbca:0xff21594a;
        border=night?0xff948161:0xffb99b66;
        red=accent=night?0xffffb081:0xff9a301d;
    }
    int dp(float n){return Math.round(n*density);}
    GradientDrawable tile(int fill,int edge,int radius){
        GradientDrawable g=new GradientDrawable();g.setColor(fill);g.setCornerRadius(dp(radius));
        if(edge!=0)g.setStroke(Math.max(1,dp(.7f)),edge);
        return g;
    }
    ColorStateList colors(int on,int off){
        return new ColorStateList(new int[][]{{-android.R.attr.state_enabled},{android.R.attr.state_checked},{}},new int[]{(off&0xffffff)|0x70000000,on,off});
    }
    void label(TextView t,float sp,int color,Typeface face){
        t.setTextSize(sp);t.setTypeface(face);t.setTextColor(color);t.setLineSpacing(0,1f);
        t.setIncludeFontPadding(false);t.setLetterSpacing(0);t.setSingleLine(false);t.setEllipsize(null);
    }
    void button(Button b,int fg,int fill,int stroke,int radius,int size,int height){
        b.setAllCaps(false);b.setStateListAnimator(null);b.setElevation(0);b.setBackgroundTintList(null);
        label(b,size,fg,serif);b.setTextColor(colors(fg,fg));b.setGravity(Gravity.CENTER);
        b.setMinWidth(0);b.setMinimumWidth(0);b.setMinimumHeight(dp(height));b.setMinHeight(dp(height));
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(night?0x30ffffff:0x23196257),tile(fill,stroke,radius),tile(-1,0,radius)));
        b.setPadding(dp(3),dp(6),dp(3),dp(6));b.setCompoundDrawablePadding(dp(4));
        b.setCompoundDrawableTintList(colors(fg,fg));
    }
    void line(View v,int top){LayoutParams p=new LayoutParams(FULL,AUTO);p.topMargin=dp(top);v.setLayoutParams(p);}
    final int desk=0xff101f1f;
    final int shaft;
    Bitmap river,rod,stroke;
    Bitmap read(String path,int sample){
        try(InputStream in=a.getAssets().open(path)){
            BitmapFactory.Options opt=new BitmapFactory.Options();opt.inSampleSize=sample;
            return BitmapFactory.decodeStream(in,null,opt);
        }catch(IOException ex){Log.w("InkPanel",path,ex);return null;}
    }
    Drawable scrollPaper(){
        if(river==null)river=read(crane?(night?"modbridge/ui/lake1.jpg":"modbridge/ui/lake0.jpg"):night?"modbridge/ui/moon.jpg":"modbridge/ui/river.jpg",width<340?2:1);
        if(rod==null)rod=read("modbridge/ui/rod.png",1);
        return new Silk(0);
    }
    Drawable leaf(boolean selected){return new Silk(selected?2:1);}
    int wash(){return (page&0xffffff)|0xcc000000;}
    int edge(){return (border&0xffffff)|0x99000000;}
    final class Silk extends Drawable {
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        final Path diamond=new Path();final RectF rect=new RectF();final Rect src=new Rect();
        final int part;
        Silk(int part){this.part=part;}
        public void setAlpha(int a){p.setAlpha(a);}
        public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
        public int getOpacity(){return PixelFormat.TRANSLUCENT;}
        void mark(Canvas c,float x,float y,float size,int color){
            diamond.reset();diamond.moveTo(x-size,y);diamond.lineTo(x,y-size);diamond.lineTo(x+size,y);
            diamond.lineTo(x,y+size);diamond.close();p.setColor(color);c.drawPath(diamond,p);
        }
        void rule(Canvas c,float w,float y){
            p.setColor(border);c.drawLine(3,y,w-3,y,p);mark(c,3,y,3,border);mark(c,w-3,y,3,border);
        }
        void band(Canvas c,float x,float h){
            p.setColor(0xff344b40);c.drawRect(x,0,x+9,h,p);p.setColor(0xffb5924f);
            c.drawLine(x+1,0,x+1,h,p);c.drawLine(x+8,0,x+8,h,p);
            for(float y=4;y<h;y+=12){mark(c,x+4.5f,y,2.4f,0xff968054);mark(c,x+4.5f,y,1.4f,0xff344b40);}
        }
        void roller(Canvas c,float w,float height,boolean top){
            int n=c.save();if(!top){c.translate(0,height);c.scale(1,-1);}
            float h=shaft/density;
            p.setColor(desk);c.drawRect(0,0,w,h,p);
            if(rod!=null){
                // Preserve both end caps at every width. The paper starts 25 dp from the edge.
                src.set(0,0,128,144);rect.set(0,0,32,h);c.drawBitmap(rod,src,rect,p);
                src.set(128,0,1432,144);rect.set(32,0,w-32,h);c.drawBitmap(rod,src,rect,p);
                src.set(1432,0,1560,144);rect.set(w-32,0,w,h);c.drawBitmap(rod,src,rect,p);
            }
            c.restoreToCount(n);
        }
        public void draw(Canvas c){
            Rect b=getBounds();if(b.isEmpty())return;
            int n=c.save();c.translate(b.left,b.top);c.scale(density,density);
            float w=b.width()/density,h=b.height()/density;p.setStrokeWidth(.75f);
            if(part==0){
                p.setColor(desk);c.drawRect(0,0,w,h,p);rect.set(25,0,w-25,h);
                p.setColor(page);c.drawRect(rect,p);
                if(river!=null)c.drawBitmap(river,null,rect,p);
                band(c,16,h);band(c,w-25,h);
                roller(c,w,h,true);roller(c,w,h,false);
            }else if(part==1 || part==2){
                if(part==2){p.setColor((accent&0xffffff)|0x19000000);c.drawRect(0,0,w,h,p);p.setColor(accent);c.drawRect(0,0,3,h,p);}
                p.setColor(edge());c.drawLine(4,h-.6f,w-4,h-.6f,p);
            }else if(part==3){
                rule(c,w,3);rule(c,w,h-3);
                for(int i=1;i<3;i++){float x=w*i/3;p.setColor(border);c.drawLine(x,h/2-10,x,h/2+10,p);mark(c,x,h/2,3,border);}
            }else if(part==4){rule(c,w,h-3);}
            else if(part==5){
                rect.set(0,0,w,h);p.setColor(0xff922916);
                if(stroke!=null)c.drawBitmap(stroke,null,rect,p);else c.drawRect(rect,p);
            }else if(part==6 || part==7){
                boolean on=part==6;int ink=on?jade:muted;
                p.setColor(ink);p.setStyle(on?Paint.Style.FILL:Paint.Style.STROKE);p.setStrokeWidth(1);
                rect.set(w/2-16,h/2-16,w/2+16,h/2+16);c.drawOval(rect,p);
                p.setStyle(Paint.Style.STROKE);p.setColor(on?page:ink);p.setStrokeWidth(.75f);
                rect.inset(3,3);c.drawOval(rect,p);p.setStyle(Paint.Style.FILL);
                p.setTypeface(serif);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(12);
                c.drawText(on?"Bật":"Tắt",w/2,h/2-(p.descent()+p.ascent())/2,p);
            }
            c.restoreToCount(n);
        }
    }
    void plaque(Button b){
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x339b814d),leaf(false),tile(-1,0,1)));
    }
    void launchStyle(Button b){
        if(stroke==null)stroke=read("modbridge/ui/stroke.png",1);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x36fff4d8),new Silk(5),null));
        b.setTypeface(serif);b.setCompoundDrawables(null,null,null,null);
    }
    // Position the hit target from the same art rectangle used by the painter.
    static final class SkyLayout {
        final int w,h,cx,cy;
        SkyLayout(int width,int height){this(width,height,false);}
        SkyLayout(int width,int height,boolean crane){
            w=Math.min(width,Math.round(height*1440f/704));h=Math.round(w*704f/1440);
            cx=(width-w)/2+Math.round(w*1020f/1440);cy=(height-h)/2+Math.round(h*(crane?304f:190f)/704);
        }
        int buttonLeft(int size){return Math.max(0,cx-size/2);}
        int buttonTop(int size){return Math.max(0,cy-size/2);}
    }
    static final class Landscape extends Drawable {
        final Bitmap art;final Paint p=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.ANTI_ALIAS_FLAG);
        final Rect dest=new Rect();final int sky,disc;
        Landscape(Bitmap art,int sky,int disc){this.art=art;this.sky=sky;this.disc=disc;}
        public void draw(Canvas c){
            Rect b=getBounds();p.setColor(sky);c.drawRect(b,p);
            SkyLayout s=new SkyLayout(b.width(),b.height());int x=b.left+(b.width()-s.w)/2,y=b.top+(b.height()-s.h)/2;
            dest.set(x,y,x+s.w,y+s.h);
            if(art!=null)c.drawBitmap(art,null,dest,p);
            else{p.setColor(disc);c.drawCircle(b.left+s.cx,b.top+s.cy,s.w*113f/1440,p);}
        }
        public void setAlpha(int i){p.setAlpha(i);}
        public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
        public int getOpacity(){return PixelFormat.OPAQUE;}
    }
    Bitmap painting(){
        return read(crane?(night?"modbridge/ui/crane1.png":"modbridge/ui/crane0.png"):
            (night?"modbridge/ui/night.png":"modbridge/ui/dawn.png"),width<340?2:1);
    }
    void header(LinearLayout body,LinearLayout head,TextView title,TextView count){
        Button dark=(Button)head.getChildAt(1),light=(Button)head.getChildAt(2);
        final Button mode=night?light:dark;head.removeView(night?dark:light);
        mode.setContentDescription(night?"Mặt trăng, chuyển sang giao diện sáng":"Mặt trời, chuyển sang giao diện tối");
        button(mode,text,0,0,32,12,48);mode.setText("");mode.setPadding(0,0,0,0);
        mode.setCompoundDrawables(null,null,null,null);mode.setLayoutParams(new LayoutParams(dp(48),dp(48)));
        Bitmap art=painting();
        head.setBackground(new Landscape(art,sky,night?0xffffe5a4:0xffc23f26));
        head.setPadding(0,0,0,0);head.setBaselineAligned(false);head.setGravity(Gravity.TOP|Gravity.LEFT);
        title.setText("Quỷ Cốc Bát Hoang");label(title,18,text,serif);
        if(art!=null){title.setVisibility(View.GONE);head.setContentDescription(title.getText());}
        else title.setLayoutParams(new LayoutParams(0,AUTO,1));
        LayoutParams h=new LayoutParams(FULL,dp(Math.min(244,Math.max(94,(width-50)*704f/1440))));
        h.setMargins(dp(25)-pad,0,dp(25)-pad,0);head.setLayoutParams(h);
        head.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            SkyLayout scene=new SkyLayout(r-l,b-t,crane);
            int size=Math.max(dp(48),Math.round(scene.w*(crane?296f:240f)/1440));
            if(mode.getLayoutParams().width!=size)mode.setLayoutParams(new LayoutParams(size,size));
            mode.setX(scene.buttonLeft(size));mode.setY(scene.buttonTop(size));
        });
        body.getChildAt(1).setVisibility(View.GONE);body.removeView(count);
        label(count,12,muted,Typeface.DEFAULT);count.setPadding(0,dp(3),0,0);
    }
    void setup(final LinearLayout body,ScrollView scroll){
        LinearLayout head=(LinearLayout)body.getChildAt(0),actions=a.findViewById(0x7f060025),tools=a.findViewById(0x7f0600e7);
        TextView title=a.findViewById(0x7f0600ac),count=a.findViewById(0x7f0600e6),status=a.findViewById(0x7f0600e0);
        TextView section=(TextView)body.getChildAt(5),foot=(TextView)body.getChildAt(8);
        Button launch=a.findViewById(0x7f0600e1);LinearLayout bar=(LinearLayout)launch.getParent();
        Window win=a.getWindow();win.setStatusBarColor(desk);win.setNavigationBarColor(desk);
        View decor=win.getDecorView();int mask=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if(Build.VERSION.SDK_INT>=26)mask|=View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        int f=decor.getSystemUiVisibility();decor.setSystemUiVisibility(f&~mask);
        View root=(View)scroll.getParent();
        if(Build.VERSION.SDK_INT>=35){
            root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener(){
                public WindowInsets onApplyWindowInsets(View v,WindowInsets in){
                    v.setPadding(in.getSystemWindowInsetLeft(),in.getSystemWindowInsetTop(),in.getSystemWindowInsetRight(),in.getSystemWindowInsetBottom());
                    return in;
                }
            });
            root.requestApplyInsets();
        }
        root.setBackgroundColor(desk);scroll.setBackground(scrollPaper());body.setBackgroundColor(0);
        scroll.setClipToPadding(true);scroll.setPadding(0,shaft,0,shaft+dp(64));
        body.setClipToPadding(false);body.setPadding(pad,0,pad,0);
        line(actions,0);actions.setBaselineAligned(false);actions.setBackground(new Silk(3));
        String[] labels={"Nhập ZIP","Thư mục","Chẩn đoán"};
        for(int i=0;i<3;i++){
            Button b=(Button)actions.getChildAt(i);b.setCompoundDrawables(null,null,null,null);
            button(b,jade,0,0,0,width<355?12:14,52);b.setTypeface(serif);b.setText(labels[i]);
            b.setLayoutParams(new LayoutParams(0,FULL,1f));
        }
        line(status,4);status.setBackground(null);status.setGravity(Gravity.CENTER);status.setPadding(0,dp(3),0,dp(3));
        label(status,12,muted,Typeface.DEFAULT);
        section.setText("Mod của tôi");label(section,17,text,serif);section.setCompoundDrawables(null,null,null,null);
        line(a.findViewById(0x7f0600df),0);line(tools,4);
        tools.setOrientation(LinearLayout.VERTICAL);tools.setVisibility(View.GONE);
        for(int i=0;i<tools.getChildCount();i++){
            Button b=(Button)tools.getChildAt(i);button(b,jade,0,0,0,13,48);plaque(b);
            if("modbridge-repair-gallery".equals(b.getTag()))b.setText("Ẩn ảnh mod khỏi Thư viện");
            if("modbridge-storage-maintenance".equals(b.getTag()))b.setText("Dung lượng & dọn dẹp");
            b.setLayoutParams(new LayoutParams(FULL,AUTO));
        }
        Button artChoice=new Button(a);
        button(artChoice,jade,0,0,0,14,48);plaque(artChoice);
        artChoice.setText(crane?"Đổi tranh   ·   Hạc Mây   ›":"Đổi tranh   ·   Sơn Hà   ›");
        artChoice.setOnClickListener(v->{
            crane=!crane;
            Bitmap next=painting();
            if(next==null){crane=!crane;return;}
            a.getSharedPreferences("ink-art",0).edit().putBoolean("crane",crane).apply();
            river=null;scroll.setBackground(scrollPaper());
            head.setBackground(new Landscape(next,sky,night?0xffffe5a4:0xffc23f26));
            head.requestLayout();
            artChoice.setText(crane?"Đổi tranh   ·   Hạc Mây   ›":"Đổi tranh   ·   Sơn Hà   ›");
            scroll.post(()->scroll.smoothScrollTo(0,0));
        });
        tools.addView(artChoice,0,new LayoutParams(FULL,AUTO));
        LinearLayout menu=new LinearLayout(a);menu.setBaselineAligned(false);
        body.addView(menu,body.indexOfChild(tools));line(menu,4);
        Button runtime=new Button(a),maintenance=new Button(a);
        for(Button b:new Button[]{runtime,maintenance}){
            button(b,jade,0,0,0,width<355?12:14,48);plaque(b);
            menu.addView(b,new LayoutParams(0,AUTO,1f));
        }
        runtime.setText("Quản lý runtime  ›");runtime.setOnClickListener(v->ModuleUi.show(a));
        maintenance.setText("Bảo trì  ▾");
        maintenance.setOnClickListener(v->{
            boolean open=tools.getVisibility()!=View.VISIBLE;
            tools.setVisibility(open?View.VISIBLE:View.GONE);
            maintenance.setText(open?"Bảo trì  ▴":"Bảo trì  ▾");
            if(open)tools.post(()->tools.requestRectangleOnScreen(new Rect(0,0,tools.getWidth(),tools.getHeight())));
        });
        line(foot,5);foot.setBackground(tile(wash(),0,0));foot.setPadding(dp(5),dp(4),dp(5),dp(4));
        foot.setText("Hãy lưu tiến trình trước khi khởi động lại game.");label(foot,12,muted,Typeface.DEFAULT);
        bar.setElevation(0);bar.setBackground(null);bar.setPadding(pad,0,pad,shaft+dp(5));bar.getChildAt(0).setVisibility(View.GONE);
        line(launch,2);button(launch,0xfffff2cf,0,0,0,width<355?15:17,60);launchStyle(launch);
        launch.setPadding(dp(8),dp(11),dp(8),dp(11));
        bar.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            int bottom=b-t;if(scroll.getPaddingBottom()!=bottom)scroll.setPadding(0,shaft,0,bottom);
        });
        header(body,head,title,count);OrderUi.header(this,body,section,count);
    }
    // A fresh InkPanel may bind additional rows during a later render.
    @SuppressWarnings("unchecked")
    static Disclosure<View> disclosures(LinearLayout list){
        Object tag=list.getTag(list.getId());
        Disclosure<View> state=tag instanceof Disclosure?(Disclosure<View>)tag:new Disclosure<>();
        if(state.current()!=null && state.current().getParent()!=list)state.clear();
        list.setTag(list.getId(),state);
        return state;
    }
    Bitmap original(View pic){
        if(!(pic instanceof ImageView) || pic.getVisibility()!=View.VISIBLE)return null;
        Drawable drawable=((ImageView)pic).getDrawable();
        if(!(drawable instanceof BitmapDrawable))return null;
        Bitmap image=((BitmapDrawable)drawable).getBitmap();
        return image==null || image.isRecycled()?null:image;
    }
    void showCover(LinearLayout extra,Bitmap image,String title,int itemWidth){
        int inset=dp(4);
        int[] box=Disclosure.fit(image.getWidth(),image.getHeight(),
            itemWidth-extra.getPaddingLeft()-extra.getPaddingRight()-2*inset,
            dp(a.getResources().getConfiguration().screenHeightDp),dp(300));
        if(box==null)return;
        ImageView art=new ImageView(a);
        art.setImageBitmap(image);art.setScaleType(ImageView.ScaleType.FIT_CENTER);
        art.setContentDescription("Ảnh giới thiệu "+title);
        art.setBackground(tile(wash(),border,3));art.setPadding(inset,inset,inset,inset);
        LayoutParams frame=new LayoutParams(box[0]+2*inset,box[1]+2*inset);
        frame.gravity=Gravity.CENTER_HORIZONTAL;frame.bottomMargin=dp(8);
        extra.addView(art,0,frame);
    }
    void card(View v,Disclosure<View> state){
        if(v instanceof TextView){
            TextView empty=(TextView)v;label(empty,14,muted,medium);empty.setGravity(Gravity.CENTER);
            empty.setText("Chưa có mod\n\nNhập ZIP hoặc thư mục xuất từ PC có chứa ModExportData.cache.");
            empty.setPadding(dp(18),dp(22),dp(18),dp(22));empty.setBackground(leaf(false));return;
        }
        LinearLayout item=(LinearLayout)v;
        // An already bound card consists of the header and one disclosure panel.
        if(item.getChildCount()!=3)return;
        LinearLayout row=(LinearLayout)item.getChildAt(0),tail=(LinearLayout)item.getChildAt(2);
        TextView title=(TextView)row.getChildAt(1),details=(TextView)item.getChildAt(1),note=(TextView)tail.getChildAt(0);
        Switch sw=(Switch)row.getChildAt(2);Button remove=(Button)tail.getChildAt(1);View pic=row.getChildAt(0);
        row.removeAllViews();tail.removeAllViews();item.removeAllViews();
        item.setGravity(Gravity.START);item.setBackground(leaf(false));item.setPadding(0,0,0,0);line(item,0);
        LinearLayout summary=new LinearLayout(a),extra=new LinearLayout(a);
        summary.setBaselineAligned(false);summary.setGravity(Gravity.CENTER_VERTICAL);
        extra.setOrientation(LinearLayout.VERTICAL);extra.setVisibility(View.GONE);
        extra.setPadding(dp(10),dp(4),dp(10),dp(6));
        item.addView(summary,new LayoutParams(FULL,AUTO));item.addView(extra,new LayoutParams(FULL,AUTO));
        // Only the left part expands. The switch and remove button are independent siblings.
        LinearLayout tap=new LinearLayout(a);tap.setBaselineAligned(false);tap.setGravity(Gravity.CENTER_VERTICAL);
        tap.setPadding(0,dp(9),0,dp(9));tap.setMinimumHeight(dp(72));tap.setFocusable(true);
        tap.setBackground(new RippleDrawable(ColorStateList.valueOf(0x239b814d),null,tile(-1,0,2)));
        summary.addView(tap,new LayoutParams(0,AUTO,1f));
        int size=width<355?30:38;LayoutParams image=new LayoutParams(dp(size),dp(size));image.rightMargin=dp(8);
        pic.setBackground(tile(paper,edge(),size));pic.setClipToOutline(true);pic.setClickable(false);tap.addView(pic,image);
        row.setOrientation(LinearLayout.VERTICAL);row.setPadding(0,0,dp(2),0);row.setGravity(Gravity.START);
        tap.addView(row,new LayoutParams(0,AUTO,1f));
        label(title,15,text,serif);label(details,12,muted,Typeface.DEFAULT);
        String n=note.getText().toString();label(note,12,n.contains("Thất bại")||n.contains("Chưa hoàn tất")?red:jade,Typeface.DEFAULT);
        for(TextView t:new TextView[]{title,note}){
            t.setPadding(0,t==title?0:dp(3),0,0);t.setMaxLines(2);t.setEllipsize(android.text.TextUtils.TruncateAt.END);
            row.addView(t,new LayoutParams(FULL,AUTO));
        }
        TextView arrow=new TextView(a);label(arrow,14,jade,Typeface.DEFAULT);arrow.setText("▾");arrow.setGravity(Gravity.CENTER);
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);tap.addView(arrow,new LayoutParams(dp(18),AUTO));
        LoadPlan.Row mod=item.getTag() instanceof LoadPlan.Row?(LoadPlan.Row)item.getTag():null;
        int visibility=pic.getVisibility();
        String description="Xem chi tiết "+title.getText()+". "+n;
        tap.setContentDescription(description);
        Runnable collapse=()->{
            arrow.setText("▾");tap.setContentDescription(description);
            title.setMaxLines(2);note.setMaxLines(2);pic.setVisibility(visibility);
            item.setBackground(leaf(false));extra.setVisibility(View.GONE);
            // The header owns the original bitmap. Drop only the expanded view.
            if(extra.getChildAt(0) instanceof ImageView)extra.removeViewAt(0);
        };
        tap.setOnClickListener(clicked->{
            if(!state.toggle(item,collapse))return;
            arrow.setText("▴");tap.setContentDescription("Thu gọn "+title.getText()+". "+n);
            title.setMaxLines(Integer.MAX_VALUE);note.setMaxLines(Integer.MAX_VALUE);
            item.setBackground(leaf(true));extra.setVisibility(View.VISIBLE);
            if(extra.getChildCount()==0 || Boolean.FALSE.equals(extra.getTag()))
                fillDetails(extra,mod,title.getText().toString(),details,tap,state);
            Bitmap cover=original(pic);
            if(cover!=null){
                showCover(extra,cover,title.getText().toString(),item.getWidth());
                if(extra.getChildAt(0) instanceof ImageView)pic.setVisibility(View.GONE);
            }
            // Wait for reflow, especially when a long description above just closed.
            item.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){
                public void onLayoutChange(View view,int l,int t,int r,int b,int ol,int ot,int or,int ob){
                    view.removeOnLayoutChangeListener(this);
                    if(state.current()!=item)return;
                    int focus=extra.getChildAt(0) instanceof ImageView?extra.getChildAt(0).getHeight()+dp(12):dp(115);
                    item.requestRectangleOnScreen(new Rect(0,0,item.getWidth(),Math.min(item.getHeight(),summary.getHeight()+focus)),true);
                }
            });
        });
        // Keep the native Switch, checked state, accessibility and repository callbacks.
        sw.setShowText(false);sw.setSwitchMinWidth(0);sw.setThumbDrawable(null);sw.setTrackDrawable(null);
        sw.setPadding(0,0,0,0);sw.setBackgroundTintList(null);
        StateListDrawable seal=new StateListDrawable();seal.addState(new int[]{android.R.attr.state_checked},new Silk(6));
        seal.addState(new int[]{},new Silk(7));sw.setBackground(seal);sw.setAlpha(sw.isEnabled()?1f:.45f);
        summary.addView(sw,new LayoutParams(dp(48),dp(48)));
        button(remove,red,0,0,0,13,48);remove.setText("Gỡ");remove.setPadding(0,0,0,0);
        remove.setContentDescription("Gỡ bỏ "+title.getText());summary.addView(remove,new LayoutParams(dp(48),AUTO));
    }
    private static final java.util.concurrent.Executor reader=java.util.concurrent.Executors.newSingleThreadExecutor();
    void paragraph(LinearLayout parent,String value,int sp,int color,Typeface font){
        TextView t=new TextView(a);label(t,sp,color,font);t.setText(value);t.setLineSpacing(dp(2),1f);
        parent.addView(t);line(t,5);
    }
    void fillDetails(LinearLayout extra,LoadPlan.Row mod,String title,TextView details,View tap,Disclosure<View> state){
        extra.removeAllViews();extra.setTag(Boolean.TRUE);
        LinearLayout info=new LinearLayout(a);info.setOrientation(LinearLayout.VERTICAL);extra.addView(info,new LayoutParams(FULL,AUTO));
        details.setPadding(0,dp(7),0,dp(3));extra.addView(details,new LayoutParams(FULL,AUTO));
        Button close=new Button(a);button(close,jade,0,0,0,13,48);close.setText("Thu gọn  ▴");
        close.setOnClickListener(v->{tap.performClick();tap.post(()->{if(tap.isAttachedToWindow() && state.current()==null)tap.requestRectangleOnScreen(new Rect(0,0,tap.getWidth(),tap.getHeight()),true);});});
        extra.addView(close,new LayoutParams(FULL,AUTO));
        if(mod==null){paragraph(info,"Không xác định được thư mục mod.",13,muted,medium);return;}
        paragraph(info,"Đang đọc thông tin…",13,muted,medium);
        reader.execute(()->{
            ModCache result=ModCache.read(mod.directory,a.getExternalFilesDir(null),mod.id);
            ModDetails d=result.data;
            V11Trace.event("mod.details id="+mod.id.substring(0,8)+" source="+result.status+" description="+(d!=null && !d.description.isEmpty()));
            a.runOnUiThread(()->{
                if(a.isDestroyed() || !info.isAttachedToWindow())return;
                info.removeAllViews();
                if(d==null){
                    extra.setTag(Boolean.FALSE);
                    String message;
                    switch(result.status){
                        case "missing":message="Không tìm thấy ModExportData.cache của mod này.";break;
                        case "oversize":message="ModExportData.cache vượt giới hạn đọc 16 MiB.";break;
                        case "no_project":message="Tệp xuất thiếu thông tin dự án.";break;
                        default:message="Không đọc được thông tin trong ModExportData.cache.";
                    }
                    paragraph(info,message,13,muted,medium);
                    return;
                }
                if(!d.name.isEmpty() && !title.equals(d.name))paragraph(info,d.name,15,text,serif);
                if(!d.author.isEmpty())paragraph(info,"Tác giả  ·  "+d.author,13,jade,medium);
                String fields=d.version.isEmpty()?"":"Phiên bản  "+d.version;
                if(!d.code.isEmpty())fields+=(fields.isEmpty()?"":"    ·    ")+"Mã  "+d.code;
                if(!fields.isEmpty())paragraph(info,fields,12,muted,Typeface.DEFAULT);
                if(d.description.isEmpty())paragraph(info,"Phần mô tả trong mod để trống.",13,muted,medium);
                else paragraph(info,d.description,14,text,medium);
            });
        });
    }
    public static void pending(Activity a){
        TextView status=a.findViewById(0x7f0600e0);
        if(status!=null && status.getText().toString().startsWith("Sẵn sàng"))
            status.setText(status.getText().toString().replace("Sẵn sàng.","Khởi động lại để áp dụng thay đổi."));
    }
    public static boolean render(Activity a,boolean night){
        try{
            ScrollView scroll=a.findViewById(0x7f0600e5);if(scroll==null)return false;
            LinearLayout body=(LinearLayout)scroll.getChildAt(0),cards=a.findViewById(0x7f0600df);
            InkPanel panel=new InkPanel(a,night);
            if(!"ink-v1".equals(body.getTag())){panel.setup(body,scroll);body.setTag("ink-v1");}
            Disclosure<View> state=disclosures(cards);
            for(int i=0;i<cards.getChildCount();i++)panel.card(cards.getChildAt(i),state);
            new OrderUi(panel).arrange();
            return true;
        }catch(RuntimeException e){Log.w("InkPanel","Layout",e);return false;}
    }
}
