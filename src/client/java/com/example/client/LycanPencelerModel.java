package com.example.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Entity;

/**
 * Tek Koordinat Kaynağı (Arm Local Space) Kurt Adam Pençe Modeli (3 parmak + 1 başparmak).
 *
 * Minecraft PlayerModel kol yerel eksenleri (arm.translateAndRotate(poseStack) sonrası):
 *  - +Y: Aşağı (kol tabanı Y = +10.0 px, parmakların uzandığı yön)
 *  - -Z: İleri (oyuncunun baktığı yön, ön yüz Z = -2.0 px, arka yüz Z = +2.0 px)
 *  - Sağ kol (Klasik 4px): X ∈ [-3.0 dış/el sırtı .. +1.0 iç/avuç]
 *  - Sağ kol (Slim 3px):   X ∈ [-2.0 dış/el sırtı .. +1.0 iç/avuç]
 *  - Sol kol: Sağ kolun X ekseninde tam simetriğidir (m = isLeft ? -1.0F : 1.0F).
 *
 * Dönüş işareti kuralı (+Y yönüne uzanan parça için):
 *  - x' = -L * sin(zRot) -> Sağ kolda içe (+X) kıvrılmak için zRot NEGATİF olmalıdır.
 *    Sol kolda zRot * m ile çarpılınca pozitif olur ve -X (sol avuç içi) yönüne kıvrılır.
 *  - z' = +L * sin(xRot) -> Öne (-Z) eğilmek için xRot NEGATİF olmalıdır (sol kolda aynalanmaz).
 */
public class LycanPencelerModel<T extends Entity> extends EntityModel<T> {

    // =========================================================================
    // İNCE AYAR SABİT BLOĞU (1 px = 1/16 blok; açılar sağ kol referanslıdır)
    // =========================================================================

    /** Kolun alt taban yüksekliği (piksel). */
    public static final float EL_ALT_Y = 10.0F;

    /** Sadece 1. şahıs (renderHand / renderArm) için opsiyonel ince ayar offset'i (varsayılan: 0, 0, 0). */
    public static final float FP_OFFSET_X = 0.0F;
    public static final float FP_OFFSET_Y = 0.0F;
    public static final float FP_OFFSET_Z = 0.0F;

    // --- 1. 3 PARMAK + TIRNAK (Sağ kol referansı) ---
    /** Parmak tabanlarının Y konumu (tam kol tabanı = 10.0 px). */
    public static final float PARMAK_PIVOT_Y = 10.0F;

    /** Sağ kolda parmakların X hizası (dış-orta hat; dış kenardan taşmaz). Sol kolda m ile aynalanır. */
    public static final float PARMAK_SAG_X_KLASIK = -1.8F;
    public static final float PARMAK_SAG_X_SLIM   = -1.0F;

    /** 3 parmağın Z ekseninde kol genişliğine eşit dağılımı (ön, orta, arka). */
    public static final float[] PARMAK_Z = {-1.3F, 0.0F, 1.3F};

    /** Parmak boğumu Z dönüşü: sağ kolda NEGATİF (-7°), neredeyse kolla düz inip hafifçe içe (+X) döner. */
    public static final float PARMAK_BOGUM_ROT_Z = (float) Math.toRadians(-7.0);

    /** Parmak tırnağı (child) ek Z dönüşü: sağ kolda NEGATİF (-16°), avuç içine doğal pençe kıvrımı. */
    public static final float PARMAK_TIRNAK_ROT_Z = (float) Math.toRadians(-16.0);

    /** Tırnağın boğum ucundaki Y pivotu (piksel). */
    public static final float PARMAK_TIRNAK_PIVOT_Y = 1.40F;

    // --- 2. BAŞPARMAK + TIRNAK (Sağ kol referansı) ---
    /** Başparmak pivotu: kolun gövdeye/içe bakan yan yüzeyinde (+0.95 px, sol kolda -0.95 px). */
    public static final float BASPARMAK_SAG_X = 0.95F;

    /** Başparmak Y konumu: kol tabanının biraz yukarısı (8.1 px). */
    public static final float BASPARMAK_Y = 8.1F;

