package vn.lily.dialogue;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.command.*;
import org.bukkit.inventory.EquipmentSlot;
import org.betonquest.betonquest.BetonQuest;
import org.betonquest.betonquest.conversation.*;
import org.betonquest.betonquest.kernel.registry.feature.ConversationIORegistry;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
public final class LilyDialogue extends JavaPlugin implements Listener {
 final Map<UUID,Talk> active=new ConcurrentHashMap<>();
 record Focus(Location loc,long when){}
 final Map<UUID,Focus> focus=new ConcurrentHashMap<>();
 @EventHandler(priority=EventPriority.LOWEST) public void npc(de.oliver.fancynpcs.api.events.NpcInteractEvent e){
  Player p=e.getPlayer();Talk t=find(p);
  if(t!=null){
   e.setCancelled(true);
   if(e.getInteractionType().name().equals("RIGHT_CLICK"))main(()->{if(find(p)==t)t.click();});
  }else{
   Location l=e.getNpc().getData().getLocation();
   if(l!=null)focus.put(p.getUniqueId(),new Focus(l.clone(),System.nanoTime()));
  }
 }
 final Set<UUID> packed=ConcurrentHashMap.newKeySet(),chat=ConcurrentHashMap.newKeySet();
 boolean requirePack;
 long tick;
 static String plain(Component c){return c==null?"":Panel.clean(PlainTextComponentSerializer.plainText().serialize(c));}
 public void onEnable(){
  saveDefaultConfig();requirePack=getConfig().getBoolean("require-pack",true);
  var registry=BetonQuest.getInstance().getComponentLoader().get(ConversationIORegistry.class);
  registry.register("lily",(conv,profile)->{
   Player p=profile.getPlayer();UUID u=p.getUniqueId();
   if(chat.contains(u)||(requirePack&&!packed.contains(u)))return registry.getFactory("tellraw").parse(conv,profile);
   return new Talk(conv,p);
  });
  getServer().getPluginManager().registerEvents(this,this);
  Bukkit.getScheduler().runTaskTimer(this,()->{
   tick++;
   for(Talk t:List.copyOf(active.values()))try{t.update();}catch(Exception e){getLogger().log(java.util.logging.Level.WARNING,"Dialogue",e);t.stop();}
  },1,1);
  getLogger().info("ConversationIO lily registered: "+registry.keySet());
 }
 public void onDisable(){for(Talk t:List.copyOf(active.values()))t.stop();}
 void main(Runnable f){if(Bukkit.isPrimaryThread())f.run();else if(isEnabled())Bukkit.getScheduler().runTask(this,f);}
 @EventHandler public void pack(PlayerResourcePackStatusEvent e){
  UUID u=e.getPlayer().getUniqueId();
  if(e.getStatus().name().equals("SUCCESSFULLY_LOADED"))packed.add(u);
  else if(Set.of("DECLINED","FAILED_DOWNLOAD","FAILED_RELOAD","DISCARDED").contains(e.getStatus().name()))packed.remove(u);
 }
 Talk find(Player p){return active.get(p.getUniqueId());}
 @EventHandler public void quit(PlayerQuitEvent e){Player p=e.getPlayer();focus.remove(p.getUniqueId());packed.remove(p.getUniqueId());chat.remove(p.getUniqueId());if(find(p)!=null)find(p).stop();}
 @EventHandler public void world(PlayerChangedWorldEvent e){if(find(e.getPlayer())!=null)find(e.getPlayer()).stop();}
 @EventHandler(priority=EventPriority.LOWEST) public void held(PlayerItemHeldEvent e){
  Talk t=find(e.getPlayer());if(t==null)return;e.setCancelled(true);
  int delta=Math.floorMod(e.getNewSlot()-e.getPreviousSlot(),9);
  if(delta!=0&&t.ready()&&!t.options.isEmpty()){
   t.selected=Math.floorMod(t.selected+(delta<=4?1:-1),t.options.size());t.dirty=true;
   t.p.playSound(t.p.getLocation(),Sound.UI_BUTTON_CLICK,.22f,1.6f);
  }
 }
 @EventHandler(priority=EventPriority.LOWEST) public void interact(PlayerInteractEvent e){
  Talk t=find(e.getPlayer());if(t==null)return;
  e.setCancelled(true);if(e.getHand()==EquipmentSlot.HAND&&e.getAction().isRightClick())t.click();
 }
 @EventHandler(priority=EventPriority.LOWEST) public void entity(PlayerInteractEntityEvent e){
  Talk t=find(e.getPlayer());if(t!=null){e.setCancelled(true);if(e.getHand()==EquipmentSlot.HAND)t.click();}
 }
 @EventHandler(priority=EventPriority.LOWEST) public void sneak(PlayerToggleSneakEvent e){
  Talk t=find(e.getPlayer());if(t!=null&&e.isSneaking())t.stop();
 }
 @EventHandler public void block(BlockBreakEvent e){if(find(e.getPlayer())!=null)e.setCancelled(true);}
 @EventHandler public void damage(EntityDamageByEntityEvent e){if(e.getDamager() instanceof Player p&&find(p)!=null)e.setCancelled(true);}
 @EventHandler public void swap(PlayerSwapHandItemsEvent e){if(find(e.getPlayer())!=null)e.setCancelled(true);}
 public boolean onCommand(CommandSender s,Command cmd,String label,String[] a){
  String op=a.length==0?"status":a[0];
  if(op.equals("reload")&&s.hasPermission("lilydialogue.admin")){reloadConfig();requirePack=getConfig().getBoolean("require-pack",true);s.sendMessage("Đã nạp LilyDialogue.");return true;}
  if(!(s instanceof Player p))return true;
  UUID u=p.getUniqueId();
  if(op.equals("stop")){if(find(p)!=null)find(p).stop();return true;}
  if(op.equals("chat")){chat.add(u);if(find(p)!=null)find(p).stop();}
  if(op.equals("hud"))chat.remove(u);
  if(op.equals("preview")&&p.hasPermission("lilydialogue.admin")&&find(p)==null){
   Talk t=new Talk(null,p);t.begin();
   t.show("Bren","Cậu đã thử đủ ba món rồi. Trong ba món, cậu thích món nào nhất?",List.of("Tôi thích cảm giác vung kiếm.","Cung vừa tay tôi nhất.","Tôi thích ma thuật.","Tôi vẫn chưa biết nữa."));return true;
  }
  p.sendMessage("LilyDialogue • "+(chat.contains(u)||requirePack&&!packed.contains(u)?"Chat":"HUD")+" • Pack "+packed.contains(u));return true;
 }
 static class Canvas implements Panel.Ink {
  Component out=Component.empty();int pos;
  void put(String font,String s,int color){out=out.append(Component.text(s,TextColor.color(color)).font(Key.key("lilydialogue",font)));}
  void move(int x){if(pos!=x)put("ui",""+(char)(0xe100+x-pos+256),0xffffff);pos=x;}
  public void sprite(String id,int x,int y,int w){
   if(id.equals("pointer")&&y< -74)id+=((-74-y)/12);move(x);put("ui",""+(char)(0xe000+List.of("frame","name","wheat","pointer","wheel","right","shift","reply1","reply2","reply3","reply4","pointer1","pointer2","pointer3").indexOf(id)),0xffffff);pos+=w+1;
  }
  public void text(int row,int x,String label,int color){
   move(x);StringBuilder b=new StringBuilder();
   for(char c:label.toCharArray())b.append(c==' '||Glyph.map.containsKey(c)?c:'?');
   put("r"+row,b.toString(),color);pos+=Panel.width(b.toString());
  }
  Component finish(){move(Panel.W);return out;}
 }
 class Talk implements ConversationIO {
  final Conversation conv;final Player p;
  String who="",speech="";final List<String> buffer=new ArrayList<>();
  List<String> options=List.of(),lines=List.of();
  int selected,page,shown,total,turn;float yaw,pitch,targetYaw,targetPitch;
  long next,accept,lastSpeak,lastDraw;boolean dirty,waiting=true,closed;
  Component cached;String name;Runnable ending;
  Talk(Conversation c,Player p){this.conv=c;this.p=p;}
  public void begin(){main(()->{
   if(closed||!p.isOnline())return;
   Talk old=find(p);if(old!=null&&old!=this)old.stop();
   active.put(p.getUniqueId(),this);accept=tick+5;
   if(conv!=null&&getConfig().getBoolean("camera",true)){
    Focus f=focus.remove(p.getUniqueId());
    Location l=f!=null&&System.nanoTime()-f.when()<2000000000L?f.loc():conv.getCenter(),eye=p.getEyeLocation();
    if(l!=null&&eye.getWorld()==l.getWorld()&&eye.distanceSquared(l)<144){
     var dir=l.clone().add(0,1.55,0).subtract(eye).toVector();
     if(dir.lengthSquared()>.16&&dir.getX()*dir.getX()+dir.getZ()*dir.getZ()>.06){
      yaw=eye.getYaw();pitch=eye.getPitch();eye.setDirection(dir);
      targetYaw=yaw+Location.normalizeYaw(eye.getYaw()-yaw);targetPitch=eye.getPitch();turn=8;
     }
    }
   }
  });}
  public synchronized void setNpcResponse(Component n,Component text){who=plain(n);speech=plain(text);buffer.clear();}
  public synchronized void addPlayerOption(Component s,ConfigurationSection props){buffer.add(plain(s));}
  public synchronized void display(){String n=who,msg=speech;var opts=List.copyOf(buffer);main(()->show(n,msg,opts));}
  public synchronized void clear(){buffer.clear();main(()->{waiting=true;cached=null;});}
  public void end(Runnable after){main(()->{
   if(!closed&&!waiting&&options.isEmpty()&&total>0&&p.isOnline()){ending=after;return;}
   close();after.run();
  });}
  void close(){
   closed=true;
   if(active.remove(p.getUniqueId(),this)&&p.isOnline())p.sendActionBar(Component.empty());
  }
  void stop(){
   if(closed)return;
   close();if(ending!=null){Runnable r=ending;ending=null;r.run();}
   else if(conv!=null&&conv.isActive())conv.endConversation();
  }
  void show(String n,String msg,List<String> opts){
   if(closed)return;if(find(p)!=this)begin();
   who=n;String role=getConfig().getString("roles."+n,"");
   name=role.isBlank()?n:n+" · "+role;
   if(Panel.width(name)>107)name=Panel.wrap(n,107).getFirst();
   options=opts;lines=Panel.wrap(msg,186);page=0;selected=0;lastSpeak=-100;startPage();
  }
  void startPage(){
   shown=0;total=0;for(int i=page;i<Math.min(lines.size(),page+3);i++)total+=lines.get(i).length();
   dirty=true;waiting=false;next=tick;accept=Math.max(accept,tick+3);
  }
  boolean more(){return page+3<lines.size();}
  boolean ready(){return !waiting&&shown>=total&&!more();}
  void click(){
   if(waiting||tick<accept||closed)return;accept=tick+5;
   if(shown<total){shown=total;dirty=true;return;}
   if(more()){page+=3;startPage();return;}
   if(options.isEmpty()||conv==null){stop();return;}
   waiting=true;cached=null;int index=selected+1;
   Bukkit.getScheduler().runTask(LilyDialogue.this,()->{if(!closed&&find(p)==this&&conv.isActive())conv.passPlayerAnswer(index);});
  }
  void update(){
   if(!p.isOnline()||p.isDead()){stop();return;}
   if(turn>0){float v=(9-turn--)/8f;v=v*v*(3-2*v);Location eye=p.getEyeLocation();eye.setYaw(yaw+(targetYaw-yaw)*v);eye.setPitch(pitch+(targetPitch-pitch)*v);p.lookAt(eye.add(eye.getDirection().multiply(5)),io.papermc.paper.entity.LookAnchor.EYES);}
   if(waiting)return;
   if(shown<total&&tick>=next){
    int step=Math.max(1,Math.min(5,getConfig().getInt("characters-per-tick",2)));
    shown=Math.min(total,shown+step);dirty=true;next=tick+1;
    if(tick-lastSpeak>=Math.max(6,getConfig().getInt("voice-interval",16))){
     lastSpeak=tick;p.playSound(p.getLocation(),Sound.ENTITY_VILLAGER_AMBIENT,(float)getConfig().getDouble("volume",.6),(float)getConfig().getDouble("pitch."+who,1));
    }
   }
   if(dirty){
    Canvas c=new Canvas();List<String> body=new ArrayList<>();int left=shown;
    for(int i=page;i<Math.min(page+3,lines.size());i++){
     String l=lines.get(i);int n=Math.min(left,l.length());body.add(l.substring(0,n));left-=n;
    }
    Panel.render(c,name,body,options,selected,shown<total,more());cached=c.finish();
   }
   if(cached!=null&&(dirty||tick-lastDraw>=16)){p.sendActionBar(cached);lastDraw=tick;dirty=false;}
  }
 }
}