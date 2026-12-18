import os,sys,subprocess,re,json,zipfile,shutil
from pathlib import Path
versions=['1.21']+['1.21.'+str(n) for n in range(1,12)]+['26.1','26.1.1','26.1.2','26.2','26.3','26.4']
v=sys.argv[1];i=versions.index(v)
d=Path('deps')/v; work=Path('work')/v;work.mkdir(parents=True,exist_ok=True)
def run(*a):subprocess.run(list(map(str,a)),check=True)
out=work/'classes';shutil.rmtree(out,ignore_errors=True);out.mkdir();Path('out').mkdir(exist_ok=True)
legacy=i<12;old=i<2;submit=i>=9;advanced=i>=15;new=i>=16
mc=d/('named.jar' if legacy else 'mc.jar')
C={};M={};O={}
if legacy:
 for line in open(d/'map.tiny'):
  a=line.strip().split('\t')
  if a[0]=='c':O[a[1]]=a[2];C[a[2]]=a[3]
  if a[0]=="m":
   M.setdefault((owner,a[3]),[]).append((a[1],a[4]))
  if a[0]=='c':owner=a[2]
def mapped(desc,dict=C):return re.sub('L([^;]+);',lambda m:'L'+dict.get(m[1],m[1])+';',desc)
def name(owner,n,desc='',prefix=False,decl=None):
 if not legacy:return n+desc
 matches=[(mapped(a,O),b) for a,b in M.get((decl or owner,n),[]) if not desc or mapped(a,O)==desc]
 assert matches,(owner,n,desc,M.get((decl or owner,n)))
 assert len(set(b for a,b in matches))==1,(n,matches)
 return matches[0][1]+mapped(desc)
def target(owner,n,desc,decl=None):return 'L'+C.get(owner,owner)+';'+name(owner,n,desc,decl=decl)
cl='net/minecraft/client/';mp=cl+'multiplayer/';r=cl+'renderer/';er=r+'entity/EndCrystalRenderer';ew='net/minecraft/world/entity/';cr='L'+ew+'boss/enderdragon/EndCrystal;';state='L'+r+'entity/state/EndCrystalRenderState;';pose='Lcom/mojang/blaze3d/vertex/PoseStack;';buf='L'+r+'MultiBufferSource;';model=cl+'model/'+('object/crystal/' if i>=11 else '')+'EndCrystalModel'
level=r+('extract/LevelExtractor' if advanced else 'LevelRenderer')
visible=['renderLevel','collectVisibleEntities','extractVisibleEntities'][0 if old else 1 if not submit else 2]
imports='' if old else 'import '+model.replace('/','.')+';import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;'
if submit:imports+='import net.minecraft.client.model.Model;'
values={'EXTRAIMPORTS':imports,'LEVELCLASS':level.replace('/','.'),'@visible':name(level,visible),'@iterTarget':target(mp+'ClientLevel','entitiesForRendering','()Ljava/lang/Iterable;'),'@useItemOn':name(mp+'MultiPlayerGameMode','useItemOn'),'@attack':name(mp+'MultiPlayerGameMode','attack'),'@handleContainerSetSlot':name('net/minecraft/network/protocol/game/ClientGamePacketListener','handleContainerSetSlot'),'@popTarget':target('net/minecraft/world/item/ItemStack','setPopTime','(I)V'),'@swingMethod':name(ew+'LivingEntity','getSwingAnimation' if new else 'getAttackAnim','(F)F')}
body=''; mb=''
if old:
 render=name(er,'render','('+cr+'FF'+pose+buf+'I)V')
 gety=name(er,'getY','('+cr+'F)F')
 for line in open(d/'map.tiny'):
  a=line.strip().split('\t')
  if a[0]=='c':owner=a[2]
  if owner==cr[1:-1] and a[0]=='f' and a[3]=='time':time=a[4];break
 body=f'''
 @ModifyExpressionValue(method="{render}",at=@At(value="FIELD",target="{mapped(cr)}{time}:I",ordinal=0))
 private int cscm$time(int value,@Local(argsOnly=true) EndCrystal c){{return Visuals.age(c);}}
 @ModifyConstant(method="{render}",constant=@Constant(floatValue=3.0f))
 private float cscm$spin(float speed){{return speed*Visuals.config.spin/100f;}}
 @Inject(method="{gety}",at=@At("HEAD"),cancellable=true)
 private static void cscm$bob(EndCrystal c,float delta,CallbackInfoReturnable<Float> cb){{
  float h=net.minecraft.util.Mth.sin((Visuals.age(c)+delta)*0.2f*Visuals.config.bob/100f)*0.5f+0.5f;
  cb.setReturnValue((h*h+h)*0.4f-1.4f);
 }}
'''
else:
 extract=name(er,'extractRenderState','('+cr+state+'F)V')
 body=f'''
 @Inject(method="{extract}",at=@At("TAIL"))
 private void cscm$state(EndCrystal c,EndCrystalRenderState s,float delta,CallbackInfo cb){{
  s.ageInTicks=Visuals.age(c)+delta;
  Visuals.mark(s,c);
 }}
'''
 setup=name(model,'setupAnim','('+state+')V')
 mb=f'''@Mixin(EndCrystalModel.class)
class MotionHook {{
 @ModifyConstant(method="{setup}",constant=@Constant(floatValue=3.0f))
 private float cscm$spin(float v){{return v*Visuals.config.spin/100f;}}
 @ModifyArg(method="{setup}",at=@At(value="INVOKE",target="{target(er,'getY','(F)F')}"),index=0)
 private float cscm$bob(float age){{return age*Visuals.config.bob/100f;}}
}}'''
if not submit:
 if not old:render=name(er,'render','('+state+pose+buf+'I)V')
 cls=cl+'model/geom/ModelPart' if old else model
 call='render' if old else 'renderToBuffer'
 t=target(cls,call,'('+pose+'Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V',cls if old else cl+'model/Model')
 body+=f'''
 @Redirect(method="{render}",at=@At(value="INVOKE",target="{t}"))
 private void cscm$draw({cls.replace('/','.')} m,PoseStack p,VertexConsumer b,int light,int overlay,@Local(argsOnly=true) {"EndCrystal" if old else "EndCrystalRenderState"} s){{
  m.{call}(p,b,light,overlay,Visuals.color(s));
 }}
'''
else:
 collector=r+'SubmitNodeCollector'
 cam=r+('state/level/' if i>=12 else 'state/')+'CameraRenderState'
 render=name(er,'submit','('+state+pose+'L'+collector+';L'+cam+';)V')
 tex=r+('rendertype/' if i>=11 else '')+'RenderType' if legacy else 'net/minecraft/resources/Identifier'
 overlay=r+'feature/ModelFeatureRenderer$CrumblingOverlay'
 t=target(collector,'submitModel','(L'+cl+'model/Model;Ljava/lang/Object;'+pose+'L'+tex+';III'+('' if new else 'L'+overlay+';')+')V',r+'OrderedSubmitNodeCollector')
 body+=f'''
 @SuppressWarnings({{"rawtypes","unchecked"}})
 @Redirect(method="{render}",at=@At(value="INVOKE",target="{t}"))
 private void cscm$draw(SubmitNodeCollector output,Model model,Object s,PoseStack p,{tex.replace('/','.')} texture,int light,int overlay,int outline{"" if new else ",net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay cracks"}){{
  output.submitModel(model,s,p,{"texture" if legacy else "model.renderType(texture)"},light,overlay,Visuals.color(s),null,outline{"" if new else ",cracks"});
 }}
'''
values.update(CRYSTALBODY=body,MODELBODY=mb,SELECTED='selected' if i<5 else 'getSelectedSlot()',GRAPHICS='GuiGraphics' if legacy else 'GuiGraphicsExtractor',GUIsetScreen='gui.setScreen' if advanced else 'setScreen',RENDER='render' if legacy else 'extractRenderState',ARGS='' if i==17 else ',int mx,int my,float dt',PASS='' if i==17 else ',mx,my,dt',CENTER='drawCenteredString' if legacy else 'centeredText')
for p in Path('src').glob('*.java'):
 s=p.read_text()
 for a,b in values.items():s=s.replace(a,b)
 (work/p.name).write_text(s)
