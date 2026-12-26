import math,random
from PIL import Image,ImageDraw,ImageFilter,ImageChops,ImageColor,ImageOps
R=random.Random(778);r=R.random;W,H=1600,416
# Fractal ridge outlines, with scattered brush marks and cloud banks.
def terrain(points,s):
 def mid(x,y,z,w):
  if z-x<2:return [y]
  k=(x+z)//2;t=y+(w-y)*(k-x)/(z-x)+R.gauss(0,s)*(z-x)**.62
  return mid(x,y,k,t)+mid(k,t,z,w)
 return sum([mid(x,y,z,w) for (x,y),(z,w) in zip(points,points[1:])],[])
def pine(d,x,y,h,c):
 x1=x+h*(r()-.5)*.22;d.line((x,y+1,x1,y-h),c,max(1,int(h/30)))
 for i in range(int(h*.67)):
  a=r()*.85;b=x1+(x-x1)*a;j=y-h+a*h;w=(.06+.23*a)*h*(r()+.3)*.73
  k=1 if i%2 else -1;d.polygon([(b,j-h*.08),(b+w*k,j+h*.075),(b,j+h*.04)],c)
def layer(points,opacity,rough,tree=0):
 global canvas
 height=terrain(points,rough);mask=Image.new('L',(W,H));d=ImageDraw.Draw(mask)
 for x,y in enumerate(height):
  d.line((x,y,x,H),int(185+50*r()));
  if tree and r()<.28:pine(d,x,y+6,tree*(.12+r()**2),235)
 for i in range(5800):
  x=R.randrange(W);y=height[x];w=r()*10;k=R.choice([-1,1]);l=r()**2*130
  d.polygon([(x,y+2),(x+w,y+3),(x+w+k*l*.35,y+l)],R.randrange(80,250))
 mask=ImageChops.multiply(mask,Image.linear_gradient('L').resize((W,H)).point(lambda v:int(max(0,255-(v/255)**2*215))))
 mask=mask.filter(ImageFilter.GaussianBlur(.64));canvas=Image.composite(Image.new('L',(W,H),opacity),canvas,mask)
 fog=Image.new("L",(W,H))
 for i in range(115):
  x=R.randrange(650,W);y=R.randrange(215,H);w=R.randrange(24,350);h=R.randrange(1,20);d=ImageDraw.Draw(fog);d.ellipse((x-w,y,x+w,y+h),R.randrange(45,200)) if r()<.35 else None
 canvas=Image.composite(Image.new("L",(W,H),23),canvas,fog.filter(ImageFilter.GaussianBlur(6)))
canvas=Image.new('L',(W,H),8)
layer([(0,380),(670,265),(820,202),(949,244),(1060,134),(1090,169),(1130,134),(1190,226),(1240,198),(1340,199),(1450,125),(1510,153),(1600,80)],77,1.35)
layer([(0,470),(580,324),(877,288),(941,222),(966,189),(1010,190),(1071,274),(1170,305),(1320,244),(1400,196),(1490,225),(1600,151)],120,1.27,13)
layer([(0,465),(740,320),(850,343),(925,305),(983,271),(1030,300),(1150,353),(1240,319),(1310,258),(1350,252),(1400,154),(1425,148),(1490,267),(1550,257),(1600,210)],172,1.28,19)
# A solitary temple on a pine-covered cliff
front=Image.new('L',(W,H));d=ImageDraw.Draw(front);ht=terrain([(0,510),(880,441),(1020,393),(1080,409),(1190,437),(1260,401),(1305,385),(1340,315),(1394,307),(1440,325),(1500,277),(1540,286),(1600,191)],1.2)
for x,y in enumerate(ht):
 d.line((x,y,x,H),int(216+10*r()));
 if r()<.25 and not 1340<x<1395:pine(d,x,y+4,(16+45*r()**3)*(1 if x>1300 else .31),239)
x,y=1367,int(min(ht[1347:1388]))+8
d.rectangle((x-15,y-22,x+15,y+10),235)
for i in range(3):
 yy=y-20-i*19;w=36-i*6
 d.rectangle((x-w*.42,yy-12,x+w*.42,yy),229)
 d.polygon([(x-w-4,yy-5),(x-w*.8,yy-3),(x-w*.5,yy-6),(x,yy-20),(x+w*.5,yy-6),(x+w*.8,yy-3),(x+w+4,yy-5),(x+w-2,yy+1),(x,yy+3),(x-w+2,yy+1)],250)
 for j in [-7,0,7]:d.rectangle((x+j-1,yy+5,x+j+1,yy+11),65)
d.line((x,y-94,x,y-74),250,2)
for i in range(5):d.ellipse((x-2,y-90+i*3,x+2,y-89+i*3),235)
for i in range(1650):
 x=R.randrange(1270,W);y=ht[x]+4+r()*104;d.line((x,y,x-12*r(),y+r()*46),R.randrange(173,240),R.randrange(1,5))
canvas=ImageChops.lighter(canvas,front)
for x,y,w in [(1040,72,23),(1100,95,15),(992,92,12),(1129,67,10),(1090,53,9),(961,78,7)]:
 for k in (-1,1):
  u=w*(.5+r()*.6);v=r()*.43+.14;ImageDraw.Draw(canvas).polygon([(x,y),(x+k*u*.43,y-u*v*.77),(x+k*u,y-u*v),(x+k*u*.45,y-u*v*.45),(x,y+.19*w)],167)
fade=Image.linear_gradient('L').rotate(90).resize((W,H)).point(lambda i:int(255*min(1,max(0,(i-119)/69))**2));canvas=ImageChops.multiply(fade,canvas)
noise=Image.effect_noise((W,H),23);wash=Image.effect_noise((400,104),29).resize((W,H),Image.Resampling.BICUBIC)
for night in [False,True]:
 sky,cloud,ink,sun=('#14292C','#567879','#08191E','#FADB96') if night else ('#F6F2E7','#93ABA1','#123F40','#CE563B')
 base=ImageOps.colorize(canvas,sky,ink,cloud,midpoint=100)
 glow=Image.new('L',(W,H));ImageDraw.Draw(glow).ellipse((1124,-10,1336,202),72);base=Image.composite(Image.new('RGB',base.size,sun),base,glow.filter(ImageFilter.GaussianBlur(49)))
 disc=Image.new('L',base.size);ImageDraw.Draw(disc).ellipse((1171,37,1289,155),255);base=Image.composite(Image.new('RGB',base.size,sun),base,ImageChops.subtract(disc,canvas.point(lambda x:min(255,x*4))))
 for tex,f in [(wash,.056),(noise,.118)]:base=ImageChops.add(base,tex.point(lambda i:int(i*f)).convert('RGB'),offset=-round(128*f))
 base.resize((1200,312),Image.Resampling.LANCZOS).save('night.png' if night else 'dawn.png')
