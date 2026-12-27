from PIL import Image,ImageDraw,ImageFont,ImageColor
from pathlib import Path
import math
root=Path('src/scroll');W,H=390,844;S=3
fdir='/usr/share/fonts/truetype/noto/'
def render(night=False,order=False):
 page,paper,text,muted,jade,edge,red,accent,button=('#14292c','#192e31','#f4edda','#c4d6cf','#9fddcb','#7ea095','#ffad94','#edc583','#21645c') if night else ('#f6f2e7','#fffdf7','#193d3b','#40544e','#186257','#708978','#a14432','#b64a32','#145a52')
 wash=(20,41,44,176) if night else (250,245,232,173)
 im=Image.open(root/('moon.jpg' if night else 'river.jpg')).convert('RGB').resize((W*S,H*S));d=ImageDraw.Draw(im,'RGBA')
 def box(x,y,w,h,r,c,line=None):d.rounded_rectangle((x*S,y*S,(x+w)*S,(y+h)*S),r*S,fill=c,outline=line,width=2)
 def label(x,y,t,s,c,face='Sans-Regular',a='lm'):
  font=ImageFont.truetype(fdir+'Noto'+face+'.ttf' if face else '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',s*S);d.text((x*S,y*S),t,fill=c,font=font,anchor=a)
 def rule(x,y,u,v,c,w=1):d.line((x*S,y*S,u*S,v*S),c,round(w*S))
 def leaf(x,y,w,h,sel=False):
  r=5;points=[(0,r),(r,0),(w-r,0),(w,r),(w,h-r),(w-r,h),(r,h),(0,h-r)]
  pts=[((x+i)*S,(y+j)*S) for i,j in points];d.polygon(pts,paper if sel else wash);d.line(pts+[pts[0]],accent if sel else edge+'7b',4 if sel else 2)
  rule(x+9,y,x+25,y,accent if sel else jade,1.25);rule(x+w-25,y+h,x+w-9,y+h,accent if sel else jade,1.25)
 def roller(y):
  for i,c in enumerate(['#30231a','#74543a','#ab8255','#c49e65','#d3ab70','#b38b58','#996f4a','#85593a','#644029','#4b321f','#332720']):
   x=1 if 2<=i<=8 else 11;rule(x,y+i,W-x,y+i,c,1)
  for x in (6,13,16,373,376,379):rule(x,y+1,x,y+10,'#deb977')
 for x in [4,7,W-7,W-4]:rule(x,0,x,H,edge+'74',.8)
 roller(3)
 if order:
  label(15,42,'Thứ tự nạp',19,text,'Serif-Bold');label(286,42,'Hủy',14,jade,a='mm');box(314,18,62,48,10,jade);label(345,42,'Lưu',14,paper,a='mm')
  label(15,80,'52 mod  ·  2 dàn khung   ·   Chạm tên để xếp',13,muted);box(14,102,362,46,12,paper,edge+'98');label(26,125,'Tìm tên, mã hoặc #vị trí',15,muted)
  for i,(title,code) in enumerate([('Fatury','ebea17'),('M Framework','8e92fb'),('MUSI DLC','0c3500'),('Wardrobe','8a642f'),('Tru Tiên','6082df'),('Thanh Vân Môn','04c2af'),('Huyền Thiên Kiếm Quyết','006279'),('Tàng Kinh Các','02d591')]):
   y=157+i*78;leaf(14,y,362,72,i==4)
   if i<2:box(18,y+16,40,40,10,jade)
   label(38,y+36,str(i+1),14,paper if i<2 else jade,a='mm');label(66,y+24,title,15,text,'Sans-Bold');label(66,y+48,('Dàn khung' if i<2 else 'Nội dung')+'  ·  '+code,12,jade if i<2 else muted)
   label(300,y+36,'↑',20,jade+('40' if i in (0,2) else 'ff'),None,'mm');label(349,y+36,'↓',20,jade+('40' if i==1 else 'ff'),None,'mm')
  box(14,788,362,48,6,wash);label(105,812,'Hoàn tác',14,jade,a='mm');label(285,812,'Tự động',14,jade,a='mm');return im
 header=Image.open(root/('night.png' if night else 'dawn.png')).convert('RGB').resize((W*S,101*S));im.paste(header,(0,14*S))
 for i in range(33*S):rule(0,82+i/S,W,82+i/S,ImageColor.getrgb(page)+(int(255*i/99),),.34)
 label(16,53,'Quỷ Cốc Bát Hoang',19,text,'Serif-Bold');label(16,78,'5 mod   ·   5 đang bật',12,muted)
 for i,name in enumerate(['Nhập ZIP','Nhập thư mục','Chẩn đoán']):
  x=16+122*i;leaf(x,127,114,64);label(x+57,173,name,13,jade,a='mm');cx=x+57
  lines=[[[(-8,-4),(0,-8.5),(8,-4),(8,4),(0,8.5),(-8,4),(-8,-4),(0,0),(8,-4)],[(0,0),(0,8)]],[[(-8,-6.5),(-3,-6.5),(-1,-4.5),(8,-4.5),(8,6),(-8,6),(-8,-6.5)],[(-8,-2),(8,-2)]],[[(-9,0),(-5,0),(-2.5,-6),(1.5,6),(4,0),(9,0)]]][i]
  for line in lines:d.line([((cx+u)*S,(148+v)*S) for u,v in line],fill=jade,width=5,joint='curve')
 box(16,200,358,24,5,wash);label(195,212,'Sẵn sàng.  Lần trước đã đọc 5 mod.',12,muted,a='mm')
 box(16,245,7,17,2,accent);label(30,253,'Mod của tôi',18,text,'Serif-Bold');leaf(249,230,125,48);label(260,254,'Thứ tự nạp',14,jade);label(354,254,'⇅',16,jade,None,'mm')
 for i,title in enumerate(['Fatury','M Framework','MUSI DLC','Wardrobe']):
  y=286+i*140;leaf(16,y,358,131)
  pic=Image.open(root/['dawn.png','night.png','dawn.png','night.png'][i]).crop([(870,0,1182,312),(640,0,952,312),(600,0,912,312),(887,0,1199,312)][i]).resize((42*S,42*S));im.paste(pic,(28*S,(y+12)*S))
  label(80,y+33,title,15,text,'Sans-Bold');box(322,y+26,36,14,7,'#367268' if night else '#97c6b8');box(340,y+23,20,20,10,jade)
  label(29,y+69,'Cấu hình & tài nguyên gốc',12,muted);label(29,y+104,'Đã tải',12,jade);label(355,y+104,'Gỡ bỏ',13,red,a='rm')
 box(0,H-83,W,83,0,page+'f4');box(16,H-72,358,52,5,button,'#c9a462');box(20,H-68,350,44,3,None,'#f3cf8799');label(190,H-46,'Khởi động game',17,'#fff4d8','Serif-Bold','mm');label(343,H-46,'→',19,'#fff4d8',None,'mm');roller(H-12)
 return im
result=Image.new('RGB',((3*W+64)*S,(H+32)*S),'#253937')
for i,img in enumerate([render(),render(True),render(False,True)]):result.paste(img,((16+i*(W+16))*S,16*S))
result.resize((1851,1314),Image.Resampling.LANCZOS).save('out/Ink_v21_2_preview.png');result.resize((1234,876),Image.Resampling.LANCZOS).save('out/small.png')
