"""Link the supplied Stage3d43 panel's cache reader at APK build time only."""
import hashlib, os, re, subprocess, zipfile
from pathlib import Path

pkg = 'com/guigugame/modbridge/'
with zipfile.ZipFile(os.environ['TAP43_APK']) as apk:
    reader = apk.read('classes3.dex')
if hashlib.sha256(reader).hexdigest() != '0a76ed859dd4561a200bdcfdb595ab24e07561046a3ec94179fa06c166008f7e':
    raise ValueError('Expected the Stage3d43 panel DEX')
Path('panel43.dex').write_bytes(reader)
subprocess.run(['java','org.jf.baksmali.Main','disassemble','--classes','L'+pkg+'PanelOverlay;',
                'panel43.dex','-o','panel43'],check=True)
s = (Path('panel43')/pkg/'PanelOverlay.smali').read_text()
# Retain the format reader and its static initialization, excluding UI, log and activity code.
owner = 'L'+pkg+'PanelOverlay;'
target = 'L'+pkg+'PanelReader43;'
method = re.search(r'(?ms)^\.method private deobfuscate\(\[B\)\[B.*?^\.end method', s)[0]
fields = re.findall(r'(?m)^\.field private static final OBF_\w+:\[B$',s)
assert len(fields)==2 and 'invoke-' not in method and 'p0' not in method
init = s.split('    .line 1510\n',1)[1].split('.end method',1)[0]
body = init.split('    return-void',1)[0]
arrays = init[init.index('    :array_146\n'):]
assert body.count('sput-object')==2 and arrays.count('.array-data')==1
output = f'''.class final {target}
.super Ljava/lang/Object;
{chr(10).join(fields)}
.method static constructor <clinit>()V
    .registers 12
{body}    return-void
{arrays}
.end method
.method constructor <init>()V
    .registers 1
    invoke-direct {{p0}}, Ljava/lang/Object;-><init>()V
    return-void
.end method
{method.replace('.method private ','.method public ')}
'''.replace(owner,target)
path = Path('trace')/pkg/'PanelReader43.smali'
path.parent.mkdir(exist_ok=True,parents=True)
path.write_text(output)