    /** Başparmak Z konumu: iç yan yüzeyin ön tarafına yakın (-1.45 px; bacağı kurtarır, öne fırlamaz). */
    public static final float BASPARMAK_Z = -1.45F;

    /** Başparmak boğumu Z dönüşü: sağ kolda NEGATİF (-18°), iç yan yüzeyden hafif içe ve aşağı çıkar. */
    public static final float BASPARMAK_ROT_Z = (float) Math.toRadians(-18.0);

    /** Başparmak boğumu X dönüşü: NEGATİF (-18°), bacağı/pantolonu kurtaracak kadar hafif öne (-Z) eğik (aynalama YOK). */
    public static final float BASPARMAK_ROT_X = (float) Math.toRadians(-18.0);

    /** Başparmak boğumu Y dönüşü (varsayılan 0°, gerekirse sağ kol referanslı ayarlanabilir). */
    public static final float BASPARMAK_ROT_Y = 0.0F;

    /** Başparmak tırnağı (child) Y pivotu (piksel). */
    public static final float BASPARMAK_TIRNAK_PIVOT_Y = 1.25F;

    /**
     * Başparmak tırnağı (child) Z dönüşü: sağ kolda POZİTİF (+14°), boğuma göre ters yönde parmaklara doğru
     * hafif kavis yaparak ucun bacağa batmasını önler. Sol kolda m ile çarpılınca -14° olur.
     */
    public static final float BASPARMAK_TIRNAK_ROT_Z = (float) Math.toRadians(14.0);

    /** Başparmak tırnağı (child) ek X dönüşü (varsayılan 0°). */
    public static final float BASPARMAK_TIRNAK_ROT_X = 0.0F;

    // =========================================================================

    public final ModelPart sagPence;
    public final ModelPart solPence;

    private final ModelPart sagParmaklarGrup;
    private final ModelPart solParmaklarGrup;

    public LycanPencelerModel(ModelPart root) {
        this.sagPence = root.getChild("sag_pence");
        this.solPence = root.getChild("sol_pence");
        this.sagParmaklarGrup = this.sagPence.getChild("parmaklar_grup");
        this.solParmaklarGrup = this.solPence.getChild("parmaklar_grup");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition root = meshDefinition.getRoot();

        // Kök pivotu elin alt tabanındadır (Y = EL_ALT_Y): dönüşüm büyüme ölçeği doğrudan bilekten dışarı çalışır.
        PartDefinition sag = root.addOrReplaceChild(
                "sag_pence",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, EL_ALT_Y, 0.0F)
        );
        buildHandClaws(sag, false);

