"""Exercise the actual preference bridge against a persistent in-memory Activity."""
from pathlib import Path
import subprocess, tempfile
root=Path(__file__).resolve().parents[1]
source=(root/'Jade.java').read_text()
bridge=source[source.index('    static final int INK='):source.index('    static final String[] modes=')]
assert 'close();palette();config=settings;' in source
assert 'a.getSharedPreferences("ink.jade.v1",0)' in source
with tempfile.TemporaryDirectory() as folder:
    test=Path(folder)/'PaletteCheck.java'
    test.write_text('''package ink.jade;
import java.util.*;
class PaletteCheck {
 static class Prefs extends HashMap<String,Object>{
   boolean getBoolean(String k,boolean d){return (Boolean)getOrDefault(k,d);}
   int getInt(String k,int d){return (Integer)getOrDefault(k,d);}
   Prefs edit(){return this;}Prefs putInt(String k,int v){put(k,v);return this;}void apply(){}
 }
 static class Activity {
   final Prefs ink=new Prefs();final Prefs local=new Prefs();
   Prefs getSharedPreferences(String k,int mode){assert k.equals("mframe_ui")&&mode==0;return ink;}
 }
 static final Activity a=new Activity();final Prefs prefs=a.local;
 void open(boolean settings){assert settings;palette();}
 void notice(String s){assert s.contains(night?"Dạ Bích":"Ngọc Sương");}
 '''+bridge+'''
 public static void main(String[] args){
   a.local.put("mark.tts",3);a.local.put("order","keys");a.local.put("right",true);
   PaletteCheck j=new PaletteCheck();j.palette();assert !j.night && j.theme==0;
   for(boolean dark:new boolean[]{true,false,true}){
    a.ink.put("dark",dark);j.palette();assert j.night==dark;
    for(int m:new int[]{1,2,3,0}){
     j.selectTheme(m);boolean old=j.night;
     j=new PaletteCheck();j.palette();assert j.theme==m && old==j.night;
     if(m==0)assert j.night==dark;
     if(m==2||m==3)assert j.night==(m==3);
     assert j.ink==(j.night?0xfffff3cd:INK);
     assert a.ink.getBoolean("dark",!dark)==dark&&a.ink.size()==1;
     assert a.local.size()==4&&a.local.get("order").equals("keys")&&a.local.getInt("mark.tts",0)==3&&a.local.getBoolean("right",false);
    }
   }
   System.out.println("Palette OK: follows Ink, selection survives recreation, existing mod preferences and Ink unchanged");
 }
}
''')
    subprocess.run(['javac','-encoding','UTF-8','-d',folder,str(test),str(root/'Theme.java')],check=True)
    subprocess.run(['java','-ea','-cp',folder,'ink.jade.PaletteCheck'],check=True)
