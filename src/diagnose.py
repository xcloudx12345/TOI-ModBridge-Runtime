"""Đọc ZIP chẩn đoán của TOI tại máy, không giải nén ra đĩa."""
from collections import Counter
from pathlib import Path
import re,sys,zipfile,json,datetime
rules={
 'BUNDLE_VERSION':('BUNDLE_VERSION|Bundle Unity version needs verification','Kiểm tra Unity của mod và tệp serialized.'),
 'TYPE_TREE':('TYPE_TREE|Bundle has no type tree','Cần bản bundle có type tree.'),
 'PLATFORM':('code=PLATFORM|Bundle platform needs verification','Kiểm tra nền tảng gốc của bundle.'),
 'METADATA':('METADATA_UNKNOWN|code=METADATA|Bundled metadata does not match|Cannot publish game metadata','Đối chiếu cache với metadata 1.1.549. Giữ bản sao lưu.'),
 'MODULE':('MODULE_IO|MODULE_CLEAN|MODULE_MARK|MODULE_FALLBACK|MODULE_IMPORT','Xem lỗi xác minh gói, I/O hoặc khởi động bị gián đoạn. Kiểm tra module.active và module.builtin.'),
 'NPC':(r'\[W17\] npc\.(?:module\.missing|check\.error|original\.error)','Kiểm tra thế giới đang tạo, module NPC và thứ tự npc.defer, npc.resume, npc.done.'),
 'PORTRAIT':(r'\[W1[67]\] body\.[a-z]+\.error','Kiểm tra dữ liệu portrait, thứ tự đăng ký Fatury và MUSI, cùng mốc body.game.begin.'),
 'CACHE':('CACHE_HASH|CACHE_SIZE|CACHE_IO|runtime integrity|preparation integrity','Xem có runtime.verified sau cảnh báo hay không.'),
 'LINK':('NATIVE_LOAD|UnsatisfiedLinkError|DllNotFoundException|dlopen failed|Missing export:','Kiểm tra ARM64 và thư viện phụ thuộc.'),
 'INTEROP':('TypeLoadException|MissingMethodException|MissingFieldException|ExecutionEngineException|EntryPointNotFoundException|BadImageFormatException','Đối chiếu lớp và chữ ký hàm của mod với DLL game.'),
 'MEMORY':('LOW_MEMORY|OutOfMemory|code=OOM','Đối chiếu process-memory.json và PID lúc thoát.'),
 'STORAGE':('DISK_FULL|ENOSPC|code=ACCESS|Permission denied|EACCES','Kiểm tra dung lượng và quyền thư mục.'),
 'JAVA':('ERROR UNCAUGHT|FATAL EXCEPTION','Xem chuỗi nguyên nhân và stack Java.'),
 'BOOT':('ERROR BOOT|Niqiu bootstrap failed','Đọc mốc cuối trước lỗi trong v11-game.log.'),
 'MOD':('ERROR MOD_PREPARE|ERROR NATIVE_CONVERT','Thử riêng ID mod ghi ở dòng lỗi.'),
 'NATIVE':('CRASH_NATIVE|SIGSEGV|SIGABRT|SIGBUS|SIGILL|Fatal signal','Đối chiếu exit-trace, native-crash.log và PID.'),
 'ANR':('\\bANR\\b|Input dispatching timed out','Xem stage-timings và trace của luồng chính.'),
 'MANAGED':('NullReferenceException|InvalidOperationException|IndexOutOfRangeException|FileNotFoundException|TypeInitializationException|HarmonyException','Đọc stack managed.log tại dòng tương ứng.')}
