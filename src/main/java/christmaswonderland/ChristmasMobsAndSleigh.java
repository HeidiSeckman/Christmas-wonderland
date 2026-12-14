package christmaswonderland;

import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import org.joml.Vector3f;
import java.util.ArrayList;
import java.util.List;

public class ChristmasMobsAndSleigh {
    private static final DustParticleEffect SLEIGH_GOLD = new DustParticleEffect(new Vector3f(1.0f, 0.85f, 0.15f), 2.2f);
    private static final DustParticleEffect SLEIGH_RED = new DustParticleEffect(new Vector3f(0.95f, 0.15f, 0.15f), 2.2f);
    private static final DustParticleEffect RUDOLPH_NOSE = new DustParticleEffect(new Vector3f(1.0f, 0.05f, 0.05f), 2.6f);

    private static ArmorStandEntity santaEntity = null;
    private static final List<HorseEntity> flyingReindeer = new ArrayList<>();

    public static void dressMob(Entity entity, ServerWorld world) {
        if (entity instanceof VillagerEntity villager && villager.getCustomName() == null) {
            villager.setCustomName(Text.literal("§a§lNorth Pole Elf"));
            villager.setCustomNameVisible(true);
        }
    }

    public static void spawnReindeerHerd(ServerWorld world, BlockPos center) {
        String[] names = {"§aReindeer", "§aReindeer", "§cRudolph"};
        for (int i = 0; i < names.length; i++) {
            HorseEntity deer = EntityType.HORSE.create(world);
            if (deer != null) {
                deer.refreshPositionAndAngles(center.getX() + (i - 1) * 2.5, center.getY(), center.getZ(), i * 60f, 0f);
                deer.setCustomName(Text.literal(names[i]));
                deer.setCustomNameVisible(true);
                ItemStack harness = new ItemStack(Items.LEATHER_HORSE_ARMOR);
                harness.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(i == 2 ? 0xD32F2F : 0x1B8A2E, true));
                deer.equipStack(EquipmentSlot.BODY, harness);
                world.spawnEntity(deer);
            }
        }
    }

    private static void ensureFlyingSleighTeam(ServerWorld world, double sx, double sy, double sz) {
        if (santaEntity == null || !santaEntity.isAlive() || santaEntity.getWorld() != world) {
            if (santaEntity != null) santaEntity.discard();
            for (HorseEntity h : flyingReindeer) if (h != null) h.discard();
            flyingReindeer.clear();

            santaEntity = EntityType.ARMOR_STAND.create(world);
            if (santaEntity != null) {
                santaEntity.refreshPositionAndAngles(sx, sy, sz, 0f, 0f);
                santaEntity.setNoGravity(true);
                santaEntity.setInvulnerable(true);
                santaEntity.setShowArms(true);
                santaEntity.setHideBasePlate(true);
                santaEntity.setGlowing(true);
                santaEntity.setCustomName(Text.literal("§c§lSanta Claus & Sleigh"));
                santaEntity.setCustomNameVisible(true);

                ItemStack hat = new ItemStack(Items.LEATHER_HELMET);
                hat.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(0xD32F2F, true));
                ItemStack coat = new ItemStack(Items.LEATHER_CHESTPLATE);
                coat.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(0xD32F2F, true));
                ItemStack pants = new ItemStack(Items.LEATHER_LEGGINGS);
                pants.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(0xD32F2F, true));
                ItemStack boots = new ItemStack(Items.LEATHER_BOOTS);
                boots.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(0x1A1A1A, true));

                santaEntity.equipStack(EquipmentSlot.HEAD, hat);
                santaEntity.equipStack(EquipmentSlot.CHEST, coat);
                santaEntity.equipStack(EquipmentSlot.LEGS, pants);
                santaEntity.equipStack(EquipmentSlot.FEET, boots);
                santaEntity.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.CHEST));
                world.spawnEntity(santaEntity);
            }

            String[] teamNames = {"§aDasher", "§aDancer", "§aPrancer", "§c§lRudolph"};
            for (int i = 0; i < teamNames.length; i++) {
                HorseEntity deer = EntityType.HORSE.create(world);
                if (deer != null) {
                    deer.refreshPositionAndAngles(sx, sy, sz, 0f, 0f);
                    deer.setNoGravity(true);
                    deer.setInvulnerable(true);
                    deer.setAiDisabled(true);
                    deer.setGlowing(true);
                    deer.setCustomName(Text.literal(teamNames[i]));
                    deer.setCustomNameVisible(true);
                    ItemStack harness = new ItemStack(Items.LEATHER_HORSE_ARMOR);
                    harness.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(i == 3 ? 0xD32F2F : 0x1B8A2E, true));
                    deer.equipStack(EquipmentSlot.BODY, harness);
                    world.spawnEntity(deer);
                    flyingReindeer.add(deer);
                }
            }
        }
    }

    public static void tickSleigh(ServerWorld world, int tick) {
        if (world.getPlayers().isEmpty()) return;
        ServerPlayerEntity anchor = world.getPlayers().get(0);
        double angle = tick * 0.022;
        double radius = 34.0;
        double sx = anchor.getX() + Math.cos(angle) * radius;
        double sz = anchor.getZ() + Math.sin(angle) * radius;
        double sy = 80.0 + Math.sin(tick * 0.05) * 2.5;

        double dirX = -Math.sin(angle);
        double dirZ = Math.cos(angle);
        float yaw = (float) (Math.atan2(-dirX, dirZ) * (180.0 / Math.PI));

        ensureFlyingSleighTeam(world, sx, sy, sz);
        if (santaEntity != null && santaEntity.isAlive()) {
            santaEntity.refreshPositionAndAngles(sx, sy, sz, yaw, 0f);
        }
        for (int i = 0; i < flyingReindeer.size(); i++) {
            HorseEntity deer = flyingReindeer.get(i);
            if (deer != null && deer.isAlive()) {
                double dist = 3.2 + i * 2.6;
                double side = (i == 3) ? 0.0 : ((i % 2 == 0) ? -1.1 : 1.1);
                double rx = sx + dirX * dist - dirZ * side;
                double rz = sz + dirZ * dist + dirX * side;
                deer.refreshPositionAndAngles(rx, sy + 0.3, rz, yaw, 0f);
                if (i == 3) {
                    for (ServerPlayerEntity p : world.getPlayers()) {
                        world.spawnParticles(p, RUDOLPH_NOSE, true, rx + dirX * 1.1, sy + 1.1, rz + dirZ * 1.1, 3, 0.08, 0.08, 0.08, 0.0);
                    }
                }
            }
        }

        for (ServerPlayerEntity p : world.getPlayers()) {
            for (int b = -2; b <= 1; b++) {
                world.spawnParticles(p, SLEIGH_RED, true, sx + dirX * b, sy + 0.3, sz + dirZ * b, 3, 0.6, 0.25, 0.6, 0.0);
                world.spawnParticles(p, SLEIGH_GOLD, true, sx + dirX * b, sy - 0.1, sz + dirZ * b, 3, 0.7, 0.1, 0.7, 0.0);
            }
            world.spawnParticles(p, ParticleTypes.FIREWORK, true, sx - dirX * 2.0, sy, sz - dirZ * 2.0, 2, 0.5, 0.3, 0.5, 0.02);
        }

        if (tick % 240 == 0) {
            BlockPos skyPos = BlockPos.ofFloored(sx, sy, sz);
            world.playSound(null, skyPos, SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.AMBIENT, 2.0f, 0.55f);
            world.playSound(null, skyPos, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.AMBIENT, 1.5f, 0.7f);
            for (ServerPlayerEntity p : world.getPlayers()) {
                p.sendMessage(Text.literal("§c§l[Santa Claus] §f§o\"Ho! Ho! Ho! Merry Christmas!\""), true);
            }
        }

        if (tick > 20 && tick % 300 == 0) {
            Random rand = world.getRandom();
            int px = (int) Math.round(sx);
            int pz = (int) Math.round(sz);
            int relX = Math.abs(Math.floorMod(px + 56, 112) - 56);
            int relZ = Math.abs(Math.floorMod(pz + 56, 112) - 56);
            boolean onRoad = (relX <= 3 || relZ <= 3);
            if (!onRoad) {
                BlockPos dropPos = new BlockPos(px, 65, pz);
                if (world.getBlockState(dropPos).isAir()) {
                    world.setBlockState(dropPos, Blocks.CHEST.getDefaultState(), 3);
                    if (world.getBlockEntity(dropPos) instanceof ChestBlockEntity chest) {
                        chest.setComponents(ComponentMap.builder().add(DataComponentTypes.CUSTOM_NAME, Text.literal("§c§lSanta's Christmas Present")).build());
                        chest.setStack(0, new ItemStack(Items.COOKIE, 4 + rand.nextInt(5)));
                        chest.setStack(1, new ItemStack(Items.GOLDEN_APPLE, 1 + rand.nextInt(2)));
                        chest.setStack(2, new ItemStack(Items.EMERALD, 3 + rand.nextInt(4)));
                        chest.setStack(3, new ItemStack(Items.SWEET_BERRIES, 6));
                        chest.setStack(4, new ItemStack(Items.FIREWORK_ROCKET, 4));
                    }
                    world.playSound(null, dropPos, SoundEvents.ENTITY_FIREWORK_ROCKET_TWINKLE, SoundCategory.AMBIENT, 1.8f, 1.1f);
                    for (ServerPlayerEntity p : world.getPlayers()) {
                        world.spawnParticles(p, ParticleTypes.TOTEM_OF_UNDYING, true, px + 0.5, 66.5, pz + 0.5, 35, 0.7, 2.0, 0.7, 0.15);
                        p.sendMessage(Text.literal("§c§l[Santa Delivery] §fSanta dropped a §a§lChristmas Present §fat §e§lX: " + px + ", Y: 65, Z: " + pz + "§f!"), false);
                        p.sendMessage(Text.literal("§c§lPresent Dropped! §eX: " + px + ", Y: 65, Z: " + pz), true);
                    }
                }
            }
        }
    }
}
