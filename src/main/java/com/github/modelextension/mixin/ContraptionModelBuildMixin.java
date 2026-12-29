package com.github.modelextension.mixin;

import com.github.modelextension.client.TrainDoorExtensionContext;
import com.github.modelextension.client.TrainDoorExtensionTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.contraptions.render.ContraptionRenderDispatcher", remap = false)
public abstract class ContraptionModelBuildMixin {
    @Inject(method = "buildStructureBuffer", at = @org.spongepowered.asm.mixin.injection.At("HEAD"), remap = false)
    private static void modelextension$beginTrainModelBuild(@Coerce Object renderWorld,
                                                             @Coerce Object contraption,
                                                             @Coerce Object renderType,
                                                             CallbackInfoReturnable<?> callback) {
        TrainDoorExtensionContext.pushModelBuild(TrainDoorExtensionTracker.extensionFor(contraption));
    }

    @Inject(method = "buildStructureBuffer", at = @org.spongepowered.asm.mixin.injection.At("RETURN"), remap = false)
    private static void modelextension$endTrainModelBuild(@Coerce Object renderWorld,
                                                           @Coerce Object contraption,
                                                           @Coerce Object renderType,
                                                           CallbackInfoReturnable<?> callback) {
        TrainDoorExtensionContext.pop();
    }

    @Inject(method = "renderBlockEntities", at = @org.spongepowered.asm.mixin.injection.At("HEAD"), remap = false)
    private static void modelextension$beginTrainDoorEntityRender(@Coerce Object level,
                                                                   @Coerce Object renderWorld,
                                                                   @Coerce Object contraption,
                                                                   @Coerce Object matrices,
                                                                   @Coerce Object bufferSource,
                                                                   CallbackInfo callback) {
        TrainDoorExtensionContext.pushBlockEntityRender(TrainDoorExtensionTracker.extensionFor(contraption));
    }

    @Inject(method = "renderBlockEntities", at = @org.spongepowered.asm.mixin.injection.At("RETURN"), remap = false)
    private static void modelextension$endTrainDoorEntityRender(@Coerce Object level,
                                                                 @Coerce Object renderWorld,
                                                                 @Coerce Object contraption,
                                                                 @Coerce Object matrices,
                                                                 @Coerce Object bufferSource,
                                                                 CallbackInfo callback) {
        TrainDoorExtensionContext.pop();
    }
}
