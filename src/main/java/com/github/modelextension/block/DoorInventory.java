package com.github.modelextension.block;

import java.util.Set;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public final class DoorInventory {
    private static final Set<String> CREATE_DOORS = Set.of(
        "andesite_door",
        "brass_door",
        "copper_door",
        "framed_glass_door",
        "train_door"
    );

    private DoorInventory() {}

    public static boolean isSupported(ResourceLocation id) {
        return ("trainutilities".equals(id.getNamespace()) && id.getPath().startsWith("door_"))
            || ("create".equals(id.getNamespace()) && CREATE_DOORS.contains(id.getPath()));
    }

    public static String getHalf(BlockState state) {
        for (var entry : state.getValues().entrySet()) {
            Property<?> property = entry.getKey();
            if ("half".equals(property.getName())) {
                return entry.getValue().toString();
            }
        }
        return null;
    }
}
