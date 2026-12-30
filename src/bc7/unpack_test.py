# Offline Linux test only. Expand UnityFS LZMA blocks before Android's native step.
import ctypes as c, lzma, struct, sys, zipfile
from pathlib import Path
lz4 = c.CDLL('liblz4.so.1')
def expand(data):
    assert data.startswith(b'UnityFS\x00\0\0\0\7')
    pos = data.index(b'\0',data.index(b'\0',12)+1)+1
    length, packed, size, flags = struct.unpack_from('>QIII',data,pos)
    assert length == len(data) and flags in (0x42,0x43), flags
    start = (pos+35)&~15
    meta = c.create_string_buffer(size)
    assert lz4.LZ4_decompress_safe(data[start:start+packed],meta,packed,size)==size
    table = bytearray(meta.raw)
    off = start+packed
    blocks = []
    for i in range(struct.unpack_from('>I',table,16)[0]):
        k = 20+i*10
        raw,chunk,codec = struct.unpack_from('>IIH',table,k)
        buf = data[off:off+chunk]
        off += chunk
        if codec & 63 == 1:
            p = buf[0]
            filters = [dict(id=lzma.FILTER_LZMA1,lc=p%9,lp=p//9%5,pb=p//45,dict_size=int.from_bytes(buf[1:5],'little'))]
            buf = lzma.LZMADecompressor(lzma.FORMAT_RAW,filters=filters).decompress(buf[5:],max_length=raw)
        else: assert codec & 63 == 0
        assert len(buf)==raw
        struct.pack_into('>IIH',table,k,raw,raw,codec & ~63)
        blocks.append(buf)
    assert off==len(data)
    result = bytearray(data[:start])+table + b''.join(blocks)
    struct.pack_into('>QIII',result,pos,len(result),size,size,64)
    return result
import hashlib
assert hashlib.sha256(Path(sys.argv[1]).read_bytes()).hexdigest()=="71abafa98518a92d1503110ac047eade1868dab0c83f5ffc091cbce7f6d16c6a"
with zipfile.ZipFile(sys.argv[1]) as archive:
    for entry in archive.namelist():
        if not entry.endswith(('.ab','/AssetBundle')): continue
        path = Path('expanded',entry)
        assert path.resolve().is_relative_to(Path('expanded').resolve())
        path.parent.mkdir(parents=True,exist_ok=True)
        path.write_bytes(expand(archive.read(entry)))
