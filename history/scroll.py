# Original ink wash for the Ink manager. Run from the project root with Pillow.
from PIL import Image,ImageDraw,ImageChops,ImageFilter,ImageOps
from pathlib import Path
import random,math
W,H=960,2048
R=random.Random(2102);rand=R.random
mask=Image.new('L',(W,H));out=Path('src/scroll');out.mkdir(exist_ok=True)
def terrain(nodes,scale):
 def part(a,b):
  x,y=a;u,v=b
  if u<=x+1:return [y]
  mid=((x+u)//2,(y+v)/2+R.gauss(0,scale)*(u-x)**.56)
  return part(a,mid)+part(mid,b)
 return sum((part(a,b) for a,b in zip(nodes,nodes[1:])),[])
def pine(d,x,y,h,k):
 xt=x+(rand()-.5)*h*.15;d.line([x,y,xt,y-h],k,max(1,int(h/25)))
 for i in range(int(h*.49)):
  f=rand()*.78;xx=xt+(x-xt)*f;yy=y-h+f*h
  end=xx+(-1 if i%2 else 1)*(.04+.27*f)*h*(.25+rand());d.polygon([(xx,yy-h*.09),(end,yy+h*.09),(xx,yy+h*.05)],k)
def range_ink(nodes,depth,tone,trees):
 global mask
 ridge=terrain(nodes,1.36);layer=Image.new('L',(W,H));d=ImageDraw.Draw(layer)
 for x,y in enumerate(ridge):
  d.line((x,y,x,y+depth),int(tone*(.8+rand()*.2)))
  if rand()<.24 and trees:pine(d,x,y+4,trees*(.1+rand()**3),tone)
 for i in range(4400):
  x=R.randrange(W);y=ridge[x];h=rand()**2*depth;w=rand()*11
  d.polygon([(x,y),(x+w,y),(x+w-h*rand()*.38,y+h)],int(tone*(.45+rand()*.55)))
 fade=Image.new('L',(W,H));fd=ImageDraw.Draw(fade)
 for x,y in enumerate(ridge):
  for j in range(24):fd.line((x,y+depth*j/24,x,y+depth*(j+1)/24),int(255*(1-j/24)**2))
  fd.line((x,y-trees*2,x,y+1),255)
 layer=ImageChops.multiply(layer,fade.filter(ImageFilter.GaussianBlur(11)))
 mask=ImageChops.lighter(mask,layer.filter(ImageFilter.GaussianBlur(.55)))
range_ink([(0,245),(85,352),(180,529),(320,624),(600,580),(800,449),(960,338)],480,46,8)
range_ink([(0,628),(95,732),(145,718),(455,992),(640,906),(760,962),(960,713)],405,35,16)
range_ink([(0,1080),(64,1210),(115,1162),(213,1369),(390,1480),(554,1516),(732,1299),(860,1352),(960,1190)],500,60,10)
range_ink([(0,1360),(61,1430),(96,1410),(150,1533),(402,1646),(612,1610),(710,1534),(778,1561),(917,1372),(960,1360)],390,84,12)
range_ink([(0,1530),(124,1669),(237,1711),(538,1769),(687,1724),(783,1657),(867,1563),(960,1508)],280,123,22)
range_ink([(0,1606),(56,1695),(148,1756),(310,1850),(500,1929),(745,1818),(898,1694),(960,1668)],400,177,47)
d=ImageDraw.Draw(mask)
# Reeds and bamboo at the scroll margin.
def leaf(x,y,u,v,b,k):
 dx=u-x;dy=v-y;h=math.hypot(dx,dy);nx=-dy/h;ny=dx/h
 points=[]
 for sign in (1,-1):
  for j in range(13):
   t=(j if sign==1 else 12-j)/12;f=math.sin(t*math.pi)*b*(.8-t*.45)*sign
   points.append((x+dx*t+nx*f,y+dy*t+ny*f-h*.12*math.sin(math.pi*t)))
 d.polygon(points,k)
for flip,orig,amount in [(1,830,54),(-1,1280,48)]:
 def xy(x,y):return (x if flip==1 else W-x,orig-y)
 for j in range(3):
  start=xy(-15,j*146);end=xy(80+j*26,86+j*152);d.line([start,end],amount,4)
  for i in range(4):
   t=.3+i*.23;x=start[0]*(1-t)+end[0]*t;y=start[1]*(1-t)+end[1]*t
   for k in range(3):
    theta=rand()*2.9-1.55;l=32+rand()*89;leaf(x,y,x+flip*l*math.cos(theta),y+l*math.sin(theta),6+rand()*7,R.randrange(24,amount+12))
# Ripples and a small fishing boat, deep in the valley.
for i in range(430):
 x=R.randrange(W);y=R.randint(1670,1970);d.line((x,y,x+rand()**3*109,y),R.randrange(15,62),1)
x,y=690,1751
d.polygon([(x-72,y-12),(x-48,y-5),(x+37,y-5),(x+68,y-15),(x+49,y+1),(x-48,y+1)],164)
d.pieslice((x-33,y-25,x+16,y+12),180,360,135);d.line((x-31,y-6,x+15,y-6),150,4)
for a in [-23,-11,0]:d.arc((x+a,y-22,x+a+17,y+10),185,283,73,2)
d.line((x+24,y-8,x+25,y-29),170,5);d.ellipse((x+22,y-34,x+28,y-27),178)
d.polygon([(x+13,y-31),(x+26,y-39),(x+37,y-31)],190);d.line((x+24,y-25,x+76,y+11),155,2)
for i in range(38):
 t=rand()*24;xx=x+R.gauss(0,31);d.line((xx,y+t+4,xx+rand()*25,y+t+4),int(84-t*3),1)
for x,y,w in [(289,1452,19),(327,1434,13),(348,1461,9),(369,1431,7),(416,1421,6)]:
 for sign in (-1,1):d.polygon([(x,y),(x+sign*w*.46,y-w*.33),(x+sign*w,y-w*.43),(x+sign*w*.4,y-w*.17),(x,y+w*.15)],113)
noise=Image.frombytes('L',(W,H),R.randbytes(W*H));wash=noise.resize((154,321)).resize((W,H),Image.Resampling.BICUBIC)
for night in (False,True):
 paper,cloud,ink=('#14292c','#44676a','#79a09b') if night else ('#f6f2e7','#a3b9ad','#2e5859')
 art=ImageOps.colorize(mask,paper,ink,cloud,midpoint=110)
 for tex,f in [(wash,.13),(noise,.036)]:art=ImageChops.add(art,tex.point(lambda i:round(i*f)).convert('RGB'),offset=-round(128*f))
 art.save(out/('moon.jpg' if night else 'river.jpg'),quality=91,subsampling=0)
 art.resize((384,819)).save('out/'+('moon' if night else 'river')+'.png')
# Run with a v16 base APK in the APK environment variable.
import os,zipfile,io
from PIL import ImageColor

def island(image,x,y,k,opacity,night):
 ink='#81aaa7' if night else '#1c5050';shade='#375b60' if night else '#7b958a';light='#a8f4df' if night else '#fffcdf'
 stamp=Image.new('RGBA',(360,490));g=ImageDraw.Draw(stamp)
 for i in range(11):
  u=R.randrange(24,301);v=R.randrange(124,152);w=R.randrange(18,64)
  g.polygon([(u-w,v),(u+w,v-10),(u+12,v+R.randrange(48,119))],shade)
 for u in range(25,328):
  v=141+7*math.sin(u/31)+R.randrange(-6,7);h=int(97*math.sin(math.pi*(u-25)/303)**.36*(.78+.3*math.sin(u/14)))+R.randint(0,16)
  g.line((u,v,u-16,v+h),R.choice([ink,ink,ink,shade]),3)
  if rand()<.17:pine(g,u,v+7,rand()*49+7,ink)
 for u,v,w,levels in [(173,124,40,4),(94,129,21,2),(238,140,26,2)]:
  g.rectangle((u-13,v-19,u+13,v+11),ink)
  for j in range(levels):
   z=v-j*20-10;a=w-j*5;g.rectangle((u-a//2,z-15,u+a//2,z+6),ink)
   g.polygon([(u-a-5,z-11),(u-a+5,z-6),(u-a//2,z-9),(u,z-23),(u+a//2,z-9),(u+a-5,z-6),(u+a+5,z-11),(u+a-2,z-1),(u,z+2),(u-a+2,z-1)],ink)
   for b in [-8,0,8]:g.line((u+b,z+2,u+b,z+7),light,2)
  g.line((u,z-41,u,z-16),ink,3)
 for u in [68,73,128,131,133,262,264,265]:
  for j in range(253):
   a=max(0,int(222-j*.95));g.point((u+int(j*j*.00032),149+j),ImageColor.getrgb(light)+(a,))
 for j in range(90):
  u=R.randrange(12,342);v=R.randrange(172,350);a=R.randrange(25,115);g.ellipse((u-25,v,u+22,v+R.randrange(1,4)),ImageColor.getrgb(light)+(a,))
 stamp=stamp.resize((round(360*k),round(490*k)),Image.Resampling.LANCZOS);stamp.putalpha(stamp.getchannel('A').point(lambda a:round(a*opacity)))
 image.paste(stamp,(x,y),stamp)

def heavens(base,night):
 R.seed(187);a=base.resize((1600,416),Image.Resampling.LANCZOS).convert('RGBA')
 gold=(255,221,149) if night else (180,113,49);mist=(151,242,225) if night else (255,254,219)
 ink='#091e26' if night else '#123d3c';trim='#fee994' if night else '#af3922'
 marks=Image.new('RGBA',a.size);d=ImageDraw.Draw(marks)
 def ring(x,y,k,c):
  for r0,w,alpha in [(73,2,182),(85,1,186),(111,1,120),(169,1,72)]:
   r=r0*k;d.ellipse((x-r,y-r,x+r,y+r),outline=c+(alpha,),width=w)
  for i in range(64):
   t=i*math.pi/32;u=math.cos(t)*k;v=math.sin(t)*k;l=84 if i%4==0 else 79
   d.line((x+u*74,y+v*74,x+u*l,y+v*l),c+(180,),2 if i%4==0 else 1)
  for i in range(8):
   t=i*math.pi/4;u=math.cos(t)*k;v=math.sin(t)*k;cx=x+85*u;cy=y+85*v
   d.polygon([(cx+12*u,cy+12*v),(cx+4*v,cy-4*u),(cx-6*u,cy-6*v),(cx-4*v,cy+4*u)],c+(220,))
 ring(1230,96,1,gold)
 for i in range(112):
  x=R.randrange(660,1600);y=R.randrange(8,290);r=R.choice([1,1,2,2,3]);d.ellipse((x-r,y-r,x+r,y+r),gold+(R.randrange(40,205),))
 for i in range(4):
  x=1000+R.randrange(-38,13);y=245+R.randrange(-14,8)
  for j in range(207):
   v=y+math.sin(j/45+i*.64)*16+j*.22;d.line((x-j,v,x-j-1,v+.4),mist+(max(1,205-j),),4-i)
 a=Image.alpha_composite(a,marks);island(a,1399,1,.44,.89,night)
 # The flying sword, hair knot, flowing sleeves and two silk streamers.
 layer=Image.new('RGBA',a.size);d=ImageDraw.Draw(layer)
 x,y=1011,224
 def poly(points,c):d.polygon([(x+i,y+j) for i,j in points],c)
 poly([(-65,47),(116,13),(86,24),(-57,51)],mist+(253,));poly([(-62,46),(116,13),(80,23),(-63,51)],ink)
 poly([(-73,48),(-35,42),(-35,48),(-74,53)],trim);poly([(-39,35),(-30,53),(-36,55),(-45,37)],gold)
 poly([(-7,4),(3,2),(19,31),(30,31),(29,35),(12,37)],ink);poly([(-8,2),(3,5),(-14,38),(-5,38),(-6,41),(-23,42)],ink)
 poly([(3,-42),(15,-35),(8,-7),(9,5),(6,27),(-10,22),(-55,35),(-31,16),(-78,22),(-46,10),(-29,-1),(-11,-27)],ink)
 poly([(-3,-38),(-32,-22),(-52,-16),(-86,-19),(-63,-10),(-25,-4),(0,-14)],ink)
 poly([(8,-36),(22,-25),(37,-23),(24,-18),(25,-6),(8,-10),(0,-23)],ink)
 poly([(18,-25),(40,-28),(45,-31),(43,-24),(23,-19)],ink)
 d.ellipse((x+2,y-61,x+19,y-42),ink);d.ellipse((x+2,y-67,x+12,y-58),ink);d.line((x+8,y-52,x+5,y-35),ink,10)
 poly([(5,-60),(-14,-50),(-36,-54),(-59,-46),(-37,-51),(-15,-44),(3,-49)],ink)
 poly([(16,-39),(-10,-43),(-54,-28),(-79,-35),(-119,-26),(-81,-31),(-58,-22),(-8,-35),(13,-34)],trim)
 poly([(-3,-40),(-27,-45),(-64,-39),(-88,-48),(-64,-36),(-30,-41),(1,-36)],trim)
 poly([(7,-19),(-7,-18),(-31,4),(-60,17),(-31,8),(-7,-13)],gold)
 poly([(12,-36),(0,-21),(-14,-19),(2,-25)],mist);poly([(-5,-12),(-24,16),(-15,10)],mist)
 back=Image.new('RGBA',a.size,mist+(0,));back.putalpha(layer.getchannel('A').filter(ImageFilter.GaussianBlur(9)).point(lambda x:min(255,x*2)))
 a=Image.alpha_composite(Image.alpha_composite(a,back),layer)
 return a.convert('RGB').resize(base.size,Image.Resampling.LANCZOS)
with zipfile.ZipFile(os.environ['APK']) as z:
 for night in (False,True):
  name='night.png' if night else 'dawn.png';im=Image.open(io.BytesIO(z.read('assets/modbridge/ui/'+name)));heavens(im,night).save(out/name)
  name='moon.jpg' if night else 'river.jpg';im=Image.open(out/name).convert('RGB');island(im,-9,649,.72,.55,night);island(im,745,905,.62,.55,night);im.save(out/name,quality=88,subsampling=0)
