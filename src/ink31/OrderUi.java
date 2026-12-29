package com.guigugame.modbridge;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.view.*;
import android.widget.*;
import android.widget.LinearLayout.LayoutParams;
import java.io.*;
import java.util.*;

final class OrderUi {
    static void attach(View card,String id,String title,File folder){
        if(id!=null && id.matches("[0-9a-f]{64}"))card.setTag(new LoadPlan.Row(id,title==null?id.substring(0,8):title,folder));
    }
    static void header(final InkPanel p,LinearLayout body,TextView section,TextView count){
        int at=body.indexOfChild(section);body.removeView(section);
        LinearLayout row=new LinearLayout(p.a);row.setGravity(Gravity.CENTER_VERTICAL);row.setBaselineAligned(false);
        body.addView(row,at);p.line(row,6);row.setPadding(0,p.dp(5),0,p.dp(8));row.setBackground(p.new Silk(4));
        LinearLayout labels=new LinearLayout(p.a);labels.setOrientation(LinearLayout.VERTICAL);row.addView(labels,flex());
        labels.addView(section,new LayoutParams(-1,-2));labels.addView(count,new LayoutParams(-1,-2));
        Button open=new Button(p.a);open.setText("Thứ tự nạp  ⇅");p.button(open,p.red,0,0,0,p.width<355?12:14,48);
        open.setOnClickListener(v->new OrderUi(p).show());row.addView(open,new LayoutParams(-2,-2));
    }
    final InkPanel p;
    final File file;
    final List<LoadPlan.Row> rows=new ArrayList<>();
    final Map<LoadPlan.Row,View> cards=new HashMap<>();
    final LinearLayout list;
    OrderUi(InkPanel panel){
        p=panel;file=new File(RuntimeModule.root(p.a),LoadPlan.FILE);list=p.a.findViewById(0x7f0600df);
        for(int i=0;i<list.getChildCount();i++){
            View card=list.getChildAt(i);Object tag=card.getTag();
            if(tag instanceof LoadPlan.Row){LoadPlan.Row r=(LoadPlan.Row)tag;rows.add(r);cards.put(r,card);}
        }
    }
    boolean ready(){return !rows.isEmpty() && rows.size()==list.getChildCount();}
    boolean covers(List<String> saved){
        for(int i=0;i<rows.size();i++){
            LoadPlan.Row r=rows.get(i);
            if(!saved.get(i).equals((r.framework?"F ":"M ")+r.id))return false;
        }
        return true;
    }
    void arrange(){
        if(!ready())return;
        try{
            List<String> saved=LoadPlan.read(file);LoadPlan.sort(rows,saved);
            // Publish the initial order and integrate newly imported mods.
            if(saved.size()!=rows.size() || !covers(saved))LoadPlan.write(file,rows);
        }
        catch(IOException e){ModuleUi.toast(p.a,"Không đồng bộ được thứ tự nạp.");return;}
        for(int i=0;i<rows.size();i++){
            View v=cards.get(rows.get(i));
            if(v!=list.getChildAt(i)){list.removeView(v);list.addView(v,i);}
        }
    }
    TextView text(String s,int size,int color){
        TextView t=new TextView(p.a);t.setText(s);p.label(t,size,color,p.medium);return t;
    }
    Button button(String s,int size){
        Button b=new Button(p.a);p.button(b,p.jade,0,0,2,size,48);b.setText(s);b.setMinWidth(0);b.setMinimumWidth(0);return b;
    }
    LoadPlan.Editor draft;
    LoadPlan.Row placing,highlight;
    Dialog dialog;
    ListView table;
    Rows adapter;
    EditText search;
    TextView caption,heading,empty;
    LinearLayout footer;
    Button undo,reset,save,clear;
    boolean after,updating;
    String previousQuery="";
    int previousTop,previousOffset;
    boolean old;

