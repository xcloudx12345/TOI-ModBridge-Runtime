import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.geom.*;
import java.io.File;
import javax.imageio.ImageIO;
class Cover {
 static Graphics2D g;
 static void color(int rgb){g.setColor(new Color(rgb));}
 static void width(float n){g.setStroke(new BasicStroke(n,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));}
 static void title(String text,Font font,int y,int rgb){color(rgb);g.setFont(font);g.drawString(text,(640-g.getFontMetrics().stringWidth(text))/2,y);}
 public static void main(String[] args)throws Exception{
  BufferedImage im=new BufferedImage(640,640,BufferedImage.TYPE_INT_RGB);g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  BufferedImage painting=ImageIO.read(new File(args[1]));
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.drawImage(painting,0,-318,640,1280,null);
  g.setPaint(new GradientPaint(0,444,new Color(0xfff7e1,true),0,604,new Color(0xf6fff6e4,true)));g.fillRect(0,444,640,196);
  color(0x557e71);width(3);g.drawRoundRect(12,12,616,616,16,16);width(1);color(0xffe8b4);g.drawRoundRect(17,17,606,606,11,11);
  g.translate(49,55);g.scale(4,4);
  Ellipse2D ring=new Ellipse2D.Double(8.8,8.8,30.4,30.4);
  width(13.5f);color(0x365951);g.draw(ring);
  g.setPaint(new LinearGradientPaint(8,6,39,43,new float[]{0,.25f,.5f,.75f,1},new Color[]{new Color(0xf4fff1),new Color(0xbde4ce),new Color(0x82bfab),new Color(0x477e73),new Color(0x94c6ac)}));
  width(11.7f);g.draw(ring);color(0xffedbf);width(.8f);g.draw(new Ellipse2D.Double(3.3,3.3,41.4,41.4));
  width(.9f);g.draw(new Ellipse2D.Double(14.1,14.1,19.8,19.8));
  width(1.35f);color(0xeaffeb);g.draw(new Arc2D.Double(5.5,5.5,37,37,-202,-49,Arc2D.OPEN));
  color(0x9ce6ce);g.draw(new Arc2D.Double(12,12,24,24,-43,-60,Arc2D.OPEN));
  for(int i=0;i<2;i++){
    g.rotate(Math.PI,24,24);Path2D cut=new Path2D.Float();cut.moveTo(19,9.5);cut.lineTo(24,6.3);cut.lineTo(29,9.5);
    width(1.8f);color(0x4e7464);g.draw(cut);width(.9f);color(0xffedbf);g.draw(cut);g.fill(new Ellipse2D.Double(22.85,9.05,2.3,2.3));
  }
  g.setTransform(new AffineTransform());
  title("Ngọc Bội",new Font("DejaVu Serif",1,72),546,0x23483f);
  title("S O N G   N G Ư    ·    H Ồ   S E N",new Font("DejaVu Sans",1,19),589,0x8e5037);
  g.dispose();ImageIO.write(im,"png",new File(args[0]));
 }
}
