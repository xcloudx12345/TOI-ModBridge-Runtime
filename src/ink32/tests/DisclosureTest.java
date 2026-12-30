package com.guigugame.modbridge;
import java.util.Random;
class DisclosureTest {
    public static void main(String[] args){
        Disclosure<Object> state=new Disclosure<>();
        Object[] ids=new Object[2048];
        boolean[] open=new boolean[ids.length];
        for(int i=0;i<ids.length;i++)ids[i]=new Object();
        Random rng=new Random(32);
        int last=-1;
        for(int step=0;step<10000;step++){
            final int i=last>=0 && step%5==0?last:rng.nextInt(ids.length);
            boolean show=state.toggle(ids[i],()->{assert open[i];open[i]=false;});
            assert show==(last!=i);
            open[i]=show;
            last=show?i:-1;
            if(step%19==0){state.clear();last=-1;}
            assert state.current()==(last<0?null:ids[last]);
            for(int j=0;j<open.length;j++)assert open[j]==(last==j);
        }
        int total=0;
        for(int w:new int[]{1,48,200,512,1024,4096})for(int h:new int[]{1,150,512,1920,4096})
        for(int width:new int[]{144,232,350,684,1180})for(int screen:new int[]{300,400,640,1280,2160}){
            int[] b=Disclosure.fit(w,h,width,screen,300);
            assert b[0]>0 && b[0]<=width && b[1]>0 && b[1]<=Math.min(300,Math.round(screen*.42f));
            assert Math.abs(b[0]*h-b[1]*w)<=Math.max(w,h);total++;
        }
        assert Disclosure.fit(0,80,240,480,300)==null;
        assert Disclosure.fit(100,80,0,480,300)==null;
        System.out.println("PASS 10000 disclosure transitions, 2048 rows and "+total+" cover layouts");
    }
}
