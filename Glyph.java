package vn.lily.dialogue;
import java.text.Normalizer;
import java.util.*;
final class Glyph {
 // Seven rows of five-bit pixels, one cell per character.
 static final String chars="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
 static final String[] masks=("""
 0e11111f111111 1e11111e11111e 0f10101010100f 1e11111111111e 1f10101e10101f 1f10101e101010 0f10101311110f 1111111f111111 0e04040404040e 0702020212120c 11121418141211 1010101010101f 111b1515111111 11191513111111 0e11111111110e 1e11111e101010 0e11111115120d 1e11111e141211 0f10100e01011e 1f040404040404 1111111111110e 111111110a0a04 1111111515150a 11110a040a1111 11110a04040404 1f01020408101f
 00000e010f110f 10101e1111111e 00000f1010100f 01010f1111110f 00000e111f100f 0609081c080808 00000f11110f01 10101e11111111 04000c0404040e 02000602020212 10101214181412 0c04040404040e 00001a15151515 00001e11111111 00000e1111110e 00001e11111e10 00000f11110f01 00001619101010 00000f100e011e 08081c08080906 0000111111110f 00001111110a04 0000111115150a 0000110a040a11 00001111110f01 00001f0204081f
 0e11131519110e 040c040404040e 0e11010204081f 1e01010601011e 02060a121f0202 1f101e0101011e 0e10101e11110e 1f010204080808 0e11110e11110e 0e11110f01010e
 """).trim().split("\\s+");
 static final String alphabet=chars+"àáảãạăằắẳẵặâầấẩẫậèéẻẽẹêềếểễệìíỉĩịòóỏõọôồốổỗộơờớởỡợùúủũụưừứửữựỳýỷỹỵđÀÁẢÃẠĂẰẮẲẴẶÂẦẤẨẪẬÈÉẺẼẸÊỀẾỂỄỆÌÍỈĨỊÒÓỎÕỌÔỒỐỔỖỘƠỜỚỞỠỢÙÚỦŨỤƯỪỨỬỮỰỲÝỶỸỴĐ.,!?:;…·-+/()[]'’“”%&=<>";
 static final Map<Character,int[]> map=new LinkedHashMap<>();
 static {for(char c:alphabet.toCharArray())map.put(c,make(c));}
 static int[] make(char c){
  String s=Normalizer.normalize(""+c,Normalizer.Form.NFD);
  char b=s.charAt(0);if(b=='Đ')b='D';if(b=='đ')b='d';
  int i=chars.indexOf(b);
  String hex=i>=0?masks[i]:switch(c){
   case '.'->"00000000000004";case ','->"00000000000404";case '!'->"04040404040004";
   case ':'->"00000400000400";case ';'->"00000400000404";case '…'->"00000000000015";
   case '·'->"00000004000000";case '-'->"0000000e000000";case '+'->"0000040e040000";
   case '/'->"01010204081010";case '('->"02040808080402";case ')'->"08040202020408";
   case '['->"0e08080808080e";case ']'->"0e02020202020e";case '\'','’'->"04040800000000";
   case '“','”'->"0a0a0000000000";case '%'->"19190204081313";case '&'->"0c12140815120d";
   case '='->"00001f001f0000";case '<'->"00020408040200";case '>'->"00080402040800";
   default->"0e110102040004";
  };
  int[] a=new int[12];for(int r=0;r<7;r++)a[4+r]=Integer.parseInt(hex.substring(2*r,2*r+2),16)<<1;
  if(c=='Đ')a[7]|=56;if(c=='đ')a[5]|=14;
  if("gypqj,".indexOf(c)>=0)a[11]=switch(c){case 'g','y'->28;case 'p'->32;case 'q'->2;case 'j'->12;default->16;};
  if(s.length()>1){
   if(b=='i')a[4]=0;
   boolean low=Character.isLowerCase(b);
   int h=low?5:3;
   if(s.indexOf(0x31b)>=0){a[h]=1;a[h+1]|=3;}
   if(s.indexOf(0x302)>=0){a[h-1]=8;a[h]=20;h-=2;}
   if(s.indexOf(0x306)>=0){a[h-1]=20;a[h]=8;h-=2;}
   if(s.indexOf(0x323)>=0)a[11]=8;
   if(s.indexOf(0x301)>=0){a[h-1]=4;a[h]=8;}
   if(s.indexOf(0x300)>=0){a[h-1]=16;a[h]=8;}
   if(s.indexOf(0x309)>=0){a[h-1]=12;a[h]=4;}
   if(s.indexOf(0x303)>=0){a[h-1]=18;a[h]=44;}
  }
  int all=0;for(int n:a)all|=n;int shift=Integer.numberOfTrailingZeros(all);
  for(int r=0;r<12;r++)a[r]>>=shift;
  return a;
 }
 static int width(char c){if(c==' ')return 3;int bits=0;for(int n:map.getOrDefault(c,map.get('?')))bits|=n;return 33-Integer.numberOfLeadingZeros(bits);}
}