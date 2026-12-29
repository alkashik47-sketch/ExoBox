package com.example.examplemod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

// Made with Blockbench 5.2.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


public class ExoBoxModel<T extends ExoBoxEntity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(ExampleMod.MODID, "exo_box"), "main");
	private final ModelPart seat;
	private final ModelPart FrontLights;
	private final ModelPart BackLights;
	private final ModelPart FrontLightsDim;
	private final ModelPart BackLightsDim;
	private final ModelPart backrest;
	private final ModelPart rightarmrest;
	private final ModelPart leftarmrest;
	private final ModelPart armrestlights;
	private final ModelPart underseat;
	private final ModelPart RotatingPart;
	private final ModelPart FlameIdleCore;
	private final ModelPart Engine;
	private final ModelPart EngineNozzle;
	private final ModelPart EngineFlame;
	private final ModelPart FlameMiddle;
	private final ModelPart FlameOuter;
	private final ModelPart FlameCore;
	private final ModelPart bb_main;
	private final ModelPart[] flameStages;
	private static final int TICKS_PER_STAGE = 1;

    private static final int FRONT_COLOR = 0x42D9F5;
    private static final int BACK_BLUE = 0x43BFFF;
    private static final int BACK_MAGENTA = 0xC144D7;
    private static final int BACK_VIOLET = 0x461483;
    private static final int ARM_BLUE = 0x428DFF;
    private static final int ARM_TURQUOISE = 0x39E5D3;
    private static final int ARM_LIME = 0xB8F832;
    private static final float BACK_CYCLE_TICKS = 60.0F;
    private static final float ARM_CYCLE_TICKS = 48.0F;
    private static final float DIM_BRIGHTNESS = 0.23F;
    private static final int FULL_BRIGHT = 0xF000F0;
    private float lightTime;

	public ExoBoxModel(ModelPart root) {
		this.seat = root.getChild("seat");
		this.FrontLights = root.getChild("FrontLights");
		this.BackLights = root.getChild("BackLights");
		this.FrontLightsDim = root.getChild("FrontLightsDim");
		this.BackLightsDim = root.getChild("BackLightsDim");
		this.backrest = root.getChild("backrest");
		this.rightarmrest = root.getChild("rightarmrest");
		this.leftarmrest = root.getChild("leftarmrest");
		this.armrestlights = root.getChild("armrestlights");
		this.underseat = root.getChild("underseat");
		this.RotatingPart = root.getChild("RotatingPart");
		this.FlameIdleCore = this.RotatingPart.getChild("FlameIdleCore");
		this.Engine = this.RotatingPart.getChild("Engine");
		this.EngineNozzle = this.Engine.getChild("EngineNozzle");
		this.EngineFlame = this.RotatingPart.getChild("EngineFlame");
		this.FlameMiddle = this.EngineFlame.getChild("FlameMiddle");
		this.FlameOuter = this.EngineFlame.getChild("FlameOuter");
		this.FlameCore = this.EngineFlame.getChild("FlameCore");
		this.bb_main = root.getChild("bb_main");
        this.flameStages = new ModelPart[] {
            FlameMiddle.getChild("FlameStage1"),
            FlameMiddle.getChild("FlameStage2"),
            FlameMiddle.getChild("FlameStage3"),
            FlameCore.getChild("FlameStage4"),
            FlameCore.getChild("FlameStage5"),
            FlameCore.getChild("FlameStage6")
        };
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition seat = partdefinition.addOrReplaceChild("seat", CubeListBuilder.create().texOffs(42, 35).addBox(-10.0F, -3.0F, 1.0F, 2.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(50, 0).addBox(-2.0F, -3.0F, 1.0F, 2.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(58, 19).addBox(-10.0F, -2.0F, 8.0F, 10.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(0, 22).addBox(-10.0F, -2.0F, -1.0F, 10.0F, 2.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(0, 33).addBox(-8.0F, -3.0F, 1.0F, 6.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, 16.0F, -3.0F));

		PartDefinition FrontLights = partdefinition.addOrReplaceChild("FrontLights", CubeListBuilder.create().texOffs(71, 31).addBox(5.44F, 3.2217F, 1.0577F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(71, 7).addBox(5.44F, 1.2217F, 1.0577F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(71, 33).addBox(-8.56F, -0.7783F, 1.0577F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(21, 37).addBox(5.44F, -0.7783F, 1.0577F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(53, 71).addBox(-8.56F, 3.2217F, 1.0577F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(71, 32).addBox(-8.56F, 1.2217F, 1.0577F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.56F, 3.8222F, -4.9484F, 0.0873F, 0.0F, 0.0F));

		PartDefinition FrontLightsDim = partdefinition.addOrReplaceChild("FrontLightsDim", CubeListBuilder.create().texOffs(37, 71).addBox(5.44F, 2.2217F, 1.0577F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(41, 71).addBox(5.44F, 4.2217F, 1.0577F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(45, 71).addBox(-8.56F, 2.2217F, 1.0577F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(65, 71).addBox(-8.56F, 4.2217F, 1.0577F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(49, 71).addBox(-8.56F, 0.2217F, 1.0577F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(67, 7).addBox(5.44F, 0.2217F, 1.0577F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.56F, 3.8222F, -4.9484F, 0.0873F, 0.0F, 0.0F));

		PartDefinition BackLights = partdefinition.addOrReplaceChild("BackLights", CubeListBuilder.create().texOffs(71, 11).addBox(-8.56F, 3.2217F, -1.9423F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(71, 27).addBox(-8.56F, -0.7783F, -1.9423F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(61, 49).addBox(5.44F, -0.7783F, -1.9423F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(19, 71).addBox(-8.56F, 1.2217F, -1.9423F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(49, 69).addBox(5.44F, 3.2217F, -1.9423F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(43, 69).addBox(5.44F, 1.2217F, -1.9423F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.56F, 3.8222F, -4.9484F, 0.0873F, 0.0F, 0.0F));

		PartDefinition BackLightsDim = partdefinition.addOrReplaceChild("BackLightsDim", CubeListBuilder.create().texOffs(25, 69).addBox(5.44F, 0.2217F, -1.9423F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(31, 69).addBox(5.44F, 2.2217F, -1.9423F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(25, 71).addBox(-8.56F, 0.2217F, -1.9423F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(37, 69).addBox(5.44F, 4.2217F, -1.9423F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(-1, 71).addBox(-8.56F, 4.2217F, -1.9423F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(71, 13).addBox(-8.56F, 2.2217F, -1.9423F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.56F, 3.8222F, -4.9484F, 0.0873F, 0.0F, 0.0F));

		PartDefinition backrest = partdefinition.addOrReplaceChild("backrest", CubeListBuilder.create().texOffs(24, 74).addBox(-6.56F, -5.7783F, 1.0577F, 2.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(68, 58).addBox(3.44F, -5.7783F, 1.0577F, 2.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(28, 33).addBox(-3.56F, -6.7783F, 1.0577F, 6.0F, 15.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(43, 66).addBox(-2.56F, -10.7783F, 1.0577F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(16, 48).addBox(-2.56F, -9.7783F, 2.0577F, 4.0F, 1.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-6.56F, -9.7783F, -0.9423F, 12.0F, 20.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(50, 9).addBox(-5.56F, -10.7783F, -0.9423F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(28, 0).addBox(-5.56F, -4.7783F, -1.9423F, 10.0F, 15.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(58, 63).addBox(-6.56F, -3.7783F, -1.9423F, 1.0F, 14.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(62, 63).addBox(4.44F, -3.7783F, -1.9423F, 1.0F, 14.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(0, 55).addBox(4.44F, -0.7783F, -0.9423F, 1.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(11, 74).addBox(5.44F, 5.2217F, -0.9423F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(0, 76).addBox(7.44F, -0.7783F, -0.9423F, 1.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(0, 55).addBox(-9.56F, 5.2217F, -0.9423F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(14, 79).addBox(-9.56F, -0.7783F, -0.9423F, 1.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(3, 55).addBox(-6.56F, -0.7783F, -0.9423F, 1.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(16, 42).addBox(4.44F, -1.7783F, -0.9423F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(72, 30).addBox(5.44F, -1.7783F, -1.9423F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(32, 72).addBox(-8.56F, -1.7783F, -1.9423F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(37, 22).addBox(7.44F, -0.7783F, -1.9423F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(10, 67).addBox(-9.56F, -0.7783F, -1.9423F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(36, 49).addBox(-8.56F, 5.2217F, -1.9423F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(20, 69).addBox(5.44F, 5.2217F, -1.9423F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(66, 63).addBox(-8.56F, -1.7783F, -0.9423F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(68, 0).addBox(5.44F, -2.7783F, -0.9423F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(68, 4).addBox(-8.56F, -2.7783F, -0.9423F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(20, 59).addBox(-4.56F, -10.7783F, 1.0577F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(19, 59).addBox(1.44F, -10.7783F, 1.0577F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.56F, 3.8222F, -4.9484F, 0.0873F, 0.0F, 0.0F));

		PartDefinition Высшаячастьспинки_r1 = backrest.addOrReplaceChild("Высшаячастьспинки_r1", CubeListBuilder.create().texOffs(58, 28).addBox(-3.0F, 2.7837F, -2.212F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.56F, 0.2217F, 3.0577F, 0.1309F, 0.0F, 0.0F));

		PartDefinition rightarmrest = partdefinition.addOrReplaceChild("rightarmrest", CubeListBuilder.create().texOffs(81, 0).addBox(-2.0F, 0.0F, -3.0F, 1.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(38, 53).addBox(-3.0F, 0.0F, -3.0F, 1.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(36, 52).addBox(-3.0F, 4.0F, -3.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(62, 40).addBox(-3.0F, -1.0F, -3.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(42, 44).addBox(-5.0F, -2.0F, -3.0F, 3.0F, 1.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(42, 22).addBox(-4.0F, -1.0F, -3.0F, 1.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(9.0F, 11.0F, 0.0F));

		PartDefinition Подлокотникправый_r1 = rightarmrest.addOrReplaceChild("Подлокотникправый_r1", CubeListBuilder.create().texOffs(69, 51).addBox(0.0F, -3.0F, -1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, 1.0F, 5.0F, 0.0873F, 0.0F, 0.0F));

		PartDefinition leftarmrest = partdefinition.addOrReplaceChild("leftarmrest", CubeListBuilder.create().texOffs(0, 42).addBox(-3.0F, -1.0F, -3.0F, 1.0F, 6.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(54, 53).addBox(-4.0F, 0.0F, -3.0F, 1.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(52, 52).addBox(-5.0F, 0.0F, -3.0F, 1.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(95, 0).addBox(-5.0F, 4.0F, -3.0F, 2.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(16, 49).addBox(-4.0F, -2.0F, -3.0F, 3.0F, 1.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(28, 63).addBox(-4.0F, -1.0F, -3.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, 11.0F, 0.0F));

		PartDefinition Подлокотниклевый_r1 = leftarmrest.addOrReplaceChild("Подлокотниклевый_r1", CubeListBuilder.create().texOffs(29, 58).addBox(0.0F, -3.0F, -1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 1.0F, 5.0F, 0.0873F, 0.0F, 0.0F));

		PartDefinition armrestlights = partdefinition.addOrReplaceChild("armrestlights", CubeListBuilder.create().texOffs(6, 71).addBox(-17.0F, 0.0F, 1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(53, 36).addBox(-4.0F, 0.0F, 1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(10.0F, 11.0F, 1.0F));

		PartDefinition underseat = partdefinition.addOrReplaceChild("underseat", CubeListBuilder.create().texOffs(58, 25).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(58, 22).addBox(-4.0F, -2.0F, 3.0F, 8.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(42, 63).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(62, 47).addBox(-3.0F, -1.0F, 2.0F, 6.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(50, 12).addBox(-4.0F, -1.0F, -1.0F, 8.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(28, 16).addBox(-5.0F, -2.0F, -2.0F, 10.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.0F, 0.0F));

		PartDefinition RotatingPart = partdefinition.addOrReplaceChild("RotatingPart", CubeListBuilder.create(), PartPose.offset(0.0F, 20.0F, 0.0F));

		PartDefinition FlameIdleCore = RotatingPart.addOrReplaceChild("FlameIdleCore", CubeListBuilder.create().texOffs(119, 4).addBox(-2.0F, 1.0F, -2.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, -2.0F, 1.0F));

		PartDefinition Engine = RotatingPart.addOrReplaceChild("Engine", CubeListBuilder.create().texOffs(62, 35).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -1.0F));

		PartDefinition EngineNozzle = Engine.addOrReplaceChild("EngineNozzle", CubeListBuilder.create().texOffs(66, 67).addBox(-17.0F, -6.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(16, 46).addBox(-16.0F, -6.0F, -3.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(0, 67).addBox(-12.0F, -6.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(68, 56).addBox(-16.0F, -6.0F, 2.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(14.0F, 4.0F, 1.0F));

		PartDefinition EngineFlame = RotatingPart.addOrReplaceChild("EngineFlame", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, 0.0F));

		PartDefinition FlameMiddle = EngineFlame.addOrReplaceChild("FlameMiddle", CubeListBuilder.create(), PartPose.ZERO);
		FlameMiddle.addOrReplaceChild("FlameStage1", CubeListBuilder.create().texOffs(95, 22).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
		FlameMiddle.addOrReplaceChild("FlameStage2", CubeListBuilder.create().texOffs(103, 22).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
		FlameMiddle.addOrReplaceChild("FlameStage3", CubeListBuilder.create().texOffs(103, 25).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

		PartDefinition FlameOuter = EngineFlame.addOrReplaceChild("FlameOuter", CubeListBuilder.create().texOffs(0, 85).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition FlameCore = EngineFlame.addOrReplaceChild("FlameCore", CubeListBuilder.create(), PartPose.ZERO);
		FlameCore.addOrReplaceChild("FlameStage4", CubeListBuilder.create().texOffs(111, 4).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
		FlameCore.addOrReplaceChild("FlameStage5", CubeListBuilder.create().texOffs(111, 7).addBox(-1.0F, 2.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
		FlameCore.addOrReplaceChild("FlameStage6", CubeListBuilder.create().texOffs(119, 4).addBox(-1.0F, 3.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

		PartDefinition bb_main = partdefinition.addOrReplaceChild("bb_main", CubeListBuilder.create().texOffs(58, 16).addBox(-5.0F, -12.0F, -3.0F, 10.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(ExoBoxEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.RotatingPart.yRot = ageInTicks * 0.1F;

        // Only the lamp colors change; geometry always stays visible.
        FrontLights.visible = true;
        BackLights.visible = true;
        FrontLightsDim.visible = true;
        BackLightsDim.visible = true;
        armrestlights.visible = true;
        this.lightTime = ageInTicks;

        boolean engineActive = entity.isEngineActive();

        FlameIdleCore.visible = !engineActive;
        EngineFlame.visible = engineActive;

        int halfCycle = flameStages.length - 1;
        int phase = (entity.tickCount / TICKS_PER_STAGE) % (halfCycle * 2);
        int visibleStages = flameStages.length - Math.min(phase, 2 * halfCycle - phase);

        for (int i = 0; i < flameStages.length; i++) {
            flameStages[i].visible = engineActive && i < visibleStages;
        }
    }

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		seat.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
		renderLamp(FrontLights, poseStack, vertexConsumer, packedOverlay, FRONT_COLOR, red, green, blue, alpha);
        renderLamp(FrontLightsDim, poseStack, vertexConsumer, packedOverlay, FRONT_COLOR,
                red * DIM_BRIGHTNESS, green * DIM_BRIGHTNESS, blue * DIM_BRIGHTNESS, alpha);
		int backColor = cycleColor(lightTime, BACK_CYCLE_TICKS, BACK_BLUE, BACK_MAGENTA, BACK_VIOLET);
        renderLamp(BackLights, poseStack, vertexConsumer, packedOverlay, backColor, red, green, blue, alpha);
        renderLamp(BackLightsDim, poseStack, vertexConsumer, packedOverlay, backColor,
                red * DIM_BRIGHTNESS, green * DIM_BRIGHTNESS, blue * DIM_BRIGHTNESS, alpha);
		backrest.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
		rightarmrest.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
		leftarmrest.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
		renderLamp(armrestlights, poseStack, vertexConsumer, packedOverlay, cycleColor(lightTime, ARM_CYCLE_TICKS, ARM_BLUE, ARM_TURQUOISE, ARM_LIME), red, green, blue, alpha);
		underseat.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
		RotatingPart.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
		bb_main.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

    /**
     * Render only the temporary assembly pose. The normal model and its light/engine
     * animations remain untouched once the assembly is complete.
     */
    void renderAssembly(PoseStack poseStack, VertexConsumer consumer, int packedLight,
                        int packedOverlay, float frame) {
        // The rotor casing appears first; the existing flame lights up near the end.
        boolean idleWasVisible = FlameIdleCore.visible;
        boolean flameWasVisible = EngineFlame.visible;
        try {
            FlameIdleCore.visible = false;
            EngineFlame.visible = false;
            NanoFrame.materialize(RotatingPart, poseStack, consumer, packedLight, packedOverlay,
                    frame, 2.5F, 4.5F, 0.0F, 19.0F, 0.0F, true, true, true);
            // The flame grows separately in the rotor's own local coordinate system.
            if (frame > 13.0F) {
                FlameIdleCore.visible = idleWasVisible;
                EngineFlame.visible = flameWasVisible;
                poseStack.pushPose();
                try {
                    RotatingPart.translateAndRotate(poseStack);
                    NanoFrame.materialize(FlameIdleCore, poseStack, consumer, packedLight, packedOverlay,
                            frame, 13.0F, 3.0F, 0.0F, 0.0F, 0.0F, true, true, true);
                    NanoFrame.materialize(EngineFlame, poseStack, consumer, packedLight, packedOverlay,
                            frame, 13.0F, 3.0F, 0.0F, 0.0F, 0.0F, true, true, true);
                } finally {
                    poseStack.popPose();
                }
            }
        } finally {
            FlameIdleCore.visible = idleWasVisible;
            EngineFlame.visible = flameWasVisible;
        }

        NanoFrame.materialize(underseat, poseStack, consumer, packedLight, packedOverlay,
                frame, 5.0F, 3.5F, 0.0F, 17.0F, 0.0F, true, false, true);
        NanoFrame.materialize(seat, poseStack, consumer, packedLight, packedOverlay,
                frame, 6.0F, 4.0F, 0.0F, 14.5F, 0.5F, true, false, true);
        NanoFrame.materialize(bb_main, poseStack, consumer, packedLight, packedOverlay,
                frame, 7.0F, 4.0F, 0.0F, 13.0F, -2.5F, true, true, false);
        NanoFrame.materialize(rightarmrest, poseStack, consumer, packedLight, packedOverlay,
                frame, 8.0F, 5.0F, 6.5F, 16.0F, 0.0F, false, true, false);
        NanoFrame.materialize(leftarmrest, poseStack, consumer, packedLight, packedOverlay,
                frame, 8.0F, 5.0F, -6.5F, 16.0F, 0.0F, false, true, false);
        NanoFrame.materialize(backrest, poseStack, consumer, packedLight, packedOverlay,
                frame, 8.5F, 5.5F, 0.0F, 14.0F, -4.5F, false, true, false);

        // Gradually power up the same lamp colors used by the normal renderer.
        if (frame > 14.0F) {
            float brightness = NanoFrame.ease((frame - 14.0F) / 2.0F);
            int backColor = cycleColor(lightTime, BACK_CYCLE_TICKS, BACK_BLUE, BACK_MAGENTA, BACK_VIOLET);
            int armColor = cycleColor(lightTime, ARM_CYCLE_TICKS, ARM_BLUE, ARM_TURQUOISE, ARM_LIME);
            renderLamp(FrontLights, poseStack, consumer, packedOverlay, FRONT_COLOR,
                    brightness, brightness, brightness, 1.0F);
            renderLamp(FrontLightsDim, poseStack, consumer, packedOverlay, FRONT_COLOR,
                    brightness * DIM_BRIGHTNESS, brightness * DIM_BRIGHTNESS, brightness * DIM_BRIGHTNESS, 1.0F);
            renderLamp(BackLights, poseStack, consumer, packedOverlay, backColor,
                    brightness, brightness, brightness, 1.0F);
            renderLamp(BackLightsDim, poseStack, consumer, packedOverlay, backColor,
                    brightness * DIM_BRIGHTNESS, brightness * DIM_BRIGHTNESS, brightness * DIM_BRIGHTNESS, 1.0F);
            renderLamp(armrestlights, poseStack, consumer, packedOverlay, armColor,
                    brightness, brightness, brightness, 1.0F);
        }
    }

    // Smooth round trip: start -> middle -> end -> middle -> start.
    private static int cycleColor(float time, float period, int start, int middle, int end) {
        float t = (float) ((1.0 - Math.cos((time % period) / period * Math.PI * 2.0)) * 0.5);
        if (t <= 0.5F) {
            return blendColor(start, middle, t * 2.0F);
        }
        return blendColor(middle, end, (t - 0.5F) * 2.0F);
    }

    private static int blendColor(int from, int to, float t) {
        int r = Math.round(((from >> 16) & 255) * (1.0F - t) + ((to >> 16) & 255) * t);
        int g = Math.round(((from >> 8) & 255) * (1.0F - t) + ((to >> 8) & 255) * t);
        int b = Math.round((from & 255) * (1.0F - t) + (to & 255) * t);
        return (r << 16) | (g << 8) | b;
    }

    private static void renderLamp(ModelPart lamp, PoseStack poseStack, VertexConsumer consumer,
                                   int packedOverlay, int color, float red, float green,
                                   float blue, float alpha) {
        // Tint the existing white lamp pixels; do not alter the texture or geometry.
        lamp.render(poseStack, consumer, FULL_BRIGHT, packedOverlay,
                red * ((color >> 16) & 255) / 255.0F,
                green * ((color >> 8) & 255) / 255.0F,
                blue * (color & 255) / 255.0F,
                alpha);
    }
}