"""Đọc ZIP chẩn đoán của TOI tại máy, không giải nén ra đĩa."""
from collections import Counter
from pathlib import Path
import re,sys,zipfile,json,datetime
rules={
 'DRAMA_UI':(r'UIDramaBase::UpdateUI|\[W25\] drama\.error','Kiểm tra phiên bản Fatury và mốc [W25] drama.ready, begin, return. Cần đối chiếu thời điểm thoát để kết luận nguyên nhân.'),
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
 'STORAGE':(r'DISK_FULL|\bENOSPC\b|code=ACCESS\b|Permission denied|\bEACCES\b','Kiểm tra dung lượng và quyền thư mục.'),
 'JAVA':('ERROR UNCAUGHT|FATAL EXCEPTION','Xem chuỗi nguyên nhân và stack Java.'),
 'BOOT':('ERROR BOOT|Niqiu bootstrap failed','Đọc mốc cuối trước lỗi trong v11-game.log.'),
 'MOD':('ERROR MOD_PREPARE|ERROR NATIVE_CONVERT','Thử riêng ID mod ghi ở dòng lỗi.'),
 'NATIVE':('CRASH_NATIVE|SIGSEGV|SIGABRT|SIGBUS|SIGILL|Fatal signal','Đối chiếu exit-trace, native-crash.log và PID.'),
 'ANR':('\\bANR\\b|Input dispatching timed out','Xem stage-timings và trace của luồng chính.'),
 'MANAGED':('NullReferenceException|InvalidOperationException|IndexOutOfRangeException|FileNotFoundException|TypeInitializationException|HarmonyException','Đọc stack managed.log tại dòng tương ứng.')}
compiled={k:re.compile(p,re.I) for k,(p,_) in rules.items()}
audio_path=re.compile(r"/ModAssets/Fatury/(Sounds/BG/[^'\r\n]+\.(?:wav|mp3))'",re.I)
def overlay_error(msg):
 return '[PortableFile]' in msg and 'overlay failed' in msg and 'Writable package file contains a linked path' in msg

def orderly_exit(events,status,fatal):
 if fatal or status.get('signalName')!='SIGKILL' or status.get('status')!=9 or status.get('reasonName')!='SIGNALED':return False
 stop=status.get('timestampUnixMs');begin=complete=None
 if type(stop)!=int:return False
 for e in events:
  msg=str(e.get('message',''))
  if e.get('level')=='FATAL' or compiled['NATIVE'].search(msg) or compiled['JAVA'].search(msg):return False
  if e.get('mod')!='MOD_B98Qea':continue
  if '[VideoPortraits][Runtime]' in msg and '收到 Unity 退出事件' in msg:
   begin=event_ms(e);complete=None
  if begin is not None and '[VideoPortraits][RuntimeExitTiming]' in msg:
   complete=None
   if all(t in msg.split() for t in ('scope=process-stop','status=complete','phase=processExit')) and not re.search(r'\bfailures=(?!0\b)',msg):complete=event_ms(e)
 return begin is not None and complete is not None and stop-5000<=begin<=complete<=stop

