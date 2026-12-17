package dev.testmaster7.crystals;
import java.util.ArrayDeque;
final class Rollbacks {
 private record Use(int slot,Object item,int count,long at) {}
 private final ArrayDeque<Use> uses=new ArrayDeque<>();
 void use(int slot,Object item,int count,long now){
  if(uses.size()>=64) uses.removeFirst();
  uses.addLast(new Use(slot,item,count,now));
 }
 boolean match(int slot,Object item,int count,long now){
  uses.removeIf(u->now-u.at>1000);
  return uses.removeIf(u->u.slot==slot && u.item==item && u.count==count);
 }
}