compiled={k:re.compile(p,re.I) for k,(p,_) in rules.items()}
def timeline(path):
 with zipfile.ZipFile(path) as z:
  def read(n):
   if n not in z.namelist() or z.getinfo(n).file_size>8*1024*1024:return ''
   return z.read(n).decode('utf-8','replace')
  def parse(s):
   try:
    o=json.loads(s);return o if isinstance(o,dict) else {}
   except (ValueError,RecursionError):return {}
  data=parse(read('process-exits.json'));game=read('v11-game.log');out=[]
  for suf in ['','.previous','.previous.2']:
   d=parse(read('diagnostic-session.json'+suf));pid=d.get('pid');sid=d.get('session')
   if not isinstance(pid,int) or not sid:continue
   events=[parse(row) for row in read('events.jsonl'+suf).splitlines()]
   events=[e for e in events if e.get('session')==sid and e.get('pid')==pid and not e.get('repeatSummary')];last=events[-1] if events else {}
   exits=[e for e in (data.get('history') or []) if isinstance(e,dict) and e.get('pid')==pid]
   if sid==data.get('session') and isinstance(data.get('sessionExit'),dict) and data['sessionExit'].get('pid')==pid:exits=[data['sessionExit']]
   status=exits[0] if len(exits)==1 else {}
   out.append('PID %d | %s | %s'%(pid,status.get('signalName') or status.get('reasonName','Chưa rõ'),{True:'Có trace hệ thống',False:'Thiếu trace hệ thống'}.get(status.get('traceAvailable'),'Chưa rõ trace')))
   if last:out.append('  Sự kiện cuối '+str(last.get('timeUtc'))+' '+str(last.get('message','')).split('] ')[-1][:105])
   markers=[str(e.get('timeUtc',''))[11:23]+' '+str(e['message'])[6:90] for e in events if str(e.get('message','')).startswith(('[W13] ','[W14] ','[W15] ','[W16] ','[W17] ','[W18] '))]
   if markers:out.append('  Mốc tương tác và dựng hình gần nhất (UTC)');out.extend('    '+m for m in markers[-16:])
   if last and type(status.get('timestampUnixMs')) is int:
    try:
     stamp=datetime.datetime.fromisoformat(last['timeUtc'].replace('Z','+00:00'))
     gap=round(status['timestampUnixMs']-stamp.timestamp()*1000)
     if stamp.tzinfo and 0<=gap<600000:out.append(f'  Từ sự kiện cuối tới lúc Android ghi nhận thoát khoảng {gap} ms.')
    except (KeyError,AttributeError,ValueError,TypeError,OverflowError,OSError):pass
   models=[]
   for ev in events:
    msg=str(ev.get('message',''))
    if 'main-preview-step' in msg and 'modelKind=' in msg:
     models.append(' '.join(re.findall(r'(?:provider|body|modelKind|source|catalogDressID)=[a-zA-Z0-9_-]+',msg)))
   if models:out.append('  Chân dung gần nhất | '+models[-1])
   for key in ['dynPortraitEnabled','dynPortraitPlayAnimEnabled']:
    flags=[str(ev.get('message')) for ev in events if str(ev.get('message','')).startswith('[W15] '+key+'=')]
    if flags:out.append('  Thiết lập ghi nhận gần nhất | '+flags[-1][6:])
   messages=[str(ev.get('message','')) for ev in events]
   if '[W11] begin PortraitModel.CreateModel' in messages:
    start=max(i for i,m in enumerate(messages) if m=='[W11] begin PortraitModel.CreateModel')
    recent=messages[start:]
    if (status.get('signalName')=='SIGABRT' and '[W11] end PortraitModel.CreateModel' not in recent
     and '[W15] dynPortraitEnabled=true' in recent and '[W15] DynamicExistsPrefix' not in recent and '[W16] body.enter' not in recent):
     out.append('  Đã yêu cầu tạo mẫu, chưa có mốc DynamicExistsPrefix. Có thể có mốc bị gộp trùng. Cần đối chiếu stack.')
   mesh=[e['message'] for e in events if str(e.get('message','')).startswith('[W14] mesh.')]
   if mesh and mesh[-1]=='[W14] mesh.begin':out.append('  Lần vẽ đầu qua FrameworkUnityApi đã bắt đầu, chưa thấy mesh.end. Cần đối chiếu stack.')
   if any('M form-ui observation System.NullReferenceException' in str(e.get('message')) for e in events):out.append('  Có NullReferenceException khi đọc form-ui. Chưa xác nhận liên quan đến crash.')
   if data.get('session')!=sid:continue
   threads={};fatal=set()
   for line in game.splitlines():
    if ' pid='+str(pid)+' ' not in line:continue
    if 'session version=' in line:threads.clear()
    if '[W12] threads' in line:threads.update(re.findall(r' ([0-9]+)=([a-zA-Z_+0-9.#-]+)',line))
   for line in str(data.get('gameExitLog','')).splitlines():
    m=line.split(None,5)
    if len(m)!=6 or m[4]!='F' or m[2]!=str(pid) or line in fatal:continue
    fatal.add(line);out.append('  '+m[1]+' TID '+m[3]+' (mẫu gần nhất '+threads.get(m[3],'chưa rõ')+') '+m[5][:180])
   if status.get('signalName') and not fatal:out.append('  Không có dòng fatal đúng PID trong gameExitLog.')
  return chr(10).join(out)

