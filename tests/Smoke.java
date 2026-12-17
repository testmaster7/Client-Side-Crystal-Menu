import net.fabricmc.loader.impl.launch.knot.Knot;
import net.fabricmc.api.EnvType;
public class Smoke {
 public static void main(String[] args)throws Exception{
  var loader=new Knot(EnvType.CLIENT).init(new String[]{"--gameDir",".","--version",args[0],"--accessToken","0"});
  for(int i=1;i<args.length;i++){
   System.out.println("Checking "+args[i]);
   Class.forName(args[i],false,loader).getDeclaredMethods();
  }
  Class<?> menu=Class.forName("dev.testmaster7.crystals.Menu",true,loader);
  Object factory=menu.getMethod("getModConfigScreenFactory").invoke(menu.getConstructor().newInstance());
  var api=Class.forName("com.terraformersmc.modmenu.api.ConfigScreenFactory",false,loader);
  if(!api.isInstance(factory))throw new AssertionError();
  System.out.println("MENU OK");
  System.out.println("SMOKE OK");
 }
}
