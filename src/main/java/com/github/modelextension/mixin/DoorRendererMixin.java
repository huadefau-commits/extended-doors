package com.github.modelextension.mixin;

import com.github.modelextension.block.DoorInventory;
import com.github.modelextension.client.TrainDoorExtensionContext;
import com.github.modelextension.client.TrainNameExtension;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
    "com.simibubi.create.content.decoration.slidingDoor.SlidingDoorRenderer",
    "net.adeptstack.Blocks.Doors.SlidingDoor.TrainSlidingDoorBlockRenderer"
}, remap = false)
public abstract class DoorRendererMixin {
    private static final double MODEL_UNITS_PER_BLOCK = 16.0;
    private static final double FULL_DOOR_HEIGHT_IN_BLOCKS = 2.0;

    @Inject(
        method = "renderSafe(Lcom/simibubi/create/content/decoration/slidingDoor/SlidingDoorBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
        at = @org.spongepowered.asm.mixin.injection.At("HEAD"),
        remap = false
    )
    private void modelextension$beginTrainDoorRender(@Coerce Object blockEntity,
                                                       float partialTick,
                                                       PoseStack poseStack,
                                                       MultiBufferSource bufferSource,
                                                       int packedLight,
                                                       int packedOverlay,
                                                       CallbackInfo callback) {
        TrainNameExtension.Extension extension = extensionFor(blockEntity);
        if (extension.isZero()) {
            return;
        }

        double belowInBlocks = extension.below() / MODEL_UNITS_PER_BLOCK;
        double totalExtensionInBlocks = (extension.below() + extension.above()) / MODEL_UNITS_PER_BLOCK;
        float scale = (float) (1.0 + totalExtensionInBlocks / FULL_DOOR_HEIGHT_IN_BLOCKS);
        if (!Float.isFinite(scale)) {
            return;
        }
        poseStack.pushPose();
        if (belowInBlocks > 0.0) {
            poseStack.translate(0.0, -belowInBlocks, 0.0);
        }
        poseStack.scale(1.0f, scale, 1.0f);
    }

    @Inject(
        method = "renderSafe(Lcom/simibubi/create/content/decoration/slidingDoor/SlidingDoorBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
        at = @org.spongepowered.asm.mixin.injection.At("RETURN"),
        remap = false
    )
    private void modelextension$endTrainDoorRender(@Coerce Object blockEntity,
                                                     float partialTick,
                                                     PoseStack poseStack,
                                                     MultiBufferSource bufferSource,
                                                     int packedLight,
                                                     int packedOverlay,
                                                     CallbackInfo callback) {
        if (!extensionFor(blockEntity).isZero()) {
            poseStack.popPose();
        }
    }

    private static TrainNameExtension.Extension extensionFor(Object blockEntity) {
        TrainNameExtension.Extension extension = TrainDoorExtensionContext.current();
        if (extension.isZero() || !(blockEntity instanceof BlockEntity doorEntity)
            || !DoorInventory.isSupported(BuiltInRegistries.BLOCK.getKey(doorEntity.getBlockState().getBlock()))) {
            return TrainNameExtension.Extension.NONE;
        }

        double totalExtensionInBlocks = (extension.below() + extension.above()) / MODEL_UNITS_PER_BLOCK;
        float scale = (float) (1.0 + totalExtensionInBlocks / FULL_DOOR_HEIGHT_IN_BLOCKS);
        return Float.isFinite(scale) ? extension : TrainNameExtension.Extension.NONE;
    }
}