    static LayoutParams flex(){return new LayoutParams(0,-2,1);}
    LinearLayout horizontal(){
        LinearLayout line=new LinearLayout(p.a);line.setBaselineAligned(false);
        line.setGravity(Gravity.CENTER_VERTICAL);return line;
    }
    LinearLayout stack(){
        LinearLayout body=new LinearLayout(p.a);body.setOrientation(LinearLayout.VERTICAL);
        body.setBackground(p.scrollPaper());body.setPadding(p.pad,p.shaft+p.dp(4),p.pad,p.shaft+p.dp(4));
        return body;
    }
    EditText input(String hint){
        EditText field=new EditText(p.a);p.label(field,15,p.text,p.medium);
        field.setSingleLine(true);field.setHint(hint);field.setHintTextColor(p.muted);
        field.setBackground(p.tile(p.paper,p.border,2));field.setMinHeight(p.dp(46));
        field.setPadding(p.dp(12),p.dp(6),p.dp(8),p.dp(6));
        field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE|android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        return field;
    }
    void hideKeyboard(View view){
        android.view.inputmethod.InputMethodManager im=(android.view.inputmethod.InputMethodManager)p.a.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if(im!=null)im.hideSoftInputFromWindow(view.getWindowToken(),0);
        view.clearFocus();
    }
    void display(Dialog d,View body,int width,int height){
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);d.setContentView(body);
        Window w=d.getWindow();w.setBackgroundDrawable(new ColorDrawable(0));
        w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        d.show();w.setLayout(p.dp(Math.min(width,p.width-16)),height);
    }
    void style(Button b,boolean active){
        p.button(b,active?p.paper:p.jade,active?p.jade:0,0,2,14,48);
    }
    void refresh(){
        draft.filter(search.getText().toString(),placing);
        int count=draft.visible.size(),total=draft.rows.size();
        boolean target=placing!=null;
        search.setHint(target?"Tìm mod để đặt cạnh…":"Tìm tên, mã hoặc #vị trí");
        heading.setText(target?(after?"Đặt sau…":"Đặt trước…"):"Thứ tự nạp");
        caption.setText(target?"Đang di chuyển  ·  "+placing.name:
            (count==total?total+" mod  ·  "+draft.split()+" dàn khung":count+" / "+total+" mod")+"   ·   Chạm tên để xếp");
        clear.setVisibility(search.length()==0?View.GONE:View.VISIBLE);
        empty.setText(target?"Không có mod phù hợp trong nhóm này.":"Không tìm thấy mod.");
        undo.setText(target?"Đặt trước":"Hoàn tác");reset.setText(target?"Đặt sau":"Tự động");
        undo.setEnabled(target || !draft.history.isEmpty());undo.setAlpha(undo.isEnabled()?1f:.45f);
        style(undo,target && !after);style(reset,target && after);
        save.setVisibility(target?View.GONE:View.VISIBLE);
        adapter.notifyDataSetChanged();
    }
    void query(String value){
        updating=true;search.setText(value);search.setSelection(value.length());updating=false;refresh();
    }
    void reveal(LoadPlan.Row r){
        placing=null;highlight=r;hideKeyboard(search);query("");
        int index=draft.rows.indexOf(r);
        if(index<0)return;
        table.setSelectionFromTop(index,Math.max(0,(table.getHeight()-p.dp(76))/2));
        table.announceForAccessibility(r.name+" ở vị trí "+(index+1));
    }
    void chooseAnchor(LoadPlan.Row r){
        previousQuery=search.getText().toString();previousTop=table.getFirstVisiblePosition();
        previousOffset=table.getChildCount()==0?0:table.getChildAt(0).getTop();
        placing=r;after=false;query("");table.setSelection(0);
    }
    void back(){
        if(placing==null){dialog.dismiss();return;}
        placing=null;hideKeyboard(search);query(previousQuery);
        table.setSelectionFromTop(previousTop,previousOffset);
    }
    void select(LoadPlan.Row r){
        hideKeyboard(search);
        if(placing==null){destination(r);return;}
        if(draft.relative(placing,r,after))reveal(placing);
    }
    final class Cell extends LinearLayout {
        final TextView rank,name,kind;
        final Button up,down;
        LoadPlan.Row row;
        Cell(){
            super(p.a);setGravity(Gravity.CENTER_VERTICAL);setBaselineAligned(false);
            setPadding(p.dp(4),p.dp(6),p.dp(4),p.dp(6));setMinimumHeight(p.dp(68));
            rank=text("",14,p.jade);rank.setGravity(Gravity.CENTER);rank.setSingleLine(true);
            addView(rank,new LayoutParams(p.dp(draft.rows.size()>999?48:40),p.dp(40)));
            LinearLayout words=new LinearLayout(p.a);words.setOrientation(LinearLayout.VERTICAL);
            words.setPadding(p.dp(8),0,p.dp(4),0);addView(words,flex());
            name=text("",15,p.text);name.setTypeface(p.serif);name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);words.addView(name);
            kind=text("",12,p.muted);kind.setPadding(0,p.dp(3),0,0);kind.setSingleLine(true);words.addView(kind);
            up=arrow(-1);down=arrow(1);
            setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        }
        Button arrow(int delta){
            Button b=button(delta<0?"↑":"↓",20);b.setFocusable(false);b.setFocusableInTouchMode(false);
            b.setOnClickListener(v->{
                int current=draft.rows.indexOf(row),to=current+delta;
                if(!draft.place(row,to))return;
                int first=table.getFirstVisiblePosition(),last=table.getLastVisiblePosition();
                int top=table.getChildCount()==0?0:table.getChildAt(0).getTop();
                highlight=row;refresh();
                if(to<=first || to>=last)table.setSelectionFromTop(to,Math.max(0,(table.getHeight()-p.dp(76))/2));
                else table.setSelectionFromTop(first,top);
            });
            addView(b,new LayoutParams(p.dp(48),-2));return b;
        }
        void bind(int index){
            row=draft.rows.get(index);boolean focused=highlight==row;
            setBackground(p.leaf(focused));
            name.setText(row.name);rank.setText(String.valueOf(index+1));
            rank.setBackground(p.tile(row.framework?p.jade:0,0,2));rank.setTextColor(row.framework?p.paper:p.jade);
            kind.setText((row.framework?"Dàn khung":"Nội dung")+"  ·  "+row.id.substring(0,6));
            kind.setTextColor(row.framework?p.jade:p.muted);
            boolean arrows=placing==null && search.length()==0 && p.width>=340;
            up.setVisibility(arrows?VISIBLE:GONE);down.setVisibility(arrows?VISIBLE:GONE);
            up.setEnabled(index>0 && row.framework==draft.rows.get(index-1).framework);
            down.setEnabled(index+1<draft.rows.size() && row.framework==draft.rows.get(index+1).framework);
            up.setAlpha(up.isEnabled()?1f:.2f);down.setAlpha(down.isEnabled()?1f:.2f);
            up.setContentDescription("Đưa lên "+row.name);down.setContentDescription("Đưa xuống "+row.name);

        }
    }
    final class Rows extends BaseAdapter {
        public int getCount(){return draft.visible.size();}
        public LoadPlan.Row getItem(int position){return draft.rows.get(draft.visible.get(position));}
        public long getItemId(int position){return draft.visible.get(position);}
        public View getView(int position,View view,ViewGroup parent){
            Cell cell=view instanceof Cell?(Cell)view:new Cell();cell.bind(draft.visible.get(position));return cell;
        }
    }
    void destination(final LoadPlan.Row r){
        Dialog picker=new Dialog(p.a);
        ScrollView scroll=new ScrollView(p.a);LinearLayout box=stack();scroll.addView(box);
        box.setFocusableInTouchMode(true);box.requestFocus();
        int start=draft.first(r)+1,end=draft.last(r)+1,current=draft.rows.indexOf(r)+1;
        TextView title=text(r.name,17,p.text);title.setTypeface(p.serif);title.setMaxLines(3);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);title.setPadding(p.dp(4),p.dp(6),p.dp(4),p.dp(4));box.addView(title);
        TextView note=text((r.framework?"Dàn khung":"Nội dung")+"   ·   #"+current+"   ·   Từ "+start+" đến "+end,13,p.jade);
        note.setPadding(p.dp(4),0,0,p.dp(8));box.addView(note);
        LinearLayout line=horizontal();box.addView(line);
        EditText number=input("Vị trí");number.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        number.setContentDescription("Vị trí mới từ "+start+" đến "+end);number.setSelectAllOnFocus(true);
        number.setGravity(Gravity.CENTER);number.setText(String.valueOf(current));
        line.addView(number,flex());Button go=button("Chuyển",14);style(go,true);
        LayoutParams params=flex();params.leftMargin=p.dp(8);line.addView(go,params);
        go.setOnClickListener(v->{
            int value=0;try{value=Integer.parseInt(number.getText().toString());}catch(NumberFormatException ignored){}
            if(value<start || value>end || !draft.place(r,value-1)){
                number.setError("Nhập vị trí từ "+start+" đến "+end);number.requestFocus();return;
            }
            hideKeyboard(number);picker.dismiss();reveal(r);
        });
        number.setOnEditorActionListener((v,id,event)->{go.performClick();return true;});
        if(start!=end){
            LinearLayout quick=horizontal();box.addView(quick);p.line(quick,4);
            Button first=button("Đầu nhóm",14),last=button("Cuối nhóm",14);
            quick.addView(first,flex());quick.addView(last,flex());
            first.setOnClickListener(v->{draft.place(r,start-1);picker.dismiss();reveal(r);});
            last.setOnClickListener(v->{draft.place(r,end-1);picker.dismiss();reveal(r);});
            Button anchor=button("Đặt trước / sau mod khác  ›",14);box.addView(anchor);p.line(anchor,0);
            p.plaque(anchor);
            anchor.setOnClickListener(v->{hideKeyboard(number);picker.dismiss();chooseAnchor(r);});
        }
        if(!r.locked){
            Button group=button(r.framework?"Chuyển sang mod nội dung":"Đánh dấu dàn khung",14);
            group.setBackground(p.tile(p.wash(),0,0));group.setOnClickListener(v->{draft.regroup(r);picker.dismiss();reveal(r);});box.addView(group);p.line(group,2);
        }
        Button close=button("Hủy",14);close.setTextColor(p.text);close.setBackground(p.tile(p.wash(),0,0));box.addView(close);p.line(close,0);
        close.setOnClickListener(v->picker.dismiss());display(picker,scroll,420,-2);
    }
    void save(){
        // The manager may finish an import while a dialog is open.
        OrderUi current=new OrderUi(p);
        Set<String> existing=new HashSet<>();
        for(LoadPlan.Row r:current.rows)existing.add(r.id);
        boolean same=current.ready() && current.rows.size()==rows.size();
        for(LoadPlan.Row r:rows)if(!existing.remove(r.id))same=false;
        if(!same){
            ModuleUi.toast(p.a,"Danh sách đã thay đổi. Mở lại Thứ tự nạp để cập nhật.");dialog.dismiss();return;
        }
        try{LoadPlan.write(file,draft.rows);}catch(IOException e){ModuleUi.toast(p.a,"Không lưu được thứ tự. Hãy kiểm tra bộ nhớ.");return;}
        dialog.dismiss();current.arrange();InkPanel.pending(p.a);
        ModuleUi.toast(p.a,old?"Đã lưu. Vào Quản lý runtime, chọn Dùng bản tích hợp v31 rồi khởi động lại.":"Đã lưu thứ tự. Khởi động lại game để áp dụng.");
    }
    void show(){
        if(!ready()){ModuleUi.toast(p.a,"Chưa có danh sách mod để sắp xếp.");return;}
        String status=RuntimeModule.status(p.a);
        old=status.matches("Gói v(17|18|19|20) .*") || status.contains("không hợp lệ");
        arrange();draft=new LoadPlan.Editor(rows);
        dialog=new Dialog(p.a){@Override public void onBackPressed(){back();}};
        dialog.setCanceledOnTouchOutside(false);
        LinearLayout body=stack();body.setFocusableInTouchMode(true);body.requestFocus();
        LinearLayout top=horizontal();body.addView(top);
        heading=text("",19,p.text);heading.setTypeface(p.serif);heading.setSingleLine(true);
        heading.setEllipsize(android.text.TextUtils.TruncateAt.END);top.addView(heading,flex());
        Button cancel=button("Hủy",14);cancel.setOnClickListener(v->back());top.addView(cancel,new LayoutParams(p.dp(54),-2));
        save=button("Lưu",14);style(save,true);save.setOnClickListener(v->save());top.addView(save,new LayoutParams(p.dp(62),-2));
        caption=text("",13,p.muted);caption.setSingleLine(true);caption.setEllipsize(android.text.TextUtils.TruncateAt.END);
        caption.setPadding(0,p.dp(3),0,p.dp(8));body.addView(caption);
        if(old){TextView warning=text("Chọn runtime tích hợp v31 để áp dụng thứ tự.",13,p.red);body.addView(warning);}
        LinearLayout find=horizontal();body.addView(find);search=input("Tìm tên, mã hoặc #vị trí");
        search.setContentDescription("Tìm mod theo tên, mã hoặc số thứ tự");find.addView(search,flex());
        clear=button("×",22);clear.setContentDescription("Xóa tìm kiếm");find.addView(clear,new LayoutParams(p.dp(48),-2));
        clear.setOnClickListener(v->{query("");table.setSelection(0);});
        FrameLayout pane=new FrameLayout(p.a);LayoutParams fill=new LayoutParams(-1,0,1);fill.topMargin=p.dp(8);body.addView(pane,fill);
        empty=text("",14,p.muted);empty.setGravity(Gravity.CENTER);pane.addView(empty,new FrameLayout.LayoutParams(-1,-1));
        table=new ListView(p.a);table.setDivider(new ColorDrawable(0));table.setDividerHeight(0);
        table.setCacheColorHint(0);table.setVerticalScrollBarEnabled(true);table.setScrollingCacheEnabled(false);
        table.setEmptyView(empty);
        pane.addView(table,new FrameLayout.LayoutParams(-1,-1));adapter=new Rows();table.setAdapter(adapter);
        table.setFastScrollEnabled(draft.rows.size()>24);table.setItemsCanFocus(false);
        table.setOnItemClickListener((parent,view,pos,id)->select(adapter.getItem(pos)));
        table.setOnScrollListener(new AbsListView.OnScrollListener(){
            public void onScrollStateChanged(AbsListView view,int state){
                if(state==SCROLL_STATE_TOUCH_SCROLL && search.hasFocus())hideKeyboard(search);
            }
            public void onScroll(AbsListView view,int first,int visible,int total){}
        });
        search.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int added){}
            public void onTextChanged(CharSequence s,int start,int count,int removed){}
            public void afterTextChanged(android.text.Editable value){if(!updating){refresh();table.setSelection(0);}}
        });
        search.setOnEditorActionListener((v,id,event)->{hideKeyboard(search);return true;});
        footer=horizontal();body.addView(footer);p.line(footer,4);footer.setBackground(p.tile(p.wash(),0,0));
        undo=button("Hoàn tác",14);reset=button("Tự động",14);
        footer.addView(undo,flex());footer.addView(reset,flex());
        undo.setOnClickListener(v->{if(placing!=null){after=false;refresh();}else if(!draft.history.isEmpty())reveal(draft.undo());});
        reset.setOnClickListener(v->{if(placing!=null){after=true;refresh();}else{draft.reset();reveal(draft.rows.get(0));}});
        search.setOnFocusChangeListener((v,focused)->{
            if(!focused){top.setVisibility(View.VISIBLE);footer.setVisibility(View.VISIBLE);}
        });
        body.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            boolean compact=b-t-2*p.shaft<p.dp(260);
            top.setVisibility(compact && search.hasFocus()?View.GONE:View.VISIBLE);
            footer.setVisibility(compact && search.hasFocus()?View.GONE:View.VISIBLE);
        });
        refresh();int height=p.a.getResources().getConfiguration().screenHeightDp;
        display(dialog,body,560,height>760?p.dp(740):LayoutParams.MATCH_PARENT);
    }
}
