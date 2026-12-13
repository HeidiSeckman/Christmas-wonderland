package christmaswonderland;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.level.ServerWorldProperties;
import org.joml.Vector3f;

public class ChristmasAtmosphere {
    private static final float[] JINGLE_BELLS_NOTES = {
        1.0f, 1.0f, 1.0f, 0.0f,
        1.0f, 1.0f, 1.0f, 0.0f,
        1.0f, 1.189f, 0.793f, 0.890f,
        1.0f, 0.0f, 0.0f, 0.0f,
        1.059f, 1.059f, 1.059f, 1.059f,
        1.059f, 1.0f, 1.0f, 1.0f,
        1.0f, 0.890f, 0.890f, 1.0f,
        0.890f, 0.0f, 1.189f, 0.0f
    };

    private static final DustParticleEffect[] SKY_BULBS = {
        new DustParticleEffect(new Vector3f(1.0f, 0.05f, 0.05f), 2.2f),
        new DustParticleEffect(new Vector3f(0.05f, 1.0f, 0.20f), 2.2f),
        new DustParticleEffect(new Vector3f(1.0f, 0.85f, 0.05f), 2.2f),
        new DustParticleEffect(new Vector3f(0.10f, 0.65f, 1.0f), 2.2f),
        new DustParticleEffect(new Vector3f(0.95f, 0.20f, 1.0f), 2.2f)
    };

    private static final DustParticleEffect RED_SNOWFLAKE = new DustParticleEffect(new Vector3f(1.0f, 0.08f, 0.12f), 1.6f);
    private static final DustParticleEffect GREEN_SNOWFLAKE = new DustParticleEffect(new Vector3f(0.08f, 0.95f, 0.22f), 1.6f);

