package local.prostotv;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.time.*;
import java.time.format.*;
public class Guide {
 static final String[] ids="pervy rossia1 match-tv ntv 5kanal-ru kultura rossia-24 karusel otr tvcentr rentv spas sts domashny tv3-ru piatnica zvezda mir tnt muztv".split(" ");
 static final DateTimeFormatter fmt=DateTimeFormatter.ofPattern("yyyyMMddHHmmss xx",Locale.ROOT);
 static long epoch(String line,String key){
  int i=line.indexOf(key+"=\"")+key.length()+2;
  return OffsetDateTime.parse(line.substring(i,i+20),fmt).toEpochSecond();
 }
 static int filter(InputStream raw,File out)throws Exception{
  long now=System.currentTimeMillis()/1000;
  int count=0; Set<Integer> found=new HashSet<>();
  try(BufferedReader in=new BufferedReader(new InputStreamReader(new GZIPInputStream(raw,65536),"UTF-8"),65536);
      DataOutputStream d=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(out)))){
   int idx=-1; long start=0,end=0; String s;
   while((s=in.readLine())!=null){
    if(s.startsWith("<programme ")){
     idx=-1; int q=s.indexOf("channel=\"")+9;
     if(q<9)continue;
     String id=s.substring(q,s.indexOf('"',q));
     for(int j=0;j<20;j++)if(ids[j].equals(id)){idx=j;break;}
     if(idx>=0){start=epoch(s,"start");end=epoch(s,"stop");if(end<now-3600||start>now+4*86400)idx=-1;}
    }if(idx>=0&&s.contains("<title")&&s.contains("</title>")){
     String t=s.substring(s.indexOf('>',s.indexOf("<title"))+1,s.indexOf("</title>")).replace("&quot;","\"").replace("&amp;","&").replace("&apos;","'").replace("&lt;","<").replace("&gt;",">");
     d.writeByte(idx);d.writeLong(start);d.writeLong(end);d.writeUTF(t);
     if(start<=now&&end>now)found.add(idx);
     idx=-1;count++;
    }
   }
  }
  if(found.size()<15)throw new IOException("No current data: "+found.size());
  return count;
 }
 public static void main(String[] args)throws Exception{
 System.out.println(filter(new FileInputStream(args[0]),new File(args[1])));
 }
}

