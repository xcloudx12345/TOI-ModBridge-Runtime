"""Original silk scroll assets. From repository root, run with Pillow + Noto Serif Display."""
from PIL import Image,ImageDraw,ImageFilter,ImageChops,ImageOps,ImageFont,ImageColor
from pathlib import Path
import math,random
D=Path('src/scroll');D.mkdir(exist_ok=True)
R=random.Random(213);r=R.random
W,H=1440,704
rgb=ImageColor.getrgb
def texture(im,strength=1):
 w,h=im.size
 for scale,amp in [(1,.052),(7,.075),(54,.09)]:
  a,b=w//scale,h//scale
  noise=Image.frombytes('L',(a,b),R.randbytes(a*b)).resize((w,h),Image.Resampling.BICUBIC)
  im=ImageChops.add(im,noise.point(lambda v:round(v*amp*strength)).convert('RGB'),offset=-round(127*amp*strength))
 return im
def ridge(points):
 def seg(x,y,u,v):
  if u<=x+1:return [int(y)]
  m=(x+u)//2;n=(v+y)*.5+R.gauss(0,1.35)*(u-x)**.57
  return seg(x,y,m,n)+seg(m,n,u,v)
 return sum([seg(*a,*b) for a,b in zip(points,points[1:])],[])
def pine(d,x,y,h,k):
 dx=h*(r()-.5)*.65
 d.line([(x,y),(x+dx*.33,y-h*.48),(x+dx,y-h)],k,max(1,int(h/21)))
 for i in range(8):
  t=r()*.71;u=x+dx*(1-t);v=y-h*(1-t);z=h*(.13+.39*t)*(.25+r())*(-1 if i%2 else 1)
  d.line((u,v,u+z,v-h*.05),k,max(1,int(h/34)))
  for j in range(28):
   a=u+z+R.gauss(0,h*.09);b=v-h*.07+R.gauss(0,h*.031);s=r()*h*.06
   d.ellipse((a-s,b-s,a+s,b+s*.5),int(k*(.7+r()*.3)))
def peaks(mask,points,depth,tone,trees):
 w,h=mask.size;crest=ridge(points);layer=Image.new('L',mask.size);d=ImageDraw.Draw(layer)
 for x,y in enumerate(crest):
  d.line((x,y,x,h),int(tone*(.82+r()*.18)))
  if trees and r()<.09:pine(d,x,y+4,trees*(.18+r()**2),tone)
 for _ in range(w*4):
  x=R.randrange(w);y=crest[x]+r()**2*60;s=r()*15;j=r()**2*depth
  d.polygon([(x,y),(x+s,y+6),(x+s-j*.23,y+j),(x-j*.21,y+j*.9)],int(tone*(.35+r()*.65)))
 fade=Image.new('L',mask.size,255);d=ImageDraw.Draw(fade)
 for x,y in enumerate(crest):
  for i in range(32):d.line((x,y+i*depth/32,x,y+(i+1)*depth/32),int(255*(1-i/32)**1.6))
  d.line((x,y+depth,x,h),0) if y+depth<h else None
 layer=ImageChops.multiply(layer,fade.filter(ImageFilter.GaussianBlur(17)))
 mask.paste(ImageChops.lighter(mask,layer.filter(ImageFilter.GaussianBlur(.65))))
def temple(d,x,y,w,levels):
 for j in range(levels):
  z=y-j*w*.44;a=w*(1-.115*j);k=240
  d.rectangle((x-a*.45,z-w*.48,x+a*.45,z),k)
  for i in range(-2,3):d.rectangle((x+i*a*.15-2,z-w*.28,x+i*a*.15+2,z-w*.1),56)
  d.line((x-a*.6,z-6,x+a*.6,z-6),k,4)
  for side in (-1,1):
   d.polygon([(x,z-w*.74),(x+side*a*.37,z-w*.51),(x+side*a*.8,z-w*.4),(x+side*a,z-w*.53),(x+side*a*.88,z-w*.34),(x,z-w*.26)],k)
   d.line((x+side*a*.86,z-w*.4,x+side*a*.86,z-w*.19),k,2)
 d.line((x,z-w*1.12,x,z-w*.5),k,4)
 for i in range(3):d.ellipse((x-4,z-w*1.07+i*7,x+4,z-w*1.07+i*7+4),k)
