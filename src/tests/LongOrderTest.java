package com.guigugame.modbridge;
import java.io.File;
import java.util.*;
import com.guigugame.modbridge.LoadPlan.Row;
import com.guigugame.modbridge.LoadPlan.Editor;
class LongOrderTest {
    public static void main(String[] args)throws Exception {
        ArrayList<Row> base=new ArrayList<>();
        for(int i=0;i<2048;i++)base.add(new Row(String.format(Locale.ROOT,"%064x",i),
            i==0?"Fatury":i==1?"3793092786_M":i==2047?"Trọng Sinh · Tru_Tiên":i==1499?"Đường 仙剑":"Gói "+i,null));
        Editor d=new Editor(base);Row f=d.rows.get(0),end=d.rows.get(2047),anchor=d.rows.get(1499);
        d.filter("tru tien",null);assert d.visible.equals(Arrays.asList(2047));
        d.filter("#1500",end);assert d.visible.equals(Arrays.asList(1499));
        d.filter("duong 仙剑",end);assert d.visible.equals(Arrays.asList(1499));
        d.filter("#1",end);assert d.visible.isEmpty();d.filter("#2048",end);assert d.visible.isEmpty();
        d.filter("",end);assert d.visible.size()==2045 && d.visible.get(0)==2;
        assert d.first(end)==2 && d.last(end)==2047 && d.first(f)==0 && d.last(f)==1;
        assert !d.place(end,1) && !d.place(end,2048) && !d.place(f,-1) && !d.relative(end,f,true);
        assert d.place(end,2);assert d.rows.get(2)==end && base.get(2047).id.equals(end.id);
        assert d.relative(end,anchor,false);assert d.rows.indexOf(end)+1==d.rows.indexOf(anchor);
        assert d.relative(end,anchor,true);assert d.rows.indexOf(anchor)+1==d.rows.indexOf(end);
        assert d.place(end,2047);assert d.relative(end,anchor,true);assert d.rows.indexOf(anchor)+1==d.rows.indexOf(end);
        assert d.relative(end,anchor,false);assert d.rows.indexOf(end)+1==d.rows.indexOf(anchor);
        d.regroup(f);assert f.framework;d.regroup(end);assert end.framework && d.split()==3 && !base.get(2047).framework;
        d.reset();assert !end.framework;d.undo();assert end.framework;d.undo();assert !end.framework;
        for(int i=0;i<45;i++)assert d.place(end,i+2);
        assert d.history.size()==32;assert d.undo()==end && d.rows.indexOf(end)==45;
        File dest=new File("long-test/plan");LoadPlan.write(dest,d.rows);List<String> saved=LoadPlan.read(dest);
        assert saved.size()==2048;LoadPlan.sort(base,saved);
        for(int i=0;i<base.size();i++)assert base.get(i).id.equals(d.rows.get(i).id);
        System.out.println("PASS 2048 rows, accented search, absolute ranks, placement both ways, group locks, draft isolation, undo and persistence");
    }
}
