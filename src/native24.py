"""Build the international 21.3 APK with the v24 config dictionary adapter."""
from pathlib import Path
import copy, hashlib, os, struct, sys, zipfile, zlib

LIB='lib/arm64-v8a/libggbhbridge.so'
APK_SHA='95203a5c162bd3d8ed17bc52ef23c86d2e6073d66351228e1fc65cef6d84ffd3'
LIB_SHA='3bd0797ebfc85974ae68bef660942c8f98a8f041f42c8e3eafaedaece801920c'
# Only this ELF has the checked .text virtual/file delta and the literal pool below.
TEXT_DELTA=0x4000
POOL=0x1e510
OLD=b'Mod row has no valid ID: \0entries\0ConfMgr.Init entered\0'
# Reuse the space of two log labels and the obsolete field name without growing the ELF.
NEW=b'Bad ID in \0_count\0_entries\0_freeCount\0ConfMgr.Init v24\0'
# PC of ADRP+ADD, argument register, original literal, new literal.
SITES=[(0x40d6c,1,0x1e52a,b'_entries'),(0x40db4,1,0x1cfab,b'_count'),
       (0x41634,1,0x1cfab,b'_count'),(0x41a38,1,0x1d0e9,b'_freeCount'),
       (0x41428,0,0x1e532,b'ConfMgr.Init v24')]

def require(ok,why):
    if not ok:raise ValueError(why)

def literal(pc,reg,target):
    pages=(target>>12)-(pc>>12)
    require(-(1<<20)<=pages<(1<<20),'ADRP range')
    return struct.pack('<II',0x90000000|((pages&3)<<29)|(((pages>>2)&0x7ffff)<<5)|reg,
                       0x91000000|((target&4095)<<10)|(reg<<5)|reg)

def adapt(data):
    require(hashlib.sha256(data).hexdigest()==LIB_SHA,'Unexpected native bridge')
    buf=bytearray(data)
    require(len(NEW)==len(OLD) and buf[POOL:POOL+len(OLD)]==OLD,'Literal pool mismatch')
    for pc,reg,old,name in SITES:
        pos=pc-TEXT_DELTA
        require(buf[pos:pos+8]==literal(pc,reg,old),'Field lookup changed at '+hex(pc))
        buf[pos:pos+8]=literal(pc,reg,POOL+NEW.index(name+b'\0'))
    buf[POOL:POOL+len(OLD)]=NEW
    return bytes(buf)

def position(f,item):
    f.seek(item.header_offset+26)
    return item.header_offset+30+sum(struct.unpack('<HH',f.read(4)))

def package(source):
    with open(source,'rb') as f:
        require(hashlib.file_digest(f,'sha256').hexdigest()==APK_SHA,'Expected signed Ink 21.3')
    with zipfile.ZipFile(source) as src,open(source,'rb') as f:
        items=src.infolist();last=max(items,key=lambda i:i.header_offset)
        old=src.getinfo(LIB);data=adapt(src.read(old))
        require(not (old.flag_bits&8 or last.flag_bits&8) and old.compress_type==0,'Unsupported ZIP layout')
        end=position(f,last)+last.compress_size
        pos=position(f,old)
        require(pos%16384==0 and end<=src.start_dir,'Unaligned input')
        with open('unsigned.apk','xb') as out:
            f.seek(0)
            while out.tell()<end:
                part=f.read(min(4194304,end-out.tell()));require(part,'Unexpected end of APK');out.write(part)
            crc=zlib.crc32(data);out.seek(old.header_offset+14);out.write(struct.pack('<I',crc))
            out.seek(pos);out.write(data);out.seek(end)
            with zipfile.ZipFile(out,'w') as dest:
                for item in items:
                    i=copy.copy(item)
                    if i.filename==LIB:i.CRC=crc
                    dest.filelist.append(i);dest.NameToInfo[i.filename]=i
    print('Native bridge v24',hashlib.sha256(data).hexdigest(),flush=True)

def verify(source,signed):
    with zipfile.ZipFile(source) as src,zipfile.ZipFile(signed) as dst:
        require(src.namelist()==dst.namelist() and len(set(dst.namelist()))==len(dst.infolist()),'APK contents')
        require(dst.read(LIB)==adapt(src.read(LIB)),'Native output mismatch')
        for i in src.infolist():
            j=dst.getinfo(i.filename)
            require((i.header_offset,i.compress_type,i.compress_size,i.file_size)==(j.header_offset,j.compress_type,j.compress_size,j.file_size),'Entry layout')
            if i.filename!=LIB:require(i.CRC==j.CRC,'Unexpected change to '+i.filename)
            if not j.compress_type and j.filename.endswith('.so'):
                require(position(dst.fp,j)%16384==0,'Native alignment')
        # Compare every original local record, compressed data and alignment byte except the bridge and its CRC.
        item=src.getinfo(LIB);pos=position(src.fp,item);crc=item.header_offset+14
        last=max(src.infolist(),key=lambda i:i.header_offset);end=position(src.fp,last)+last.compress_size
        for start,stop in [(0,crc),(crc+4,pos),(pos+item.file_size,end)]:
            src.fp.seek(start);dst.fp.seek(start)
            while start<stop:
                n=min(4194304,stop-start);x=src.fp.read(n)
                require(len(x)==n and x==dst.fp.read(n),'Unrelated APK change');start+=n
        print('PASS',len(src.infolist()),'entries, original layout, 16 KiB alignment, only native bridge changed')

if __name__=='__main__':
    if len(sys.argv)==1:package(os.environ['APK'])
    else:verify(os.environ['APK'],sys.argv[1])
