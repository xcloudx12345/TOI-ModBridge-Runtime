from PIL import Image,ImageDraw,ImageFont,ImageOps
from pathlib import Path
D=Path('src/scroll');S=3;W,H=390,844
F='/usr/share/fonts/truetype/noto/Noto'
def preview(night=False,order=False):
 page,paper,ink,muted,jade,red,line=('#192d34','#213a40','#ffedc9','#d0c8ae','#afdbca','#ffb081','#948161') if night else ('#f5e9cd','#fbefd8','#1f302b','#62523c','#21594a','#9a301d','#b99b66')
 im=Image.new('RGB',(W*S,H*S),'#101f1f');d=ImageDraw.Draw(im,'RGBA')
 def rect(x,y,u,v,c):d.rectangle((x*S,y*S,u*S,v*S),c)
 def rule(x,y,u,v,c,w=.65):d.line((x*S,y*S,u*S,v*S),c,max(1,round(S*w)))
 def label(x,y,t,size,color=ink,face='Serif-Bold',anchor='lm'):
  f=ImageFont.truetype(F+face+'.ttf' if face else '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',round(size*S));d.text((x*S,y*S),t,fill=color,font=f,anchor=anchor)
 def paste(name,x,y,w,h,flip=False):
  a=Image.open(D/name).resize((w*S,h*S),Image.Resampling.LANCZOS)
  if flip:a=ImageOps.flip(a)
  im.paste(a,(x*S,y*S),a if a.mode=='RGBA' else None)
 def diamond(x,y,r,c):d.polygon([((x+a)*S,(y+b)*S) for a,b in [(-r,0),(0,-r),(r,0),(0,r)]],c)
 def divider(y):
  rule(32,y,358,y,line);diamond(32,y,3,line);diamond(358,y,3,line)
 def seal(x,y,active=True):
  c=jade if active else muted
  for a in [16,13]:d.rounded_rectangle(((x-a)*S,(y-a)*S,(x+a)*S,(y+a)*S),S*3,c if active else None,c if a==16 or not active else page,2)
  label(x,y,'Bật' if active else 'Tắt',12,page if active else c,'Serif-Bold','mm')
 paste('moon.jpg' if night else 'river.jpg',25,34,340,776)
 for x in [16,365]:
  rect(x,33,x+9,811,'#344b40');rule(x+1,33,x+1,811,'#b5924f');rule(x+8,33,x+8,811,'#b5924f')
  for y in range(39,810,12):diamond(x+4.5,y,2.4,'#968054');diamond(x+4.5,y,1.4,'#344b40')
 if not order:
  paste('night.png' if night else 'dawn.png',25,36,340,166)
  divider(202);divider(251)
  for x in (132,258):rule(x,218,x,236,line);diamond(x,227,3,line)
  for x,name in [(82,'Nhập ZIP'),(195,'Thư mục'),(308,'Chẩn đoán')]:label(x,226,name,14,jade,'Serif-Bold','mm')
  label(195,268,'Sẵn sàng.  Lần trước đã đọc 5 mod.',12,muted,'Sans-Regular','mm')
  label(34,304,'Mod của tôi',17);label(34,325,'5 mod   ·   4 đang bật',12,muted,'Sans-Regular');label(332,313,'Thứ tự nạp',14,red,'Serif-Bold','rm');label(346,313,'⇅',16,red,None,'mm');divider(341)
  for i,t in enumerate(['Fatury','M Framework','MUSI DLC','Wardrobe','Tru Tiên']):
   y=341+79*i
   pic=Image.open(D/('night.png' if i%2 else 'dawn.png')).crop([(940,92,1390,542),(1070,111,1430,471),(812,33,1190,411),(18,305,399,686),(810,160,1140,490)][i]).resize((38*S,38*S));mask=Image.new('L',pic.size);ImageDraw.Draw(mask).ellipse((0,0,38*S-1,38*S-1),255);im.paste(pic,(34*S,(y+20)*S),mask)
   label(81,y+18,t,15);label(81,y+40,'Cấu hình & tài nguyên gốc',12,muted,'Sans-Regular');label(81,y+59,'Đã tải' if i!=3 else 'Đã tắt',12,jade,'Sans-Regular');seal(286,y+39,i!=3);label(334,y+39,'Gỡ',13,red,'Serif-Regular','mm');rule(37,y+79,353,y+79,line+'a0')
  paste('stroke.png',34,742,322,60);label(195,772,'Khởi động game',17,'#fff2cf','Serif-Bold','mm')
 else:
  label(35,69,'Thứ tự nạp',19);label(263,69,'Hủy',14,jade,'Serif-Bold','mm');rect(308,50,347,89,jade);label(327,69,'Lưu',14,page,'Serif-Bold','mm')
  label(35,107,'52 mod  ·  2 dàn khung   ·   Chạm tên để xếp',13,muted,'Sans-Regular');rect(35,128,355,174,paper);label(47,151,'Tìm tên, mã hoặc #vị trí',15,muted,'Serif-Regular');divider(174)
  for i,t in enumerate(['Fatury','M Framework','MUSI DLC','Wardrobe','Tru Tiên','Thanh Vân Môn','Tàng Kinh Các','Bạch Hạc']):
   y=185+i*69
   if i==4:rect(33,y,357,y+69,red+'19');rect(33,y,36,y+69,red)
   if i<2:rect(42,y+19,74,y+51,jade)
   label(58,y+35,str(i+1),15,page if i<2 else jade,'Serif-Bold','mm');label(86,y+23,t,15);label(86,y+46,('Dàn khung' if i<2 else 'Nội dung')+'  ·  '+['ebea17','8e92fb','0c3500','8a642f','6082df','04c2af','006279','02d591'][i],12,muted,'Sans-Regular');rule(35,y+69,355,y+69,line+'b0')
   for x,a in [(282,'↑'),(330,'↓')]:label(x,y+35,a,21,jade+'38' if (x==282 and i in (0,2)) or (x==330 and i==1) else jade,None,'mm')
  rect(33,745,357,803,page+'bb')
  for x,t in [(114,'Hoàn tác'),(276,'Tự động')]:label(x,773,t,14,ink,'Serif-Bold','mm')
 paste('rod.png',0,0,390,36);paste('rod.png',0,808,390,36,True);return im
result=Image.new('RGB',((3*W+48)*S,(H+24)*S),'#101f1f')
for i,pic in enumerate([preview(),preview(True),preview(False,True)]):
 result.paste(pic,((12+i*(W+12))*S,12*S));pic.save('out/silk%d.png'%i)
result.resize((1218,868),Image.Resampling.LANCZOS).save('out/silk.png');result.resize((2436,1736),Image.Resampling.LANCZOS).save('out/Ink_21_3.png')