def startup(events):
 stages={};pending={};audio=set();out=[];overlay=Counter();order=[];components=set()
 for e in events:
  msg=str(e.get('message',''));mod=e.get('mod')
  if overlay_error(msg):
   seen=re.search(r'\brawExists=(True|False)\b',msg);overlay[seen[1] if seen else '?']+=1
   part=re.search(r'\[W20\] component=([^\r\n]+)',msg)
   if part:components.add(part[1][:240])
  if e.get('command')=='InitModMain' and isinstance(mod,str):
   name={'MOD_vPvldb':'Wardrobe','MOD_B98Qea':'M Framework'}.get(mod,mod)
   if e.get('status')=='initializing':order.append(name)
   stages[name]=str(e.get('status','?'))
  if mod=='MOD_B98Qea' and '[VideoPortraits][Runtime]' in msg:
   if '初始化完成' in msg:out.append('  M Framework đã báo khởi tạo runtime thành công.')
   if '初始化失败' in msg:out.append('  M Framework đã báo khởi tạo runtime thất bại.')
  if mod=='Fatury' and 'FileNotFoundException' in msg:
   match=audio_path.search(msg)
   if match:audio.add(match[1])
  match=re.match(r'\[W19\] patch\.(begin|end) (\d+)\b(.*)',msg)
  if match:
   key=(str(e.get('thread')),match[2])
   if match[1]=='begin':pending[key]=match[3].strip()[:120]
   else:pending.pop(key,None)
 if stages:out.insert(0,'  '+' | '.join(k+' InitModMain='+v for k,v in stages.items()))
 for (thread,num),name in list(pending.items())[-3:]:
  out.append(f'  Luồng {thread} | {name} | chưa thấy patch.end {num}. Cần đối chiếu stack.')
 if order:out.insert(0,'  Bắt đầu InitModMain | '+' → '.join(order))
 if overlay:
  out.append(f"  Overlay ({sum(overlay.values())}) | Lượt gặp liên kết đường dẫn. Tệp gốc có {overlay['True']}, không thấy {overlay['False']}, chưa rõ {overlay['?']}.")
  for part in sorted(components)[:5]:out.append('    Thành phần bị chặn | '+part)
 if audio:
  wav=sum(x.lower().endswith('.wav') for x in audio)
  out.append(f'  Âm thanh Fatury thiếu ({len(audio)}) | {wav} WAV, {len(audio)-wav} MP3. Kiểm tra tên và nội dung gói mod.')
  out.extend('    '+x for x in sorted(audio))
 return out

def event_ms(e):
 try:
  stamp=datetime.datetime.fromisoformat(e['timeUtc'].replace('Z','+00:00'))
  if stamp.tzinfo:return round(stamp.timestamp()*1000)
 except (KeyError,AttributeError,ValueError,TypeError,OverflowError,OSError):pass

def load_order(pid,runtime,engine,plan):
 labels={'q9CYCo':'Fatury','B98Qea':'M Framework','JErMDC':'MUSI DLC','vPvldb':'Wardrobe','FMQkR0':'Tru Tiên','ModExt':'ModExt'}
 def rows(doc,key='events'):
  values=doc.get(key)
  if type(doc.get('pid'))!=int or doc['pid']!=pid or not isinstance(values,list):return []
  return [r for r in values if isinstance(r,dict)]
 def mod(row):
  name=row.get('soleID')
  return name if isinstance(name,str) and re.fullmatch('[a-zA-Z0-9_-]{1,100}',name) else '?'
 def show(seq):return ' → '.join(labels.get(k,k) for k in seq)
 out=[]
 state=[r for r in rows(plan) if r.get('stage') in ('order_applied','order_not_applied','order_failed')]
 if state:
  entry=state[-1];reason=entry.get('reason') or entry.get('exceptionType')
  out.append('  Xếp thứ tự | '+entry['stage']+(' · '+str(reason)[:100] if reason else ''))
 projects=[mod(r) for r in rows(runtime,'projects')]
 rounds=[];batch=[]
 for r in rows(engine):
  if r.get('stage')=='engine_load_result':batch.append(r)
  elif r.get('stage')=='engine_initialization_selection' and batch:
   rounds.append(batch);batch=[]
 if batch:rounds.append(batch)
 if projects:out.append('  Danh sách runtime | '+show(projects))
 for i,results in enumerate(rounds,1):
  if len(rounds)>1:out.append(f'  Lượt nạp {i}/{len(rounds)}')
  loaded=[mod(r) for r in results if r.get('hasData') is True and r.get('failurePresent') is False]
  if loaded:out.append('  Game nạp thành công | '+show(loaded))
  failed=[mod(r) for r in results if r.get('failurePresent') is True or r.get('hasData') is False]
  if failed:out.append('  Game báo lỗi hoặc thiếu dữ liệu | '+show(failed))
  if 'FMQkR0' in loaded and 'q9CYCo' in loaded and loaded.index('FMQkR0')<loaded.index('q9CYCo'):
   out.append('  Cảnh báo | Game nạp Tru Tiên trước Fatury.')
 return out

