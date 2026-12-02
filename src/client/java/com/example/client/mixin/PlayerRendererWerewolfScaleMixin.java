package com.example.client.mixin;

import com.example.WerewolfScale;
import com.example.client.WerewolfClawsLayer;
import com.example.client.WerewolfEarsLayer;
import com.example.client.WerewolfEyesLayer;
import com.example.client.WolfClientState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererWerewolfScaleMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    @Unique
    private WerewolfClawsLayer wolfblood$clawsLayer;

    protected PlayerRendererWerewolfScaleMixin(EntityRendererProvider.Context context, PlayerModel<AbstractClientPlayer> model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Inject(method = "scale", at = @At("TAIL"))
    private void wolfblood$olcek(AbstractClientPlayer player, PoseStack poseStack, float partialTick, CallbackInfo ci) {
        float ilerleme = WolfClientState.getIlerleme(player.getUUID(), partialTick);
        if (ilerleme <= 0f) {
            return;
        }

        float hedefOlcek = WerewolfScale.OLCEK;
        float uygulananOlcek = Mth.lerp(ilerleme, 1f, hedefOlcek);

        poseStack.scale(uygulananOlcek, uygulananOlcek, uygulananOlcek);
    }

    // addLayer protected; mixin LivingEntityRenderer alt sınıfı olduğu için doğrudan çağrılabilir.
    @Inject(method = "<init>", at = @At("TAIL"))
    private void wolfblood$layerEkle(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        PlayerRenderer self = (PlayerRenderer) (Object) this;
        this.addLayer(new WerewolfEyesLayer(self));
        this.addLayer(new WerewolfEarsLayer(self, context.getModelSet()));
        this.wolfblood$clawsLayer = new WerewolfClawsLayer(self, context.getModelSet(), slim);
        this.addLayer(this.wolfblood$clawsLayer);
    }

    /**
     * 1. Şahıs kol çizimi: Mojang mappings'te {@code PlayerRenderer#renderHand} (Yarn: {@code renderArm}).
     * Vanilla metodun sonunda kolun rotasyonları (xRot=0, zRot=±0.1 vs.) ayarlanmış ve kol çizilmiştir.
     * Burada {@code poseStack.pushPose()} -> {@code rendererArm.translateAndRotate(poseStack)} (Yarn: {@code arm.rotate(matrices)})
     * çağırarak 3. şahıs ile birebir aynı kol yerel uzayında (Arm Local Space) pençeleri çizeriz.
     */
    @Inject(method = "renderHand", at = @At("TAIL"))
    private void wolfblood$renderFirstPersonArmClaws(PoseStack poseStack, MultiBufferSource buffer, int combinedLight,
                                                     AbstractClientPlayer player, ModelPart rendererArm, ModelPart rendererArmwear,
                                                     CallbackInfo ci) {
        if (this.wolfblood$clawsLayer == null) {
            return;
        }

        float ilerleme = WolfClientState.getIlerleme(player.getUUID(), 1.0F);
        if (ilerleme <= 0.0F || player.isInvisible()) {
            return;
        }

        boolean isLeft = (rendererArm == this.getModel().leftArm);

        poseStack.pushPose();
        rendererArm.translateAndRotate(poseStack);
        this.wolfblood$clawsLayer.renderArmClaw(poseStack, buffer, combinedLight, isLeft, ilerleme, true);
        poseStack.popPose();
    }
}
