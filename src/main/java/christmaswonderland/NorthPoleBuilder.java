package christmaswonderland;

import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

public class NorthPoleBuilder {
    public static void build(ServerWorld world, BlockPos origin) {
        BlockPos ground = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, origin);

        for (int y = 0; y < 8; y++) {
            world.setBlockState(ground.up(y), (y % 2 == 0 ? Blocks.RED_CONCRETE : Blocks.WHITE_CONCRETE).getDefaultState());
        }
        world.setBlockState(ground.up(8), Blocks.SEA_LANTERN.getDefaultState());

        BlockPos tree = ground.add(6, 0, 0);
        for (int y = 0; y < 9; y++) world.setBlockState(tree.up(y), Blocks.SPRUCE_LOG.getDefaultState());
        for (int layer = 0; layer < 7; layer++) {
            int r = Math.max(1, 4 - (layer / 2));
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) <= r + 1 && !(dx == 0 && dz == 0)) {
                        BlockPos lp = tree.add(dx, 2 + layer, dz);
                        int mod = Math.abs(dx + dz + layer) % 5;
                        if (mod == 0) world.setBlockState(lp, Blocks.SHROOMLIGHT.getDefaultState());
                        else if (mod == 1) world.setBlockState(lp, Blocks.SEA_LANTERN.getDefaultState());
                        else if (mod == 2) world.setBlockState(lp, Blocks.GLOWSTONE.getDefaultState());
                        else world.setBlockState(lp, Blocks.SPRUCE_LEAVES.getDefaultState());
                    }
                }
            }
        }
        world.setBlockState(tree.up(9), Blocks.GLOWSTONE.getDefaultState());

        for (int p = -12; p <= 16; p += 4) {
            BlockPos pole = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ground.add(p, 0, -4));
            world.setBlockState(pole, Blocks.SPRUCE_FENCE.getDefaultState());
            world.setBlockState(pole.up(1), Blocks.SPRUCE_FENCE.getDefaultState());
            world.setBlockState(pole.up(2), Blocks.SPRUCE_FENCE.getDefaultState());
            world.setBlockState(pole.up(3), (p % 8 == 0 ? Blocks.SHROOMLIGHT : Blocks.SEA_LANTERN).getDefaultState());
        }

        buildWorkshopCabin(world, ground.add(-8, 0, 4), "Santa's Workshop");
        buildWorkshopCabin(world, ground.add(12, 0, 10), "Elf Toy Factory");
        buildWorkshopCabin(world, ground.add(-6, 0, -12), "Reindeer Stables");
    }

    private static void buildWorkshopCabin(ServerWorld world, BlockPos origin, String title) {
        BlockPos cabin = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, origin);
        for (int dx = 0; dx <= 6; dx++) {
            for (int dz = 0; dz <= 6; dz++) {
                world.setBlockState(cabin.add(dx, -1, dz), Blocks.SPRUCE_PLANKS.getDefaultState());
                for (int dy = 0; dy <= 3; dy++) {
                    boolean wall = dx == 0 || dx == 6 || dz == 0 || dz == 6;
                    world.setBlockState(cabin.add(dx, dy, dz), wall ? (dy == 2 ? Blocks.RED_WOOL : Blocks.SPRUCE_LOG).getDefaultState() : Blocks.AIR.getDefaultState());
                }
                world.setBlockState(cabin.add(dx, 4, dz), Blocks.SNOW_BLOCK.getDefaultState());
                if (dx == 0 || dx == 6 || dz == 0 || dz == 6) {
                    world.setBlockState(cabin.add(dx, 5, dz), ((dx + dz) % 2 == 0 ? Blocks.SHROOMLIGHT : Blocks.SEA_LANTERN).getDefaultState());
                }
            }
        }
        world.setBlockState(cabin.add(3, 0, 0), Blocks.AIR.getDefaultState());
        world.setBlockState(cabin.add(3, 1, 0), Blocks.AIR.getDefaultState());
        world.setBlockState(cabin.add(2, 2, -1), Blocks.LANTERN.getDefaultState());
        world.setBlockState(cabin.add(4, 2, -1), Blocks.LANTERN.getDefaultState());
        world.setBlockState(cabin.add(3, 1, 3), Blocks.SHROOMLIGHT.getDefaultState());

        VillagerEntity elf = EntityType.VILLAGER.create(world);
        if (elf != null) {
            elf.refreshPositionAndAngles(cabin.getX() + 3.5, cabin.getY(), cabin.getZ() + 3.5, 0, 0);
            elf.setCustomName(Text.literal("§a" + title + " Elf"));
            elf.setCustomNameVisible(true);
            world.spawnEntity(elf);
        }
    }
}
