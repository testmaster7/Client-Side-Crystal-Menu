package dev.testmaster7.crystals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GRAPHICS;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.*;
import net.minecraft.network.chat.Component;
import java.util.function.*;

final class Options extends Screen {
 private final Screen parent;
 private Settings c=Settings.load();
 private int page,x,y,w;
 private String status="";
 private static final String[] tabs={"General","Motion","Color"};
 Options(Screen parent){super(Component.literal("Client Side Crystal Menu"));this.parent=parent;}
 private Button button(int x,int y,int w,Component label,Runnable run){
  return addRenderableWidget(Button.builder(label,b->run.run()).bounds(x,y,w,20).build());
 }
 private Component label(String name,boolean on){
  return Component.literal(name+"   ").append(Component.literal(on?"ON":"OFF").withColor(on?0xd6b5ff:0xaaaaaa));
 }
 private void toggle(int row,String name,BooleanSupplier read,Consumer<Boolean> set,String tip){
  var b=Button.builder(label(name,read.getAsBoolean()),btn->{
   set.accept(!read.getAsBoolean());btn.setMessage(label(name,read.getAsBoolean()));
  }).bounds(x,y+row*22,w,20).build();
  b.setTooltip(Tooltip.create(Component.literal(tip)));addRenderableWidget(b);
 }
 private void slider(int row,String name,int lo,int hi,int step,int initial,String suffix,IntConsumer set){
  addRenderableWidget(new AbstractSliderButton(x,y+row*22,w,20,Component.literal(name+"  "+initial+suffix),(initial-lo)/(double)(hi-lo)){
   int number(){return lo+step*(int)Math.round(value*(hi-lo)/step);}
   protected void updateMessage(){setMessage(Component.literal(name+"  "+number()+suffix));}
   protected void applyValue(){set.accept(number());}
  });
 }
 protected void init(){
  w=Math.min(344,width-24);x=(width-w)/2;y=height/2-66;
  for(int i=0;i<3;i++){
   int tab=i;
   button(x+i*(w/3),y-25,w/3-1,Component.literal(tabs[i]).withColor(i==page?0xe0c0ff:0xffffff),()->{page=tab;rebuildWidgets();});
  }
  if(page==0){
   toggle(0,"Instant",()->c.instant,v->c.instant=v,"Show a visual crystal immediately after a successful local placement.");
   toggle(1,"Seamless",()->c.seamless,v->c.seamless=v,"Keep the preview's animation phase when the server crystal arrives.");
   toggle(2,"Instant Arm Swing",()->c.swing,v->c.swing=v,"Start the local swing animation immediately on crystal use or attack.");
   toggle(3,"Color Fake Crystal",()->c.tint,v->c.tint=v,"Tint unconfirmed crystals only. Choose the tint under Color.");
   toggle(4,"No Bounce",()->c.bounce,v->c.bounce=v,"Suppress hotbar pop when a recently used block or crystal stack returns to its previous count.");
   toggle(5,"Crystal Optimizer",()->c.optimizer,v->c.optimizer=v,"Briefly hide a crystal you attack. Its hitbox stays active. Check server rules first.");
  }else if(page==1){
   slider(0,"Spinning Speed",0,200,5,c.spin,"%",v->c.spin=v);
   slider(1,"Bobbing Speed",0,200,5,c.bob,"%",v->c.bob=v);
   slider(2,"Preview Timeout",100,1000,25,c.timeout," ms",v->c.timeout=v);
   button(x,y+77,w/2-1,Component.literal("Slow & Instant"),()->{c.instant=c.seamless=true;c.spin=c.bob=50;rebuildWidgets();});
   button(x+w/2+1,y+77,w/2-1,Component.literal("Vanilla Speed"),()->{c.spin=c.bob=100;rebuildWidgets();});
  }else{
   toggle(0,"Color Fake Crystal",()->c.tint,v->c.tint=v,"Only previews receive this tint.");
   for(int i=0;i<3;i++){
    int shift=16-i*8;
    slider(i+1,new String[]{"Red","Green","Blue"}[i],0,255,1,c.rgb>>shift&255,"",v->c.rgb=(c.rgb&~(255<<shift))|(v<<shift));
   }
  }
  int third=w/3;
  button(x,y+148,third-1,Component.literal("Reset"),()->{c=new Settings();rebuildWidgets();});
  button(x+third,y+148,third-1,Component.literal("Cancel"),this::onClose);
  button(x+third*2,y+148,w-third*2,Component.literal("Save").withColor(0xdbc2ff),()->{
   if(c.save()){Visuals.config=c;onClose();}else status="Could not write configuration";
  });
 }
 public void onClose(){Minecraft.getInstance().GUIsetScreen(parent);}
 public void RENDER(GRAPHICS g ARGS){
  super.RENDER(g PASS);
  g.CENTER(font,title,width/2,y-40,0xffe1cdff);
  if(page==1)g.CENTER(font,"100% = vanilla  /  0% = still",width/2,y+110,0xffdfd0ff);
  if(page==2){
   g.fill(x,y+93,x+w,y+103,0xff000000|c.rgb);
   g.CENTER(font,String.format("#%06X",c.rgb),width/2,y+110,0xffffffff);
  }
  if(!status.isEmpty())g.CENTER(font,status,width/2,y+134,0xffff8888);
 }
}