    public static void tick(ServerWorld world, int tick) {
        if (world.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE)) {
            world.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false, world.getServer());
        }
        if (world.getGameRules().getBoolean(GameRules.DO_WEATHER_CYCLE)) {
            world.getGameRules().get(GameRules.DO_WEATHER_CYCLE).set(false, world.getServer());
        }
        if (world.getGameRules().getBoolean(GameRules.DO_FIRE_TICK)) {
            world.getGameRules().get(GameRules.DO_FIRE_TICK).set(false, world.getServer());
        }
        world.setTimeOfDay(16500L);
        if (world.getLevelProperties() instanceof ServerWorldProperties props) {
            props.setRaining(false);
            props.setThundering(false);
            props.setRainTime(0);
            props.setThunderTime(0);
            props.setClearWeatherTime(1000000);
        }
        world.setWeather(1000000, 0, false, false);

        Random random = world.getRandom();
        for (ServerPlayerEntity player : world.getPlayers()) {
            for (int i = 0; i < 1800; i++) {
                int x = player.getBlockX() + random.nextInt(180) - 90;
                int z = player.getBlockZ() + random.nextInt(180) - 90;
                BlockPos top = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, new BlockPos(x, 0, z));
                BlockPos below = top.down();
                BlockState topState = world.getBlockState(top);
                BlockState belowState = world.getBlockState(below);

                if (topState.isOf(Blocks.FIRE) || topState.isOf(Blocks.SOUL_FIRE)) {
                    world.setBlockState(top, Blocks.SNOW.getDefaultState());
                    continue;
                }
                if (belowState.isOf(Blocks.FIRE) || belowState.isOf(Blocks.SOUL_FIRE) || belowState.isOf(Blocks.CAMPFIRE)) {
                    world.setBlockState(below, Blocks.SNOW.getDefaultState());
                    continue;
                }

                if (isBlockedFoliage(belowState.getBlock())) {
                    world.setBlockState(below, Blocks.SNOW.getDefaultState());
                    if (isBlockedFoliage(world.getBlockState(below.down()).getBlock())) {
                        world.setBlockState(below.down(), Blocks.SNOW.getDefaultState());
                    }
                    continue;
                }
                if (isBlockedFoliage(topState.getBlock())) {
                    world.setBlockState(top, Blocks.SNOW.getDefaultState());
                    continue;
                }

                if (belowState.isOf(Blocks.WATER)) {
                    world.setBlockState(below, Blocks.ICE.getDefaultState());
                } else if (topState.isAir()
                        && belowState.isSolidBlock(world, below)
                        && !belowState.isOf(Blocks.SNOW)
                        && !belowState.isOf(Blocks.SHROOMLIGHT)
                        && !belowState.isOf(Blocks.SEA_LANTERN)
                        && !belowState.isOf(Blocks.GLOWSTONE)
                        && !belowState.isOf(Blocks.RED_CANDLE)
                        && !belowState.isOf(Blocks.GREEN_CANDLE)) {
                    world.setBlockState(top, Blocks.SNOW.getDefaultState());
                    int deco = random.nextInt(50);
                    if (deco == 0 && (belowState.isOf(Blocks.GRASS_BLOCK) || belowState.isOf(Blocks.DIRT) || belowState.isOf(Blocks.SNOW_BLOCK))) {
                        for (int ty = 0; ty < 9; ty++) world.setBlockState(top.up(ty), Blocks.SPRUCE_LOG.getDefaultState());
                        for (int layer = 0; layer < 7; layer++) {
                            int r = Math.max(1, 4 - (layer / 2));
                            for (int dx = -r; dx <= r; dx++) {
                                for (int dz = -r; dz <= r; dz++) {
                                    if (Math.abs(dx) + Math.abs(dz) <= r + 1 && !(dx == 0 && dz == 0)) {
                                        BlockPos lp = top.add(dx, 2 + layer, dz);
                                        if (world.getBlockState(lp).isAir()) {
                                            int mod = Math.abs(dx + dz + layer) % 5;
                                            if (mod == 0) world.setBlockState(lp, Blocks.SHROOMLIGHT.getDefaultState());
                                            else if (mod == 1) world.setBlockState(lp, Blocks.SEA_LANTERN.getDefaultState());
                                            else if (mod == 2) world.setBlockState(lp, Blocks.GLOWSTONE.getDefaultState());
                                            else world.setBlockState(lp, Blocks.SPRUCE_LEAVES.getDefaultState());
                                        }
                                    }
                                }
                            }
                        }
                        world.setBlockState(top.up(9), Blocks.GLOWSTONE.getDefaultState());
                    } else if (deco == 1) world.setBlockState(top, Blocks.SEA_LANTERN.getDefaultState());
                    else if (deco == 2) world.setBlockState(top, Blocks.GLOWSTONE.getDefaultState());
                    else if (deco == 3) world.setBlockState(top, Blocks.RED_CANDLE.getDefaultState());
                    else if (deco == 4) world.setBlockState(top, Blocks.GREEN_CANDLE.getDefaultState());
                    else if (deco == 5) world.setBlockState(top, Blocks.SHROOMLIGHT.getDefaultState());
                }
            }

            for (int s = 0; s < 150; s++) {
                double sx = player.getX() + (random.nextDouble() - 0.5) * 40.0;
                double sy = player.getY() + random.nextDouble() * 16.0;
                double sz = player.getZ() + (random.nextDouble() - 0.5) * 40.0;
                world.spawnParticles(ParticleTypes.SNOWFLAKE, sx, sy, sz, 1, 0.02, -0.09, 0.02, 0.02);

                if (s % 3 == 0) {
                    world.spawnParticles(RED_SNOWFLAKE, sx + 0.4, sy, sz, 1, 0.02, -0.08, 0.02, 0.01);
                } else if (s % 3 == 1) {
                    world.spawnParticles(GREEN_SNOWFLAKE, sx - 0.4, sy, sz, 1, 0.02, -0.08, 0.02, 0.01);
                }
                if (s % 5 == 0) {
                    world.spawnParticles(ParticleTypes.END_ROD, sx, sy, sz, 1, 0.05, -0.04, 0.05, 0.01);
                    world.spawnParticles(ParticleTypes.WAX_ON, sx, sy - 0.3, sz, 1, 0.05, 0.02, 0.05, 0.01);
                }
            }

            for (int strand = -1; strand <= 1; strand++) {
                for (int b = -24; b <= 24; b += 2) {
                    double lx = player.getX() + b;
                    double lz = player.getZ() + strand * 14.0;
                    double sag = Math.cos((b / 24.0) * (Math.PI / 2.0)) * 3.5;
                    double ly = player.getY() + 14.0 - sag;
                    DustParticleEffect bulb = SKY_BULBS[Math.abs(b / 2 + strand + tick / 6) % SKY_BULBS.length];
                    world.spawnParticles(bulb, lx, ly, lz, 1, 0.0, 0.0, 0.0, 0.0);
                }
            }

            if (tick % 6 == 0) {
                float pitch = JINGLE_BELLS_NOTES[(tick / 6) % JINGLE_BELLS_NOTES.length];
                if (pitch > 0.0f) {
                    player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 0.75f, pitch);
                    player.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 0.40f, pitch);
                }
            }
        }
    }

    private static boolean isBlockedFoliage(Block block) {
        return block instanceof FlowerBlock
                || block instanceof TallPlantBlock
                || block == Blocks.SHORT_GRASS
                || block == Blocks.TALL_GRASS
                || block == Blocks.FERN
                || block == Blocks.LARGE_FERN
                || block == Blocks.DEAD_BUSH
                || block == Blocks.PINK_PETALS
                || block == Blocks.SWEET_BERRY_BUSH
                || block == Blocks.CACTUS;
    }
}
