import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.util.jar.*;
class Link{
 static JarFile mc;
 static Map<String,ClassNode> classes=new HashMap<>();
 static ClassNode get(String n){
  if(classes.containsKey(n))return classes.get(n);
  try{var e=mc.getJarEntry(n+".class");if(e==null)return null;
   ClassNode c=new ClassNode();new ClassReader(mc.getInputStream(e)).accept(c,ClassReader.SKIP_CODE);
   classes.put(n,c);return c;
  }catch(Exception e){throw new RuntimeException(e);}
 }
 static boolean exists(String o,String n,String d){
  ClassNode c=get(o);if(c==null)return false;
  if(d.startsWith("(")){for(var m:c.methods)if(m.name.equals(n)&&m.desc.equals(d))return true;}
  else for(var f:c.fields)if(f.name.equals(n)&&f.desc.equals(d))return true;
  for(String t:c.interfaces)if(exists(t,n,d))return true;
  return c.superName!=null&&exists(c.superName,n,d);
 }
 public static void main(String[] args)throws Exception{
  mc=new JarFile(args[0]);var mod=new JarFile(args[1]);int count=0;
  for(var e:Collections.list(mod.entries()))if(e.getName().endsWith(".class")){
   var c=new ClassNode();new ClassReader(mod.getInputStream(e)).accept(c,0);classes.put(c.name,c);
   for(var m:c.methods)for(var i:m.instructions){
    String o,n,d;
    if(i instanceof MethodInsnNode a){o=a.owner;n=a.name;d=a.desc;}
    else if(i instanceof FieldInsnNode a){o=a.owner;n=a.name;d=a.desc;}
    else continue;
    if(!(o.startsWith("net/minecraft/")||o.equals(c.name)&&!n.startsWith("lambda$")))continue;
    count++;if(!exists(o,n,d))System.out.println(args[1]+" missing "+o+" "+n+d);
   }
  }
  System.out.println(args[1]+" checked "+count);
 }
}
