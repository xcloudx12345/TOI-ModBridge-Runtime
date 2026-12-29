package ink.jade;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class Jade {
    static final Handler ui=new Handler(Looper.getMainLooper());
    static final ConcurrentLinkedQueue<String> commands=new ConcurrentLinkedQueue<>();
    static Jade live;
    static volatile long heartbeat;
    static void log(Throwable e){android.util.Log.w("NgocBoi","Ink v29",e);}
    public static void sync(Activity a,Class<?> t,Class<?> k,Class<?> u,String state){
        heartbeat=SystemClock.uptimeMillis();
        ui.post(()->{
            try{
                if(live!=null && (live.a!=a||!live.layer.isAttachedToWindow()))detach();
                if(a.isFinishing()||a.isDestroyed()){detach();return;}
                if(live==null){live=new Jade(a);live.attach();}
                live.update(new Class<?>[]{t,k,u},state);
            }catch(Throwable e){log(e);detach();}
        });
    }
    public static String poll(){String s=commands.poll();return s==null?"":s;}
    public static void stop(){ui.post(Jade::detach);}
    static void detach(){
        Jade j=live;live=null;commands.clear();commands.offer("\n");
        if(j==null)return;
        ui.removeCallbacks(j.watch);j.close();j.gem.removeCallbacks(j.fade);j.dock.dispose();
        for(Launch l:j.launchers)if(l!=null)l.park(false);
        if(j.dialog!=null)j.dialog.dismiss();
        if(j.layer.getParent()==j.decor)j.decor.removeView(j.layer);
    }
    final Runnable watch=new Runnable(){public void run(){
        if(live!=Jade.this)return;
        if(SystemClock.uptimeMillis()-heartbeat>5500 || !layer.isAttachedToWindow() || a.isDestroyed()){detach();return;}
        if(!touching && page==null && picker==null)position();
        ui.postDelayed(this,2000);
    }};
    final Activity a;
    final SharedPreferences prefs;
    final FrameLayout layer;
    final ViewGroup decor;
    final Pendant gem;
    final DockWindow dock;
    final Launch[] launchers=new Launch[3];
    final Map<String,String> names=new LinkedHashMap<>();
    final Map<String,Launch> nativeActions=new HashMap<>();
    final Set<Integer> reported=new HashSet<>();
    final Set<String> tested=new HashSet<>();
    final ArrayList<String> order=new ArrayList<>();
    static final int KEEP=0,GROUP=1,HIDE=2;
    static final int INK=0xff203f3c,TEA=0xff824934,PAPER=0xfff9f5e9;
    boolean night;
    int theme,ink,tea,paper,mint;
    void palette(){
        theme=Theme.valid(prefs.getInt("theme",Theme.INK));
        boolean follow=theme==Theme.INK && a.getSharedPreferences("mframe_ui",0).getBoolean("dark",false);
        int hour=theme==Theme.CLOCK?Calendar.getInstance().get(Calendar.HOUR_OF_DAY):0;
        night=Theme.dark(theme,follow,hour);
        ink=night?0xfffff3cd:INK;tea=night?0xffffbd86:TEA;
        paper=night?0xff183b44:PAPER;mint=night?0xffc0e7d7:0xff365e58;
    }
    void selectTheme(int mode){
        prefs.edit().putInt("theme",mode).apply();open(true);
        notice(Theme.labels[mode]+" · "+(night?"Dạ Bích":"Ngọc Sương")+(mode==Theme.CLOCK?" · Sáng 06–18h":""));
    }
    static final String[] modes={"Giữ nguyên","Gom","Ẩn"};
    static final String[] marks={"月","山","雲","音","劍","星","道","風"};
    final long start=SystemClock.uptimeMillis();
    static int sequence;
    int retries,fanPage;
    String focusId;
    boolean docked;
    final int[] delays={5000,16000,35000};
    View page;
    ScrollView scroll;
    AlertDialog dialog;
    boolean right,config;
    Picker picker;
    float fraction;
    int left,top,bottom,end;
    boolean touching;
    final Rect frame=new Rect();
    final int[] origin=new int[2];
    final Runnable fade=()->{if(!touching && page==null && picker==null){docked=true;position();}};
    float edge(){return right?end:left;}
    float anchorY(){return top+clamp(fraction,0,1)*(bottom-top);}
    Jade(Activity a){
        this.a=a;decor=(ViewGroup)a.getWindow().getDecorView();
        prefs=a.getSharedPreferences("ink.jade.v1",0);
        right=prefs.getBoolean("right",true);fraction=prefs.getFloat("y",.43f);
        for(String id:prefs.getString("order","").split("\t"))if(!id.isEmpty()&&!order.contains(id))order.add(id);
        layer=new FrameLayout(a);gem=new Pendant(a);
        dock=new DockWindow(a.getWindowManager(),new Pendant(a),dp(48));
    }
    int dp(float n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
    void attach(){
        layer.setTranslationZ(dp(8));layer.addView(gem,new FrameLayout.LayoutParams(dp(48),dp(48),Gravity.TOP|Gravity.LEFT));
        bind(gem);bind(dock.icon);
        layer.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            if(r-l!=or-ol || b-t!=ob-ot){
                if(!touching && picker==null && page==null)position();
                View current=page;
                if(current!=null && !(current instanceof Fan))ui.post(()->{
                    if(page!=current || live!=this)return;
                    if(picker!=null)picker.cancel();else open(config);
                });
            }
        });
        decor.addView(layer,new ViewGroup.LayoutParams(-1,-1));
        idle();ui.postDelayed(watch,2000);
    }
    void bind(Pendant target){
        target.setContentDescription("Ngọc Bội • Chạm để mở, giữ để sắp xếp");target.setClickable(true);
        target.setOnClickListener(v->{fanPage=0;open(false);});target.setOnLongClickListener(v->{open(true);return true;});
        target.setOnTouchListener(new View.OnTouchListener(){
            float x,y,x0,y0;boolean dragged,held;
            final Runnable hold=()->{if(live==Jade.this && page==null){held=true;touching=false;target.performLongClick();}};
            public boolean onTouch(View v,MotionEvent e){
                if(live!=Jade.this || page!=null){v.removeCallbacks(hold);touching=false;return true;}
                switch(e.getActionMasked()){
                    case 0: touching=true;x=e.getRawX();y=e.getRawY();wake();x0=gem.getX();y0=gem.getY();dragged=held=false;v.postDelayed(hold,480);break;
                    case 2:
                        float dx=e.getRawX()-x,dy=e.getRawY()-y;
                        if(held)break;
                        if(Math.abs(dx)+Math.abs(dy)>dp(7)){dragged=true;v.removeCallbacks(hold);}
                        if(dragged){moveGem(clamp(x0+dx,left,end),clamp(y0+dy,top,bottom));}break;
                    case 1:case 3: touching=false;
                        v.removeCallbacks(hold);
                        if(dragged){
                            savePoint(gem.getX(),gem.getY());
                            prefs.edit().putBoolean("right",right).putFloat("y",fraction).apply();idle();
                        }else if(!held && e.getActionMasked()==1)v.performClick();else if(page==null)idle();break;
                }return true;
            }
        });
    }
    void moveGem(float x,float y){
        // Keep local coordinates for fan geometry, even when the child window owns the touch.
        gem.setScaleX(1);gem.setScaleY(1);gem.setX(x);gem.setY(y);gem.rest(docked,right);
        boolean floating=page==null && dock.place(layer,x,y,docked,right);
        gem.setVisibility(floating || picker!=null?View.INVISIBLE:View.VISIBLE);
    }
    static float clamp(float n,float low,float high){return Float.isNaN(n)?low:Math.max(low,Math.min(high,n));}
    void savePoint(float x,float y){
        if(end>left)right=x>(left+end)*.5f;
        if(bottom>top)fraction=clamp((y-top)/(bottom-top),0,1);
    }
    boolean bounds(){
        // Intersect the window and layer in local coordinates. Ignore transient layout passes.
        int width=layer.getWidth(),height=layer.getHeight(),size=dp(48);
        if(width<size || height<size)return false;
        WindowInsets w=layer.getRootWindowInsets();
        int l=w==null?0:w.getSystemWindowInsetLeft(),t=w==null?0:w.getSystemWindowInsetTop();
        int r=width-(w==null?0:w.getSystemWindowInsetRight()),b=height-(w==null?0:w.getSystemWindowInsetBottom());
        if(w!=null && Build.VERSION.SDK_INT>=28){
            DisplayCutout cut=w.getDisplayCutout();
            if(cut!=null){
                l=Math.max(l,cut.getSafeInsetLeft());t=Math.max(t,cut.getSafeInsetTop());
                r=Math.min(r,width-cut.getSafeInsetRight());b=Math.min(b,height-cut.getSafeInsetBottom());
            }
        }
        layer.getWindowVisibleDisplayFrame(frame);layer.getLocationOnScreen(origin);
        if(!frame.isEmpty()){
            l=Math.max(l,frame.left-origin[0]);t=Math.max(t,frame.top-origin[1]);
            r=Math.min(r,frame.right-origin[0]);b=Math.min(b,frame.bottom-origin[1]);
        }
        if(r-l<size || b-t<size)return false;
        int gap=Math.min(dp(2),(r-l-size)/2),pad=Math.min(dp(4),(b-t-size)/2);
        left=l+gap;end=r-gap-size;top=t+pad;bottom=b-pad-size;
        return true;
    }
    void position(){
        if(!bounds())return;
        if(layer.getVisibility()!=View.VISIBLE)layer.setVisibility(View.VISIBLE);
        if(layer.getAlpha()!=1f)layer.setAlpha(1f);
        gem.setAlpha(1f);moveGem(edge(),anchorY());
    }
    void wake(){gem.removeCallbacks(fade);docked=false;position();}
    void idle(){position();gem.removeCallbacks(fade);gem.postDelayed(fade,2400);}
    int mode(String id){return prefs.getInt("mode."+id,id.startsWith("pick.")?KEEP:GROUP);}
    String title(String id){return prefs.getString("title."+id,names.get(id));}
    void update(Class<?>[] types,String state){
        String[] rows=state.split("\n");String[] msg=rows[0].split("\t",-1);
        Map<String,String> old=new LinkedHashMap<>(names);names.clear();nativeActions.clear();
        for(int i=1;i<rows.length;i++){
            String[] pair=rows[i].split("\t",2);if(pair.length==2)names.put(pair[0],pair[1]);
        }
        for(int i=0;i<types.length;i++){
            Launch l=launchers[i];
            try{
                if(l!=null&&l.button.getDeclaringClass()!=types[i]){l.park(false);l=launchers[i]=null;}
                if(types[i]==null)continue;
                if(l==null)l=launchers[i]=new Launch(i,types[i]);
                if(l.ready(decor)){names.put(l.id,l.title);nativeActions.put(l.id,l);}
            }catch(Exception e){if(l!=null)l.park(false);if(reported.add(i))log(e);}
        }
        boolean changed=!old.equals(names);
        if(changed){
            for(String id:names.keySet())if(!order.contains(id))order.add(id);
            saveOrder();
        }
        if(!msg[0].isEmpty()){fallback(msg[0]);changed=true;}
        if(msg.length>1 && !msg[1].isEmpty()){
            if(msg[1].equals("?"))notice("Không tìm thấy một nút Unity riêng biệt tại đây.");
            else if(msg[1].startsWith("+")){focusId=msg[1].substring(1);notice("Nút này đã có trong danh sách.");}
            else {String id=focusId=msg[1];tested.remove(id);setMode(id,KEEP);notice("Chạm Thử, rồi chọn Gom nếu đúng nút.");}
            open(true);
        }else if(changed&&page!=null&&picker==null)open(config);
        if(page instanceof Mask && msg.length>2 && !msg[2].isEmpty())((Mask)page).display(msg[2]);
        String request="";
        if(picker==null && retries<delays.length && SystemClock.uptimeMillis()-start>=delays[retries]){
            retries++;
            ArrayList<String> missing=new ArrayList<>();
            for(String key:order)if(key.startsWith("pick.")&&mode(key)!=KEEP&&!names.containsKey(key))missing.add(key);
            if(!missing.isEmpty())request="~"+TextUtils.join("\t",missing);
        }
        apply(request);
    }
    void saveOrder(){prefs.edit().putString("order",TextUtils.join("\t",order)).apply();}
    void apply(String action){
        ArrayList<String> hidden=new ArrayList<>();
        for(String id:names.keySet()){
            boolean remove=mode(id)!=KEEP;
            Launch l=nativeActions.get(id);
            if(l!=null)l.park(remove);else if(remove)hidden.add(id);
        }
        commands.offer(TextUtils.join("\t",hidden)+"\n"+action);
    }
    void setMode(String id,int value){prefs.edit().putInt("mode."+id,value).apply();apply("");}
    void fallback(String id){tested.remove(id);setMode(id,KEEP);notice("Không mở được. Đã trả lại nút gốc.");}
    void launch(String id,boolean hold){
        close();if(!names.containsKey(id)){fallback(id);return;}
        Launch l=nativeActions.get(id);
        try{if(l!=null)l.invoke(decor,hold);else{tested.add(id);apply(id);}}
        catch(Exception e){log(e);fallback(id);}
    }
    void notice(String message){Toast.makeText(a,message,Toast.LENGTH_SHORT).show();}
    void close(){
        // Removing a touched child can dispatch CANCEL back into its listener.
        View old=page;page=null;scroll=null;
        Picker session=picker;picker=null;
        if(session!=null)session.dispose();
        if(old!=null && old.getParent()==layer)layer.removeView(old);
        if(live==this){gem.setVisibility(View.VISIBLE);idle();}
    }
    void pick(){
        if(live!=this)return;
        close();dock.hide();gem.setVisibility(View.INVISIBLE);layer.bringToFront();
        String token=Integer.toString(++sequence);
        Mask capture=new Mask(this,token);page=capture;
        picker=new Picker(ui,capture,(point,settings)->{
            if(live!=this || page!=capture)return;
            boolean attached=capture.getParent()==layer && capture.isAttachedToWindow() && !a.isFinishing() && !a.isDestroyed();
            close();
            if(!attached || live!=this || page!=null)return;
            if(point!=null && point.startsWith("@")){apply(point);return;}
            apply("!"+token);
            if(point!=null && point.startsWith("+")){focusId=point.substring(1);open(true);}
            else if(settings)open(true);
        });
        Picker session=picker;
        capture.cancel.setOnClickListener(v->session.cancel());
        layer.addView(capture,new FrameLayout.LayoutParams(-1,-1));
        apply("%"+token);
    }
    GradientDrawable tile(int base,int edge,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(base);d.setStroke(Math.max(1,dp(.7f)),edge);d.setCornerRadius(dp(radius));return d;
    }
    TextView label(String s,int sp,int color){
        TextView v=new TextView(a);v.setText(s);v.setTextColor(color);v.setTextSize(sp);v.setGravity(Gravity.CENTER);
        v.setSingleLine();v.setEllipsize(TextUtils.TruncateAt.END);v.setIncludeFontPadding(false);return v;
    }
    TextView chip(String s,int color,Runnable run){
        TextView v=label(s,13,color);v.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x30628e80),tile(night?0x7029545b:0x70fffcef,night?0x809db8ac:0x58839983,7),null));
        v.setOnClickListener(x->run.run());return v;
    }
    LinearLayout line(boolean row){LinearLayout l=new LinearLayout(a);l.setOrientation(row?0:1);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    void cell(LinearLayout parent,View part,int width,int height,int gap){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(width<0?-1:dp(width),dp(height),width==0?1:0);
        if(parent.getOrientation()==0)p.leftMargin=dp(gap);else p.topMargin=dp(gap);parent.addView(part,p);
    }
    GradientDrawable activeTile(){return tile(night?0xff396961:0xffb2d1c1,night?0xffd1b37b:0xff689183,7);}
    int symbol(String id){return prefs.contains("mark."+id)?-1:Theme.symbol(id);}
    String mark(String id){
        int n=prefs.getInt("mark."+id,id.equals("cmp")?4:id.equals("keys")?7:id.equals("editor")?1:id.equals("wardrobe")?2:id.equals("tts")||id.equals("voice")?3:0);
        return marks[Math.floorMod(n,marks.length)];
    }
    void edit(String id){
        LinearLayout box=line(false);box.setPadding(dp(18),dp(12),dp(18),dp(6));box.setBackgroundColor(paper);
        EditText field=new EditText(a);field.setText(title(id));field.setTextColor(ink);field.setSingleLine();field.setSelectAllOnFocus(true);
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(36)});cell(box,field,-1,48,0);
        LinearLayout glyphs=line(true);int[] choice={symbol(id)>=0?-1:Arrays.asList(marks).indexOf(mark(id))};
        for(int i=0;i<marks.length;i++){
            final int n=i;
            TextView v=chip(marks[i],tea,()->{choice[0]=n;for(int j=0;j<glyphs.getChildCount();j++)glyphs.getChildAt(j).setAlpha(j==n?1:.45f);});
            v.setAlpha(i==choice[0]?1:.45f);v.setTextSize(17);cell(glyphs,v,0,42,1);
        }
        cell(box,glyphs,-1,48,6);
        TextView automatic=chip("Dùng biểu tượng mặc định",tea,()->{
            choice[0]=-1;for(int j=0;j<glyphs.getChildCount();j++)glyphs.getChildAt(j).setAlpha(.45f);
        });cell(box,automatic,-1,38,3);
        AlertDialog.Builder builder=new AlertDialog.Builder(a,night?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert).setTitle("Tên và ấn hiệu").setView(box)
            .setNegativeButton("Hủy",null).setPositiveButton("Lưu",(d,which)->{
                String value=field.getText().toString().trim();SharedPreferences.Editor changes=prefs.edit().putString("title."+id,value.isEmpty()?null:value);
                if(choice[0]<0)changes.remove("mark."+id);else changes.putInt("mark."+id,choice[0]);
                changes.apply();open(true);
            });
        if(id.startsWith("pick."))builder.setNeutralButton("Bỏ nút",(d,w)->{setMode(id,KEEP);apply("-"+id);tested.remove(id);close();});
        dialog=builder.show();
    }
    void move(String id,int delta){
        List<String> active=new ArrayList<>(order);active.retainAll(names.keySet());int at=active.indexOf(id)+delta;
        if(at<0||at>=active.size())return;
        Collections.swap(order,order.indexOf(id),order.indexOf(active.get(at)));saveOrder();open(true);
    }
    void reset(){
        SharedPreferences.Editor e=prefs.edit();for(String k:prefs.getAll().keySet())if(k.startsWith("mode."))e.putInt(k,KEEP);
        for(String key:order)e.putInt("mode."+key,KEEP);e.apply();apply("");open(true);notice("Đã trả lại các nút gốc.");
    }
    void fan(){
        List<String> keys=new ArrayList<>();
        for(String id:order)if(names.containsKey(id) && mode(id)==GROUP)keys.add(id);
        if(keys.isEmpty()){open(true);return;}
        FanLayout geometry=new FanLayout(right,keys.size(),fanPage);
        fanPage=geometry.page;
        Fan menu=new Fan(this,geometry,keys);page=menu;
        layer.addView(menu,new FrameLayout.LayoutParams(-1,-1));
        // Leave the full-screen touch surface untransformed during measurement.
        menu.setAlpha(.15f);menu.animate().alpha(1).setDuration(160).start();
    }
    void open(boolean settings){
        if(live!=this)return;
        int offset=settings&&config&&scroll!=null?scroll.getScrollY():0;
        close();palette();config=settings;wake();dock.hide();gem.setVisibility(View.VISIBLE);layer.bringToFront();
        if(!settings){fan();return;}
        FrameLayout sheet=new FrameLayout(a);page=sheet;sheet.setOnClickListener(v->close());
        layer.addView(sheet,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout card=line(false);card.setClickable(true);card.setPadding(dp(12),dp(8),dp(12),dp(11));
        card.setBackground(new Silk(a.getResources().getDisplayMetrics().density,night));card.setElevation(dp(6));
        LinearLayout header=line(true);TextView title=label("Quản lý nút nổi",19,tea);
        title.setTypeface(Typeface.SERIF,Typeface.BOLD);title.setLetterSpacing(.03f);title.setGravity(Gravity.CENTER_VERTICAL);
        cell(header,title,0,42,4);cell(header,chip("＋ Thêm",tea,this::pick),78,37,4);
        cell(header,chip("×",ink,this::close),38,37,5);cell(card,header,-1,44,0);
        LinearLayout themes=line(true);
        for(int i=0;i<Theme.labels.length;i++){
            final int selected=i;
            TextView option=chip(Theme.labels[i],theme==i?ink:mint,()->selectTheme(selected));
            option.setTextSize(12);option.setSelected(i==theme);
            if(i==theme)option.setBackground(activeTile());
            cell(themes,option,0,36,i==0?0:4);
        }
        cell(card,themes,-1,38,2);
        LinearLayout stack=line(false);scroll=new ScrollView(a);scroll.addView(stack,new ScrollView.LayoutParams(-1,-2));
        scroll.setVerticalScrollBarEnabled(true);scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        boolean grouped=false;
        int count=0;String focus=focusId;focusId=null;
        for(String key:order){
            if(!names.containsKey(key))continue;
            if(mode(key)==GROUP)grouped=true;
            boolean selected=key.equals(focus);if(selected)offset=dp(count*86);
            count++;
            LinearLayout row=line(true);row.setPadding(dp(3),0,dp(3),0);
            if(selected)row.setBackground(tile(0x355a9b8b,0x9988a799,8));
            View seal;
            if(symbol(key)<0)seal=label(mark(key),18,tea);
            else {
                ImageView img=new ImageView(a);int x=symbol(key)*96;
                img.setImageBitmap(Bitmap.createBitmap(PondArt.atlas(),x,night?96:0,96,96));
                img.setPadding(dp(4),dp(4),dp(4),dp(4));seal=img;
            }
            seal.setBackground(tile(night?0xbd224c53:0xbdfff5df,0x99b39368,16));
            cell(row,seal,32,32,1);
            TextView name=label(title(key),15,ink);name.setGravity(Gravity.CENTER_VERTICAL);cell(row,name,0,43,10);
            name.setOnClickListener(v->edit(key));seal.setOnClickListener(v->edit(key));
            cell(row,chip("↑",mint,()->move(key,-1)),37,36,3);cell(row,chip("↓",mint,()->move(key,1)),37,36,4);
            cell(row,chip("Thử",tea,()->launch(key,false)),45,36,4);cell(stack,row,-1,44,3);
            LinearLayout buttons=line(true);
            for(int i=0;i<3;i++){
                final int m=i;boolean on=mode(key)==i;
                TextView v=chip(modes[i],on?ink:mint,()->{
                    if(m!=KEEP && mode(key)==KEEP && key.startsWith("pick.")&&!tested.contains(key)){notice("Hãy thử nút trước khi gom hoặc ẩn.");return;}
                    setMode(key,m);open(true);
                });
                if(on)v.setBackground(activeTile());cell(buttons,v,0,36,i==0?0:5);
            }
            cell(stack,buttons,-1,39,0);
        }
        if(count==0){
            TextView empty=label("Chưa thấy nút mod đang hiện.",14,mint);cell(stack,empty,-1,56,0);
        }
        int width=Math.min(dp(345),end-left+dp(48));
        boolean hint=bottom-top+dp(48)>=dp(280);
        int fixed=hint?170:145;
        int available=Math.max(dp(40),bottom-top+dp(48)-dp(fixed+4));
        int height=Math.min(available,dp(count==0?56:count*86+3));
        card.addView(scroll,new LinearLayout.LayoutParams(-1,height));
        if(hint)cell(card,label("Chạm tên để đổi tên và ấn hiệu",12,mint),-1,24,1);
        LinearLayout foot=line(true);
        if(grouped)cell(foot,chip("Mở quạt",tea,()->{fanPage=0;open(false);}),0,39,0);
        cell(foot,chip("Trả nút gốc",ink,this::reset),0,39,grouped?6:0);cell(card,foot,-1,41,1);
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(width,-2,Gravity.TOP|Gravity.LEFT);
        lp.leftMargin=right?end+dp(48)-width:left;
        int h=height+dp(fixed);
        if(h>bottom-top+dp(48)){
            ScrollView compact=new ScrollView(a);compact.addView(card,new ScrollView.LayoutParams(-1,-2));
            lp.topMargin=top;lp.height=bottom-top+dp(48);sheet.addView(compact,lp);
        }else{
            lp.topMargin=Math.round(clamp(gem.getY()+dp(26)-h*.5f,top,bottom+dp(48)-h));sheet.addView(card,lp);
        }
        if(offset!=0){ScrollView sv=scroll;int y=offset;sv.post(()->sv.scrollTo(0,y));}
        card.setAlpha(.2f);card.setTranslationX(dp(right?10:-10));card.animate().alpha(1).translationX(0).setDuration(140).start();
    }
}