def story22(events):
 rows=[];versions=set()
 for e in events:
  msg=str(e.get('message',''))
  if e.get('repeatSummary'):msg=re.sub(r'^\[重复 \d+ 次\] ','',msg)
  match=re.match(r'^\[W(22|23)\] FMQkR0 (.*)',msg)
  if not match:continue
  versions.add('v'+match[1]);detail=match[2][:340]
  if e.get('repeatSummary'):
   n=e.get('additionalOccurrences');detail+=' (lặp thêm %d lần)'%n if type(n)==int and n>0 else ' (lặp)'
  rows.append(detail)
 if not rows:return []
 out=['  Tru Tiên | FMQkR0 · '+', '.join(sorted(versions))+' · đối chiếu ID, có thể trùng giữa các mod']
 names={'input':'Đầu vào','fort':'Bảng kỳ ngộ','index':'Chỉ mục theo loại','map':'Danh sách trên bản đồ',
        'registered':'Kích hoạt hội thoại đã đăng ký','drama':'Bảng kích hoạt hội thoại','dungeon':'Kích hoạt phó bản',
        'dialogue':'Khởi tạo hội thoại','open':'Yêu cầu mở hội thoại','world':'Thế giới','types':'ID / loại / có trong chỉ mục'}
 names.update(phase='Thời điểm',base='Danh sách chung',lookup='Tra cứu theo ID',typed='Danh sách kỳ ngộ',buckets='Nhóm kỳ ngộ',source='Phân loại đầu vào')
 for row in rows[:192]:
  key,_,detail=row.partition(' ')
  out.append('    '+names.get(key,key)+' '+detail)
 if not any(r.startswith('world tick=') for r in rows):out.append('    Chưa có mẫu sau khi vào thế giới trong phiên này.')
 if not any(r.startswith('input table=FortuitousEvent ') for r in rows):out.append('    Chưa thấy bảng FortuitousEvent đầu vào. Không thể kết luận mất kỳ ngộ sau gộp.')
 if not any('DLC story trace ' in str(e.get('message','')) for e in events):out.append('    Thiếu log theo dõi hội thoại của M. Chưa thể kết luận hội thoại có mở hay không.')
 return out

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
   session=[e for e in events if e.get('session')==sid and e.get('pid')==pid]
   events=[e for e in session if not e.get('repeatSummary')];last=events[-1] if events else {}
   exits=[e for e in (data.get('history') or []) if isinstance(e,dict) and e.get('pid')==pid]
   if sid==data.get('session') and isinstance(data.get('sessionExit'),dict) and data['sessionExit'].get('pid')==pid:exits=[data['sessionExit']]
   end=event_ms(last)
   if end is not None:exits=[e for e in exits if type(e.get('timestampUnixMs')) is not int or e['timestampUnixMs']>=end]
   status=exits[0] if len(exits)==1 else {}
   out.append('PID %d | %s | %s'%(pid,status.get('signalName') or status.get('reasonName','Chưa rõ'),{True:'Có trace hệ thống',False:'Thiếu trace hệ thống'}.get(status.get('traceAvailable'),'Chưa rõ trace')))
   if not suf:out.extend(load_order(pid,parse(read('runtime.json')),parse(read('private-load-diagnostics.json')),parse(read('mod-load-order-diagnostics.json'))))
   out.extend(startup(events))
   out.extend(story22(session))
   drama=[str(e.get('message',''))[6:120] for e in events if str(e.get('message','')).startswith('[W25] drama.')]
   if drama:out.append('  Giao diện hội thoại | '+' → '.join(drama[-6:]))
   if last:out.append('  Sự kiện cuối '+str(last.get('timeUtc'))+' '+str(last.get('message','')).split('] ')[-1][:105])
   markers=[str(e.get('timeUtc',''))[11:23]+' '+str(e['message'])[6:90] for e in events if str(e.get('message','')).startswith(('[W13] ','[W14] ','[W15] ','[W16] ','[W17] ','[W18] ','[W19] '))]
   if markers:out.append('  Mốc runtime gần nhất (UTC)');out.extend('    '+m for m in markers[-16:])
   if end is not None and type(status.get('timestampUnixMs')) is int:
    gap=status['timestampUnixMs']-end
    if 0<=gap<600000:out.append(f'  Từ sự kiện cuối tới lúc Android ghi nhận thoát khoảng {gap} ms.')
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
   if data.get('session')!=sid:
    if status.get('signalName'):out.append('  gameExitLog không thuộc phiên này. Xuất ZIP ngay sau khi văng, trước lần chơi tiếp theo.')
    continue
   threads={};fatal=set()
   for line in game.splitlines():
    if ' pid='+str(pid)+' ' not in line:continue
    if 'session version=' in line:threads.clear()
    if '[W12] threads' in line:threads.update(re.findall(r' ([0-9]+)=([a-zA-Z_+0-9.#-]+)',line))
   for line in str(data.get('gameExitLog','')).splitlines():
    m=line.split(None,5)
    if len(m)!=6 or m[4]!='F' or m[2]!=str(pid) or line in fatal:continue
    fatal.add(line);out.append('  '+m[1]+' TID '+m[3]+' (mẫu gần nhất '+threads.get(m[3],'chưa rõ')+') '+m[5][:180])
   if data.get('sessionPid')==pid and status==data.get('sessionExit') and orderly_exit(events,status,fatal):
    out.append('  Unity đã hoàn tất dọn dẹp trước SIGKILL. Dấu hiệu phù hợp với thoát game bình thường.')
   if status.get('signalName') and not fatal:out.append('  Không có dòng fatal đúng PID trong gameExitLog.')
  return chr(10).join(out)

