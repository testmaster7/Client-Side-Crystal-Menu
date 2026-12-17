package dev.testmaster7.crystals;
import java.nio.file.*;
import java.io.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
public final class Settings {
 public boolean instant=true,seamless=true,swing=false,tint=false,bounce=true,optimizer=false;
 public int rgb=0xff6677,spin=50,bob=50,timeout=350;
 public static int limit(int v,int min,int max){return Math.clamp(v,min,max);}
 static Path file(){return FabricLoader.getInstance().getConfigDir().resolve("client-side-crystal-menu.properties");}
 static Settings load(){
  Settings c=new Settings();
  if(Files.exists(file()))try(var in=Files.newInputStream(file())){
   Properties p=new Properties();p.load(in);
   for(var f:Settings.class.getFields()){
    String v=p.getProperty(f.getName());
    if(v==null) continue;
    if(f.getType()==boolean.class) f.setBoolean(c,Boolean.parseBoolean(v));
    else try{f.setInt(c,Integer.parseInt(v));}catch(NumberFormatException ignored){}
   }
  }catch(Exception e){System.err.println("Crystal settings: "+e);}
  c.rgb&=0xffffff;c.spin=limit(c.spin,0,200);c.bob=limit(c.bob,0,200);c.timeout=limit(c.timeout,100,1000);
  return c;
 }
 boolean save(){
  try {
   Properties p=new Properties();
   for(var f:Settings.class.getFields()) p.setProperty(f.getName(),String.valueOf(f.get(this)));
   Path tmp=Files.createTempFile(file().getParent(),"cscm",".tmp");
   try(var out=Files.newOutputStream(tmp)){p.store(out,"Client Side Crystal Menu");}
   Files.move(tmp,file(),StandardCopyOption.REPLACE_EXISTING);
   return true;
  }catch(Exception e){System.err.println("Crystal settings: "+e);return false;}
 }
}
