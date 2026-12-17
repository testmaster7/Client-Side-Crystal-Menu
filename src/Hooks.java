package dev.testmaster7.crystals.mixin;
import dev.testmaster7.crystals.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import com.mojang.blaze3d.vertex.*;
EXTRAIMPORTS

@Mixin(MultiPlayerGameMode.class)
class InputHook {
 @Unique private boolean cscm$crystal;
 @Inject(method="@useItemOn",at=@At("HEAD"))
 private void cscm$begin(LocalPlayer p,InteractionHand h,BlockHitResult hit,CallbackInfoReturnable<InteractionResult> cb){
  Visuals.before(p,h);
  cscm$crystal=p.getItemInHand(h).is(Items.END_CRYSTAL) && !p.isSpectator();
 }
 @Inject(method="@useItemOn",at=@At("RETURN"))
 private void cscm$end(LocalPlayer p,InteractionHand h,BlockHitResult hit,CallbackInfoReturnable<InteractionResult> cb){
  if(cscm$crystal && cb.getReturnValue().consumesAction())Visuals.placed(hit);
 }
 @Inject(method="@attack",at=@At("TAIL"))
 private void cscm$attack(Player p,Entity target,CallbackInfo cb){if(!p.isSpectator())Visuals.attacked(target);}
}
@Mixin(ClientPacketListener.class)
class SlotHook {
 @ModifyArg(method="@handleContainerSetSlot",at=@At(value="INVOKE",target="@popTarget"),index=0)
 private int cscm$pop(int ticks,@Local(argsOnly=true) ClientboundContainerSetSlotPacket packet){
  return Visuals.pop(ticks,packet);
 }
}
@Mixin(LivingEntity.class)
class SwingHook {
 @Inject(method="@swingMethod",at=@At("RETURN"),cancellable=true)
 private void cscm$swing(float delta,CallbackInfoReturnable<Float> cb){
  float value=cb.getReturnValueF(), adjusted=Visuals.swing(this,value);
  if(value!=adjusted)cb.setReturnValue(adjusted);
 }
}
@Mixin(LEVELCLASS.class)
class ViewHook {
 @ModifyExpressionValue(method="@visible",at=@At(value="INVOKE",target="@iterTarget"))
 private Iterable<Entity> cscm$visible(Iterable<Entity> input){return Visuals.render(input);}
}
@Mixin(EndCrystalRenderer.class)
class CrystalHook {
CRYSTALBODY
}
MODELBODY
