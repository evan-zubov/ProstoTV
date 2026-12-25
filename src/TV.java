package local.prostotv;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.util.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.datasource.*;
import androidx.media3.exoplayer.*;
import androidx.media3.exoplayer.source.*;
import java.util.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;

public class TV extends Activity {
 static final String TAG="ProstoTV";
 static final String[] names={"Первый канал","Россия 1","Матч ТВ","НТВ","Пятый канал","Россия Культура","Россия 24","Карусель","ОТР","ТВ Центр","РЕН ТВ","Спас","СТС","Домашний","ТВ-3","Пятница!","Звезда","Мир","ТНТ","МУЗ-ТВ"};
 static final String[] codes="1TVSD RUSSIA1 MATCHTV NTV 5TV RUSSIAK RUSSIA24 KARUSEL OTR TVC RENTV SPAS STS DOMASHNIY TV3 PYATNIZZA ZVEZDA MIR TNT MUZTV".split(" ");
 static final String[] kinds={"Новости и развлечения","Новости и сериалы","Спорт","Новости и сериалы","Сериалы и новости","Искусство и история","Новости","Детские передачи","Общественное телевидение","Новости и кино","Кино и передачи","Культура и общество","Кино и развлечения","Сериалы","Кино и сериалы","Путешествия и шоу","История и новости","Новости и кино","Юмор и сериалы","Музыка"};
 String url(){
  String alt=null;
  if(ch==1||ch==5||ch==6)alt="https://live.smotrim.ru/vgtrk/0/"+(ch==1?"russia1":ch==5?"kultura":"russia24")+"-hd/index.m3u8";
  if(ch==3)alt="https://cdn-dvr.ntv.ru/ntv0_hd/index.m3u8";
  if(ch==11)alt="https://tvspas.mediacdn.ru/cdn/spas/playlist.m3u8";
  return alt!=null&&tries%2==0?alt:"https://zabava-htlive.cdn.ngenix.net/hls/CH_"+codes[ch]+"/variant.m3u8";
 }
 static class Show {int channel;long start,end;String title;}
 List<Show> guide=Collections.emptyList();
 Handler h=new Handler(Looper.getMainLooper());
 int ch,tries; boolean running,ready;
 ExoPlayer player; SurfaceView video; FrameLayout root;
 Panel panel; TextView status; SharedPreferences prefs;
 Runnable hide=()->{panel.animate().alpha(0).setDuration(200).start(); Log.i(TAG,"hide");};
 Runnable timeout=()->retry("timeout");
 Runnable tune=this::play;
 void read(InputStream is)throws IOException{
  List<Show> shows=new ArrayList<>();
  try(DataInputStream d=new DataInputStream(new BufferedInputStream(is))){
   int id;while((id=d.read())!=-1){
    Show s=new Show();s.channel=id;s.start=d.readLong();s.end=d.readLong();s.title=d.readUTF();shows.add(s);
   }
  }
  h.post(()->{guide=shows;panel.invalidate();Log.i(TAG,"guide "+shows.size());});
 }
 static boolean updating;
 void schedule(){
  File dir=getFilesDir(), cache=new File(dir,"guide-epgx");
  new Thread(()->{
   try{read(getAssets().open("guide.bin"));if(cache.exists())read(new FileInputStream(cache));}catch(Exception e){Log.w(TAG,"read",e);}
   synchronized(TV.class){if(updating||System.currentTimeMillis()-cache.lastModified()<21600000)return;updating=true;}
   try{
    File tmp=new File(dir,"guide.new");
    URLConnection c=new URL("https://doas.top/epg.xml.gz").openConnection();
    c.setConnectTimeout(8000);c.setReadTimeout(15000);
    try(InputStream is=c.getInputStream()){Guide.filter(is,tmp);}
    if(tmp.renameTo(cache)){read(new FileInputStream(cache));Log.i(TAG,"updated");}
   }catch(Exception e){Log.w(TAG,"update "+e);}
   finally{synchronized(TV.class){updating=false;}}
  },"XMLTV").start();
 }
 Runnable refresh=new Runnable(){public void run(){schedule();h.postDelayed(this,3600000);}};
 final SimpleDateFormat clock=new SimpleDateFormat("HH:mm",Locale.ROOT);
 String time(long sec){return clock.format(new Date(sec*1000));}
 class Panel extends View{
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  Typeface bold=Typeface.create("sans-serif-medium",0);
  Panel(){super(TV.this);}
  void txt(Canvas c,String s,float x,float y,float size,int color,float max){
   p.setTextSize(size);p.setColor(color);p.setTypeface(bold);
   if(p.measureText(s)>max)s=s.substring(0,p.breakText(s,true,max-size,null))+"…";
   c.drawText(s,x,y,p);
  }
  protected void onDraw(Canvas c){
   float k=getWidth()/1280f; c.scale(k,k);c.translate(0,getHeight()/k-244);
   p.setShader(new LinearGradient(0,0,0,244,0x00040b17,0xe6030812,Shader.TileMode.CLAMP));c.drawRect(0,0,1280,244,p);p.setShader(null);
   p.setColor(0xf2121c2a);c.drawRoundRect(52,54,1228,214,21,21,p);
   int mint=0xff62eed4, pale=0xffb6c4d6;
   p.setColor(mint);c.drawRoundRect(80,82,184,186,18,18,p);
   txt(c,String.format(Locale.ROOT,"%02d",ch+1),100,152,55,0xff09212b,80);
   long now=System.currentTimeMillis()/1000; Show cur=null,next=null;
   for(Show s:guide)if(s.channel==ch){
    if(s.start<=now&&now<s.end)cur=s;
    if(s.start>now&&(next==null||s.start<next.start))next=s;
   }
   txt(c,names[ch],216,100,26,mint,760);
   txt(c,time(now),1116,100,26,Color.WHITE,95);
   txt(c,cur==null?kinds[ch]:time(cur.start)+" – "+time(cur.end)+"    "+cur.title,216,139,28,Color.WHITE,972);
   p.setColor(0xff3a495c);c.drawRoundRect(216,153,1196,157,2,2,p);
   if(cur!=null){p.setColor(mint);c.drawRoundRect(216,153,216+980f*(now-cur.start)/(cur.end-cur.start),157,2,2,p);}
   txt(c,next==null?"Прямой эфир": "Далее   "+time(next.start)+"    "+next.title,216,187,20,pale,976);
  }
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  getWindow().getDecorView().setSystemUiVisibility(5894);
  prefs=getPreferences(0);ch=prefs.getInt("last",0);
  root=new FrameLayout(this);root.setBackgroundColor(0xff060d18);
  video=new SurfaceView(this);root.addView(video,new FrameLayout.LayoutParams(-1,-1,17));
  status=new TextView(this);status.setTextSize(20);status.setTextColor(0xffcae3e7);status.setGravity(17);
  root.addView(status,new FrameLayout.LayoutParams(-1,-2,17));
  panel=new Panel();root.addView(panel);setContentView(root);
  root.setOnClickListener(v->info());
 }
 void info(){
  panel.animate().cancel();panel.setAlpha(1);panel.invalidate();h.removeCallbacks(hide);h.postDelayed(hide,4000);
  Log.i(TAG,"panel "+(ch+1));
 }
 void select(int delta){
  ch=Math.floorMod(ch+delta,20);tries=0;
  prefs.edit().putInt("last",ch).apply();
  clear();status.setText("Подключаем эфир…");info();h.postDelayed(tune,140);
 }
 void clear(){
  h.removeCallbacks(tune);h.removeCallbacks(timeout);ready=false;
  ExoPlayer old=player;player=null;if(old!=null)old.release();
 }
 void retry(String cause){
  if(!running||player==null)return;
  Log.w(TAG,"retry "+(ch+1)+" "+cause);
  clear();tries++;
  status.setText(tries==1?"Переподключаемся…":"Эфир недоступен. Повторяем подключение…\n←  Выберите другой канал  →");
  h.postDelayed(tune,tries==1?300:Math.min(15000,2000*tries));
 }
 void play(){
  if(!running)return;
  DefaultHttpDataSource.Factory http=new DefaultHttpDataSource.Factory().setUserAgent("ProstoTV/1.0 AndroidTV").setConnectTimeoutMs(5000).setReadTimeoutMs(6500);
  ExoPlayer ex=new ExoPlayer.Builder(this).setBandwidthMeter(new androidx.media3.exoplayer.upstream.DefaultBandwidthMeter.Builder(this).setInitialBitrateEstimate(8500000L).build()).setMediaSourceFactory(new DefaultMediaSourceFactory(this).setDataSourceFactory(http))
   .setLoadControl(new DefaultLoadControl.Builder().setBufferDurationsMs(5000,20000,800,1500).build()).build();
  player=ex;
  ex.setAudioAttributes(AudioAttributes.DEFAULT,true);
  ex.setVideoSurfaceView(video);
  ex.addListener(new Player.Listener(){
   public void onVideoSizeChanged(VideoSize s){
    if(player!=ex||s.height==0)return;
    float ratio=s.width*s.pixelWidthHeightRatio/s.height;
    int w=root.getWidth(),h=root.getHeight();if(w*h==0)return;
    video.setLayoutParams(new FrameLayout.LayoutParams(Math.min(w,Math.round(h*ratio)),Math.min(h,Math.round(w/ratio)),17));
   }
   public void onRenderedFirstFrame(){
    if(player!=ex)return;
    h.removeCallbacks(timeout);status.setText("");if(!ready){ready=true;info();}
    Log.i(TAG,"FRAME "+(ch+1)+" "+ex.getVideoSize().width+" audio="+(ex.getAudioFormat()!=null)+" "+UriHost());
   }
   public void onPlaybackStateChanged(int state){
    if(player!=ex)return;
    if(state==Player.STATE_READY){if(ready)h.removeCallbacks(timeout);status.setText("");}
    if(state==Player.STATE_BUFFERING){h.removeCallbacks(timeout);h.postDelayed(timeout,12000);}
    if(state==Player.STATE_ENDED)h.post(()->{if(player==ex)retry("ended");});
   }
   public void onPlayerError(PlaybackException e){
    h.post(()->{if(player==ex)retry(e.getErrorCodeName()+" "+e.getCause());});
   }
  });
  Log.i(TAG,"tune "+(ch+1)+" "+UriHost());
  ex.setMediaItem(MediaItem.fromUri(url()));ex.prepare();ex.play();h.postDelayed(timeout,12000);
 }
 String UriHost(){return android.net.Uri.parse(url()).getHost();}
 protected void onResume(){super.onResume();running=true;h.post(refresh);select(0);}
 protected void onPause(){running=false;clear();h.removeCallbacksAndMessages(null);super.onPause();}
 public boolean dispatchKeyEvent(KeyEvent e){
  int k=e.getKeyCode();
  if(k==21||k==22||k==166||k==167||k==23||k==66||k==96){
   if(e.getAction()==0&&e.getRepeatCount()==0&&running){
    if(k==21||k==167)select(-1);else if(k==22||k==166)select(1);else info();
   }
   return true;
  }
  if(k==4){if(e.getAction()==1)finish();return true;}
  return super.dispatchKeyEvent(e);
 }
}


