package com.guigugame.modbridge;

// One controller per list. Each callback restores the entire collapsed header.
final class Disclosure<T> {
    private T current;
    private Runnable collapse;
    T current(){return current;}
    boolean toggle(T next,Runnable close){
        boolean opening=current!=next;
        clear();
        if(opening){current=next;collapse=close;}
        return opening;
    }
    void clear(){
        Runnable previous=collapse;
        current=null;collapse=null;
        if(previous!=null)previous.run();
    }
    static int[] fit(int w,int h,int available,int screenHeight,int cap){
        if(w<=0 || h<=0 || available<=0 || screenHeight<=0 || cap<=0)return null;
        int limit=Math.max(1,Math.min(cap,Math.round(screenHeight*.42f)));
        double scale=Math.min((double)available/w,(double)limit/h);
        return new int[]{Math.max(1,(int)Math.round(w*scale)),Math.max(1,(int)Math.round(h*scale))};
    }
}
