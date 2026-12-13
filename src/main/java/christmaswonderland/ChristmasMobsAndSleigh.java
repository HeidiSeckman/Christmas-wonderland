package christmaswonderland;

import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MagmaCubeEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

import java.util.ArrayList;
import java.util.List;

public class ChristmasMobsAndSleigh {
    private static VillagerEntity flyingSanta = null;
    private static DisplayEntity.BlockDisplayEntity sleighBody = null;
    private static DisplayEntity.BlockDisplayEntity sleighTrim = null;
    private static final List<HorseEntity> flyingReindeer = new ArrayList<>();

    public static void dressMob(Entity entity, ServerWorld world) {
        if (entity instanceof BlazeEntity || entity instanceof MagmaCubeEntity || entity instanceof GhastEntity) {
            entity.discard();
            return;
        }
        if (entity instanceof HostileEntity || entity instanceof VillagerEntity) {
            MobEntity mob = (MobEntity) entity;
            mob.extinguish();
            applySweater(mob);
        }
    }

    public static void applySweater(MobEntity mob) {
        if (!mob.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.LEATHER_CHESTPLATE)) {
            int sweaterColor = (mob.getId() % 2 == 0) ? 0xC81D25 : 0x1B7F3A;
            ItemStack sweater = new ItemStack(Items.LEATHER_CHESTPLATE);
            sweater.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(sweaterColor, true));
            mob.equipStack(EquipmentSlot.CHEST, sweater);
            mob.setEquipmentDropChance(EquipmentSlot.CHEST, 0.0f);
        }
        if (!mob.getEquippedStack(EquipmentSlot.HEAD).isOf(Items.LEATHER_HELMET)) {
            ItemStack santaHat = new ItemStack(Items.LEATHER_HELMET);
            santaHat.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(0xD90429, true));
            mob.equipStack(EquipmentSlot.HEAD, santaHat);
            mob.setEquipmentDropChance(EquipmentSlot.HEAD, 0.0f);
        }
    }

    public static void spawnReindeerHerd(ServerWorld world, BlockPos center) {
        String[] names = {"Rudolph", "Dasher", "Dancer", "Prancer", "Vixen", "Comet", "Cupid", "Donner", "Blitzen"};
        for (int i = 0; i < names.length; i++) {
            HorseEntity reindeer = EntityType.HORSE.create(world);
            if (reindeer != null) {
                BlockPos pos = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, center.add((i % 3) * 4 - 4, 0, (i / 3) * 4 - 4));
                reindeer.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
                reindeer.setCustomName(Text.literal((i == 0 ? "§c§l" : "§6") + names[i]));
                reindeer.setCustomNameVisible(true);
                ItemStack harness = new ItemStack(Items.LEATHER_HORSE_ARMOR);
                harness.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(i == 0 ? 0xD90429 : 0x1B7F3A, true));
                reindeer.equipStack(EquipmentSlot.BODY, harness);
                world.spawnEntity(reindeer);
            }
        }
    }

    public static void tickSleigh(ServerWorld world, int tick) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (tick % 20 == 0) {
                for (Entity e : world.getOtherEntities(player, player.getBoundingBox().expand(80.0))) {
                    if (e instanceof BlazeEntity || e instanceof MagmaCubeEntity || e instanceof GhastEntity) {
                        e.discard();
                    } else if (e instanceof HostileEntity || e instanceof VillagerEntity) {
                        MobEntity mob = (MobEntity) e;
                        mob.extinguish();
                        applySweater(mob);
                    }
                }
            }

            // Slow, graceful, majestic glide across the night sky
            double angle = tick * 0.012;
            double sx = player.getX() + Math.cos(angle) * 20.0;
            double sy = player.getY() + 11.0 + Math.sin(tick * 0.03) * 1.2;
            double sz = player.getZ() + Math.sin(angle) * 20.0;

            double dx = -Math.sin(angle);
            double dz = Math.cos(angle);
            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));

            // 1. Solid 3D Red & Gold Sleigh Blocks
            if (sleighBody == null || !sleighBody.isAlive() || sleighBody.getWorld() != world) {
                sleighBody = EntityType.BLOCK_DISPLAY.create(world);
                if (sleighBody != null) {
                    sleighBody.setBlockState(Blocks.RED_CONCRETE.getDefaultState());
                    sleighBody.setGlowing(true);
                    world.spawnEntity(sleighBody);
                }
            }
            if (sleighTrim == null || !sleighTrim.isAlive() || sleighTrim.getWorld() != world) {
                sleighTrim = EntityType.BLOCK_DISPLAY.create(world);
                if (sleighTrim != null) {
                    sleighTrim.setBlockState(Blocks.GOLD_BLOCK.getDefaultState());
                    sleighTrim.setGlowing(true);
                    world.spawnEntity(sleighTrim);
                }
            }
            if (sleighBody != null) sleighBody.refreshPositionAndAngles(sx - 0.5, sy, sz - 0.5, yaw, 0f);
            if (sleighTrim != null) sleighTrim.refreshPositionAndAngles(sx - 0.5, sy - 0.4, sz - 0.5, yaw, 0f);

            // 2. Santa Claus sitting inside the sleigh
            if (flyingSanta == null || !flyingSanta.isAlive() || flyingSanta.getWorld() != world) {
                flyingSanta = EntityType.VILLAGER.create(world);
                if (flyingSanta != null) {
                    flyingSanta.setNoGravity(true);
                    flyingSanta.setInvulnerable(true);
                    flyingSanta.setGlowing(true);
                    flyingSanta.setCustomName(Text.literal("§c§l🎅 Santa Claus"));
                    flyingSanta.setCustomNameVisible(true);
                    ItemStack suit = new ItemStack(Items.LEATHER_CHESTPLATE);
                    suit.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(0xD90429, true));
                    flyingSanta.equipStack(EquipmentSlot.CHEST, suit);
                    ItemStack hat = new ItemStack(Items.LEATHER_HELMET);
                    hat.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(0xD90429, true));
                    flyingSanta.equipStack(EquipmentSlot.HEAD, hat);
                    world.spawnEntity(flyingSanta);
                }
            }
            if (flyingSanta != null) {
                flyingSanta.refreshPositionAndAngles(sx, sy + 0.6, sz, yaw, 0f);
                flyingSanta.setVelocity(Vec3d.ZERO);
            }

            // 3. Real 3D Flying Reindeer Team pulling the sleigh in front
            if (flyingReindeer.size() < 4 || !flyingReindeer.get(0).isAlive() || flyingReindeer.get(0).getWorld() != world) {
                flyingReindeer.forEach(Entity::discard);
                flyingReindeer.clear();
                String[] team = {"Dasher", "Prancer", "Comet", "Rudolph"};
                for (int i = 0; i < 4; i++) {
                    HorseEntity deer = EntityType.HORSE.create(world);
                    if (deer != null) {
                        deer.setNoGravity(true);
                        deer.setInvulnerable(true);
                        deer.setGlowing(true);
                        deer.setCustomName(Text.literal((i == 3 ? "§c§l★ " : "§6") + team[i]));
                        deer.setCustomNameVisible(true);
                        ItemStack harness = new ItemStack(Items.LEATHER_HORSE_ARMOR);
                        harness.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(i == 3 ? 0xD90429 : 0x1B7F3A, true));
                        deer.equipStack(EquipmentSlot.BODY, harness);
                        world.spawnEntity(deer);
                        flyingReindeer.add(deer);
                    }
                }
            }
            for (int i = 0; i < flyingReindeer.size(); i++) {
                HorseEntity deer = flyingReindeer.get(i);
                double lead = 3.2 + i * 2.4;
                double bob = Math.sin(tick * 0.08 + i) * 0.25;
                deer.refreshPositionAndAngles(sx + dx * lead, sy + 0.2 + bob, sz + dz * lead, yaw, 0f);
                deer.setVelocity(Vec3d.ZERO);
            }

            // Soft magical stardust trail behind the sleigh (no red/fire cloud)
            if (tick % 2 == 0) {
                world.spawnParticles(ParticleTypes.END_ROD, sx - dx * 1.2, sy + 0.2, sz - dz * 1.2, 2, 0.3, 0.15, 0.3, 0.01);
            }

            if (tick % 200 == 0) {
                SoundEvent santaVoice = SoundEvent.of(Identifier.of("christmaswonderland", "santa_hohoho"));
                player.playSoundToPlayer(santaVoice, SoundCategory.MASTER, 1.0f, 1.0f);
                player.sendMessage(Text.literal("§c§l🎅 Santa: §f\"Ho! Ho! Ho! Merry Christmas!\""), true);
            }
            if (tick % 140 == 0) {
                BlockPos drop = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, BlockPos.ofFloored(sx, sy, sz));
                if (world.getBlockState(drop).isAir() || world.getBlockState(drop).isOf(Blocks.SNOW)) {
                    world.setBlockState(drop, Blocks.CHEST.getDefaultState());
                    if (world.getBlockEntity(drop) instanceof ChestBlockEntity chest) {
                        chest.setStack(0, new ItemStack(Items.COOKIE, 8));
                        chest.setStack(1, new ItemStack(Items.GOLDEN_APPLE, 2));
                        chest.setStack(2, new ItemStack(Items.EMERALD, 5));
                        chest.setStack(3, new ItemStack(Items.DIAMOND, 2));
                    }
                    world.spawnParticles(ParticleTypes.FIREWORK, drop.getX() + 0.5, drop.getY() + 1.0, drop.getZ() + 0.5, 25, 0.4, 0.6, 0.4, 0.05);
                    player.sendMessage(Text.literal("§e★ Santa's Present dropped at §b" + drop.getX() + ", " + drop.getY() + ", " + drop.getZ()), true);
                }
            }
        }
    }
}
