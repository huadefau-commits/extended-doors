package com.github.modelextension.client;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.simibubi.create.CreateClient;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.render.ContraptionRenderDispatcher;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class TrainDoorExtensionTracker {
    private static final Map<Contraption, TrainNameExtension.Extension> EXTENSIONS = new WeakHashMap<>();

    private TrainDoorExtensionTracker() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Level level = Minecraft.getInstance().level;
        if (level == null) {
            EXTENSIONS.clear();
            return;
        }

        Set<Contraption> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Train train : CreateClient.RAILWAYS.sided(level).trains.values()) {
            if (train.carriages == null) {
                continue;
            }

            TrainNameExtension.Extension extension =
                TrainNameExtension.parse(train.name == null ? null : train.name.getString());
            for (Carriage carriage : train.carriages) {
                Carriage.DimensionalCarriageEntity dimensional = carriage.getDimensionalIfPresent(level.dimension());
                if (dimensional == null) {
                    continue;
                }

                WeakReference<CarriageContraptionEntity> reference = dimensional.entity;
                CarriageContraptionEntity entity = reference == null ? null : reference.get();
                if (entity == null) {
                    continue;
                }

                Contraption contraption = entity.getContraption();
                if (contraption == null) {
                    continue;
                }

                seen.add(contraption);
                TrainNameExtension.Extension previous = EXTENSIONS.put(contraption, extension);
                if (previous == null ? !extension.isZero() : !previous.equals(extension)) {
                    ContraptionRenderDispatcher.invalidate(contraption);
                }
            }
        }

        EXTENSIONS.keySet().removeIf(contraption -> !seen.contains(contraption));
    }

    public static TrainNameExtension.Extension extensionFor(Object contraption) {
        TrainNameExtension.Extension extension = EXTENSIONS.get(contraption);
        return extension == null ? TrainNameExtension.Extension.NONE : extension;
    }
}
