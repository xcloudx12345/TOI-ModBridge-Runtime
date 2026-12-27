from diagnose import load_order

def result(name,ok=True):return dict(stage='engine_load_result',soleID=name,hasData=ok,failurePresent=not ok)
def report(pid=7):return dict(pid=pid,events=[result('FMQkR0'),result('q9CYCo'),result('B98Qea',False)])
plan=dict(pid=7,events=[dict(stage='order_not_applied',reason='no_active_constraint')])
s=' '.join(load_order(7,{},report(),plan))
assert 'Tru Tiên → Fatury' in s and 'Cảnh báo' in s and 'no_active_constraint' in s and 'thiếu dữ liệu | M Framework' in s,s
assert not load_order(6,dict(pid=7,projects=[dict(soleID='FMQkR0')]),report(),plan)
assert not load_order(7,{},dict(pid=7,events=None),dict(pid=7,events=[{},1]))
plan['events']=[dict(stage='order_applied')]
data=report();data['events'].reverse();s=' '.join(load_order(7,{},data,plan))
assert 'order_applied' in s and 'Fatury → Tru Tiên' in s and 'Cảnh báo' not in s,s
print('PASS v21 engine results, plan status, failures and PID filtering')
end=dict(stage='engine_initialization_selection')
seq=[result('q9CYCo'),result('FMQkR0'),end,result('FMQkR0'),result('q9CYCo'),end,result('q9CYCo')]
s='\n'.join(load_order(7,{},dict(pid=7,events=seq),{}))
assert s.count('Game nạp thành công')==3 and s.count('Cảnh báo')==1 and 'Tru Tiên → Fatury →' not in s,s
print('PASS distinct loader generations and per-round dependency warning')
