package vn.lily.dialogue;
import java.io.*;
import java.nio.file.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.*;
public class Build {
 static File root=new File("cloud/plugins/ItemsAdder/contents/lilydialogue/resourcepack/assets/lilydialogue");
 static Map<String,BufferedImage> sprites=new LinkedHashMap<>();
 static Map<String,Integer> offsets=new LinkedHashMap<>();
 static final int G=0xffe4a641,L=0xffffde86,D=0xff422d23,N=0xf5192032,K=0xff090d19;
 static BufferedImage make(int w,int h){return new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);}
 static void rect(BufferedImage a,int x,int y,int w,int h,int rgb){
  for(int i=x;i<x+w;i++)for(int j=y;j<y+h;j++)a.setRGB(i,j,rgb);
 }
 static void frame(String id,int x,int y,int w,int h){
  BufferedImage a=make(w,h);
  for(int i=0;i<w;i++)for(int j=0;j<h;j++){
   int dx=Math.min(i,w-1-i),dy=Math.min(j,h-1-j),m=Math.min(dx,dy);
   int depth=Math.min(m,dx+dy-3);if(depth<0)continue;
   int col=depth==0?K:depth==1?(j<3?L:G):depth==2?D:N;
   if(dx<=4&&dy<=4&&dx+dy>=4)col=dx+dy==6?L:(dx==dy?G:D);
   a.setRGB(i,j,col);
  }
  if(id.equals("frame")){
   rect(a,8,39,w-16,1,0xffa87d43);
   for(int px:new int[]{59,138}){rect(a,px-1,47,3,1,L);rect(a,px,46,1,3,L);}
  }
  sprites.put(id,a);offsets.put(id,y);
 }
 static void icon(String id,int y,int width,String...rows){
  var a=make(width,rows.length);
  for(int i=0;i<rows.length;i++)for(int n=0;n<rows[i].length();n++){
   int col=switch(rows[i].charAt(n)){case 'g'->G;case 'y'->L;case 'k'->K;case 'w'->0xfff4e6c5;case 's'->0xff81796c;case 'd'->0xff363640;default->0;};
   if(col!=0)a.setRGB(n,i,col);
  }
  sprites.put(id,a);offsets.put(id,y);
 }
 static void write(String path,String text)throws Exception{Files.writeString(new File(root,path).toPath(),text);}
 static void png(String id,BufferedImage a)throws Exception{ImageIO.write(a,"png",new File(root,"textures/gui/"+id+".png"));}
 static String bitmap(String id,int h,String chars){
  return "{\"type\":\"bitmap\",\"file\":\"lilydialogue:gui/"+id+".png\",\"height\":"+h+",\"ascent\":"+h+",\"chars\":["+chars+"]}";
 }
 public static void main(String[] args)throws Exception{
  new File(root,"font").mkdirs();new File(root,"textures/gui").mkdirs();
  frame("frame",0,-46,204,57);frame("name",7,-58,128,15);
  icon("wheat",-56,9,".......gy","....g.gy.","....gy..g","..g.g.gy.","..gy.g...","g..gg....",".gg.gy...","..g...g..",".g.......","g........");
  icon("pointer",-74,8,"....y...","....gy..","yyyyygy.","gggggggg","....ggg.","....gg..","....g...");
  icon("wheel",-5,14,".kkkkkk....g..","kwwggwwk..gyg.","kwwggwwk.ggygg","kwwggwwk...g..","kwwkkwwk...g..","kwwwwwwk......","kwwwwwwk...g..","kwwwwwwk...g..","kwwwwwwk.ggygg",".kssss k..gyg.",".kkkkkk....g..");
  icon("right",-5,10,"..kkkkkk..",".kwwkgggk.","kwwwkggggk","kwwwkggggk","kkkkkkkkkk","kwwwwwwwwk","kwwwwwwwwk","kwwwwwwwwk",".kwwwwwwk.","..kssssk..","...kkkk...");
  icon("shift",-5,13,".kkkkkkkkkkk.","ksssssssssssk","ksddddyddddsk","ksdddyyydddsk","ksddygdgyddsk","ksdyggdggydsk","ksdddgdgdddsk","ksdddgggdddsk","ksdddddddddsk","ksssssssssssk",".kkkkkkkkkkk.");
  for(int i=1;i<=4;i++)frame("reply"+i,19,-66-12*i,183,6+12*i);
  for(int i=1;i<=3;i++){sprites.put("pointer"+i,sprites.get("pointer"));offsets.put("pointer"+i,-74-12*i);}
  StringJoiner ui=new StringJoiner(",\n");int k=0;
  for(String id:sprites.keySet()){
   var a=sprites.get(id);int asc=7-offsets.get(id);int h=Math.max(asc,a.getHeight());
   BufferedImage padded=make(a.getWidth(),h);padded.getGraphics().drawImage(a,0,0,null);png(id,padded);
   ui.add(bitmap(id,h,"\""+(char)(0xe000+k++)+"\"").replace("\"ascent\":"+h,"\"ascent\":"+asc));
  }
  StringJoiner space=new StringJoiner(",");
  for(int i=-256;i<=256;i++)space.add("\""+(char)(0xe200+i)+"\":"+i);
  ui.add("{\"type\":\"space\",\"advances\":{"+space+"}}");
  write("font/ui.json","{\"providers\":["+ui+"]}");
  for(int row=0;row<Panel.ROW.length;row++){
   int h=7-Panel.ROW[row],cols=32;
   String chars=Glyph.alphabet;
   while(chars.length()%cols!=0)chars+="\0";
   var atlas=make(7*cols,h*(chars.length()/cols));StringJoiner lines=new StringJoiner(",");
   for(int i=0;i<chars.length();i++){
    if(i%cols==0)lines.add("\""+chars.substring(i,i+cols).replace("\0","\\u0000")+"\"");
    char c=chars.charAt(i);if(c==0)continue;int[] mask=Glyph.map.get(c);
    int w=Glyph.width(c)-1;
    for(int r=0;r<12;r++)for(int x=0;x<w;x++)if((mask[r]&(1<<(w-x-1)))!=0)atlas.setRGB(7*(i%cols)+x,h*(i/cols)+r,0xffffffff);
   }
   png("r"+row,atlas);write("font/r"+row+".json","{\"providers\":[{\"type\":\"space\",\"advances\":{\" \":3}},"+bitmap("r"+row,h,lines.toString())+"]}");
  }
  var preview=make(224,133);
  rect(preview,0,0,224,133,0xff504236);
  var ink=new Panel.Ink(){
   public void sprite(String id,int x,int y,int w){preview.getGraphics().drawImage(sprites.get(id),10+x,118+y,null);}
   public void text(int row,int x,String label,int color){
    for(char c:label.toCharArray()){
     int w=Glyph.width(c)-1;
     if(c!=' '){var mask=Glyph.map.get(c);
     for(int r=0;r<12;r++)for(int i=0;i<w;i++)if((mask[r]&(1<<(w-1-i)))!=0)preview.setRGB(10+x+i,118+Panel.ROW[row]+r,0xff000000|color);}
     x+=w+1;
    }
   }
  };
  Panel.render(ink,"Bren · Kỵ sĩ làng",Panel.wrap("Cậu đã thử đủ ba món rồi. Trong ba món, cậu thích món nào nhất?",186),List.of("Tôi thích cảm giác vung kiếm.","Cung vừa tay tôi nhất.","Tôi thích ma thuật.","Tôi vẫn chưa biết nữa."),1,false,false);
  var scaled=make(896,532);scaled.getGraphics().drawImage(preview,0,0,896,532,null);ImageIO.write(scaled,"png",new File("preview.png"));
 }
}