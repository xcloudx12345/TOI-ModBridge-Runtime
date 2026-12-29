package com.guigugame.modbridge;
public final class InkHeaderTest {
    public static void main(String[] args) {
        int cases=0;
        for(float density:new float[]{1,1.5f,2,2.625f,3,4}){
            for(int dp:new int[]{190,270,305,340,362,396,550,790,1230}){
                int width=Math.round(dp*density);
                for(int heightDp:new int[]{94,132,166,202,244}){
                    int height=Math.round(heightDp*density);
                    InkPanel.SkyLayout scene=new InkPanel.SkyLayout(width,height);
                    int size=Math.max(Math.round(48*density),Math.round(scene.w*240f/1440));
                    int x=scene.buttonLeft(size),y=scene.buttonTop(size);
                    assert x>=0 && x+size<=width && y>=0 && y+size<=height;
                    int left=(width-scene.w)/2,top=(height-scene.h)/2;
                    assert x<=left+scene.w*907f/1440 && x+size>=left+scene.w*1133f/1440;
                    assert y<=top+scene.h*77f/704 && y+size>=top+scene.h*303f/704;
                    InkPanel.SkyLayout bird=new InkPanel.SkyLayout(width,height,true);
                    size=Math.max(Math.round(48*density),Math.round(bird.w*296f/1440));
                    x=bird.buttonLeft(size);y=bird.buttonTop(size);
                    assert x>=0 && x+size<=width && y>=0 && y+size<=height;
                    assert x<=left+bird.w*878f/1440 && x+size>=left+bird.w*1160f/1440;
                    assert y<=top+bird.h*163f/704 && y+size>=top+bird.h*445f/704;
                    cases+=2;
                }
            }
        }
        System.out.println("PASS Ink sun/moon touch bounds: "+cases+" layouts");
    }
}
