from pathlib import Path as P
from PIL import Image,ImageChops,ImageDraw,ImageFilter,ImageFont
import os,math,random
src=P(os.environ['source29'])/'scroll';dest=P('scroll')
def smooth(im,r):
 soft=im.filter(ImageFilter.GaussianBlur(r));edge=ImageChops.difference(im,soft).convert('L').point(lambda x:max(0,min(245,(x-6)*12))).filter(ImageFilter.GaussianBlur(.7))
 return Image.composite(im,soft,edge)
def fade(im,color,start,end):
 mask=Image.new('L',(1,im.height));mask.putdata([round(255*(.5-.5*math.cos(math.pi*min(1,max(0,(y-start)/(end-start))))) )for y in range(im.height)])
 return Image.composite(Image.new('RGB',im.size,color),im,mask.resize(im.size))
board=Image.new('RGB',(1544,1780),'#10272b');d=ImageDraw.Draw(board);font=ImageFont.truetype('/usr/share/fonts/truetype/noto/NotoSerif-Bold.ttf',34)
for i,(head,body) in enumerate([('dawn.png','river.jpg'),('night.png','moon.jpg')]):
 im=Image.open(src/head).convert('RGB');paper=Image.open(src/body).convert('RGB');bg=smooth(paper,1.8);bg=Image.blend(bg,Image.new('RGB',bg.size,bg.crop((0,0,960,500)).resize((1,1)).getpixel((0,0))),.13);bg.save(dest/body,quality=94,subsampling=0)
 art=smooth(im,1.34);draw=ImageDraw.Draw(art,'RGBA');rng=random.Random(31);gold=(255,219,147) if i else (173,115,46)
 for r in [146,151,197]:
  for a,b in [(18,64),(67,102),(107,150),(182,234),(238,308),(313,360)]:draw.arc((1020-r,190-r,1020+r,190+r),a,b,fill=gold+(83,),width=1)
 for j in range(130):
  theta=rng.random()*6.28;r=rng.gauss(161,29);x=1020+r*math.cos(theta);y=190+r*math.sin(theta);z=rng.random()**4*2+.4
  draw.ellipse((x-z,y-z,x+z,y+z),fill=gold+(rng.randrange(32,145),))
 for j in range(92):
  x=rng.randrange(12,1405);y=rng.randrange(512,697);w=rng.randrange(26,237);draw.ellipse((x-w,y-2,x+w,y+2),fill=(225,245,245,9) if i else (255,253,232,24))
 art=fade(art,bg.crop((0,0,960,100)).resize((1,1)).getpixel((0,0)),606,705);art.save(dest/head)
 raw=Image.open('raw'+str(i)+'.png');crane=raw.crop((129,150,1791,963)).resize((1440,704),Image.Resampling.LANCZOS);base=raw.crop((129,1100,1791,4008));base=base.resize((960,1840),Image.Resampling.LANCZOS);base.save(dest/('lake'+str(i)+'.jpg'),quality=93)
 crane=fade(crane,base.crop((0,200,960,300)).resize((1,1)).getpixel((0,0)),602,704);crane.save(dest/('crane'+str(i)+'.png'))
 for j,(label,pic) in enumerate([('Sơn Hà',art),('Hạc Mây',crane)]):
  y=20+(j*2+i)*438;d.text((52,y),label+'   ·   '+('Đêm' if i else 'Ngày'),font=font,fill='#f0d6a0'); board.paste(pic.resize((720,352),Image.Resampling.LANCZOS),(52,y+64));board.paste(pic.crop((720,0,1440,352)),(777,y+64))
board.save('Tranh_v31.png');board.resize((730,842),Image.Resampling.LANCZOS).save('check.png')
