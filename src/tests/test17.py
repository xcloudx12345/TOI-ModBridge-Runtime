import io,zipfile
from diagnose import analyze
b=io.BytesIO()
with zipfile.ZipFile(b,'w') as z:
 z.writestr('v11-game.log','1 pid=10 stage=old ERROR MODULE_IO\n2 pid=11 stage=start session version=1.1.549\n3 pid=11 stage=runtime.install ERROR MODULE_FALLBACK code=BOOT_INTERRUPTED\n4 pid=11 stage=runtime.install module.builtin runtime='+'f'*64)
 z.writestr('managed.log','[W17] body.fatury.error\n[W17] npc.module.missing\n[W17] npc.ready')
s=analyze(b);assert all(x in s for x in ('MODULE (1)','BOOT_INTERRUPTED','builtin','f'*12,'NPC (1)','PORTRAIT (1)')),s
print('PASS v17 module identity, fallback reason, NPC and portrait error categories')
b=io.BytesIO()
with zipfile.ZipFile(b,'w') as z:
 z.writestr('managed.log', '''[pid=42] M framework MOD_B98Qea [VideoPortraits][Runtime] 初始化失败：HarmonyLib.HarmonyException
 ---> System.InvalidOperationException: Dobby hook failed: -1
[pid=42] Code Mod InitModMain MOD_B98Qea: initialized
[pid=43] M framework MOD_B98Qea [VideoPortraits][Runtime] 初始化完成，版本 1.4.400
[pid=44] [W18] npc.shared''')
s=analyze(b)
assert 'M Framework | pid=42 | Khởi tạo thất bại' in s and 'Dobby hook failed: -1' in s and 'M Framework | pid=43 | Khởi tạo thành công' in s and 'pid=44 | Khởi tạo' not in s,s
print('PASS M Framework initialization reported by PID independently of InitModMain')
