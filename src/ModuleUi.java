package com.guigugame.modbridge;
import android.app.*;
import android.content.*;
import android.widget.Toast;
import java.io.*;
import java.util.concurrent.atomic.AtomicBoolean;
public final class ModuleUi {
    static final int PICK=0x5417;
    static final AtomicBoolean busy=new AtomicBoolean();
    static void toast(Activity a,String s){Toast.makeText(a,s,Toast.LENGTH_LONG).show();}
    static void show(final Activity a){
        if(busy.get()){toast(a,"Đang kiểm tra gói…");return;}
        new AlertDialog.Builder(a).setTitle("Runtime")
          .setMessage("Đã chọn  ·  "+RuntimeModule.status(a)+"\n\nChọn tệp .toirt đã ký. Lưu tiến trình và khởi động lại game để áp dụng.")
          .setPositiveButton("Chọn gói",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int which){
              try{a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),PICK);}
              catch(ActivityNotFoundException ex){toast(a,"Không mở được trình chọn tệp.");}
          }})
          .setNeutralButton("Dùng bản tích hợp",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int which){apply(a,null);}})
          .setNegativeButton("Đóng",null).show();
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
