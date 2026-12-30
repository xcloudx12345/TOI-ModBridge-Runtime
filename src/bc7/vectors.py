from PIL import Image
from pathlib import Path
import random, subprocess, os
rng = random.Random(32)
for w,h,n in [(512,512,1),(257,129,9),(1,31,5),(7,1,3),(1,1,1)]:
    source,expected = bytearray(), bytearray()
    for level in range(n):
        size = max(1,w>>level),max(1,h>>level)
        blocks = ((size[0]+3)//4)*((size[1]+3)//4)
        raw = bytearray(rng.randbytes(16*blocks))
        for i in range(blocks):
            mode = i%8
            raw[16*i] = (raw[16*i] & (255<<mode)) | (1<<mode)
        source.extend(raw)
        expected.extend(Image.frombytes('RGBA',size,bytes(raw),'bcn',7).tobytes())
    Path('vectors.bin').write_bytes(source)
    subprocess.run([os.environ['DOTNET8'],'Vectors.exe','vectors.bin',str(w),str(h),str(n),'vectors.rgba'],check=True)
    got=Path('vectors.rgba').read_bytes()
    assert got==expected, next((i,a,b) for i,(a,b) in enumerate(zip(got,expected)) if a!=b)
    print('PASS',w,h,n,len(source)//16)
