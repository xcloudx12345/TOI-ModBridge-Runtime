import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.util.Random;
import javax.imageio.ImageIO;
import java.io.*;
import static java.lang.Math.*;

// Original painting for the fan. All of this runs at packaging time.
class Pond {
 static final int S=4, W=212*S,H=424*S;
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
 static final double[] grid=new double[256*256];
 static double noise(double x,double y){int i=(int)floor(x),j=(int)floor(y);double u=x-i,v=y-j;u*=u*(3-2*u);v*=v*(3-2*v);int a=(i+256*j)&65535;return (grid[a]*(1-u)+grid[(a+1)&65535]*u)*(1-v)+(grid[(a+256)&65535]*(1-u)+grid[(a+257)&65535]*u)*v;}
 static int limit(double v){return (int)max(0,min(255,v));}
 static void texture(BufferedImage im){
  for(int i=0;i<grid.length;i++)grid[i]=rand()-.5;
  int[] src=im.getRGB(0,0,W,H,null,0,W);
  for(int y=0;y<H;y++)for(int x=0;x<W;x++){
   double a=noise(x*.017,y*.017),b=noise(y*.044,x*.044),c=noise(x*.26,y*.26);
   int u=(int)round(x+2.5*a+b+1.6*c),v=(int)round(y+1.7*b+noise(y*.23,x*.23)*1.9);
   int rgb=src[max(0,min(H-1,v))*W+max(0,min(W-1,u))];
   double n=a*9+b*8+c*9+rand()*9-4.5+noise(x*.081,y*.6)*6;
   double t=.04+.054*noise(x*.02,y*.02)+.09*c;
   int r=limit((rgb>>16&255)*(1-t)+249*t+n),g=limit((rgb>>8&255)*(1-t)+245*t+n),bl=limit((rgb&255)*(1-t)+226*t+n);
   im.setRGB(x,y,r<<16|g<<8|bl);
  }
 }
 public static void main(String[] args)throws Exception{
  BufferedImage im=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.scale(S,S);g.translate(0,212);
  g.setPaint(new GradientPaint(0,-144,new Color(0xfff6df),180,181,new Color(0xe5eee0)));g.fillRect(0,-212,212,424);
  mist(178,0,96,232,0xa484b9b0);mist(75,22,114,163,0xbbfff8e5);mist(76,-156,150,84,0x966ba19a);
  for(int i=0;i<140;i++)mist(rand()*212,rand()*424-212,rand()*46+5,rand()*14+3,rand()<.6?0x29fffbee:0x14649291);
  for(int i=0;i<370;i++){
   double x=rand()*220,y=rand()*424-212,l=rand()*38;
   line(rand()<.55?0x87fffeef:0x3267918d,rand()*.5,x,y,x+l*.6,y+.7,x+l*.8,y-1,x+l,y);
  }
  ripple(101,-60,44);ripple(150,48,65);ripple(76,112,36);ripple(174,-83,25);ripple(66,-5,58);
  line(0x996e8970,1,19,-208,57,-165,25,-139,104,-90);
  line(0xb858806c,1.1,70,-131,124,-128,161,-107,166,-60);
  line(0xb66c8e72,.85,9,207,66,158,55,131,158,89);
  line(0xbd3f6857,1.2,50,212,61,182,79,139,124,127);
  pad(19,-170,51,33,-34,0xff578579,0xffbac693);pad(85,-188,45,26,35,0xffa1b898,0xff63928a);
  pad(124,-129,27,17,-140,0xff95b69b,0xff5b9588);pad(18,-101,34,19,144,0xff799d89,0xffb7c690);
  pad(166,118,38,24,130,0xff98b9a3,0xff467e72);pad(33,181,57,36,160,0xff507f75,0xff9eb890);
  pad(97,173,45,21,-27,0xff528479,0xffbccba7);pad(1,140,35,18,38,0xff9cb790,0xff73917a);
  lotus(78,-119,1.19,9);lotus(113,146,.81,-17);
  petal(34,125,-28,17,31,true);petal(32,124,-9,12,25,false);
  line(0xc55b795b,1.1,33,125,46,141,35,146,31,162);
  for(int i=0;i<22;i++){
   double x=35+rand()*143,y=rand()*294-147;
   if(y<-76 || y>80 || x>160)petal(x,y,rand()*360,2+rand()*4,5+rand()*7,true);
  }
  koi(116,58,151,.91,false);koi(124,-64,-26,1.06,true);
  for(int i=0;i<60;i++){
   double x=rand()*205,y=rand()*400-200;
   if(x>90&&x<160&&abs(y)<69)continue;
   for(int j=0;j<4;j++)dot(x+rand()*7,y+rand()*4,.16+rand()*.67,rand()<.5?0xa1b49252:0x88fffce0);
  }
  g.dispose();texture(im);ImageIO.write(im,"jpeg",new File(args[0]));
 }
}