def analyze(path):
 hits=Counter();examples={};notes=[];total=0;old=set();current=None;known=set()
 with zipfile.ZipFile(path) as z:
  # Deduplicate structured mirrors only when matching the active session.
  try:
   if z.getinfo('diagnostic-session.json').file_size<=1024**2 and z.getinfo('events.jsonl').file_size<=8*1024**2:
    d=json.loads(z.read('diagnostic-session.json'))
    if isinstance(d,dict) and isinstance(d.get('session'),str) and type(d.get('pid'))==int:
     current=(d['session'],d['pid'])
     for line in z.read('events.jsonl').splitlines():
      try:e=json.loads(line)
      except (ValueError,RecursionError):continue
      if isinstance(e,dict) and (e.get('session'),e.get('pid'))==current:known.add(str(e.get('message','')))
  except (KeyError,ValueError,RecursionError):pass
  known_first_lines={msg.partition(chr(10))[0] for msg in known}
  for i in z.infolist():
   n=Path(i.filename).name
   if not n.endswith(('.log','.json','.jsonl')):continue
   if i.file_size>16*1024**2 or total+i.file_size>96*1024**2:notes.append('Bỏ qua tệp lớn '+n);continue
   total+=i.file_size;data=z.read(i).decode('utf-8','replace');lines=data.splitlines();start=0
   if n=='runtime.log':
    # No PID here. Report the most recent native startup separately from module selection.
    native=max((j for j,s in enumerate(lines) if 'Native bridge started before original game Activity' in s),default=0)
    recent=lines[native:]
    marks=[s for s in recent if re.fullmatch(r'\d+ ConfMgr\.Init (?:v24|entered)',s)]
    if marks:
     notes.append('runtime.log | Lần khởi động gần nhất trong tệp, không có PID | '+marks[-1]+' | Số lần khởi tạo '+str(len(marks)))
     for s in reversed(recent):
      if s==marks[-1]:break
      if 'ConfMgr.Init returned' in s:notes.append('runtime.log | '+s[:150]);break
     errors=Counter(m[1] for s in recent[recent.index(marks[0]):] if (m:=re.fullmatch(r'\d+ (?:Bad ID in |Mod row has no valid ID: )([A-Za-z0-9_]{1,90})',s)))
     if errors:notes.append('runtime.log | Cảnh báo ID đã ghi, có giới hạn số dòng | '+', '.join('%s × %s'%pair for pair in errors.most_common(15)))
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
     if not pid or (known and pid[1]!=str(current[1])):continue
     prefix='M Framework | pid='+pid[1]+' | '
     if '初始化失败' in line:
      detail=re.search(r'Dobby hook failed: -?\d+',lines[pos+1] if pos+1<len(lines) and lines[pos+1].lstrip().startswith('--->') else '')
      notes.append(prefix+'Khởi tạo thất bại'+(' · '+detail[0] if detail else '')+f' · managed.log dòng {pos+1}')
     elif '初始化完成' in line:notes.append(prefix+'Khởi tạo thành công')
    for line in reversed(lines):
     marker=re.search(r'\[pid=(\d+)\].*?\[W11\] (begin|end) ([.a-zA-Z0-9_]+)',line)
     if marker and (not known or marker[1]==str(current[1])):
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
   stale=False
   for line_no,s in enumerate(lines[start:],start+1):
    if current and n in ('events.jsonl','alerts.jsonl','mframework.jsonl','managed.log'):
     msg=None
     if n=='managed.log':
      tag=re.search(r'\[session=([^\]]+)\]\[pid=(\d+)\]',s)
      if tag:
       stale=(tag[1],tag[2])!=(current[0],str(current[1]))
       if stale:old.add(tag[2])
      if stale and (tag or s.startswith(' ')):continue
      if tag:msg=re.sub(r'^(?:\[[^\]]*\])+ ','',s[tag.end():],count=1).lstrip()
      if msg and (msg in known or (overlay_error(msg) and msg in known_first_lines)):continue
     else:
      try:e=json.loads(s)
      except (ValueError,RecursionError):e=None
      if isinstance(e,dict) and (('session' in e and e['session']!=current[0]) or ('pid' in e and e['pid']!=current[1])):continue
      if isinstance(e,dict) and (e.get('session'),e.get('pid'))==current:
       msg=str(e.get('message',''))
       if n!='events.jsonl' and msg in known:continue
     if msg and n=='events.jsonl':
      if overlay_error(msg) or ('FileNotFoundException' in msg and audio_path.search(msg) and e.get('mod')=='Fatury'):continue
      if e.get('level')=='WARN' and ('Current login unavailable' in msg or '[SlowInstances]' in msg):
       detail='Tải tài nguyên chậm | '+' '.join(msg.split('] ')[-1].split()[:2]) if '[SlowInstances]' in msg else msg.split('] ')[-1][:100]
       notes.append('Cảnh báo | '+str(e.get('mod'))+' | '+detail);continue
     if msg and 'Fatury' in s and re.search(r'\[Console\]\s+at (?:Interop\.ThrowExceptionForIoErrno|Microsoft\.Win32\.SafeHandles\.SafeFileHandle\.Open)\(',msg):continue
    matches=[k for k,r in compiled.items() if r.search(s)]
    if not matches and re.search(r'\b(ERROR|FATAL|Exception|WARN)\b|[A-Za-z]+Exception\b',s):matches=['OTHER']
    for key in matches:
     hits[key]+=1;ctx=' '.join(re.findall(r'(?:pid|stage|mod|rc|code)=[a-zA-Z0-9_.-]+',s)[:5]);examples[key]=f'{n} dòng {line_no} {ctx}'
 if not any('v11-game.log' in s for s in notes):notes.append('Thiếu mốc khởi động v11 của game. Kiểm tra đúng ZIP và thời điểm xuất.')
 if old:notes.append('Đã tách dòng managed.log của phiên khác có PID '+', '.join(sorted(old))+'.')
 out=['TOI v25 • Chẩn đoán tại máy','Đây là dấu hiệu theo dòng. Log hệ thống có thể chứa phiên cũ. Đối chiếu PID và thời gian.']+notes
 for key,count in hits.most_common():out.append(f'{key} ({count}) | {examples[key]} | '+rules.get(key,('','Xem stack và các dòng ngay trước sự kiện.'))[1])
 if not hits and not any(x.startswith('Cảnh báo') for x in notes):out.append('Không có dấu hiệu bổ sung ngoài báo cáo từng phiên. Điều này chưa xác nhận game chạy ổn định.')
 return timeline(path)+chr(10)+chr(10).join(out)
if __name__=='__main__':
 if len(sys.argv)!=2:sys.exit('python3 diagnose.py ten-tep.zip')
 try:print(analyze(sys.argv[1]))
 except (OSError,zipfile.BadZipFile,RuntimeError) as e:sys.exit('Không đọc được ZIP. '+str(e))
