package christmaswonderland;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

import java.util.HashSet;
import java.util.Set;

public class ChristmasWonderland implements ModInitializer {
    private static final Set<String> BUILT_SECTORS = new HashSet<>();
    private static int tick = 0;

    @Override
    public void onInitialize() {
        ServerEntityEvents.ENTITY_LOAD.register(ChristmasMobsAndSleigh::dressMob);
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            tick++;
            ChristmasAtmosphere.tick(world, tick);
            ChristmasMobsAndSleigh.tickSleigh(world, tick);
            for (ServerPlayerEntity p : world.getPlayers()) {
                int sx = Math.floorDiv(p.getBlockX(), 160);
                int sz = Math.floorDiv(p.getBlockZ(), 160);
                String key = sx + ":" + sz;
                if (BUILT_SECTORS.add(key)) {
                    BlockPos center = p.getBlockPos().add(10, 0, 10);
                    NorthPoleBuilder.build(world, center);
                    ChristmasMobsAndSleigh.spawnReindeerHerd(world, center.add(4, 0, -6));
                }
            }
        });
    }
}
