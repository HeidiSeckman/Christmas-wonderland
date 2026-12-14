package christmaswonderland;

import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.random.Random;
import org.joml.Vector3f;

public class ChristmasAtmosphere {
    private static final DustParticleEffect RED_FLAKE = new DustParticleEffect(new Vector3f(0.95f, 0.12f, 0.15f), 1.35f);
    private static final DustParticleEffect GREEN_FLAKE = new DustParticleEffect(new Vector3f(0.10f, 0.88f, 0.25f), 1.35f);
    private static final DustParticleEffect AURORA_GREEN = new DustParticleEffect(new Vector3f(0.15f, 1.0f, 0.55f), 2.2f);
    private static final DustParticleEffect AURORA_CYAN = new DustParticleEffect(new Vector3f(0.20f, 0.75f, 1.0f), 2.2f);
    private static final DustParticleEffect AURORA_MAGENTA = new DustParticleEffect(new Vector3f(0.85f, 0.25f, 0.95f), 2.0f);

    private static final float[] MELODY = {
        1.0f, 1.0f, 1.0f, 0f, 1.0f, 1.0f, 1.0f, 0f,
        1.0f, 1.189f, 0.794f, 0.891f, 1.0f, 0f, 0f, 0f,
        1.059f, 1.059f, 1.059f, 1.059f, 1.059f, 1.0f, 1.0f, 1.0f,
        1.0f, 0.891f, 0.891f, 1.0f, 0.891f, 0f, 1.189f, 0f
    };

    public static void tick(ServerWorld world, int tick) {
        Random rand = world.getRandom();
        for (ServerPlayerEntity player : world.getPlayers()) {
            double px = player.getX();
            double py = player.getY();
            double pz = player.getZ();

            // 1. Visible floating White Snowflakes (ParticleTypes.SNOWFLAKE) + Red & Green festive flakes
            world.spawnParticles(player, ParticleTypes.SNOWFLAKE, true,
                    px, py + 7.0, pz, 45, 18.0, 6.0, 18.0, 0.01);

            for (int i = 0; i < 16; i++) {
                double sx = px + (rand.nextDouble() - 0.5) * 34.0;
                double sy = py + 1.5 + rand.nextDouble() * 12.0;
                double sz = pz + (rand.nextDouble() - 0.5) * 34.0;
                DustParticleEffect flake = (i % 2 == 0) ? RED_FLAKE : GREEN_FLAKE;
                world.spawnParticles(player, flake, true, sx, sy, sz, 1, 0.2, 0.2, 0.2, 0.005);
            }

            // 2. Magical Aurora Borealis & Starlight in the sky
            if (tick % 2 == 0) {
                double wave = tick * 0.04;
                for (int i = 0; i < 14; i++) {
                    double ax = px + (i - 7) * 5.5 + Math.sin(wave + i * 0.5) * 4.0;
                    double az = pz + Math.cos(wave + i * 0.4) * 18.0;
                    double ay = 96.0 + Math.sin(wave + i * 0.7) * 4.0;
                    DustParticleEffect aurora = (i % 3 == 0) ? AURORA_GREEN : (i % 3 == 1 ? AURORA_CYAN : AURORA_MAGENTA);
                    world.spawnParticles(player, aurora, true, ax, ay, az, 1, 0.8, 0.6, 0.8, 0.0);
                }
                world.spawnParticles(player, ParticleTypes.END_ROD, true,
                        px + (rand.nextDouble() - 0.5) * 56.0,
                        88.0 + rand.nextDouble() * 16.0,
                        pz + (rand.nextDouble() - 0.5) * 56.0,
                        2, 1.5, 1.5, 1.5, 0.01);
            }

            // 3. Festive Christmas Chime Music
            if (tick % 8 == 0) {
                float pitch = MELODY[(tick / 8) % MELODY.length];
                if (pitch > 0f) {
                    world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(),
                            SoundCategory.AMBIENT, 0.35f, pitch);
                }
            }
        }
    }
}
