import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.util.Random;
import javax.imageio.ImageIO;
import java.io.*;
import static java.lang.Math.*;

// Original painting for the fan. All of this runs at packaging time.
class Pond {
 static final int S=3, W=220*S,H=440*S;
 static final Random rnd=new Random(292013);
 static Graphics2D g;
 static double rand(){return rnd.nextDouble();}
 static Color col(int rgb){return new Color(rgb,true);}
 static void pen(int rgb,double w){g.setColor(col(rgb));g.setStroke(new BasicStroke((float)w,1,1));}
 static void dot(double x,double y,double r,int c){g.setColor(col(c));g.fill(new Ellipse2D.Double(x-r,y-r,2*r,2*r));}
 static Path2D curve(double... a){Path2D p=new Path2D.Double();p.moveTo(a[0],a[1]);for(int i=2;i<a.length;i+=6)p.curveTo(a[i],a[i+1],a[i+2],a[i+3],a[i+4],a[i+5]);return p;}
 static void line(int c,double w,double... a){pen(c,w);g.draw(curve(a));}
 static void wash(Shape p,float x,float y,float u,float v,int a,int b){g.setPaint(new GradientPaint(x,y,col(a),u,v,col(b)));g.fill(p);}
 static void mist(double x,double y,double w,double h,int c){
  AffineTransform t=g.getTransform();g.translate(x,y);g.scale(w,h);
  g.setPaint(new RadialGradientPaint(0,0,1,new float[]{0,.6f,1},new Color[]{col(c),col((c&0xffffff)|((c>>>25)<<24)),col(c&0xffffff)}));g.fill(new Ellipse2D.Double(-1,-1,2,2));g.setTransform(t);
 }
 static void ripple(int x,int y,double w){
  for(int j=0;j<4;j++){
   double r=w*(.56+j*.15);for(int k=0;k<4;k++){
    double ang=k*90+rand()*30;
    for(int l=0;l<2;l++){pen(l==0?0x6072968b:0xdafffbe6,l==0?.36:.62);g.draw(new Arc2D.Double(x-r,y-r*.40+l*.65,2*r,.8*r,ang,15+rand()*52,Arc2D.OPEN));}
   }
  }
 }
 static void pad(double x,double y,double w,double h,double angle,int base,int edge){
  AffineTransform old=g.getTransform();g.translate(x,y);g.rotate(toRadians(angle));g.scale(1,h/w);
  for(int pass=0;pass<2;pass++){
   Path2D p=new Path2D.Double();p.moveTo(-1,3);
   for(int j=0;j<=200;j++){
    double a=j*.0299+.42, r=w*(1+.07*sin(a*4+.25)+.05*cos(a*9)+.021*cos(a*27)+rand()*.025);
    p.lineTo(cos(a)*r,sin(a)*r);
   }
   p.closePath();if(pass==0){g.translate(1,2);pen(0x37465a4d,.4);g.fill(p);g.translate(-1,-2);}
   else {wash(p,(float)-w,0,(float)w,12,base,edge);pen(0x95627e69,.45);g.draw(p);}
  }
  for(int j=0;j<19;j++){
   double a=.52+j*.317,r=w*(.66+rand()*.29);
   g.rotate(a);line(0x8ef4f1cb,.46,-1,1,r*.3,-2,r*.6,1,r,0);
   for(int k=0;k<7;k++){
    double q=r*(.25+rand()*.6),hh=r*(rand()*.16)*(k%2==0?1:-1);
    line(0x66ededd2,.25,q,0,q+2,hh*.15,q+2,hh*.82,q+r*.16,hh);
   }
   g.rotate(-a);
  }
  for(int k=0;k<95;k++){
   double a=rand()*6.28,r=rand()*w*.96;
   dot(cos(a)*r,sin(a)*r,.35+rand()*1.7,0x12435747);
  }
  dot(0,0,2,0xdadbe2b1);dot(0,0,.86,0xffaba977);
  for(int i=0;i<6;i++){double u=(rand()-.5)*w,v=(rand()-.5)*w,z=.44+rand()*1.6;dot(u,v+.6,z,0x70465748);dot(u,v,z,0xaafcffe0);dot(u-.2,v-.4,z*.45,0xedffffff);}
  g.setTransform(old);
 }
 static void petal(double x,double y,double angle,double w,double h,boolean rose){
  AffineTransform old=g.getTransform();g.translate(x,y);g.rotate(toRadians(angle));g.scale(w,h);
  Path2D leaf=curve(0,0,-.67,-.18,-.40,-.71,.02,-1,.12,-.76,.86,-.27,0,0);
  wash(leaf,0,-.15f,0,-1,0xfffdf4d8,rose?0xf5e88b92:0xfaf8c5be);
  pen(0xafa56063,.018);g.draw(leaf);
  for(int i=-4;i<=4;i++)line(0x63bb6468,.009,0,0,.12*i,-.35,.04*i,-.71,.02,-.98+rand()*.13);
  line(0xcafffeeb,.03,0,0,-.5,-.12,-.52,-.6,.02,-1);g.setTransform(old);
 }
 static void lotus(double x,double y,double size,double angle){
  AffineTransform old=g.getTransform();g.translate(x,y);g.rotate(toRadians(angle));g.scale(size,size);
  for(int j=-4;j<=4;j++)petal(0,-1,j*22+rand()*5,16+rand()*4,26+rand()*8,j%2==0);
  for(int j=-3;j<=3;j++)petal(0,1,j*28+rand()*6,15,18+rand()*7,false);
  for(int j=0;j<45;j++){
   double a=rand()*PI*2,r=rand()*7+3,u=r*cos(a),v=r*.46*sin(a)-4;
   pen(0xffce9144,.37);g.draw(new Line2D.Double(0,0,u,v));dot(u,v,.82,0xffebaf4a);dot(u,v-.3,.37,0xfffff7ae);
  }
  for(int j=-2;j<=2;j++)petal(0,1,180+j*31,12,10+abs(j)*5,j%2==0);
  g.setTransform(old);
 }
 static void fin(int color,double... a){
  Path2D shape=curve(a);wash(shape,(float)a[0],(float)a[1],(float)a[6],(float)a[7],(color&0xffffff)|0xb0000000,0x67fffcdf);
  pen((color&0xffffff)|0x95000000,.38);g.draw(shape);
  for(int i=1;i<12;i++){
   double q=i/12.;line((color&0xffffff)|0x49000000,.24,a[0],a[1],a[2]*(1-q)+a[12]*q,a[3]*(1-q)+a[13]*q,a[4]*(1-q)+a[10]*q,a[5]*(1-q)+a[11]*q,a[6],a[7]);
  }
 }
 static void koi(double x,double y,double angle,double size,boolean red){
  AffineTransform old=g.getTransform();g.translate(x,y);g.rotate(toRadians(angle));g.scale(size,size);
  int color=red?0xffbe4f30:0xff2b5050,light=red?0xfff3a45c:0xff7b9a92;
  Path2D body=curve(-2,0,8,-1,22,14,21,31,20,50,6,59,-1,70,-5,76,-3,80,-5,84,-11,80,-10,71,-7,60,-5,47,-13,39,-14,26,-16,13,-11,2,-2,0);
  AffineTransform shift=g.getTransform();g.translate(2,4);pen(0x28255148,.1);g.fill(body);g.setTransform(shift);
  fin(color,-6,75,-10,90,-47,82,-45,111,-34,96,-12,106,-4,78);
  fin(color,-5,77,-10,89,7,99,-8,118,6,112,18,90,-5,77);
  fin(color,17,21,24,26,43,30,36,48,29,42,20,44,16,28);
  fin(color,-11,20,-20,20,-35,35,-27,48,-24,37,-9,44,-9,24);
  fin(color,-6,51,-10,56,-19,57,-18,66,-9,63,-5,60,-6,51);
  fin(color,10,54,18,55,16,65,22,68,13,67,9,62,10,54);
  wash(body,-13,5,20,36,0xfffaf3d7,red?0xffedc69b:0xffb1c6b9);Shape clip=g.getClip();g.clip(body);
  for(int j=0;j<110;j++){
   double yy=rand()*80,xx=rand()*42-17;
   if(sin(yy*.22+sin(xx*.28))+.48*cos(xx*.35+yy*.14)>.1 || (yy<14&&abs(xx)<7))dot(xx,yy,rand()*5+1,(rand()<.45?light:color)&0xffffff|0xd0000000);
  }
  for(int k=0;k<19;k++)for(int j=-5;j<6;j++){
   double u=j*3.6+(k%2)*1.8,v=18+k*2.86;
   line(0x92fff5cc,.29,u,v,u+.3,v+2.4,u+3.2,v+2.5,u+3.6,v);
  }
  g.setClip(clip);pen((color&0xffffff)|0xc0000000,.55);g.draw(body);
  line(0xe4fff9d9,1.08,-5,3,-20,22,-5,37,-5,54);
  line(0xc2fff8ce,.85,4,22,15,42,1,55,-4,73);
  line(color,.54,5,20,14,37,-1,55,-3,64);
  for(int k:new int[]{-1,1}){
   double xx=k*9.8;dot(xx,10,2.25,0xfffce8b5);dot(xx,10,1.61,0xff243834);dot(xx-.4,9.55,.55,0xffffffff);
   line(color,.44,k*4,2,k*13,1,k*11,-6,k*16,-6);
   line(0xff956e50,.45,k*13,15,k*11,19,k*10,18,k*7,20);
  }
  g.setTransform(old);
 }
 static boolean night;
 static void hints(){g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON);g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);}
 static double cs(double a){return cos(toRadians(a));}static double sn(double a){return sin(toRadians(a));}
 static void rot(double a){g.rotate(toRadians(a));}
 static void seg(double x,double y,double u,double v){g.draw(new Line2D.Double(x,y,u,v));}
 static void ring(double x,double y,double r){g.draw(new Ellipse2D.Double(x-r,y-r,2*r,2*r));}
 static void arc(double x,double y,double r,double a,double b){g.draw(new Arc2D.Double(x-r,y-r,2*r,2*r,-a,-b,0));}
 static void diamond(double x,double y,double w,double h,int c){Path2D a=new Path2D.Double();a.moveTo(x-w,y);a.lineTo(x,y-h);a.lineTo(x+w,y);a.lineTo(x,y+h);a.closePath();g.setColor(col(c));g.fill(a);}
 static void draw(int c,double w,double... pts){pen(c,w);Path2D p=new Path2D.Double();p.moveTo(pts[0],pts[1]);for(int i=2;i<pts.length;i+=2)p.lineTo(pts[i],pts[i+1]);g.draw(p);}
 static void icon(int i,int k,int b){
  double p=1.32;pen(k,p);
  switch(i){
   case 0:draw(k,p,-3,1,4,-6,9,-8,7,-3,0,4);draw(k,p,-6,-1,2,7);draw(k,2,-2,3,-7,8);draw(b,1.5,-8,6,-5,9);diamond(-6,-6,1.6,3,b);break;
   case 1:draw(k,p,-4,-8,-10,-3,-7,1,-4,-1,-7,8,7,8,4,-1,7,1,10,-3,4,-8,-4,-8,1,-2);draw(k,p,4,-8,-2,0);draw(b,1.9,-4,1,4,1);draw(b,1,1,2,3,6);break;
   case 2:draw(k,p,-9,-3,-6,-3,-1,-8,-1,8,-6,3,-9,3,-9,-3);pen(b,1.45);arc(-2,0,6,-47,94);arc(-2,0,10,-47,94);break;
   case 3:g.draw(new RoundRectangle2D.Double(-10,-6.5,20,13,2.5,2.5));for(int j=-6;j<=6;j+=4)for(int h=-3;h<1;h+=3)dot(j,h,.86,k);draw(b,1.3,-4,3,4,3);break;
   case 4:draw(k,p,-5,0,-8,0,-8,8,5,8,5,5);draw(k,p,-4,4,-3,0,5,-8,8,-5,0,3,-4,4);draw(b,1.6,3,-6,6,-3);break;
   case 5:arc(0,0,8,204,312);draw(k,p,-9,6,-3,-2,2,4,5,0,9,6);dot(2,-4,2,b);draw(b,1.1,-5,9,5,9);break;
   case 6:ring(-3,0,6.2);pen(b,p);arc(3,0,6.2,143,291);diamond(0,-7,1.5,2.5,b);break;
   case 7:arc(0,0,7,-14,208);draw(k,p,-8,-2,8,-2);draw(k,p,-5,-5,5,-5);draw(k,p,-5,5,-7,8);draw(k,p,5,5,7,8);line(b,1.3,0,-7,-3,-9,2,-9,0,-11);diamond(0,2,1.6,2.5,b);break;
   case 8:line(k,p,-4,-4,-12,4,-8,8,0,8,9,8,11,3,4,-4);draw(k,p,-3,-4,-6,-8,0,-7,6,-8,3,-4);draw(b,1.7,-5,-3,5,-3);pen(b,p);ring(0,2.5,2.6);break;
   case 9:draw(k,p,0,-9,8,0,0,9,-8,0,0,-9);pen(b,p);ring(0,0,3.5);dot(-9,-6,1,b);dot(9,6,1,b);break;
   case 10:line(k,p,0,-8,-10,-9,-10,5,-1,5,6,5,6,-4,1,-4,-3,-4,-3,1,0,1);draw(b,1.4,0,-8,7,-8,7,3,2,8,-6,8);break;
   case 11:for(int j=-1;j<2;j++){rot(j*45);line(k,p,0,5,-5,0,-3,-3,0,-8,3,-3,5,0,0,5);rot(-j*45);}draw(b,1.4,-6,8,6,8);break;
   case 12:draw(k,p,0,-5,-9,-8,-9,5,0,8,9,5,9,-8,0,-5,0,8);draw(b,1.2,-6,-3,-3,-2);draw(b,1.2,3,-2,6,-3);break;
   case 13:draw(k,p,-9,-6,-3,-8,3,-5,9,-7,9,6,3,8,-3,5,-9,7,-9,-6);draw(k,1,-3,-8,-3,5);draw(k,1,3,-5,3,8);dot(2,0,2.3,b);break;
   case 14:ring(0,-6.5,2.3);draw(k,p,-7,2,-3,-2,3,-2,7,2);line(k,p,-3,1,-3,5,-13,4,-7,7,-5,9,2,6,4,6);line(k,p,3,1,4,4,13,6,6,8);diamond(0,2,1.5,2,b);break;
   default:for(int j=-1;j<=1;j++){draw(k,1.2,-7,j*5,7,j*5);dot(j==0?3:-3,j*5,1.9,b);}
  }
 }
 static void painting(){
  g.setPaint(new GradientPaint(0,-198,col(night?0xff23515a:0xfffff6db),119,180,col(night?0xff153a46:0xfff1e9ce)));g.fillRect(-2,-230,240,460);
  mist(121,22,89,216,night?0xff34686a:0xcc6eab9b);mist(45,-124,99,52,night?0xff396968:0xda8db6a4);mist(58,130,101,62,night?0xff386867:0xdd659e8b);
  for(int j=0;j<270;j++){double r=135+rand()*42-19,a=rand()*180-90;mist(r*cs(a),r*sn(a),6+rand()*30,rand()*12,rand()<.56?0x1c3a7c79:0x15fcf2d5);}
  for(int i=0;i<370;i++){double u=rand()*229,v=rand()*460-230;line(night?0x337bbbb5:0x3cfffef0,.16+rand()*.34,u,v,u+5,v+1,u+18,v-.8,u+rand()*43,v);}
  ripple(112,-41,47);ripple(135,20,35);ripple(79,87,55);ripple(39,-108,47);ripple(135,-120,22);
  line(0xb2638964,1.16,-14,-115,49,-130,78,-157,106,-110);line(0xa57ea47a,1.3,1,112,66,88,118,116,117,139);
  pad(14,-141,40,22,20,0xff397268,0xff96b292);pad(85,-124,27,14,32,0xff7ca496,0xff3a7363);pad(15,121,39,30,-22,0xff3f8276,0xff749a80);pad(106,120,29,22,37,0xff99bba1,0xff427d72);pad(39,161,42,23,39,0xff3b6d62,0xff91ac89);
  lotus(51,-124,1.14,-14);lotus(66,132,.87,18);petal(21,102,-5,13,25,false);petal(21,102,-25,13,24,true);
  for(int i=0;i<15;i++){double a=rand()*172-86,r=115+rand()*48;petal(r*cs(a),r*sn(a),rand()*360,2+rand()*4,3+rand()*7,true);}
  koi(133,-8,151,.99,true);koi(138,15,31,.91,false);
  for(int i=0;i<510;i++){double a=rand()*180-90,r=106+rand()*57;dot(r*cs(a),r*sn(a),.09+rand()*.68,rand()<.5?0x99ffedbb:0x9bd6a556);}
 }
 static void jade(){
  dot(0,0,23.4,0xff172e31);pen(0xfff3d597,.8);ring(0,0,23.4);
  g.setPaint(new LinearGradientPaint(-12,-18,13,18,new float[]{0,.25f,.47f,.68f,1},new Color[]{col(0xfff2ffe4),col(0xff92d9b8),col(0xff4ca592),col(0xff195955),col(0xff9cdbc1)}));g.setStroke(new BasicStroke(12));ring(0,0,15.6);
  for(int j=0;j<260;j++){double a=rand()*360,d=11+rand()*9;mist(d*cs(a),d*sn(a),rand()*2,rand()*2,0x26eeffe2);}
  pen(0xfff4d89b,.88);ring(0,0,21.85);ring(0,0,9.68);pen(0xb5fffadf,.8);arc(0,0,20,-163,57);arc(0,0,11,24,63);
  for(int i=0;i<2;i++){rot(180);draw(0xff467165,1.52,-6,-14,0,-18,6,-14);draw(0xfff6e0a7,.9,-6,-14,0,-18,6,-14);diamond(0,-14,1.47,2.04,0xfff9e4a8);}
 }
 static void paper(boolean dark,String file)throws Exception{
  night=dark;rnd.setSeed(9284);
  BufferedImage im=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
  g=im.createGraphics();hints();g.scale(S,S);g.translate(0,220);painting();g.dispose();
  ImageIO.write(im,"jpeg",new File(file));
 }
 static void ornaments(String file)throws Exception{
  // Two rows of 15 independent seals, and a transparent 48dp jade ring.
  BufferedImage im=new BufferedImage(15*24*4,96*4,BufferedImage.TYPE_INT_ARGB);
  g=im.createGraphics();hints();g.scale(4,4);AffineTransform base=g.getTransform();
  for(int row=0;row<2;row++)for(int i=0;i<15;i++){
   g.setTransform(base);g.translate(12+24*i,12+24*row);
   icon(i,row==0?0xff123e3b:0xfffff3cd,row==0?0xffae4c32:0xffffb36b);
  }
  g.setTransform(base);g.translate(24,72);rnd.setSeed(192829);jade();
  g.setComposite(AlphaComposite.Clear);dot(0,0,9.1,0xffffffff);g.setComposite(AlphaComposite.SrcOver);
  g.setTransform(base);g.translate(78,72);icon(15,0xfffff5d3,0xffefbe7a);
  g.dispose();ImageIO.write(im,"png",new File(file));
 }
 public static void main(String[] args)throws Exception{
  paper(false,args[0]);paper(true,args[1]);ornaments(args[2]);
 }
}
