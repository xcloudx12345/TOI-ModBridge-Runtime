set -euo pipefail
s=$(cd "$(dirname "$0")" && pwd)
A=MOD_NgocB1.dll
mkdir -p checked stage/MOD_NgocB1/ModCode/dll helper
bash "$s/build.sh"
mcs -out:Mock.exe "$s/Manager.cs" "$s/tests/Mock.cs"
mono Mock.exe
python3 "$s/tests/overlay.py"
python3 "$s/tests/picker.py"
python3 "$s/tests/dock.py"
python3 "$s/tests/palette.py"
javac -encoding UTF-8 -d helper "$s/Theme.java" "$s/tests/ThemeTest.java" "$s/FanLayout.java" "$s/tests/LayoutTest.java"
java -ea -cp helper ink.jade.LayoutTest
java -ea -cp helper ink.jade.ThemeTest
javac -encoding UTF-8 -cp "$INFO/translated" -d helper "$s/tools/Export.java" "$s/tools/Cover.java"
java -Djava.awt.headless=true -cp helper Cover stage/MOD_NgocB1/ModProjectPreview.png pond.jpg
java -cp helper:"$INFO/translated" com.guigugame.modbridge.Export "$s/project.json" stage/MOD_NgocB1/ModExportData.cache
cp raw/$A stage/MOD_NgocB1/ModCode/dll/
python3 - <<'PY'
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import json
root=Path('stage/MOD_NgocB1')
with ZipFile('Ngoc_Boi_Quan_Ly_Nut_Noi_Ink_v29_v1.4.1.zip','w',ZIP_DEFLATED,compresslevel=9) as z:
 for name in ['ModExportData.cache','ModProjectPreview.png','ModCode/dll/MOD_NgocB1.dll']:
  p=root/name;z.write(p,p.relative_to('stage'))
with ZipFile(z.filename) as f:
 assert f.testzip()==None and len(f.namelist())==3
 for n in f.namelist():assert f.read(n)==(Path('stage')/n).read_bytes()
 f.extractall('verified')
PY
java -ea -cp "$INFO/check:$INFO/translated:$INFO/android-json.jar" com.guigugame.modbridge.Real verified/MOD_NgocB1 | tee metadata.log
grep -Fq 'id=NgocB1 ver=1.4.1' metadata.log
for src in "verified/MOD_NgocB1/ModCode/dll/$A" "$C/port/InkCmpUI.dll" "$t" MOD_UiEditor.dll MOD_PcKeys.dll MOD_vPvldb.dll;do
 "$DOTNET8" "$TTS/Rewrite.exe" "$rt" "$src" "checked/$(basename "$src")"
done
mono "$C/Check.exe" "$rt" "checked/$A" >refs
if grep -E '^(MISS|TYPE|PIN|HOOK)' refs;then exit 1;fi
grep -c '^OK ' refs
"$DOTNET8" "$C/Jit.exe" "$rt" "checked/$A" | tee prepared.log
grep -Eq '^Prepared=[1-9][0-9]* errors=0$' prepared.log
mcs -out:Resource.exe "$s/tests/Resource.cs"
for path in checked/$A verified/MOD_NgocB1/ModCode/dll/$A;do mono Resource.exe "$path" dex/classes.dex;done
java org.jf.baksmali.Main disassemble dex/classes.dex -o smali
python3 - <<'PY'
import base64,re
from pathlib import Path
src=Path('smali/ink/jade/PondArt.smali').read_text()
for method,name in [('dayPaper','pond.jpg'),('nightPaper','night.jpg'),('makeAtlas','ornaments.png')]:
 body=src.split(' '+method+'()Landroid/graphics/Bitmap;',1)[1].split('.end method',1)[0]
 chunks=re.findall(r'const-string(?:/jumbo)? v[0-9]+, "([a-zA-Z0-9+/=]+)"',body)
 art=base64.b64decode(''.join(chunks),validate=True)
 assert art==Path(name).read_bytes() and len(art)>0
 print(name,'verified in DEX',len(art),'bytes')
PY
for sig in 'sync(Landroid/app/Activity;Ljava/lang/Class;Ljava/lang/Class;Ljava/lang/Class;Ljava/lang/String;)V' 'poll()Ljava/lang/String;' 'stop()V'; do grep -Fxq ".method public static $sig" smali/ink/jade/Jade.smali;done
mcs -out:LiveBindings.exe "$s/tests/LiveBindings.cs"
cp "$C/Jit.runtimeconfig.json" LiveBindings.runtimeconfig.json
"$DOTNET8" LiveBindings.exe "$rt"
sha256sum Ngoc_Boi_Quan_Ly_Nut_Noi_Ink_v29_v1.4.1.zip > passed
cat passed
