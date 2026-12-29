package com.github.modelextension.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.github.modelextension.block.DoorInventory;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;

public final class DoorModelBaking {
    private static final double MODEL_UNITS_PER_BLOCK = 16.0;

    private DoorModelBaking() {}

    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ResourceLocation, BakedModel> models = event.getModels();
        models.replaceAll((id, model) -> DoorInventory.isSupported(id) ? new StretchingModel(model) : model);
    }

    private static List<BakedQuad> stretchQuads(List<BakedQuad> quads, BlockState state) {
        if (state == null) {
            return quads;
        }

        TrainNameExtension.Extension extension = TrainDoorExtensionContext.modelBuildExtension();
        if (extension.isZero()) {
            return quads;
        }

        String half = DoorInventory.getHalf(state);
        double amount = "upper".equals(half) ? extension.above() : "lower".equals(half) ? extension.below() : 0.0;
        if (amount == 0.0) {
            return quads;
        }

        float extensionInBlocks = (float) (amount / MODEL_UNITS_PER_BLOCK);
        float scale = 1.0f + extensionInBlocks;
        if (!Float.isFinite(extensionInBlocks) || !Float.isFinite(scale)) {
            return quads;
        }
        float offset = "lower".equals(half) ? -extensionInBlocks : 0.0f;
        List<BakedQuad> stretched = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            int[] vertices = quad.getVertices().clone();
            for (int i = 0; i < vertices.length; i += 8) {
                float y = Float.intBitsToFloat(vertices[i + 1]);
                vertices[i + 1] = Float.floatToRawIntBits(y * scale + offset);
            }
            stretched.add(new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(),
                quad.isShade(), quad.hasAmbientOcclusion()));
        }
        return stretched;
    }

    private static final class StretchingModel extends BakedModelWrapper<BakedModel> {
        private StretchingModel(BakedModel originalModel) {
            super(originalModel);
        }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
            return stretchQuads(originalModel.getQuads(state, side, random), state);
        }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData modelData,
                                        RenderType renderType) {
            return stretchQuads(originalModel.getQuads(state, side, random, modelData, renderType), state);
        }
    }
}
