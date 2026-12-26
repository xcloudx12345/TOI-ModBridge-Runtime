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
    final int page, paper, text, muted, jade, border, sky, red, accent, pad, width;
    final float density;
    final Typeface serif=Typeface.create("serif", Typeface.BOLD);
    final Typeface medium=Typeface.create("sans-serif-medium", Typeface.NORMAL);
    InkPanel(Activity a, boolean night) {
        this.a=a; this.night=night;
        density=a.getResources().getDisplayMetrics().density;
        width=a.getResources().getConfiguration().screenWidthDp;
        pad=dp(width<355?12:16);
        page=night?0xff101f22:0xfff6f4ed;
        sky=night?0xff14292c:0xfff6f2e7;
        paper=night?0xff192e31:0xfffffdf7;
        text=night?0xfff4edda:0xff193d3b;
        muted=night?0xffb1c4c1:0xff506461;
        jade=night?0xff9fddcb:0xff186257;
        border=night?0xff32494a:0xffd9ded4;
        red=night?0xffffad94:0xffa14432;
        accent=night?0xffedc583:0xffb64a32;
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
        label(b,size,fg,medium);b.setTextColor(colors(fg,fg));b.setGravity(Gravity.CENTER);
        b.setMinWidth(0);b.setMinimumWidth(0);b.setMinimumHeight(dp(height));b.setMinHeight(dp(height));
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(night?0x30ffffff:0x23196257),tile(fill,stroke,radius),tile(-1,0,radius)));
        b.setPadding(dp(3),dp(6),dp(3),dp(6));b.setCompoundDrawablePadding(dp(4));
        b.setCompoundDrawableTintList(colors(fg,fg));
    }
    void line(View v,int top){LayoutParams p=new LayoutParams(FULL,AUTO);p.topMargin=dp(top);v.setLayoutParams(p);}
    // Both paintings use the same 1600 x 416 artboard (history/art.py).
    // Fit to the bottom right, even when large fonts stretch the header.
    static final class SkyLayout {
        final int w,h,cx,cy;
        SkyLayout(int width,int height){
            w=Math.min(width,Math.round(height*1600f/416));h=Math.round(w*416f/1600);
            cx=width-w+Math.round(w*1230f/1600);cy=height-h+Math.round(h*96f/416);
        }
        int buttonLeft(int size){return Math.max(0,cx-size/2);}
        int buttonTop(int size){return Math.max(0,cy-size/2);}
    }
    static final class Landscape extends Drawable {
        final Bitmap art; final Paint p=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.ANTI_ALIAS_FLAG);
        final int sky,disc;
        Landscape(Bitmap art,int sky,int disc){this.art=art;this.sky=sky;this.disc=disc;}
        public void draw(Canvas c){
            Rect b=getBounds();p.setColor(sky);c.drawRect(b,p);
            SkyLayout scene=new SkyLayout(b.width(),b.height());
            if(art!=null){
                c.drawBitmap(art,null,new Rect(b.right-scene.w,b.bottom-scene.h,b.right,b.bottom),p);
            }else{
                p.setColor(disc);c.drawCircle(b.left+scene.cx,b.top+scene.cy,scene.w*59f/1600,p);
            }
        }
        public void setAlpha(int i){p.setAlpha(i);}
        public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
        public int getOpacity(){return PixelFormat.OPAQUE;}
    }
    void header(LinearLayout body,LinearLayout head,TextView title,TextView count){
        Button dark=(Button)head.getChildAt(1),light=(Button)head.getChildAt(2);
        // Keep the original XML click handler and its persisted theme preference.
        final Button mode=night?light:dark;head.removeView(night?dark:light);
        mode.setContentDescription(night?"Mặt trăng, chuyển sang giao diện sáng":"Mặt trời, chuyển sang giao diện tối");
        mode.setText("");mode.setStateListAnimator(null);mode.setElevation(0);mode.setBackgroundTintList(null);
        mode.setMinWidth(0);mode.setMinHeight(0);mode.setPadding(0,0,0,0);
        mode.setBackground(new RippleDrawable(ColorStateList.valueOf(night?0x40fadb96:0x30ce563b),null,tile(-1,0,24)));
        mode.setLayoutParams(new LayoutParams(dp(48),dp(48)));
        head.setBaselineAligned(false);head.setGravity(Gravity.CENTER_VERTICAL);
        Bitmap art=null;
        try(InputStream in=a.getAssets().open(night?"modbridge/ui/night.png":"modbridge/ui/dawn.png")){
            art=BitmapFactory.decodeStream(in);
        }catch(IOException e){Log.w("InkPanel","Landscape",e);}
        head.setBackground(new Landscape(art,sky,night?0xfffadb96:0xffce563b));
        head.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){
            public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob){
                SkyLayout scene=new SkyLayout(r-l,b-t);
                mode.setX(scene.buttonLeft(mode.getWidth()));mode.setY(scene.buttonTop(mode.getHeight()));
            }
        });
        head.setPadding(pad,dp(6),0,dp(6));head.setMinimumHeight(dp(Math.min(116,Math.max(90,Math.round(width*.26f)))));
        LayoutParams h=new LayoutParams(FULL,AUTO);h.setMargins(-pad,0,-pad,0);head.setLayoutParams(h);
        LinearLayout words=new LinearLayout(a);words.setOrientation(LinearLayout.VERTICAL);
        title.setText("Quỷ Cốc Bát Hoang");label(title,width<355?18:width<392?20:22,text,serif);
        label(count,13,muted,Typeface.DEFAULT);count.setPadding(0,dp(4),0,0);
        body.getChildAt(1).setVisibility(View.GONE);body.removeView(count);head.removeView(title);
        words.addView(title,new LayoutParams(FULL,AUTO));words.addView(count,new LayoutParams(FULL,AUTO));
        words.setPadding(0,dp(7),dp(Math.round(Math.min(width,446)*.23125f)-16),dp(7));
        head.addView(words,0,new LayoutParams(0,AUTO,1f));
    }
    void setup(final LinearLayout body,ScrollView scroll){
        LinearLayout head=(LinearLayout)body.getChildAt(0),actions=a.findViewById(0x7f060025),tools=a.findViewById(0x7f0600e7);
        TextView title=a.findViewById(0x7f0600ac),count=a.findViewById(0x7f0600e6),status=a.findViewById(0x7f0600e0);
        TextView section=(TextView)body.getChildAt(5),foot=(TextView)body.getChildAt(8);
        Button launch=a.findViewById(0x7f0600e1);LinearLayout bar=(LinearLayout)launch.getParent();
        Window win=a.getWindow();win.setStatusBarColor(sky);win.setNavigationBarColor(Build.VERSION.SDK_INT>=26?page:0xff14292c);
        View decor=win.getDecorView();int mask=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if(Build.VERSION.SDK_INT>=26)mask|=View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        int f=decor.getSystemUiVisibility();decor.setSystemUiVisibility(night?f&~mask:f|mask);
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
        root.setBackgroundColor(page);scroll.setBackgroundColor(page);
        body.setClipToPadding(false);body.setPadding(pad,0,pad,dp(90));
        line(actions,12);actions.setBaselineAligned(false);
        for(int i=0;i<3;i++){
            Button b=(Button)actions.getChildAt(i);Drawable icon=b.getCompoundDrawables()[1];
            button(b,jade,paper,border,12,width<355?12:13,64);
            if(icon!=null){icon.setBounds(0,0,dp(22),dp(22));b.setCompoundDrawables(null,icon,null,null);}
            LayoutParams p=new LayoutParams(0,FULL,1f);if(i>0)p.leftMargin=dp(8);b.setLayoutParams(p);
        }
        line(status,9);status.setBackground(null);status.setGravity(Gravity.CENTER);status.setPadding(0,0,0,0);
        label(status,12,muted,Typeface.DEFAULT);
        section.setText("Mod của tôi");label(section,18,text,serif);line(section,13);
        GradientDrawable mark=tile(accent,0,2);mark.setBounds(0,0,dp(4),dp(16));
        section.setCompoundDrawables(mark,null,null,null);section.setCompoundDrawablePadding(dp(8));
        line(a.findViewById(0x7f0600df),8);line(tools,2);
        tools.setOrientation(LinearLayout.HORIZONTAL);tools.setBaselineAligned(false);
        for(int i=0;i<tools.getChildCount();i++){
            Button b=(Button)tools.getChildAt(i);button(b,jade,0,border,10,13,48);
            if("modbridge-repair-gallery".equals(b.getTag()))b.setText("Sửa hiển thị thư viện");
            if("modbridge-storage-maintenance".equals(b.getTag()))b.setText("Dung lượng & dọn dẹp");
            LayoutParams p=new LayoutParams(0,FULL,1f);if(i>0)p.leftMargin=dp(8);b.setLayoutParams(p);
        }
        Button runtime=new Button(a);runtime.setText("Quản lý runtime  ›");
        button(runtime,jade,0,0,10,13,48);line(runtime,4);
        runtime.setOnClickListener(new View.OnClickListener(){public void onClick(View v){ModuleUi.show(a);}});
        body.addView(runtime,body.indexOfChild(foot));
        line(foot,2);foot.setText("Hãy lưu tiến trình trước khi khởi động lại game.");label(foot,12,muted,Typeface.DEFAULT);
        bar.setElevation(0);bar.setBackgroundColor(page);bar.setPadding(pad,0,pad,dp(10));bar.getChildAt(0).setBackgroundColor(border);
        line(launch,10);button(launch,0xfffff4d8,night?0xff21645c:0xff145a52,night?0xff618e7c:0xff145a52,14,17,52);
        launch.setPadding(dp(18),dp(10),dp(18),dp(10));launch.setTypeface(serif);
        bar.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){
            public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob){
                int bottom=b-t+dp(16);if(body.getPaddingBottom()!=bottom)body.setPadding(pad,0,pad,bottom);
            }
        });
        header(body,head,title,count);
    }
    void card(View v){
        if(v instanceof TextView){
            TextView empty=(TextView)v;label(empty,14,muted,Typeface.DEFAULT);empty.setGravity(Gravity.CENTER);
            empty.setText("Chưa có mod\n\nNhập ZIP hoặc thư mục xuất từ PC có chứa ModExportData.cache.");
            empty.setPadding(dp(18),dp(22),dp(18),dp(22));empty.setBackground(tile(paper,border,14));return;
        }
        LinearLayout item=(LinearLayout)v,row=(LinearLayout)item.getChildAt(0),tail=(LinearLayout)item.getChildAt(2);
        TextView title=(TextView)row.getChildAt(1),details=(TextView)item.getChildAt(1),note=(TextView)tail.getChildAt(0);
        Switch sw=(Switch)row.getChildAt(2);Button remove=(Button)tail.getChildAt(1);
        item.setBackground(tile(paper,border,14));item.setPadding(dp(12),dp(9),dp(10),dp(2));
        LayoutParams p=new LayoutParams(FULL,AUTO);p.bottomMargin=dp(9);item.setLayoutParams(p);
        row.setBaselineAligned(false);tail.setBaselineAligned(false);row.setGravity(Gravity.CENTER_VERTICAL);tail.setGravity(Gravity.CENTER_VERTICAL);
        LayoutParams pic=new LayoutParams(dp(42),dp(42));pic.rightMargin=dp(10);row.getChildAt(0).setLayoutParams(pic);
        label(title,15,text,medium);title.setPadding(0,0,dp(4),0);
        sw.setShowText(false);sw.setMinimumHeight(dp(48));sw.setMinimumWidth(dp(48));sw.setSwitchPadding(0);
        sw.setThumbTintList(colors(jade,night?0xffa4b2b1:0xff738986));sw.setTrackTintList(colors(night?0xff367268:0xff97c6b8,night?0xff506467:0xffd4ddd9));
        label(details,12,muted,Typeface.DEFAULT);details.setPadding(dp(1),dp(3),0,0);
        String n=note.getText().toString();label(note,12,n.contains("Thất bại")||n.contains("Chưa hoàn tất")?red:jade,Typeface.DEFAULT);
        button(remove,red,0,0,9,13,48);remove.setLayoutParams(new LayoutParams(AUTO,AUTO));remove.setPadding(dp(9),0,dp(9),0);
        remove.setContentDescription("Gỡ bỏ "+title.getText());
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
            for(int i=0;i<cards.getChildCount();i++)panel.card(cards.getChildAt(i));
            return true;
        }catch(RuntimeException e){Log.w("InkPanel","Layout",e);return false;}
    }
}