run('javac','-J-XX:ActiveProcessorCount=2','-proc:none','--release','21' if legacy else '25','-classpath',str(mc)+':deps/lib/26.4.jar:deps/lib/*','-d',out,*work.glob('*.java'))
base='dev.testmaster7.crystals'
meta=dict(schemaVersion=1,id='client_side_crystal_menu',name='Client Side Crystal Menu',version='1.0.0+'+v,environment='client',icon='icon.png',authors=['testmaster7'],description='Instant visual previews, adjustable spin and bob, No Bounce and optional visual hiding. Open via Mod Menu. Made by testmaster7.',contact={'homepage':'https://discord.gg/1989xcpvp','sources':'https://github.com/testmaster7/Client-Side-Crystal-Menu'},entrypoints={'modmenu':[base+'.Menu']},mixins=['cscm.mixins.json'],depends=dict(fabricloader='>=0.19.3',minecraft='='+v,java='>=21' if legacy else '>=25'),suggests={'modmenu':'*'})
mix={'required':True,'package':base+'.mixin','compatibilityLevel':'JAVA_21','client':['InputHook','SlotHook','ViewHook','CrystalHook','SwingHook']+([] if old else ['MotionHook']),'injectors':{'defaultRequire':1}}
dest=Path('out')/('client-side-crystal-menu-1.0.0+'+v+'.jar')
dest.unlink(missing_ok=True)
with zipfile.ZipFile(work/'raw.jar','w',8) as z:
 for f in Path('resources/assets').rglob('*.json'):z.write(f,f.relative_to('resources'))
 for f in out.rglob('*.class'):z.write(f,f.relative_to(out))
 z.writestr('fabric.mod.json',json.dumps(meta,indent=2));z.writestr('cscm.mixins.json',json.dumps(mix,indent=2));z.write('icon.png')
if legacy:
 with open(work/'prod.tiny','w') as f:
  for line in open(d/'map.tiny'):
   a=line.strip().split('\t')
   if a[0]=='m' and a[2]==a[4] and a[3]!=a[2]:continue
   f.write(line)
if legacy:run('java' ,'-XX:ActiveProcessorCount=2','-Xmx800m','-jar','deps/tr.jar',work/'raw.jar',dest,work/'prod.tiny','named','intermediary',mc,'--ignoreConflicts')
else:shutil.copy(work/'raw.jar',dest)
print('Built',v)