def crane(d,x,y,k):
 for pts in [[(0,0),(-12,-3),(-23,-24),(-49,-34),(-19,-16),(-14,-1)],[(0,0),(-3,-12),(12,-27),(32,-34),(15,-23),(4,-7),(5,1)],[(-30,5),(-7,-3),(13,-1),(28,-6),(41,-5),(26,-4),(13,2),(0,4)]]:
  d.polygon([(x+a*k,y+b*k) for a,b in pts],239)
mask=Image.new('L',(W,H))
peaks(mask,[(0,401),(140,521),(371,558),(625,484),(765,285),(797,332),(860,220),(945,421),(1276,300),(1440,96)],410,80,0)
peaks(mask,[(0,399),(97,499),(364,567),(529,529),(748,425),(877,500),(992,341),(1045,431),(1140,359),(1198,316),(1280,289),(1440,86)],385,132,13)
peaks(mask,[(0,464),(99,524),(227,540),(340,602),(609,633),(756,522),(927,539),(1069,438),(1152,471),(1273,390),(1400,270),(1440,225)],350,170,28)
peaks(mask,[(0,437),(150,565),(479,681),(894,644),(1094,533),(1154,422),(1195,423),(1265,382),(1308,396),(1440,321)],450,253,42)
d=ImageDraw.Draw(mask);temple(d,1257,388,85,4);temple(d,1156,435,44,2);temple(d,1367,391,47,2)
for a in [(1392,363,152),(1339,377,99),(1434,320,205),(1096,521,94),(140,560,51),(36,512,131)]:pine(d,*a,250)
for a in [(924,323,1.35),(844,375,.9),(785,383,.68),(714,441,.53),(990,297,.63),(772,449,.47)]:crane(d,*a)
fog=Image.new("L",mask.size);d=ImageDraw.Draw(fog)
for i in range(108):
 x=R.randrange(100,W);y=R.randrange(385,H);a=R.randrange(30,300)
 d.ellipse((x-a,y,x+a,y+r()*6),R.randrange(0,24)) if y>480 or x<1090 else None
