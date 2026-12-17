package dev.testmaster7.crystals;
class Check {
 public static void main(String[] args) {
  Rollbacks r=new Rollbacks();
  r.use(36,"obsidian",16,1000);
  assert !r.match(37,"obsidian",16,1050);
  assert !r.match(36,"crystal",16,1050);
  assert !r.match(36,"obsidian",17,1050);
  assert r.match(36,"obsidian",16,1100);
  assert !r.match(36,"obsidian",16,1150);
  r.use(40,"crystal",3,2000);
  assert !r.match(40,"crystal",3,4000);
  r.use(39,"crystal",1,4000);
  assert r.match(39,"crystal",1,4010);
  assert Settings.limit(-1,0,200)==0;
  assert Settings.limit(300,0,200)==200;
  System.out.println("Rollback and range checks passed");
 }
}
