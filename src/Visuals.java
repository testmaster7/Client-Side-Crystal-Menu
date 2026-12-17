package dev.testmaster7.crystals;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;

/** Only the renderer receives previews. Nothing is added to the level's entity manager. */
public final class Visuals {
 public static Settings config=Settings.load();
 private record Preview(EndCrystal model,long start){}
 private static final Map<BlockPos,Preview> pending=new LinkedHashMap<>();
 private static final Map<EndCrystal,Integer> phase=new WeakHashMap<>();
 private static final Map<EndCrystal,Long> hidden=new WeakHashMap<>();
 private static final Set<Object> tinted=Collections.newSetFromMap(new WeakHashMap<>());
 private static Rollbacks uses=new Rollbacks();
 private static ClientLevel world;
 private static long lastSwing=-10000;
 private static long now(){return System.nanoTime()/1000000L;}
 public static void sync(){
  ClientLevel next=Minecraft.getInstance().level;
  if(world!=next){
   world=next; pending.clear(); phase.clear(); hidden.clear(); tinted.clear();
   uses=new Rollbacks();lastSwing=now()-1000;
  }
 }
 public static void before(LocalPlayer p,InteractionHand hand){
  sync();
  ItemStack s=p.getItemInHand(hand);
  if(config.bounce && (s.is(Items.END_CRYSTAL)||s.getItem() instanceof BlockItem))
   uses.use(hand==InteractionHand.OFF_HAND?45:36+p.getInventory().SELECTED,s.getItem(),s.getCount(),now());
 }
 public static int pop(int normal,ClientboundContainerSetSlotPacket pkt){
  ItemStack s=pkt.getItem();
  return config.bounce && uses.match(pkt.getSlot(),s.getItem(),s.getCount(),now())?0:normal;
 }
 public static void placed(BlockHitResult hit){
  if(world==null)return;
  BlockPos base=hit.getBlockPos(),pos=base.above();
  var b=world.getBlockState(base);
  if(!(b.is(Blocks.OBSIDIAN)||b.is(Blocks.BEDROCK))||!world.isEmptyBlock(pos))return;
  lastSwing=now();
  if(!config.instant || pending.containsKey(pos) || pending.size()>=16)return;
  EndCrystal model=new EndCrystal(world,pos.getX()+0.5,pos.getY(),pos.getZ()+0.5);
  model.setShowBottom(false);
  model.setOldPosAndRot();
  pending.put(pos,new Preview(model,lastSwing));
 }
 public static void attacked(Entity entity){
  sync();
  if(entity instanceof EndCrystal crystal){
   lastSwing=now();
   if(config.optimizer)hidden.put(crystal,lastSwing);
  }
 }
 public static float swing(Object entity,float original){
  long elapsed=now()-lastSwing;
  return config.swing && entity==Minecraft.getInstance().player && elapsed>=0 && elapsed<260 ?
    Math.min(1f,(elapsed+35)/295f):original;
 }
 public static Iterable<Entity> render(Iterable<Entity> original){
  sync();
  long t=now();
  if(!config.instant)pending.clear();
  if(!config.optimizer)hidden.clear();
  if(!hidden.isEmpty())hidden.entrySet().removeIf(e->e.getKey().isRemoved()||t-e.getValue()>=config.timeout);
  if(!pending.isEmpty())pending.values().removeIf(p->t-p.start>=config.timeout);
  if(pending.isEmpty() && hidden.isEmpty())return original;
  // Resolve confirmations before appending predictions, even for several placements per frame.
  List<Entity> visible=new ArrayList<>();
  for(Entity e:original){
   if(e instanceof EndCrystal c){
    if(hidden.containsKey(c))continue;
    Preview p=pending.remove(c.blockPosition());
    if(p!=null && config.seamless)phase.put(c,p.model.time-c.time);
   }
   visible.add(e);
  }
  for(Preview p:pending.values()){
   int ticks=(int)((t-p.start)/50);
   p.model.time+=ticks-p.model.tickCount;
   p.model.tickCount=ticks;
   visible.add(p.model);
  }
  return visible;
 }
 public static int age(EndCrystal c){return c.time+(config.seamless?phase.getOrDefault(c,0):0);}
 public static boolean fake(EndCrystal c){
  Preview p=pending.get(c.blockPosition());return p!=null && p.model==c;
 }
 public static void mark(Object state,EndCrystal c){
  if(config.tint && fake(c)) tinted.add(state);else tinted.remove(state);
 }
 public static int color(Object state){
  return config.tint && (state instanceof EndCrystal c?fake(c):tinted.contains(state)) ? 0xff000000|config.rgb : -1;
 }
}