mask=ImageChops.subtract(mask,fog.filter(ImageFilter.GaussianBlur(12)))
mask=Image.blend(mask,mask.filter(ImageFilter.GaussianBlur(4)),.37)
body=Image.new('L',(960,1840));peaks(body,[(0,450),(240,770),(560,990),(960,620)],450,18,0)
peaks(body,[(0,1260),(470,1610),(690,1490),(960,1130)],580,36,22)
peaks(body,[(0,1460),(178,1600),(537,1780),(760,1640),(960,1400)],420,77,52)
peaks(body,[(0,1550),(270,1780),(585,1820),(960,1540)],540,160,62)
for night in [0,1]:
 base,mid,ink,disc,title=('#192d34','#4e7176','#07151d','#ffe5a4','#ffe9bc') if night else ('#f5e9cd','#86a098','#132e2b','#c23f26','#172e29')
 bg=ImageOps.colorize(body,base,'#89aba4' if night else '#4b645a');texture(bg,.46).save(D/('moon.jpg' if night else 'river.jpg'),quality=90)
 art=Image.new('RGB',(W,H),base);x,y=1020,190
 glow=Image.new('L',art.size);ImageDraw.Draw(glow).ellipse((x-144,y-144,x+144,y+144),100 if night else 65)
 art=Image.composite(Image.new('RGB',art.size,disc),art,glow.filter(ImageFilter.GaussianBlur(80)))
 d=ImageDraw.Draw(art,'RGBA');gold=rgb('#f3c57c' if night else '#be8534')
 for radius,alpha in [(155,140),(160,87),(205,75),(240,53)]:d.ellipse((x-radius,y-radius,x+radius,y+radius),outline=gold+(alpha,),width=2)
 for i in range(175):
  a=R.randrange(605,W);b=R.randrange(0,400);s=r()**4*4;d.ellipse((a-s,b-s,a+s,b+s),gold+(R.randrange(40,202),))
 d.ellipse((x-113,y-113,x+113,y+113),disc)
 for i in range(28):
  a=R.randrange(873,1165);b=R.randrange(194,298);s=r()*147;d.ellipse((a-s,b,a+s,b+r()*5),rgb(base)+(R.randrange(15,89),))
 art=Image.composite(ImageOps.colorize(mask,base,ink,mid,midpoint=100),art,mask.point(lambda x:min(255,round(1.9*x))))
 if night:
  # Light at the pavilion windows and the ridge in moonlight.
  rim=ImageChops.subtract(mask,ImageChops.offset(mask,1,3));art=Image.composite(Image.new('RGB',art.size,'#a5d6ca'),art,rim.point(lambda v:v//2))
 d=ImageDraw.Draw(art,'RGBA')
 font='/usr/share/fonts/truetype/noto/NotoSerifDisplay-BoldItalic.ttf'
 for word,a,b,size in [('Quỷ Cốc',78,80,140),('Bát Hoang',113,240,116)]:
  f=ImageFont.truetype(font,size);d.text((a,b),word,title,font=f,anchor='lt',stroke_width=1)
 # Vermilion seal of the mountains
 a,b=652,115;red='#af3926' if not night else '#ce5135';cream='#ffedbc'
 d.rounded_rectangle((a,b,a+65,b+78),6,red);d.rounded_rectangle((a+5,b+5,a+60,b+73),4,outline=cream,width=2)
 d.line([(a+15,b+28),(a+15,b+58),(a+50,b+58),(a+50,b+28)],cream,5);d.line((a+33,b+16,a+33,b+59),cream,6)
 for i in range(64):
  a=R.gauss(355,89);b=413+R.gauss(0,5);d.line((a,b,a+r()*138,b-3),rgb(title)+(R.randrange(7,70),),R.randrange(1,4))
 fade=Image.linear_gradient('L').resize(art.size).point(lambda i:round(255*max(0,(i-182)/73)**1.7));art=Image.composite(Image.new('RGB',art.size,base),art,fade)
 texture(art,.75).save(D/('night.png' if night else 'dawn.png'))
 art.resize((720,352)).save('out/hero%d.png'%night)
# Rods, brass ferrules and patterned damask. Stretch the middle only.
im=Image.new('RGBA',(1560,144));d=ImageDraw.Draw(im)
def band(x,y,w,h,stops):
 for j in range(h):
  v=j*(len(stops)-1)/h;i=int(v);a,b=map(rgb,stops[i:i+2]);c=tuple(int(u+(z-u)*(v-i)) for u,z in zip(a,b));d.line((x,y+j,x+w-1,y+j),c)
wood=['#150e0c','#57311b','#aa6738','#72401e','#502513','#361707','#1d100c','#55311c','#160e0b']
gold=['#55321a','#e5ad52','#ffecaa','#c68838','#976431','#5e3518','#c79846','#49301b']
silk=['#1b2624','#42534a','#597566','#354a42','#32463e','#1e2d27','#0f1c1c','#273b33']
band(19,38,1522,60,wood)
for x in [4,1501]:
 band(x,31,55,71,wood);band(x+3,30,8,73,gold);band(x+44,30,8,73,gold);band(x+11,34,33,65,gold)
 for j in range(5):d.line((x+13+j*7,39,x+13+j*7,92),'#734324',2)
for x in [72,1460]:band(x,28,28,79,gold)
# Silk wraps around the wood and lies flat against the paper.
band(100,20,1360,124,['#263931','#395246']);band(92,19,1376,93,silk)
for x in range(94,1452,32):
 for y in range(30,133,32):
  d.line([(x,y),(x+16,y-11),(x+32,y),(x+16,y+11),(x,y)],'#9b885781',2)
  d.ellipse((x+13,y-3,x+19,y+3),'#bfa36592')
for x in [92,110,1442,1460]:band(x,19,8,93,gold)
for y,c in [(19,'#e4be78'),(105,'#81613b'),(109,'#1a140e'),(111,'#140e08'),(135,'#bb9c5f'),(141,'#8e6737')]:d.line((100,y,1459,y),c,3)
im.save(D/'rod.png')
im=Image.new('RGBA',(1200,224));d=ImageDraw.Draw(im)
for i in range(520):
 y=R.uniform(17,207);a=R.gauss(86,30)+abs(115-y)*.44;b=R.gauss(1117,29)-abs(115-y)*.33
 c=R.choice(['#86281c','#a4381e','#952a14','#9a301b','#8e2916']);d.line([(a,y+3),(500,y),(b,y+R.uniform(-7,6))],c,R.randint(1,7))
for i in range(170):
 x=R.randrange(10,1180);y=R.choice([R.randint(6,27),R.randint(199,218)]);d.line((x,y,x+r()*60,y-1),'#d8984866',R.randint(1,3))
for x in [236,964]:
 for m in (-1,1):d.line((x,112,x+61*m,112),'#f6d794',3)
 d.polygon([(x,97),(x-14,112),(x,127),(x+14,112)],'#ffe6ad');d.ellipse((x-5,107,x+5,117),'#922716')
im.save(D/'stroke.png')
