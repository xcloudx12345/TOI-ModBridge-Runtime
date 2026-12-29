package ink.jade;
class LayoutTest {
    static void check(FanLayout f,float d,float l,float t,float r,float b){
        float margin=Math.min(d*10,Math.min(r-l,b-t)*.08f)-.001f;
        assert f.y-f.vertical*f.unit>=t+margin && f.y+f.vertical*f.unit<=b-margin;
        assert f.x>=l && f.x<=r && f.x+f.sign*f.r>=l+margin && f.x+f.sign*f.r<=r-margin;
        assert f.hit(f.x,f.y)==FanLayout.OUT;
        assert f.hit(f.x-f.sign*48*f.unit,f.y)==FanLayout.OUT;
        float cx=f.x+f.sign*f.controlX*f.unit;
        assert f.hit(cx,f.y+f.controlY*f.unit)==FanLayout.MANAGE;
        if(f.pages>1)assert f.hit(cx,f.y-f.controlY*f.unit)==FanLayout.NEXT;
        assert f.hit(f.x+f.sign*8*f.unit,f.y+48*f.unit)==FanLayout.OUT;
        assert f.hit(f.x+f.sign*8*f.unit,f.y-48*f.unit)==FanLayout.OUT;
        assert Math.abs(f.mainRib(0)-f.start(0))<.001f;
        assert Math.abs(f.mainRib(f.inner)+f.start(0))<.001f;
        assert f.outerRibs.length==f.outer;
        for(int j=0;j<f.outer;j++){
            float a=f.outerRibs[j];
            assert Math.abs(a+f.outerRibs[f.outer-1-j])<.001f;
            assert Math.abs(a)<-f.start(f.inner);
            if(j>0)assert a-f.outerRibs[j-1]>=10;
            for(int k=0;k<=f.inner;k++)assert Math.abs(a-f.mainRib(k))>6.99f;
        }
        assert f.hit(f.x+f.sign*(f.extent+1)*f.unit,f.y)==FanLayout.OUT;
        for(int i=0;i<f.count;i++){
            if(i!=0 && i!=5)assert Math.abs(f.angle(i)-f.angle(i-1)-f.step(i))<.001f;
            for(int a=-1;a<=1;a++){
                double rad=Math.toRadians(f.angle(i)+a*f.step(i)*.47);
                double dx=f.sign*Math.cos(rad),dy=Math.sin(rad);
                for(int j=0;j<3;j++){
                    float radius=j==0?f.low(i)+1:j==1?f.middle(i):f.high(i)-1;
                    float x=f.x+radius*f.unit*(float)dx,y=f.y+radius*f.unit*(float)dy;
                    assert x>=l && x<=r && y>=t && y<=b && f.hit(x,y)==i;
                }
            }
        }
    }
    public static void main(String[] args){
        float previous=0;
        for(int n=1;n<=FanLayout.LIMIT;n++){
            FanLayout f=new FanLayout(false,n,0);
            assert Math.abs(-2*f.start(0)-176f*f.inner/FanLayout.INNER)<.001f;
            if(f.outer>0){
                float sweep=-2*f.start(f.inner);
                assert sweep>previous && sweep<=176.001f;
                previous=sweep;
                for(int i=f.inner;i<f.count;i++)assert Math.abs(f.step(i)*f.outer-sweep)<.001f;
                assert (Math.abs(sweep-176)<.001f)==(n==FanLayout.LIMIT);
                f.fit(1,0,0,500,500,250);
                if(n<FanLayout.LIMIT){
                    double gap=Math.toRadians(sweep/2+1);
                    assert f.hit(f.x+175*(float)Math.cos(gap),f.y+175*(float)Math.sin(gap))==FanLayout.OUT;
                }
            }
        }
        int tests=0;
        for(int h:new int[]{160,210,250,280,320,360,480,720})for(float d:new float[]{1,1.5f,2.75f,4})
        for(boolean right:new boolean[]{false,true})for(float y:new float[]{-100,h/2,h+100})for(int n=1;n<=64;n++){
            int seen=0;
            for(int page=0;;page++){
                FanLayout f=new FanLayout(right,n,page);
                assert f.pages==(n+14)/15 && f.page==page && f.first==seen;
                assert f.count==Math.min(n-seen,15) && f.inner==Math.min(n-seen,5) && f.outer==Math.max(0,f.count-5);
                assert f.fit(d,0,0,600*d,h*d,y*d);check(f,d,0,0,600*d,h*d);
                assert !f.fit(d,0,0,0,0,0);
                assert f.fit(d,18*d,37*d,185*d,(h-12)*d,y*d);check(f,d,18*d,37*d,185*d,(h-12)*d);
                assert !f.fit(d,18*d,37*d,185*d,(h-12)*d,y*d);
                seen+=f.count;
                if(page+1==f.pages)break;
            }
            assert seen==n && new FanLayout(right,n,999).page==(n-1)/15;tests++;
        }
        System.out.println("Fan OK: "+tests+" configurations, two viewports each, equal sectors, 5+10, page boundaries and hit regions");
    }
}
