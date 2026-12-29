package ink.jade;

final class Theme {
    static final int INK=0, CLOCK=1, DAY=2, NIGHT=3;
    static final String[] labels={"Theo Ink","Theo giờ","Sáng","Tối"};
    static int valid(int mode){return mode>=INK && mode<=NIGHT?mode:INK;}
    static boolean dark(int mode,boolean inkDark,int hour){
        switch(mode){
            case CLOCK:return hour<6 || hour>=18;
            case DAY:return false;
            case NIGHT:return true;
            default:return inkDark;
        }
    }
    static int symbol(String id){
        switch(id){
            case "cmp":return 0;
            case "wardrobe":return 1;
            case "voice":case "tts":return 2;
            case "keys":return 3;
            case "editor":return 4;
            default:return 5+Math.floorMod(id.hashCode(),10);
        }
    }
}
