package com.guigugame.modbridge;
import android.app.*;
import android.content.*;
import android.widget.*;
import android.view.*;
import android.graphics.drawable.ColorDrawable;
import java.io.*;
import java.util.concurrent.atomic.AtomicBoolean;
public final class ModuleUi {
    static final int PICK=0x5417;
    static final AtomicBoolean busy=new AtomicBoolean();
    static void toast(Activity a,String s){Toast.makeText(a,s,Toast.LENGTH_LONG).show();}
    static void show(final Activity a){
        if(busy.get()){toast(a,"Đang kiểm tra gói…");return;}
        boolean night=a.getSharedPreferences("mframe_ui",0).getBoolean("dark",false);
        InkPanel p=new InkPanel(a,night);Dialog dialog=new Dialog(a);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        ScrollView scroll=new ScrollView(a);LinearLayout body=new LinearLayout(a);body.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(body);body.setBackground(p.scrollPaper());body.setPadding(p.pad,p.shaft+p.dp(10),p.pad,p.shaft+p.dp(8));
        TextView title=new TextView(a);title.setText("Quản lý runtime");p.label(title,20,p.text,p.serif);body.addView(title);
        TextView note=new TextView(a);p.label(note,14,p.muted,p.medium);
        note.setText("Đã chọn  ·  "+RuntimeModule.status(a)+"\n\nChọn tệp .toirt đã ký. Lưu tiến trình và khởi động lại game để áp dụng.");
        note.setPadding(0,p.dp(8),0,p.dp(10));body.addView(note);
        Button choose=new Button(a),builtin=new Button(a),cancel=new Button(a);
        for(Button b:new Button[]{choose,builtin,cancel}){
            p.button(b,p.jade,0,0,6,14,48);p.plaque(b);body.addView(b);p.line(b,6);
        }
        choose.setText("Chọn gói");p.launchStyle(choose);choose.setTextColor(0xfffff4d8);
        choose.setOnClickListener(v->{
            dialog.dismiss();
            try{a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),PICK);}
            catch(ActivityNotFoundException ex){toast(a,"Không mở được trình chọn tệp.");}
        });
        builtin.setText("Dùng bản tích hợp");builtin.setOnClickListener(v->{dialog.dismiss();apply(a,null);});
        cancel.setText("Đóng");cancel.setOnClickListener(v->dialog.dismiss());
        dialog.setContentView(scroll);Window win=dialog.getWindow();win.setBackgroundDrawable(new ColorDrawable(0));
        dialog.show();win.setLayout(p.dp(Math.min(420,p.width-16)),-2);
    }
    public static boolean handle(Activity a,int code,int result,Intent data){
        if(code!=PICK)return false;
        if(result==Activity.RESULT_OK&&data!=null&&data.getData()!=null)apply(a,data.getData());
        return true;
    }
    static void apply(final Activity a,final android.net.Uri uri){
        if(!busy.compareAndSet(false,true))return;
        if(uri!=null)toast(a,"Đang kiểm tra chữ ký và nội dung gói…");
        new Thread(new Runnable(){public void run(){
            String message;
            try{
                if(uri==null){RuntimeModule.reset(a);message="Đã chọn bản tích hợp.";}
                else try(InputStream in=a.getContentResolver().openInputStream(uri)){
                    if(in==null)throw new IOException("open");
                    message="Đã chọn runtime v"+RuntimeModule.install(a,in)+".";
                }
                message+=" Khởi động lại game và Mod Manager để áp dụng.";
            }catch(Exception e){V11Trace.report("MODULE_IMPORT",e);message="Không thể áp dụng. Kiểm tra gói .toirt, phiên bản và dung lượng trống.";}
            finally{busy.set(false);}
            final String text=message;a.runOnUiThread(new Runnable(){public void run(){if(!a.isDestroyed()){InkPanel.pending(a);toast(a,text);}}});
        }},"RuntimeImport").start();
    }
}
