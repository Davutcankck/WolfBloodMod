package com.example.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * 1. şahıs ve 3. şahıs için TEK KOORDİNAT KAYNAĞI (Arm Local Space) pençe katmanı.
 *
 * - 3. Şahıs: {@link #render} içinde `getParentModel().rightArm.translateAndRotate(poseStack)`
 *   ve `leftArm.translateAndRotate(poseStack)` (Yarn: `arm.rotate(matrices)`) çağrılarak çizilir.
 * - 1. Şahıs: `PlayerRenderer#renderHand` (Yarn: `renderArm`) TAIL mixin'inden aynı
 *   {@link #renderArmClaw} metodu çağrılır.
 */
public class WerewolfClawsLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    public static final ResourceLocation PENCE_TEXTURE =
            new ResourceLocation("wolfblood", "textures/entity/lycan_pencesi.png");

    private final LycanPencelerModel<AbstractClientPlayer> pencelerModel;
    private final boolean slim;

    public WerewolfClawsLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> context,
                              EntityModelSet modelSet,
                              boolean slim) {
        super(context);
        this.pencelerModel = new LycanPencelerModel<>(modelSet.bakeLayer(WolfModelLayers.LYCAN_PENCE));
        this.slim = slim;
    }

    public LycanPencelerModel<AbstractClientPlayer> getModel() {
        return pencelerModel;
    }

    public boolean isSlim() {
        return slim;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {

        float ilerleme = WolfClientState.getIlerleme(player.getUUID(), partialTicks);
        if (ilerleme <= 0.0F || player.isInvisible()) {
            return;
        }

        PlayerModel<AbstractClientPlayer> model = getParentModel();

        // 3. Şahıs Sağ Kol: kolun yerel uzayına geç (Yarn: rightArm.rotate(matrices))
        poseStack.pushPose();
        model.rightArm.translateAndRotate(poseStack);
        renderArmClaw(poseStack, buffer, packedLight, false, ilerleme, false);
        poseStack.popPose();

        // 3. Şahıs Sol Kol: kolun yerel uzayına geç (Yarn: leftArm.rotate(matrices))
        poseStack.pushPose();
        model.leftArm.translateAndRotate(poseStack);
        renderArmClaw(poseStack, buffer, packedLight, true, ilerleme, false);
        poseStack.popPose();
    }

    /**
     * Hem 3. şahıs FeatureRenderer hem de 1. şahıs {@code renderHand} (Yarn: {@code renderArm}) tarafından
     * kolun yerel uzayına (`arm.translateAndRotate(poseStack)`) geçildikten hemen sonra çağrılan ortak metod.
     *
     * @param poseStack   Kolun yerel uzayındaki matris yığını
     * @param buffer      Render buffer
     * @param packedLight Işık değeri
     * @param isLeft      Sol kol ise true, sağ kol ise false
     * @param ilerleme    Dönüşüm ilerlemesi (0..1)
     * @param firstPerson 1. şahıs ise opsiyonel ince ayar offset'ini uygular
     */
    public void renderArmClaw(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                              boolean isLeft, float ilerleme, boolean firstPerson) {
        if (firstPerson && (LycanPencelerModel.FP_OFFSET_X != 0.0F
                || LycanPencelerModel.FP_OFFSET_Y != 0.0F
                || LycanPencelerModel.FP_OFFSET_Z != 0.0F)) {
            float m = isLeft ? -1.0F : 1.0F;
            poseStack.translate(
                    (LycanPencelerModel.FP_OFFSET_X * m) / 16.0F,
                    LycanPencelerModel.FP_OFFSET_Y / 16.0F,
                    LycanPencelerModel.FP_OFFSET_Z / 16.0F
            );
        }

        ModelPart pence = pencelerModel.hazirlaKol(isLeft, this.slim, ilerleme);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(PENCE_TEXTURE));
        pence.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
