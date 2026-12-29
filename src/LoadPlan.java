package com.guigugame.modbridge;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.text.Normalizer;
import java.util.regex.Pattern;

// Rows keep the repository ID. Display names can change after a game launch.
final class LoadPlan {
    static final String FILE="load-order-v1.txt";
    static final class Row {
        final String id, name;
        final File directory;
        final int auto;
        final boolean locked;
        boolean framework;
        Row(Row source){
            directory=source.directory;id=source.id;name=source.name;auto=source.auto;locked=source.locked;framework=source.framework;
        }
        Row(String id,String name,File dir){
            directory=dir;this.id=id;this.name=name;
            String title=name.toLowerCase(Locale.ROOT);
            File dll=new File(dir,"payload/ModCode/dll");
            boolean library=new File(dll,"MOD_ModExt.dll").isFile() || new File(dll,"MOD_Tc85Yz.dll").isFile();
            if(id.equals("ebea1752ff7839999ec6f1f564dbcbd8733f90fdf161bd336a528bef75e8855e") ||
               new File(dll,"Fatury.dll").isFile() || title.equals("fatury") || title.startsWith("2814703549") || title.startsWith("3848586873"))auto=0;
            else if(id.equals("8e92fbb4f08faff0b3376e04f868291728fa00343501eb8dad0e85bfdb6866a1") ||
                    new File(dll,"MOD_B98Qea.dll").isFile() || title.startsWith("3793092786"))auto=1;
            else if(library || title.contains("framework") || title.contains("dàn khung") || title.contains("dankhung") || title.contains("框架"))auto=2;
            else if(id.equals("6082dfb3ef6e37a497369ccb8b608394eaca2a37334870d338f0d96bdc9c0afd") || title.startsWith("2931062538") || title.contains("tru tiên") || title.contains("tru_tien"))auto=4;
            else auto=3;
            locked=auto<2 || library;
            framework=auto<3;
        }
    }
    static List<String> read(File file)throws IOException{
        ArrayList<String> result=new ArrayList<>();HashSet<String> seen=new HashSet<>();
        if(!file.isFile() || file.length()>2048*67)return result;
        try(BufferedReader in=new BufferedReader(new InputStreamReader(new FileInputStream(file),StandardCharsets.US_ASCII))){
            String line;
            while((line=in.readLine())!=null){
                if(!line.matches("[FM] [0-9a-f]{64}") || !seen.add(line.substring(2)))return Collections.emptyList();
                result.add(line);
            }
        }
        return result;
    }
    static void write(File file,List<Row> rows)throws IOException{
        File dir=file.getParentFile();if(!dir.isDirectory()&&!dir.mkdirs()&&!dir.isDirectory())throw new IOException("folder");
        if(rows.size()>2048)throw new IOException("limit");
        StringBuilder b=new StringBuilder();HashSet<String> seen=new HashSet<>();
        for(Row r:rows){
            if(!r.id.matches("[0-9a-f]{64}") || !seen.add(r.id))throw new IOException("mod ID");
            b.append(r.framework?"F ":"M ").append(r.id).append((char)10);
        }
        File tmp=File.createTempFile("order-",".tmp",dir);
        try{
            try(FileOutputStream out=new FileOutputStream(tmp)){out.write(b.toString().getBytes(StandardCharsets.US_ASCII));out.getFD().sync();}
            if(!tmp.renameTo(file))throw new IOException("rename");
        }finally{if(tmp.exists())tmp.delete();}
    }
    static void sort(List<Row> rows,List<String> lines){
        final Map<String,Integer> rank=new HashMap<>();final Set<String> frameworks=new HashSet<>();
        for(String line:lines){String id=line.substring(2);rank.put(id,rank.size());if(line.startsWith("F"))frameworks.add(id);}
        for(Row r:rows)r.framework=r.locked || (rank.containsKey(r.id)?frameworks.contains(r.id):r.auto<3);
        Collections.sort(rows,new Comparator<Row>(){
            public int compare(Row a,Row b){
                if(a.framework!=b.framework)return a.framework?-1:1;
                Integer x=rank.get(a.id),y=rank.get(b.id);
                if(x!=null && y!=null)return x.compareTo(y);
                if(x!=null || y!=null){Row fresh=x==null?a:b;int side=fresh.auto==0?-1:1;return x==null?side:-side;}
                return a.auto!=b.auto?a.auto-b.auto:a.id.compareTo(b.id);
            }
        });
    }
    // The editor owns its draft. Closing the window never changes the saved rows.
    static final class Editor {
        final ArrayList<Row> rows=new ArrayList<>();
        final ArrayList<Integer> visible=new ArrayList<>();
        final HashMap<Row,String> keys=new HashMap<>();
        final ArrayDeque<State> history=new ArrayDeque<>();
        static final Pattern marks=Pattern.compile("\\p{M}+");
        static final Pattern separators=Pattern.compile("[^\\p{L}\\p{N}]+");
        static String fold(String value){
            String s=Normalizer.normalize(value.toLowerCase(Locale.ROOT),Normalizer.Form.NFD).replace('đ','d');
            return separators.matcher(marks.matcher(s).replaceAll("")).replaceAll(" ").trim();
        }
        Editor(List<Row> input){
            for(Row source:input){
                Row r=new Row(source);rows.add(r);keys.put(r,fold(r.name)+" "+r.id);
            }
            filter("",null);
        }
        void filter(String query,Row placing){
            visible.clear();query=query.trim();boolean byNumber=query.startsWith("#");
            String key=byNumber?query.substring(1).trim():fold(query);
            for(int i=0;i<rows.size();i++){
                Row r=rows.get(i);
                if(placing!=null && (r==placing || r.framework!=placing.framework))continue;
                if(key.isEmpty() || (byNumber?Integer.toString(i+1).equals(key):keys.get(r).contains(key)))visible.add(i);
            }
        }
        int split(){int i=0;while(i<rows.size() && rows.get(i).framework)i++;return i;}
        int first(Row r){return r.framework?0:split();}
        int last(Row r){return r.framework?split()-1:rows.size()-1;}
        static final class State {
            final ArrayList<Row> order;
            final BitSet frameworks=new BitSet();
            final Row focus;
            State(List<Row> rows,Row r){
                order=new ArrayList<>(rows);focus=r;
                for(int i=0;i<order.size();i++)if(order.get(i).framework)frameworks.set(i);
            }
        }
        void remember(Row r){
            if(history.size()==32)history.removeFirst();
            history.addLast(new State(rows,r));
        }
        Row undo(){
            if(history.isEmpty())return null;
            State state=history.removeLast();rows.clear();rows.addAll(state.order);
            for(int i=0;i<rows.size();i++)rows.get(i).framework=state.frameworks.get(i);
            return state.focus;
        }
        boolean place(Row row,int index){
            int from=rows.indexOf(row);
            if(from<0 || index<0 || index>=rows.size() || rows.get(index).framework!=row.framework)return false;
            if(from!=index){remember(row);rows.remove(from);rows.add(index,row);}
            return true;
        }
        boolean relative(Row row,Row anchor,boolean after){
            int from=rows.indexOf(row),to=rows.indexOf(anchor);
            if(row==anchor || from<0 || to<0 || anchor.framework!=row.framework)return false;
            return place(row,to-(from<to?1:0)+(after?1:0));
        }
        void regroup(Row r){if(!r.locked && rows.contains(r)){remember(r);toggle(rows,r);}}
        void reset(){remember(rows.get(0));sort(rows,Collections.<String>emptyList());}
    }
    static boolean move(List<Row> rows,int i,int delta){
        int j=i+delta;if(i<0||i>=rows.size()||j<0||j>=rows.size()||rows.get(i).framework!=rows.get(j).framework)return false;
        Collections.swap(rows,i,j);return true;
    }
    static void toggle(List<Row> rows,Row r){
        if(r.locked)return;
        rows.remove(r);r.framework=!r.framework;int i=0;
        while(i<rows.size() && rows.get(i).framework)i++;
        rows.add(i,r);
    }
}
