from PIL import Image
from pathlib import Path

def read(root):
    rows = Path(root+'-pixels.tsv').read_text().splitlines()
    assert rows[-1] == 'Passed 8, failed 0'
    return {row[1]: row[2:] for row in (line.split('\t') for line in rows[:-1])}

total=0
for key,row in read('expanded').items():
    raw = Path('expanded-pixels',key).read_bytes()
    name,fmt,w,h,levels,inline,stream=row
    if fmt=='25':
        assert levels=='1'
        raw=Image.frombytes('RGBA',(int(w),int(h)),raw,'bcn',7).tobytes()
        row=[name,'4',w,h,levels,str(len(raw)),'0']
        total+=len(raw)//4
    for root in ('resultBundlePreparation','resultBridgeRuntime'):
        assert read(root)[key]==row,(root,key)
        assert Path(root+'-pixels',key).read_bytes()==raw,(root,key)
    print('PASS',name,fmt,w,h)
print('BC7 pixels',total)
for old in Path('old31all').rglob('*'):
    if old.is_file():
        new=Path('resultBundlePreparation',old.relative_to('old31all'))
        assert old.read_bytes()==new.read_bytes(),old
print('Unchanged output for all successful v31 bundles')
