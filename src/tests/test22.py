import io,json,zipfile
from diagnose import timeline,story22
assert not story22([{'message':'[W19] hi'}])
b=io.BytesIO()
with zipfile.ZipFile(b,'w') as z:
 for suffix,pid in [('',7),('.previous',9)]:
  z.writestr('diagnostic-session.json'+suffix,json.dumps(dict(pid=pid,session='s'+str(pid))))
  messages=['begin','world tick=1','input table=FortuitousEvent rows=1','index buckets=1 scanned=1 partial=0 matched=0/1','map t6=0/3'] if pid==9 else ['begin']
  rows=[dict(pid=pid,session='s'+str(pid),message='[W22] FMQkR0 '+s) for s in messages]
  rows.append(dict(pid=pid,session='wrong',message='[W22] FMQkR0 open id=999'))
  if pid==9:
   rows.append(dict(pid=pid,session='s9',repeatSummary=True,additionalOccurrences=1,message='[重复 1 次] [W22] FMQkR0 map t6=0/3'))
   rows.append(dict(pid=pid,session='wrong',repeatSummary=True,additionalOccurrences=1,message='[重复 1 次] [W22] FMQkR0 fort matched=999'))
  z.writestr('events.jsonl'+suffix,chr(10).join(map(json.dumps,rows)))
s=timeline(b)
assert '999' not in s and s.count('Chưa có mẫu')==1 and s.count('Chưa thấy bảng')==1 and 'matched=0/1' in s and s.count('Thiếu log theo dõi')==2,s
print('PASS v22 partial diagnostics, previous session and PID isolation')
assert s.count('t6=0/3')==3 and 'lặp thêm 1 lần' in s and '[重复' not in s,s
assert 'v23' in ' '.join(story22([dict(message='[W23] FMQkR0 phase before')]))
from diagnose import analyze
b=io.BytesIO()
with zipfile.ZipFile(b,'w') as z:
 z.writestr('diagnostic-session.json',json.dumps(dict(pid=7,session='d')))
 z.writestr('events.jsonl',json.dumps(dict(pid=7,session='d',message='[Error] System.NullReferenceException: x\n at _UnhollowedWrapper_Il2Cpp_UIDramaBase::UpdateUI(UIDramaBase this)')))
assert 'DRAMA_UI' in analyze(b)
print('PASS dialogue callback error identified without a fatal stack')
b=io.BytesIO()
with zipfile.ZipFile(b,'w') as z:
 z.writestr('diagnostic-session.json',json.dumps(dict(pid=8,session='d')))
 z.writestr('events.jsonl','\n'.join(json.dumps(dict(pid=pid,session='d',message=m)) for pid,m in [(7,'UIDramaBase::UpdateUI'),(8,'[W25] drama.ready targets=9'),(8,'[W25] drama.begin UIDramaBigTexture')]))
s=analyze(b)
assert 'DRAMA_UI' not in s and 'drama.ready targets=9 → drama.begin UIDramaBigTexture' in s,s
print('PASS current drama stage without stale callback error')
