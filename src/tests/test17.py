import io,zipfile
from diagnose import analyze
b=io.BytesIO()
with zipfile.ZipFile(b,'w') as z:
 z.writestr('v11-game.log','1 pid=10 stage=old ERROR MODULE_IO\n2 pid=11 stage=start session version=1.1.549\n3 pid=11 stage=runtime.install ERROR MODULE_FALLBACK code=BOOT_INTERRUPTED\n4 pid=11 stage=runtime.install module.builtin runtime='+'f'*64)
 z.writestr('managed.log','[W17] body.fatury.error\n[W17] npc.module.missing\n[W17] npc.ready')
s=analyze(b);assert all(x in s for x in ('MODULE (1)','BOOT_INTERRUPTED','builtin','f'*12,'NPC (1)','PORTRAIT (1)')),s
print('PASS v17 module identity, fallback reason, NPC and portrait error categories')
