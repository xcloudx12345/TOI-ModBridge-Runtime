"""Run inside the audit directory after inventory.exe. Pinned 1.1.549 ARM64 only."""
import array, hashlib, struct
from pathlib import Path
from elftools.elf.elffile import ELFFile
from capstone import Cs, CS_ARCH_ARM64, CS_MODE_ARM

if not __debug__:raise RuntimeError('Python assertions required')
lib=Path('base/lib/arm64-v8a/libil2cpp.so')
with lib.open('rb') as stream:
    assert hashlib.file_digest(stream,'sha256').hexdigest()=='39e2afd8c55ae76f9c05f899a4f4aab3f9758d1b6676b957b82cc57150c00f55'
    elf=ELFFile(stream);section=elf.get_section_by_name('il2cpp');start=section['sh_addr']
    words=array.array('I',section.data());ro=elf.get_section_by_name('.rodata')
    name=ro['sh_addr']+ro.data().index(b'Assembly-CSharp.dll\0')
    rel={off:value for off,kind,value in struct.iter_unpack('<QQq',elf.get_section_by_name('.rela.dyn').data()) if kind==1027}
    module,=[p for p,v in rel.items() if v==name];table=rel[module+16]
    addresses={}
    for line in Path('body.tsv').read_text().splitlines():
        if not line.startswith('Assembly-CSharp\tIl2Cpp.UIDrama'):continue
        _,owner,_,field,token=line.split('\t')
        if field.startswith('NativeMethodInfoPtr_UpdateUI_Public_Virtual_'):
            slot=table+8*(int(token)-0x6000001)
            addresses[owner.split('UIDrama')[1]]=(rel[slot],rel[slot+8])
    base=addresses.pop('Base')[0];assert base==0x47dca58
    assert set(addresses)==set('BigTexture Dialogue DialogueBigTexture Fortuitous Letter Potmon Sprite SpriteSub SutraLetter'.split())
    calls={}
    for index,op in enumerate(words):
        if op&0x7c000000!=0x14000000:continue
        pc=start+4*index
        if pc+4*((op&0x3ffffff)-((op&0x2000000)<<1))!=base:continue
        target,=[k for k,(lo,hi) in addresses.items() if lo<=pc<hi]
        assert target not in calls
        calls[target]=pc
    assert calls.keys()==addresses.keys()
    decoder=Cs(CS_ARCH_ARM64,CS_MODE_ARM)
    def instructions(at,n):
        stream.seek(next(elf.address_offsets(at)))
        return [(i.mnemonic,i.op_str) for i in decoder.disasm(stream.read(n*4),at)]
    for k,pc in calls.items():
        first=instructions(addresses[k][0],16)
        assert ('mov','x20, x0') in first or ('mov','x19, x0') in first,k
        prev=instructions(pc-8,2)
        if k=='BigTexture':assert prev==[('str','x20, [x0, #0x10]!'),('bl','#0x2615928')]
        elif k=='Dialogue':assert prev[-1]==('bl','#0x7cf9a2c')
        else:assert prev==[('mov','x0, x19'),('mov','x1, xzr')],k
        print(k,hex(pc),prev)
    print('PASS nine direct callers, two missing receiver restores, concrete entries preserve receiver')
