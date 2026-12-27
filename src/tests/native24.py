"""Independent readback of ARM64 config-field arguments and both game interop contracts."""
import io, subprocess, sys, tempfile, zipfile, re
from pathlib import Path
from capstone import Cs, CS_ARCH_ARM64, CS_MODE_ARM
from elftools.elf.elffile import ELFFile

lib='lib/arm64-v8a/libggbhbridge.so'

def inspect(apk,expected):
    with zipfile.ZipFile(apk) as z:
        raw=z.read(lib)
        rt=zipfile.ZipFile(io.BytesIO(z.read('assets/modbridge/runtime.zip')))
        with tempfile.TemporaryDirectory() as tmp:
            f=Path(tmp)/'Il2Cppmscorlib.dll';f.write_bytes(rt.read('interop/Il2Cppmscorlib.dll'))
            def fields(name):
                il=subprocess.check_output(['mono',sys.argv[1],str(f),name,'.cctor'],text=True)
                return set(re.findall(r'ldstr "([^"]+)"',il))
            names=fields('Dictionary'+chr(96)+'2');entry=fields('Entry')
            assert {'key','value','hashCode'}<=entry
    elf=ELFFile(io.BytesIO(raw));d=Cs(CS_ARCH_ARM64,CS_MODE_ARM);d.detail=True
    def arg(pc,reg):
        off=next(elf.address_offsets(pc)); a,b=list(d.disasm(raw[off:off+8],pc))
        assert a.mnemonic=='adrp' and b.mnemonic=='add'
        assert a.reg_name(a.operands[0].reg)==reg and a.operands[0].reg==b.operands[0].reg==b.operands[1].reg
        loc=next(elf.address_offsets(a.operands[1].imm+b.operands[2].imm))
        return raw[loc:loc+80].split(bytes(1))[0].decode()
    actual=[arg(pc,'x1') for pc in [0x40d6c,0x40db4,0x41634,0x41a38]]
    assert actual==expected,actual
    print(Path(apk).name,actual,'missing',sorted(set(actual)-names),arg(0x41428,'x0'),arg(0x42e94,'x0'))
    if actual[0]=='_entries':
        assert arg(0x41428,'x0')=='ConfMgr.Init v24' and arg(0x42e94,'x0')=='Bad ID in '
        assert arg(0x40f40,'x1')=='key' and arg(0x40f54,'x1')=='value' and arg(0x40f6c,'x1')=='hashCode'
    return set(actual)-names

old=['entries','count','count','freeCount']
assert inspect(sys.argv[2],old)==set()
assert inspect(sys.argv[3],old)==set(old)
assert inspect(sys.argv[4],['_'+n for n in old])==set()
print('PASS TapTap baseline, international regression reproduced, v24 names match international metadata')
