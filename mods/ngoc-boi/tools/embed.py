from pathlib import Path
import base64, sys

# Keep only the current paper in memory. DEX strings have a per-constant limit.
code = '''package ink.jade;
import android.graphics.*;
import android.util.Base64;
final class PondArt {
    private static Bitmap paper, ornaments;
    private static boolean dark;
    static Bitmap get(boolean night){
        if(paper==null || dark!=night){
            paper=night?nightPaper():dayPaper();dark=night;
        }
        return paper;
    }
    static Bitmap atlas(){
        if(ornaments==null)ornaments=makeAtlas();
        return ornaments;
    }
    private static Bitmap decode(StringBuilder s){
        byte[] data=Base64.decode(s.toString(),Base64.NO_WRAP);
        return BitmapFactory.decodeByteArray(data,0,data.length);
    }
'''
for method,src in zip(['dayPaper','nightPaper','makeAtlas'],sys.argv[2:],strict=True):
    data=base64.b64encode(Path(src).read_bytes()).decode('ascii')
    code+='    private static Bitmap '+method+'(){\n        StringBuilder s=new StringBuilder('+str(len(data))+');\n'
    for i in range(0,len(data),32000):
        code+='        s.append("'+data[i:i+32000]+'");\n'
    code+='        return decode(s);\n    }\n'
Path(sys.argv[1]).write_text(code+'}\n')
