import java.awt.*;import java.awt.geom.*;import java.awt.image.*;import java.io.*;import javax.imageio.*;import static java.lang.Math.*;
class Hac extends Pond{
 static boolean n; static int ink,jade,red,gold,paper,muted; static Font serif,sans,disp,bold;
 static Font font(String s)throws Exception{return Font.createFont(0,new File("/usr/share/fonts/truetype/noto/Noto"+s+".ttf"));}
 static int a(int c,int v){return c&0xffffff|v<<24;}
 static void rect(double x,double y,double w,double h,int c){g.setColor(col(c));g.fill(new Rectangle2D.Double(x,y,w,h));}
 static void stroke(double x,double y,double u,double v,int c,double w){pen(c,w);g.draw(new Line2D.Double(x,y,u,v));}
 static void ring(double x,double y,double r,int c,double w){pen(c,w);g.draw(new Ellipse2D.Double(x-r,y-r,2*r,2*r));}
 static void txt(String s,Font f,double z,double x,double y,int c,boolean mid){g.setFont(f.deriveFont((float)z));g.setColor(col(c));double w=g.getFontMetrics().getStringBounds(s,g).getWidth();g.drawString(s,(float)(mid?x-w/2:x),(float)y);}
 static void poly(int c,double...p){Path2D t=new Path2D.Double();t.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)t.lineTo(p[i],p[i+1]);g.setColor(col(c));g.fill(t);}
 static void peaks(double y,double h,int c,int seed){for(int x=22;x<618;x++){
 double top=y-h*(.39+.54*cos(x*.015+seed)+.74*noise(x*.02,seed)+.26*noise(x*.065,seed+3)+.12*noise(x*.3,seed)+.05*rand());
 double l=(y+h*.65-top)*(.74+.34*rand()); if(l<2)continue;
 wash(new Rectangle2D.Double(x,top,1.6,l),x,(float)top,x,(float)(top+l),a(c,(int)((c>>>24)*(.62+.38*rand()))),a(c,0));
 if(rand()<.13){double z=3+rand()*6;stroke(x,top,x,top-z,c,.6);for(int k=0;k<6;k++)dot(x+rand()*4-2,top-z+rand()*4,rand()*2,a(c,65));}
 }}
 static void blossom(double x,double y,double z){for(int j=0;j<5;j++){double t=j*1.257;dot(x+cos(t)*z*.63,y+sin(t)*z*.63,z*.55,rand()<.6?0xefdf7768:0xf7f0aaa0);}dot(x,y,z*.32,0xff9c3633);for(int j=0;j<7;j++)dot(x+rand()*z-z/2,y+rand()*z-z/2,.62,0xffffeaa4);}
 static void twig(double x,double y,double z,double dir,int dep){double u=x+z*cos(dir),v=y+z*sin(dir);int c=n?0xff788e8d:0xff493e39;line(c,dep*dep*.27+.5,x,y,x+z*.3*cos(dir-.28),y+z*.3*sin(dir-.28),u-z*.22*cos(dir+.18),v-z*.22*sin(dir+.18),u,v);if(dep>0){twig(u,v,z*(.65+rand()*.29),dir+rand()*.68-.34,dep-1);twig(u,v,z*(.39+rand()*.44),dir+(rand()<.5?1:-1)*(.55+rand()*.65),dep-1);}else if(rand()<.68)blossom(u,v,2+rand()*5);}
 static void crane(double x,double y,double scale,double angle){AffineTransform t=g.getTransform();g.translate(x,y);g.rotate(angle);g.scale(scale,scale);
 int k=0xff192d32,iv=0xfffff9e6;
 for(int side=0;side<2;side++){AffineTransform s=g.getTransform();if(side==0){g.scale(.76,-.6);g.rotate(.2);}for(int i=0;i<15;i++){double b=i/14.,u=-14+88*b,v=-76+12*sin(b*6)-30*b;Shape feather=curve(-10,-1,5,-36,u-9,v+15,u,v,u+1,v+26,31,-14,8,1);wash(feather,0,-12,(float)u,(float)v,iv,i>=6?k:0xffa4b7af);pen(0x6051625e,.55);g.draw(feather);}g.setColor(col(iv));g.fill(curve(-16,0,-4,-38,6,-59,29,-54,12,-30,24,-6,20,0));g.setTransform(s);}
 for(int i=0;i<2;i++)stroke(16,1,93,7+i*3,k,1.55);poly(k,10,-7,56,3,18,7);line(k,5,-17,1,-50,8,-62,-19,-87,-16);line(iv,2,-16,0,-46,4,-64,-21,-87,-17);dot(-86,-16,4,k);dot(-87,-19,2.6,0xffc34933);poly(0xffb08148,-89,-18,-110,-15,-89,-15);g.setColor(col(iv));g.fill(curve(-32,-1,-7,-13,8,-11,33,0,13,2,2,17,-32,-1));g.setTransform(t);}
 static void rod(int y){for(int i=0;i<38;i++){double b=sin(PI*i/38);int c=new Color((int)(18+63*b*b),(int)(35+63*b*b),(int)(35+51*b*b)).getRGB();rect(34,y+i,572,1,c);for(int x:new int[]{7,592}){rect(x,y+5+i*.72,41,1,0xff361f1b);for(int j:new int[]{0,4,15,30,36})rect(x+j,y+5+i*.72,5,1,new Color((int)(104+139*b),(int)(64+141*b),(int)(37+100*b)).getRGB());}}
 for(int i=53;i<582;i+=14){poly(0x30ebc990,i,y+18,i+7,y+13,i+14,y+18,i+7,y+23);dot(i+7,y+18,1,0xff354341);}for(int i:new int[]{43,48,590,595})rect(i,y,2,38,0xffc0945a);}
 static void diamond(int x,int y,int z,int c){poly(c,x-z,y,x,y-z,x+z,y,x,y+z);}
 static void icon(int i,int x,int y,int c){AffineTransform t=g.getTransform();g.translate(x,y);pen(c,2);
 if(i==0){g.drawRoundRect(-12,-13,23,26,3,3);for(int j=0;j<5;j++)rect(-3+j%2*3,-13+j*3,3,3,c);g.drawRect(-2,3,4,6);}
 if(i==1){g.drawPolygon(new int[]{-14,-14,-4,0,14,14},new int[]{10,-11,-11,-7,-7,10},6);stroke(-13,-3,13,-3,c,2);}
 if(i==2){ring(-3,-3,10,c,2);stroke(5,5,14,14,c,2);stroke(-7,-3,1,-3,c,1.5);stroke(-3,-7,-3,1,c,1.5);}
 if(i==3){for(int j:new int[]{-1,1}){stroke(j*6,-11,j*6,11,c,2);stroke(j*6,11*j,j*12,5*j,c,2);stroke(j*6,11*j,0,5*j,c,2);}}
 g.setTransform(t);}
 static void paint()throws Exception{
 rnd.setSeed(31313);for(int i=0;i<grid.length;i++)grid[i]=rand()-.5;
 ink=n?0xfff7e6c9:0xff193639;muted=n?0xffb0c9c7:0xff576a66;jade=n?0xff95dcce:0xff15695e;red=n?0xfff8a48a:0xffaa3928;gold=n?0xffdfbc84:0xff9b713a;paper=n?0xff132e38:0xfff7f0dc;
 BufferedImage im=new BufferedImage(1280,2772,1);g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON);g.scale(2,2);rect(0,0,640,1386,0xff10252a);rect(35,30,570,1326,0xff315152);rect(43,30,554,1326,paper);g.setClip(43,30,554,1326);
 mist(433,143,384,317,n?0xef256071:0xccadd6c9);mist(97,1285,410,220,n?0xbb23667b:0xee8bbfb1);
 int x=435,y=188;mist(x,y,145,145,n?0xb4fff2d2:0xbaffd697);dot(x,y,65,n?0xfffff4ce:0xffd5654a);ring(x,y,73,a(gold,170),.8);ring(x,y,94,a(gold,100),.7);for(int i=0;i<8;i++)diamond((int)(x+94*cos(i*PI/4)),(int)(y+94*sin(i*PI/4)),2,gold);
 for(int i=0;i<360;i++){double u=rand()*560+40,v=rand()*300+42;dot(u,v,rand()*1.25,a(n?0xfffff0c7:gold,100));}
 for(int j=0;j<3;j++){peaks(280+j*43,84-j*8,n?0xb2689999:0x9070a197,j+2);peaks(321+j*28,69,n?0xf60d2935:0xbf315b59,j+6);}
 for(int j=0;j<120;j++){double u=40+rand()*550,v=270+rand()*90;mist(u,v,15+rand()*110,rand()*8,a(paper,80));}
 wash(new Rectangle(43,290,554,161),0,299,0,385,a(paper,0),paper);crane(459,254,1.12,-.24);crane(306,286,.35,-.18);crane(247,275,.22,.16);twig(607,61,57,2.72,5);// Tie the secondary bough to the t=.5 point of the trunk.
 int bark=n?0xff788e8d:0xff493e39;
 line(bark,4.85,552,71,561,71.5,570,78,580.664,75.676);
 line(bark,2.6,567,74.5,573,76,576,78,581,76.1);
 twig(552,71,37,3.33,4);
 line(n?0x7fd9be8c:0x79be955f,.68,596,66.8,579,75.3,577,78.6,561,71.8);
 line(n?0x7fd9be8c:0x79be955f,.56,580,74.4,577,75.3,571,75.5,567,73.2);
 for(int j=0;j<19;j++)dot(290+rand()*270,109+rand()*209,rand()*2.4,0xb9e37f65);
 for(int j=0;j<3;j++)peaks(1248+j*39,78,n?0x9968a1a2:0x7870a69c,j+2);
 for(int j=0;j<270;j++){int u=(int)(rand()*560)+41,v=1212+(int)(rand()*132);stroke(u,v,u+rand()*86,v,a(ink,26),.55);}
 wash(new Rectangle(43,1010,554,240),0,1130,0,1250,paper,a(paper,0));twig(25,1300,34,-.73,5);twig(37,1248,29,-1.26,4);
 for(int xx=0;xx<1280;xx++)for(int yy=0;yy<2772;yy++){int p=im.getRGB(xx,yy);double q=rand()*9-4+noise(xx*.09,yy*.16)*6+noise(xx*.023,yy*.022)*6;im.setRGB(xx,yy,limit((p>>16&255)+q)<<16|limit((p>>8&255)+q)<<8|limit((p&255)+q));}
 txt("Quỷ Cốc",disp,55,82,151,ink,false);txt("Bát Hoang",disp,49,90,218,ink,false);
 rect(307,103,24,39,0xffad4233);g.setColor(col(0xffffe4b5));g.drawRect(309,105,20,35);Font han=Font.createFont(0,new File("/usr/share/fonts/truetype/droid/DroidSansFallbackFull.ttf"));txt("山",han,15,319,120,0xffffebce,true);txt("河",han,15,319,136,0xffffebce,true);
 for(int j=0;j<3;j++){int xx=144+j*176;icon(j,xx,380,jade);txt(new String[]{"Nhập ZIP","Thư mục","Chẩn đoán"}[j],bold,21,xx,425,ink,true);if(j<2){stroke(xx+88,371,xx+88,424,a(gold,112),.85);diamond(xx+88,398,3,gold);}}
 for(int yy:new int[]{450,540,1156}){stroke(67,yy,573,yy,a(gold,170),1);diamond(67,yy,3,gold);diamond(573,yy,3,gold);}
 txt("Mod của tôi",bold,29,78,491,ink,false);txt("8 mod   ·   6 đang bật",sans,18,80,522,muted,false);icon(3,416,497,red);txt("Thứ tự nạp",bold,21,440,505,red,false);
 String[] names={"M Framework","Fatury","MUSI Wardrobe","Tru Tiên","Ngũ Đóa Kim Hoa","Đọc hội thoại"};String[] sub={"Khung hỗ trợ","Khung hỗ trợ","Trang phục","Cốt truyện","Chân dung NPC","Giọng nói"};
 for(int i=0;i<6;i++){int yy=591+102*i;boolean on=i!=3;int c=on?jade:muted;
 if(i>0)stroke(86,yy-51,551,yy-51,a(gold,79),.8);
 txt("0"+(i+1),disp,28,104,yy+9,gold,true);stroke(136,yy-21,136,yy+21,a(gold,128),1);
 txt(names[i],bold,23,157,yy-2,ink,false);txt(sub[i],sans,17.5,158,yy+26,muted,false);
 if(on)dot(484,yy,23,n?0xff337369:0xff23645b);ring(484,yy,26,a(c,170),.85);txt(on?"Bật":"Tắt",bold,16,484,yy+6,on?0xfffff4dd:muted,true);
 for(int j=-1;j<=1;j++)dot(548,yy+7*j,2,muted);}
 rect(584,551,1,586,a(gold,92));rect(582,551,4,198,a(gold,190));
 txt("Bảo trì",bold,19,170,1198,ink,true);poly(gold,215,1189,225,1189,220,1195);diamond(302,1191,3,gold);txt("Quản lý runtime",bold,19,436,1198,ink,true);
 int cy=1274;for(int j=-32;j<=32;j++){double l=186-abs(j)*.63+rand()*22;stroke(320-l,cy+j,320+l+rand()*9,cy+j,n?0xffb6523e:0xffa13a2c,1.75);}for(int j=0;j<65;j++){double u=rand()*430+106,v=cy+rand()*68-34;stroke(u,v,u+rand()*22,v,0x44ffe2ac,.65);}txt("Khởi động game",bold,26,320,cy+9,0xffffefd8,true);for(int j:new int[]{-1,1}){diamond(320+j*143,cy,5,0xffefce91);stroke(320+j*143,cy,320+j*168,cy,0xffefce91,1);}
 g.setClip(null);for(int j:new int[]{38,601}){stroke(j,22,j,1360,0xffcca56d,1);for(int k=60;k<1351;k+=17)diamond(j,k,2,0xffc9a261);}rod(12);rod(1336);g.dispose();ImageIO.write(im,"png",new File(n?"Dem.png":"Ngay.png"));}
 public static void main(String[] args)throws Exception{serif=font("Serif-Regular");bold=font("Serif-Bold");disp=font("SerifDisplay-BoldItalic");sans=font("Sans-Regular");paint();n=true;paint();}
}
