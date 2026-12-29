package ink.jade;

// A page owns its indices independently of display size. Drawing and hit testing
// use the same local coordinates, mirrored horizontally at the right edge.
final class FanLayout {
    static final int OUT=-1,MANAGE=-2,NEXT=-3,INNER=5,OUTER=10,LIMIT=INNER+OUTER;
    final int page,pages,first,count,inner,outer;
    final float sign,split,extent,hub,vertical;
    final float controlX,controlY;
    final float[] outerRibs;
    float x,y,r,unit;
    FanLayout(boolean right,int size,int requested){
        sign=right?-1:1;
        pages=Math.max(1,(size+LIMIT-1)/LIMIT);
        page=Math.min(Math.max(0,requested),pages-1);
        first=page*LIMIT;count=Math.min(LIMIT,size-first);
        inner=Math.min(count,INNER);outer=count-inner;
        hub=outer>0?64:70;split=outer>0?138:160;extent=outer>0?212:160;
        // Pull both controls together on a narrow last page.
        controlX=pages==1?42:inner<=2?44:34;
        controlY=pages==1?0:inner<=2?20:29;
        outerRibs=new float[outer];
        // Project each outer leaf onto the open root. Keep a gap beside each
        // main rib when the outer and inner sweeps are not yet aligned.
        for(int i=0;i<outer;i++){
            float a=angle(inner+i),half=step(0)*.5f;
            float middle=Math.round(a/step(0))*step(0);
            float limit=half-7f;
            outerRibs[i]=middle+Math.max(-limit,Math.min(limit,a-middle));
        }
        // A partially populated outer ring can be wider than the inner ring
        // without reaching its top. Reserve only the arc actually drawn.
        vertical=outer==0 ? Math.max(hub,arcHeight(0)) : Math.max(split,arcHeight(inner));
    }
    float arcHeight(int i){return high(i)*(float)Math.sin(Math.toRadians(-start(i)));}
    boolean fit(float density,float left,float top,float right,float bottom,float anchorY){
        float width=right-left,height=bottom-top;
        if(width<=0 || height<=0)return false;
        float inset=Math.min(10*density,Math.min(width,height)*.08f);
        float offset=Math.min(24*density,width/2);
        float scale=Math.min(density,Math.min((height*.5f-inset)/vertical,(width-offset-inset)/extent));
        float radius=extent*scale,dy=vertical*scale;
        float cx=sign>0?left+offset:right-offset;
        float cy=Math.max(top+inset+dy,Math.min(bottom-inset-dy,anchorY));
        if(cx==x && cy==y && radius==r)return false;
        x=cx;y=cy;r=radius;unit=scale;
        return true;
    }
    float low(int i){return i<inner?hub:split;}
    float high(int i){return i<inner?split:extent;}
    float middle(int i){return .5f*(low(i)+high(i));}
    // Leave a comfortable first outer button, then open the arc progressively.
    // Its sectors always share the available sweep equally.
    float step(int i){
        if(i<inner)return 176f/INNER;
        float sweep=36f+(176f-36f)*(outer-1)/(OUTER-1);
        return sweep/outer;
    }
    float start(int i){return -.5f*(i<inner?inner:outer)*step(i);}
    float angle(int i){return start(i)+((i<inner?i:i-inner)+.5f)*step(i);}
    float mainRib(int i){return start(0)+i*step(0);}
    int hit(float px,float py){
        if(unit<=0)return OUT;
        double dx=(px-x)*sign,dy=py-y,d=Math.hypot(dx,dy)/unit;
        if(dx<0 || d<26 || d>extent)return OUT;
        if(d<hub){
            double u=dx/unit-controlX,v=dy/unit;
            if(Math.hypot(u,v-controlY)<=19)return MANAGE;
            if(pages>1 && Math.hypot(u,v+controlY)<=19)return NEXT;
            return OUT;
        }
        int base=d<split || outer==0?0:inner;
        double a=Math.toDegrees(Math.atan2(dy,dx));
        float firstAngle=start(base);
        if(a<firstAngle || a>=-firstAngle)return OUT;
        int slot=(int)((a-firstAngle)/step(base));
        return slot<(base==0?inner:outer)?base+slot:OUT;
    }
}
