package christmaswonderland;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.GameRules;
import java.util.HashSet;
import java.util.Set;

public class ChristmasWonderland implements ModInitializer {
    private static final Set<Long> BUILT_VILLAGES = new HashSet<>();
    private static final Set<Long> PREPARED_CHUNKS = new HashSet<>();

    @Override
    public void onInitialize() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof HostileEntity || entity instanceof SlimeEntity) {
                entity.discard();
                return;
            }
            ChristmasMobsAndSleigh.dressMob(entity, world);
        });

        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (!player.isCreative() && pos.getY() == 64 && (state.isOf(Blocks.COBBLESTONE)
                    || state.isOf(Blocks.STONE_BRICKS) || state.isOf(Blocks.BLUE_ICE)
                    || state.isOf(Blocks.PACKED_ICE) || state.isOf(Blocks.GRAVEL)
                    || state.isOf(Blocks.DARK_OAK_PLANKS))) {
                return false;
            }
            return true;
        });

        ServerTickEvents.END_WORLD_TICK.register((ServerWorld world) -> {
            if (world.getRegistryKey() != ServerWorld.OVERWORLD) return;
            long tick = world.getTime();
            world.setTimeOfDay(114000L);

            if (tick == 1) {
                world.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false, world.getServer());
                world.getGameRules().get(GameRules.DO_WEATHER_CYCLE).set(false, world.getServer());
                world.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, world.getServer());
                world.getGameRules().get(GameRules.DO_MOB_GRIEFING).set(false, world.getServer());
                world.setWeather(60000, 0, false, false);
                world.setSpawnPos(new BlockPos(0, 65, 9), 180.0F);
            }

            if (tick % 40 == 0) {
                world.iterateEntities().forEach(e -> {
                    if (e instanceof HostileEntity || e instanceof SlimeEntity) e.discard();
                });
            }

            ChristmasAtmosphere.tick(world, (int) tick);
            ChristmasMobsAndSleigh.tickSleigh(world, (int) tick);

            for (ServerPlayerEntity player : world.getPlayers()) {
                if (tick <= 5 && player.getY() < 65.0) {
                    player.requestTeleport(0.5, 65.0, 9.5);
                }

                int pChunkX = player.getChunkPos().x;
                int pChunkZ = player.getChunkPos().z;
                for (int dx = -4; dx <= 4; dx++) {
                    for (int dz = -4; dz <= 4; dz++) {
                        prepareChunkOnce(world, pChunkX + dx, pChunkZ + dz);
                    }
                }

                int vGridX = Math.floorDiv(player.getBlockX() + 56, 112);
                int vGridZ = Math.floorDiv(player.getBlockZ() + 56, 112);
                if (tick % 60 == 0) {
                    int tx = vGridX * 112;
                    int tz = vGridZ * 112;
                    net.minecraft.util.math.Box townBox = new net.minecraft.util.math.Box(tx - 36, 60, tz - 36, tx + 36, 75, tz + 36);
                    if (world.getEntitiesByClass(net.minecraft.entity.passive.VillagerEntity.class, townBox, e -> e.hasCustomName() && e.getCustomName().getString().contains("Mrs. Claus")).isEmpty()) {
                        net.minecraft.entity.passive.VillagerEntity mrs = net.minecraft.entity.EntityType.VILLAGER.create(world);
                        if (mrs != null) {
                            mrs.refreshPositionAndAngles(tx - 4.5, 65.0, tz + 4.5, 180f, 0f);
                            mrs.setPersistent();
                            mrs.setCustomName(net.minecraft.text.Text.literal("§c§lMrs. Claus"));
                            mrs.setCustomNameVisible(true);
                            world.spawnEntity(mrs);
                        }
                    }
                }
                for (int gx = vGridX - 1; gx <= vGridX + 1; gx++) {
                    for (int gz = vGridZ - 1; gz <= vGridZ + 1; gz++) {
                        long vKey = (((long) gx) << 32) | (gz & 0xffffffffL);
                        if (!BUILT_VILLAGES.contains(vKey)) {
                            int vx = gx * 112;
                            int vz = gz * 112;
                            int vChunkX = vx >> 4;
                            int vChunkZ = vz >> 4;
                            for (int cx = vChunkX - 3; cx <= vChunkX + 3; cx++) {
                                for (int cz = vChunkZ - 3; cz <= vChunkZ + 3; cz++) {
                                    prepareChunkOnce(world, cx, cz);
                                }
                            }
                            BUILT_VILLAGES.add(vKey);
                            NorthPoleBuilder.build(world, new BlockPos(vx, 64, vz));
                        }
                    }
                }
            }
        });
    }

    private static void prepareChunkOnce(ServerWorld world, int chunkX, int chunkZ) {
        long cKey = ChunkPos.toLong(chunkX, chunkZ);
        if (PREPARED_CHUNKS.contains(cKey)) return;
        PREPARED_CHUNKS.add(cKey);
        world.getChunk(chunkX, chunkZ);
        flattenAndDecorateChunk(world, chunkX, chunkZ);
    }

    private static void flattenAndDecorateChunk(ServerWorld world, int chunkX, int chunkZ) {
        int startX = chunkX * 16;
        int startZ = chunkZ * 16;

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = startX + lx;
                int wz = startZ + lz;

                for (int y = 65; y <= 320; y++) {
                    BlockPos pos = new BlockPos(wx, y, wz);
                    if (!world.getBlockState(pos).isAir()) {
                        world.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
                    }
                }
                for (int y = 58; y < 64; y++) {
                    world.setBlockState(new BlockPos(wx, y, wz), Blocks.DIRT.getDefaultState(), 2);
                }

                // Perfectly centered 5-block-wide highways on every 112-block grid line (-2..+2)
                int relX = Math.floorMod(wx + 56, 112) - 56;
                int relZ = Math.floorMod(wz + 56, 112) - 56;
                boolean isEWRoad = Math.abs(relZ) <= 2;
                boolean isNSRoad = Math.abs(relX) <= 2;

                if (isEWRoad || isNSRoad) {
                    BlockState roadBlock = ((wx + wz) % 3 == 0 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS).getDefaultState();
                    world.setBlockState(new BlockPos(wx, 64, wz), roadBlock, 2);
                } else {
                    world.setBlockState(new BlockPos(wx, 64, wz), Blocks.SNOW_BLOCK.getDefaultState(), 2);
                    // Zero-gap birch fences & lampposts all the way down every road (relX == +-3 or relZ == +-3)
                    boolean isEWEdge = Math.abs(relZ) == 3 && Math.abs(relX) > 2;
                    boolean isNSEdge = Math.abs(relX) == 3 && Math.abs(relZ) > 2;
                    if (isEWEdge || isNSEdge) {
                        world.setBlockState(new BlockPos(wx, 65, wz), Blocks.BIRCH_FENCE.getDefaultState(), 2);
                        if ((isEWEdge && Math.floorMod(wx, 12) == 0) || (isNSEdge && Math.floorMod(wz, 12) == 0)) {
                            world.setBlockState(new BlockPos(wx, 66, wz), Blocks.SPRUCE_FENCE.getDefaultState(), 2);
                            world.setBlockState(new BlockPos(wx, 67, wz), Blocks.LANTERN.getDefaultState(), 2);
                        }
                    }
                }
            }
        }

        // Surrounding Magical Christmas Pine Forests outside village boundaries
        for (int lx = 2; lx < 14; lx += 5) {
            for (int lz = 2; lz < 14; lz += 5) {
                int wx = startX + lx;
                int wz = startZ + lz;
                int hash = Math.abs(wx * 31 + wz * 17) % 100;
                if (hash < 24) {
                    int relX = Math.abs(Math.floorMod(wx + 56, 112) - 56);
                    int relZ = Math.abs(Math.floorMod(wz + 56, 112) - 56);
                    boolean inVillage = (relX <= 42 && relZ <= 42);
                    boolean nearRoad = (relX <= 7 || relZ <= 7);
                    if (!inVillage && !nearRoad) {
                        placeChristmasTree(world, new BlockPos(wx, 65, wz), hash % 4);
                    }
                }
            }
        }

        if (Math.floorMod(chunkX, 5) == 0 && Math.floorMod(chunkZ, 5) == 0) {
            int wx = startX + 8;
            int wz = startZ + 8;
            int relX = Math.abs(Math.floorMod(wx + 56, 112) - 56);
            int relZ = Math.abs(Math.floorMod(wz + 56, 112) - 56);
            if (!(relX <= 42 && relZ <= 42) && !(relX <= 7 || relZ <= 7)) {
                ChristmasMobsAndSleigh.spawnReindeerHerd(world, new BlockPos(wx, 65, wz));
            }
        }
    }

    private static void placeChristmasTree(ServerWorld world, BlockPos base, int variant) {
        int height = 6 + variant;
        for (int y = 0; y < height; y++) {
            world.setBlockState(base.up(y), Blocks.SPRUCE_LOG.getDefaultState(), 2);
        }
        for (int y = 2; y <= height + 1; y++) {
            int radius = Math.max(1, (height + 2 - y) / 2);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) <= radius + 1 && !(dx == 0 && dz == 0 && y < height)) {
                        BlockPos leafPos = base.add(dx, y, dz);
                        if (world.getBlockState(leafPos).isAir()) {
                            int deco = Math.abs(dx * 7 + dz * 13 + y * 5) % 12;
                            if (deco == 0) {
                                world.setBlockState(leafPos, Blocks.SHROOMLIGHT.getDefaultState(), 2);
                            } else if (deco == 1) {
                                world.setBlockState(leafPos, Blocks.SEA_LANTERN.getDefaultState(), 2);
                            } else {
                                world.setBlockState(leafPos, Blocks.SPRUCE_LEAVES.getDefaultState(), 2);
                                if (world.getBlockState(leafPos.up()).isAir()) {
                                    world.setBlockState(leafPos.up(), Blocks.SNOW.getDefaultState(), 2);
                                }
                            }
                        }
                    }
                }
            }
        }
        world.setBlockState(base.up(height + 2), Blocks.GLOWSTONE.getDefaultState(), 2);
    }
}
