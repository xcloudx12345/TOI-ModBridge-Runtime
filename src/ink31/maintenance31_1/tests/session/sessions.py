import subprocess,tempfile,contextlib,pathlib
with tempfile.TemporaryDirectory() as tmp,contextlib.ExitStack() as stack:
 def start(folder=tmp):
  p=subprocess.Popen(['java','-Dguard.root='+folder,'-cp','test-session:jclasses','com.guigugame.modbridge.Session'],stdin=subprocess.PIPE,stdout=subprocess.PIPE,text=True)
  stack.callback(p.wait);stack.callback(p.stdin.close);return p
 def send(p,cmd,want='ok'):
  print(cmd,file=p.stdin,flush=True);got=p.stdout.readline().strip();assert got==want,(cmd,got,want)
 def check(expect):
  for job in ('clean','compact'):send(manager,'probe',expect)
 manager=start();game=start();check('allowed');print('PASS service-only main process, cold start')
 send(game,'privacy');send(game,'picker');check('allowed');send(game,'pickerDone');check('allowed');print('PASS non-player activities')
 send(game,'pre');check('game');send(game,'open');send(game,'background');check('game');print('PASS pre-create and stopped Unity')
 send(game,'rotate');check('game');send(game,'open');check('game');send(game,'second');send(game,'close');check('game');send(game,'secondDone');check('allowed');print('PASS rotation, overlapping players, cached process')
 for _ in range(5):send(game,'open');check('game');send(game,'close');check('allowed')
 print('PASS legacy creation and repeated sessions')
 send(game,'open');send(game,'background');check('game');game.kill();game.wait();check('allowed');print('PASS kernel unlock after test child death without onDestroy')
 restart=start();check('allowed');send(restart,'open');check('game');send(restart,'close');check('allowed');print('PASS new game process')
 bad=start(tmp+'/missing');send(bad,'probe','unknown');print('PASS unknown storage state rejects maintenance separately')
