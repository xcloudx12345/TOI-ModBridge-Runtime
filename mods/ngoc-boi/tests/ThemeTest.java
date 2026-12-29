package ink.jade;
class ThemeTest {
 public static void main(String[] args){
  for(boolean ink:new boolean[]{true,false})for(int h=0;h<24;h++){
   assert Theme.dark(0,ink,h)==ink;
   assert Theme.dark(1,ink,h)==(h<6||h>=18);
   assert !Theme.dark(2,ink,h) && Theme.dark(3,ink,h);
   assert Theme.dark(Theme.valid(-1),ink,h)==ink && Theme.valid(4)==0;
  }
  String[] ids={"cmp","wardrobe","tts","keys","editor"};
  for(int i=0;i<5;i++)assert Theme.symbol(ids[i])==i;
  assert Theme.symbol("voice")==Theme.symbol("tts");
  for(int i=0;i<5000;i++){int id=Theme.symbol("pick."+i);assert id>=5&&id<15;}
  System.out.println("Theme OK: 4 modes x 24 hours x 2 Ink palettes, fallback, 5 adapters and 5000 custom IDs");
 }
}
