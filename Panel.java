package vn.lily.dialogue;
import java.util.*;
import java.text.Normalizer;
import java.util.function.*;
final class Panel {
 static final int W=204;
 static final int[] ROW={-57,-44,-32,-20,-5,-77,-89,-101,-113};
 static final int[] FOOT={0,1,2};
 static final int GOLD=0xffcf50, WHITE=0xfff6e4;
 static String clean(String s){return Normalizer.normalize(s,Normalizer.Form.NFC).replaceAll("§.","").replaceAll("\\s+"," ").trim();}
 static int width(String s){int w=0;for(char c:s.toCharArray())w+=Glyph.width(c);return w;}
 static List<String> wrap(String raw,int limit){
  var lines=new ArrayList<String>();String row="";
  for(String word:clean(raw).split(" ")){
   if(!row.isEmpty()&&width(row+" "+word)>limit){lines.add(row);row="";}
   if(!row.isEmpty())row+=" ";
   for(char c:word.toCharArray()){
    if(width(row)+Glyph.width(c)>limit){lines.add(row);row="";}
    row+=c;
   }
  }
  if(!row.isEmpty()||lines.isEmpty())lines.add(row);
  return lines;
 }
 interface Ink { void sprite(String id,int x,int y,int width);void text(int row,int x,String label,int color); }
 static void render(Ink g,String name,List<String> body,List<String> opts,int selected,boolean typing,boolean more){
  g.sprite("frame",0,-46,W);
  g.sprite("name",7,-58,128);
  g.sprite("wheat",11,-56,9);
  g.text(0,23,name,GOLD);
  for(int n=0;n<body.size();n++)g.text(n+1,9,body.get(n),WHITE);
  if(!typing&&!more&&!opts.isEmpty()){
   List<List<String>> rows=new ArrayList<>();int first=selected,count=0;
   for(int i=0;i<opts.size();i++)rows.add(wrap((i+1)+". "+opts.get(i),163));
   count=rows.get(first).size();
   while(first>0&&count+rows.get(first-1).size()<=4)count+=rows.get(--first).size();
   int end=selected+1;while(end<opts.size()&&count+rows.get(end).size()<=4)count+=rows.get(end++).size();
   count=Math.min(count,4);
   int y=-60-count*12-6;
   g.sprite("reply"+count,19,y,183);
   int k=count-1;
   for(int i=first;i<end;i++){
    if(i==selected)g.sprite("pointer",23,ROW[5+k]+3,8);
    for(String line:rows.get(i)){
     if(k<0)break;
     g.text(5+k--,33,line,i==selected?GOLD:WHITE);
    }
   }
  }
  boolean choose=!typing&&!more&&!opts.isEmpty();
  if(choose){g.sprite("wheel",12,-5,14);g.text(4,29,"Chọn",WHITE);}
  g.sprite("right",choose?70:22,-5,10);
  g.text(4,choose?84:36,typing?"Hiện toàn bộ":more?"Tiếp tục":choose?"Xác nhận":"Đóng",WHITE);
  g.sprite("shift",151,-5,13);g.text(4,168,"Thoát",WHITE);
 }
}