def analyze(path):
 hits=Counter();examples={};notes=[];total=0
 with zipfile.ZipFile(path) as z:
  for i in z.infolist():
   n=Path(i.filename).name
   if not n.endswith(('.log','.json','.jsonl')):continue
   if i.file_size>16*1024**2 or total+i.file_size>96*1024**2:notes.append('Bỏ qua tệp lớn '+n);continue
   total+=i.file_size;data=z.read(i).decode('utf-8','replace');lines=data.splitlines();start=0
   if n.startswith('v11-'):
    start=max([j for j,s in enumerate(lines) if ' session version=' in s] or [0]);stages=[s.split('stage=',1)[1].split()[0] for s in lines[start:] if 'stage=' in s and s.split('stage=',1)[1].split()];
    active=[re.search(r'module\.(active v=\d+ prep=(?:true|false)|builtin) runtime=([0-9a-f]{64})',line) for line in lines[start:] if ' module.' in line]
    for record in [m for m in active if m][-1:]:notes.append(n+' | Runtime '+record[1]+' · '+record[2][:12])
    if stages:notes.append(n+' | Mốc cuối '+stages[-1])
   if n=='managed.log' and '[V11] interop.' in data:notes.append('managed.log | '+('Đã trở về từ InitializeInterop' if data.rfind('[V11] interop.return')>data.rfind('[V11] interop.begin') else 'Đã bắt đầu interop, chưa thấy mốc trở về'))
   if n=='managed.log':
    # InitModMain can return normally after M Framework has stopped its own runtime.
    for pos,line in enumerate(lines):
     if '[VideoPortraits][Runtime]' not in line or 'M framework ' not in line:continue
     pid=re.search(r'\[pid=(\d+)\]',line)
     if not pid:continue
     prefix='M Framework | pid='+pid[1]+' | '
     if '初始化失败' in line:
      detail=re.search(r'Dobby hook failed: -?\d+',lines[pos+1] if pos+1<len(lines) and lines[pos+1].lstrip().startswith('--->') else '')
      notes.append(prefix+'Khởi tạo thất bại'+(' · '+detail[0] if detail else '')+f' · managed.log dòng {pos+1}')
     elif '初始化完成' in line:notes.append(prefix+'Khởi tạo thành công')
    for line in reversed(lines):
     marker=re.search(r'\[pid=(\d+)\].*?\[W11\] (begin|end) ([.a-zA-Z0-9_]+)',line)
     if marker:
      notes.append(f'Mốc W11 cuối trong managed.log | pid={marker[1]} {marker[2]} {marker[3]} (chưa chứng minh nguyên nhân)')
      break
   if n=='process-exits.json':
    try:
     def records(v):
      if isinstance(v,dict):
       if 'reasonName' in v:yield v
       for x in v.values():yield from records(x)
      if isinstance(v,list):
       for x in v:yield from records(x)
     obj=json.loads(data)
     exits={}
     for x in records(obj):
      key=tuple(str(x.get(k,'-')) for k in ('timestampUnixMs','pid','reasonName','status'))
      exits[key]=str(x.get('signalName') or exits.get(key,''))
     for key in sorted(exits,reverse=True)[:4]:notes.append(('Lịch sử thoát | '+' '.join(key)+' '+exits[key]).strip())
     if isinstance(obj,dict):
      pid=str(obj.get('sessionPid') or '')
      for line_no,line in enumerate(str(obj.get('gameExitLog','')).splitlines(),1):
       row=re.match(r'^\s*\d+-\d+\s+([0-9:.]+)\s+(\d+)\s+(\d+)\s+F\s+libc\s*:\s*FORTIFY:\s*(\w+) called on a destroyed mutex',line)
       if row and pid==row[2]:
        hits['NATIVE']+=1
        examples['NATIVE']=f'{n} gameExitLog dòng {line_no} {row[1]} pid={pid} tid={row[3]} FORTIFY {row[4]} gọi trên mutex đã bị hủy'
        if isinstance(obj.get('sessionExit'),dict) and obj['sessionExit'].get('traceAvailable') is False:notes.append('Hệ thống không cung cấp stack native cho phiên này.')
     continue
    except (ValueError,RecursionError):notes.append('Không đọc được cấu trúc lịch sử thoát.')
   for line_no,s in enumerate(lines[start:],start+1):
    matches=[k for k,r in compiled.items() if r.search(s)]
    if not matches and re.search(r'\b(ERROR|FATAL|Exception|WARN)\b|[A-Za-z]+Exception\b',s):matches=['OTHER']
    for key in matches:
     hits[key]+=1;ctx=' '.join(re.findall(r'(?:pid|stage|mod|rc|code)=[a-zA-Z0-9_.-]+',s)[:5]);examples[key]=f'{n} dòng {line_no} {ctx}'
 if not any('v11-game.log' in s for s in notes):notes.append('Thiếu mốc khởi động v11 của game. Kiểm tra đúng ZIP và thời điểm xuất.')
 out=['TOI v18 • Chẩn đoán tại máy','Đây là dấu hiệu theo dòng. Log hệ thống có thể chứa phiên cũ. Đối chiếu PID và thời gian.']+notes
 for key,count in hits.most_common():out.append(f'{key} ({count}) | {examples[key]} | '+rules.get(key,('','Xem stack và các dòng ngay trước sự kiện.'))[1])
 if not hits:out.append('Chưa nhận diện lỗi theo mẫu. Điều này chưa xác nhận game chạy ổn định.')
 return timeline(path)+chr(10)+chr(10).join(out)
if __name__=='__main__':
 if len(sys.argv)!=2:sys.exit('python3 diagnose.py ten-tep.zip')
 try:print(analyze(sys.argv[1]))
 except (OSError,zipfile.BadZipFile,RuntimeError) as e:sys.exit('Không đọc được ZIP. '+str(e))
