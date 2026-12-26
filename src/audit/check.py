from native import *
with (base/'libil2cpp.so').open('rb') as f:
 symbols={x.name for x in ELFFile(f).get_section_by_name('.dynsym').iter_symbols() if x['st_shndx']!='SHN_UNDEF'}
 keys=set(re.findall('"(il2cpp_[a-z_]+)"',P('../Live.cs').read_text()));assert len(keys)==5 and not keys-symbols
assert len(rows('modules'))==346 and not rows('failures')
assert len(rows('icalls'))>=131 and not any(r[-1] in ('absent','different') for r in rows('icalls'))
assert not any(r[-1]=='missing' for r in rows('pinvoke'))
assert not any(r[0]=='root' and r[3]!='OK' for r in rows('api'))
assert not any(r[2] in ('Routes','Live') for r in rows('refs'))
print('PASS Unity and game references, 5 liveness exports, no missing packaged symbols')
print('Generated interop warnings',sum(r[0]=='interop' and r[3]!='OK' for r in rows('api')))