        PartDefinition sol = root.addOrReplaceChild(
                "sol_pence",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, EL_ALT_Y, 0.0F)
        );
        buildHandClaws(sol, true);

        return LayerDefinition.create(meshDefinition, 16, 16);
    }

    /**
     * Sağ veya sol el için 3 parmak + 1 başparmak hiyerarşisini inşa eder.
     *
     * UV notu (lycan_pencesi.png 16x16 grid):
     *  - Koyu kürk boğum bölgesi: u ∈ [2..4], v ∈ [0..9] (0.5 x 1.3 x 0.5 kutu = 2.0 x 1.8 UV, tüm yüzler dolu)
     *  - Kemik/tırnak bölgesi:    u ∈ [7..9], v ∈ [3..7] (0.4 x 1.5 x 0.4 kutu = 1.6 x 1.9 UV, tüm yüzler dolu)
     */
    private static void buildHandClaws(PartDefinition armRoot, boolean isLeft) {
        float m = isLeft ? -1.0F : 1.0F;

        // --- 3 PARMAK GRUBU (Slim/Klasik X hizası hazirlaKol() içinde dinamik güncellenir) ---
        PartDefinition parmaklarGrup = armRoot.addOrReplaceChild(
                "parmaklar_grup",
                CubeListBuilder.create(),
                PartPose.offset(PARMAK_SAG_X_KLASIK * m, PARMAK_PIVOT_Y - EL_ALT_Y, 0.0F)
        );

        int[] bogumUvV  = {0, 3, 6};
        int[] tirnakUvV = {3, 4, 5};

        for (int i = 0; i < 3; i++) {
            float zPos = PARMAK_Z[i];

            // Parmak boğumu: tabanı kol içine 0.2 px gömülü başlar, +Y yönünde uzanır ve hafifçe içe kıvrılır
            PartDefinition parmak = parmaklarGrup.addOrReplaceChild(
                    "parmak_" + i,
                    CubeListBuilder.create()
                            .texOffs(2, bogumUvV[i])
                            .addBox(-0.25F, 0.0F, -0.25F, 0.5F, 1.3F, 0.5F, new CubeDeformation(0.20F)),
                    PartPose.offsetAndRotation(0.0F, 0.0F, zPos, 0.0F, 0.0F, PARMAK_BOGUM_ROT_Z * m)
            );

            // Parmak tırnağı (child): boğum ucundan +Y yönünde çıkıp avuç içine (-16° * m) doğal kıvrım yapar
            parmak.addOrReplaceChild(
                    "tirnak_" + i,
                    CubeListBuilder.create()
                            .texOffs(7, tirnakUvV[i])
                            .addBox(-0.20F, 0.0F, -0.20F, 0.4F, 1.5F, 0.4F, new CubeDeformation(0.08F)),
                    PartPose.offsetAndRotation(0.0F, PARMAK_TIRNAK_PIVOT_Y, 0.0F, 0.0F, 0.0F, PARMAK_TIRNAK_ROT_Z * m)
            );
        }

        // --- 1 BAŞPARMAK + TIRNAK (Kolun gövdeye/içe bakan yan yüzeyinde) ---
        // Tabanı hem X (+0.95 ± 0.43 -> 0.48 px içeride) hem Y (-0.33 px yukarıda) kol içine gömülüdür; boşluk kalmaz.
        PartDefinition basparmak = armRoot.addOrReplaceChild(
                "basparmak",
                CubeListBuilder.create()
                        .texOffs(2, 0)
                        .addBox(-0.25F, -0.15F, -0.25F, 0.5F, 1.2F, 0.5F, new CubeDeformation(0.18F)),
                PartPose.offsetAndRotation(
                        BASPARMAK_SAG_X * m,
                        BASPARMAK_Y - EL_ALT_Y,
                        BASPARMAK_Z,
                        BASPARMAK_ROT_X,
                        BASPARMAK_ROT_Y * m,
                        BASPARMAK_ROT_Z * m
                )
        );

        // Başparmak tırnağı (child): boğuma göre ters yönde (+14° * m) parmaklara doğru kavisli
        basparmak.addOrReplaceChild(
                "basparmak_tirnak",
                CubeListBuilder.create()
                        .texOffs(7, 4)
                        .addBox(-0.20F, 0.0F, -0.20F, 0.4F, 1.25F, 0.4F, new CubeDeformation(0.07F)),
                PartPose.offsetAndRotation(
                        0.0F,
                        BASPARMAK_TIRNAK_PIVOT_Y,
                        0.0F,
                        BASPARMAK_TIRNAK_ROT_X,
                        0.0F,
                        BASPARMAK_TIRNAK_ROT_Z * m
                )
        );
    }

    /**
     * Slim (Alex 3px) veya Klasik (Steve 4px) kol tipine ve dönüşüm ilerlemesine göre
     * ilgili kolun pençe ModelPart'ını hazırlar ve döndürür.
     */
    public ModelPart hazirlaKol(boolean isLeft, boolean isSlim, float ilerleme) {
        ModelPart pence = isLeft ? this.solPence : this.sagPence;
        ModelPart parmaklar = isLeft ? this.solParmaklarGrup : this.sagParmaklarGrup;

        float m = isLeft ? -1.0F : 1.0F;
        parmaklar.x = (isSlim ? PARMAK_SAG_X_SLIM : PARMAK_SAG_X_KLASIK) * m;
        parmaklar.y = PARMAK_PIVOT_Y - EL_ALT_Y;

        pence.x = 0.0F;
        pence.y = EL_ALT_Y;
        pence.z = 0.0F;
        pence.xScale = ilerleme;
        pence.yScale = ilerleme;
        pence.zScale = ilerleme;

        return pence;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        sagPence.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        solPence.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
