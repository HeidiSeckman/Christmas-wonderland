package christmaswonderland;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.VillagerProfession;

public class NorthPoleBuilder {
    public static void build(ServerWorld world, BlockPos center) {
        int gx = Math.floorDiv(center.getX() + 56, 112);
        int gz = Math.floorDiv(center.getZ() + 56, 112);
        int theme = Math.floorMod(gx * 3 + gz * 5, 7);

        // Cohesive Theme Palette (wall, trim, accent, roof)
        Block[] pal = switch (theme) {
            case 1 -> new Block[]{Blocks.RED_CONCRETE, Blocks.QUARTZ_BLOCK, Blocks.RED_WOOL, Blocks.SNOW_BLOCK};         // Candy Cane
            case 2 -> new Block[]{Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.SEA_LANTERN, Blocks.SNOW_BLOCK};           // Crystal Ice
            case 3 -> new Block[]{Blocks.TERRACOTTA, Blocks.QUARTZ_BLOCK, Blocks.GLOWSTONE, Blocks.SPRUCE_PLANKS};      // Gingerbread
            case 4 -> new Block[]{Blocks.RED_WOOL, Blocks.BLUE_WOOL, Blocks.GOLD_BLOCK, Blocks.DARK_OAK_PLANKS};        // Nutcracker Royal
            case 5 -> new Block[]{Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, Blocks.EMERALD_BLOCK, Blocks.SNOW_BLOCK};    // Alpine Evergreen
            case 6 -> new Block[]{Blocks.QUARTZ_BLOCK, Blocks.WHITE_CONCRETE, Blocks.GOLD_BLOCK, Blocks.SNOW_BLOCK};    // Starlight White & Gold
            default -> new Block[]{Blocks.RED_NETHER_BRICKS, Blocks.QUARTZ_BLOCK, Blocks.GOLD_BLOCK, Blocks.SPRUCE_PLANKS}; // Santa Classic
        };

        // 1. Clear full 76x76 town grounds (X: -38..+38, Z: -38..+38)
        for (int dx = -38; dx <= 38; dx++) {
            for (int dz = -38; dz <= 38; dz++) {
                world.setBlockState(center.add(dx, 0, dz), Blocks.SNOW_BLOCK.getDefaultState(), 2);
                for (int dy = 1; dy <= 30; dy++) {
                    world.setBlockState(center.add(dx, dy, dz), Blocks.AIR.getDefaultState(), 2);
                }
            }
        }

        // 2. Clean 4-Way Cross Roads + Plaza Ring + Walkways Connecting Straight to Every Door
        for (int dx = -38; dx <= 38; dx++) {
            for (int dz = -38; dz <= 38; dz++) {
                boolean mainCross = Math.abs(dx) <= 2 || Math.abs(dz) <= 2;
                boolean plazaRing = (Math.abs(dx) <= 6 && Math.abs(dz) <= 6);
                // West side avenues along front of all NW & SW houses (Z = -18..-17 and Z = +14..+15)
                boolean westNorthAve = (dx >= -31 && dx <= -2 && (dz == -18 || dz == -17));
                boolean westSouthAve = (dx >= -31 && dx <= -2 && (dz == 14 || dz == 15));
                // Direct door paths for NW houses (doors at x=-29,-19,z=-19 and x=-29,-19,z=-7)
                boolean nwDoorPaths = ((dx == -29 || dx == -19) && (dz == -19 || (dz >= -7 && dz <= -2)));
                // Direct door paths for SW houses (doors at x=-29,-19,z=13 and x=-29,z=25..26)
                boolean swDoorPaths = ((dx == -29 || dx == -19) && dz == 13) || (dx == -29 && (dz == 25 || dz == 26));
                // East side avenue connecting Main Cross -> Rink Entrance (x=7,z=14..15) -> East Cottages & Reindeer Stables
                boolean eastRinkAve = (dx >= 2 && dx <= 29 && (dz == 14 || dz == 15));
                boolean eastNorthAve = (dx >= 2 && dx <= 16 && (dz == -12 || dz == -11));
                boolean stablesPath = (dx >= 14 && dx <= 16 && dz >= -14 && dz <= -11);
                boolean eastDoorPaths = (dx == 28 && (dz == 13 || dz == 25 || dz == 26));

                if (mainCross || plazaRing || westNorthAve || westSouthAve || nwDoorPaths || swDoorPaths
                        || eastRinkAve || eastNorthAve || stablesPath || eastDoorPaths) {
                    var blk = ((dx + dz) % 2 == 0) ? Blocks.STONE_BRICKS : Blocks.COBBLESTONE;
                    world.setBlockState(center.add(dx, 0, dz), blk.getDefaultState(), 2);
                }
            }
        }

        // 3. Streetlamps lining town avenues & plaza corners
        int[][] townLamps = {
            {-6, -6}, {6, -6}, {-6, 6}, {6, 6},
            {-14, -3}, {-14, 3}, {14, -3}, {14, 3}, {-26, -3}, {-26, 3}, {26, -3}, {26, 3},
            {-3, -14}, {3, -14}, {-3, 14}, {3, 14}, {-3, -26}, {3, -26}, {-3, 26}, {3, 26}
        };
        for (int[] l : townLamps) placeLamppost(world, center.add(l[0], 1, l[1]));

        // 4. Giant Lit Christmas Tree DEAD-CENTER of Town (0, 1, 0)
        buildCenterpieceTree(world, center.add(0, 1, 0));

        // 5. 8 Varied Village Houses & Shops with Real Glass Windows (Different Shapes & Sizes!)
        // NW Quadrant: Grand Landmark + 2 Cottages
        buildCottage(world, center.add(-33, 1, -26), 9, 7, 6, pal, "§c§lToy Workshop", true, true);
        buildCottage(world, center.add(-22, 1, -26), 7, 6, 5, pal, "§a§lBakery Elf", false, false);
        buildCottage(world, center.add(-33, 1, -14), 8, 7, 5, pal, "§e§lPostmaster", true, false);
        buildCottage(world, center.add(-22, 1, -13), 6, 6, 4, pal, "§b§lCarol Singer", false, false);

        // SW Quadrant: 3 Cozy Houses + Giant Bumble
        buildCottage(world, center.add(-33, 1, 7), 8, 6, 5, pal, "§c§lCandy Maker", true, false);
        buildCottage(world, center.add(-22, 1, 7), 6, 7, 4, pal, "§a§lGift Wrapper", false, false);
        buildCottage(world, center.add(-33, 1, 19), 9, 6, 5, pal, "§6§lHot Cocoa Host", false, true);
        buildGiantBumble(world, center.add(-21, 1, 20));

        // 6. NE Quadrant: Reindeer Stables + Standalone Giant Snowman Courtyard
        buildReindeerStables(world, center.add(7, 1, -26));
        buildGiantSnowmanMonument(world, center.add(28, 1, -18), theme);

        // 7. SE Quadrant: Fenced Ice Skating Rink (1 Entrance Only) + 2 Rinkside Cottages
        buildFencedSkatingRink(world, center.add(7, 0, 7));
        buildCottage(world, center.add(25, 1, 7), 7, 6, 5, pal, "§b§lSkate Rental", false, false);
        buildCottage(world, center.add(25, 1, 18), 8, 7, 5, pal, "§c§lTown Mayor", true, true);

        // 8. Dedicated Train & Railroad Corridor along South Edge (Z = +32, crossing road cleanly)
        buildVillageTrainAndTracks(world, center.add(-34, 1, 32));

                // Peaceful Slim-Arm Female Mrs. Claus in Town Square
        VillagerEntity mrsClaus = EntityType.VILLAGER.create(world);
        if (mrsClaus != null) {
            mrsClaus.refreshPositionAndAngles(center.getX() - 4.5, 65, center.getZ() + 4.5, 180f, 0f);
            mrsClaus.setBaby(false);
            mrsClaus.setSilent(true);
            mrsClaus.setInvulnerable(true);
            mrsClaus.setPersistent();
            mrsClaus.setCustomName(Text.literal("§c§lMrs. Claus"));
            mrsClaus.setCustomNameVisible(true);
            world.spawnEntity(mrsClaus);
        }

        // 9. Zero-Gap White Birch Perimeter Fence + 4 Striped Gate Archways (N, S, E, W)
        for (int dx = -38; dx <= 38; dx++) {
            for (int dz = -38; dz <= 38; dz++) {
                boolean border = (Math.abs(dx) == 38 || Math.abs(dz) == 38);
                boolean gate = (Math.abs(dz) == 38 && Math.abs(dx) <= 2) || (Math.abs(dx) == 38 && Math.abs(dz) <= 2);
                if (border && !gate) {
                    world.setBlockState(center.add(dx, 1, dz), Blocks.BIRCH_FENCE.getDefaultState(), 2);
                }
            }
        }
        buildGateArch(world, center.add(0, 1, -38), true);
        buildGateArch(world, center.add(0, 1, 38), true);
        buildGateArch(world, center.add(-38, 1, 0), false);
        buildGateArch(world, center.add(38, 1, 0), false);
    }

    private static void placeLamppost(ServerWorld world, BlockPos base) {
        world.setBlockState(base, Blocks.BIRCH_FENCE.getDefaultState(), 2);
        world.setBlockState(base.up(1), Blocks.SPRUCE_FENCE.getDefaultState(), 2);
        world.setBlockState(base.up(2), Blocks.LANTERN.getDefaultState(), 2);
    }

    private static void buildGateArch(ServerWorld world, BlockPos pos, boolean alongX) {
        for (int y = 0; y <= 4; y++) {
            var mat = (y % 2 == 0 ? Blocks.RED_WOOL : Blocks.QUARTZ_BLOCK).getDefaultState();
            if (alongX) {
                world.setBlockState(pos.add(-3, y, 0), mat, 2);
                world.setBlockState(pos.add(3, y, 0), mat, 2);
            } else {
                world.setBlockState(pos.add(0, y, -3), mat, 2);
                world.setBlockState(pos.add(0, y, 3), mat, 2);
            }
        }
        for (int s = -3; s <= 3; s++) {
            var top = (Math.abs(s) % 2 == 0 ? Blocks.RED_WOOL : Blocks.QUARTZ_BLOCK).getDefaultState();
            BlockPos beam = alongX ? pos.add(s, 5, 0) : pos.add(0, 5, s);
            world.setBlockState(beam, top, 2);
            if (s == 0) world.setBlockState(beam.up(), Blocks.SEA_LANTERN.getDefaultState(), 2);
        }
    }

    private static void buildCottage(ServerWorld world, BlockPos origin, int w, int d, int h, Block[] pal,
                                     String residentName, boolean redOutfit, boolean tallSpires) {
        Block wall = pal[0], trim = pal[1], accent = pal[2], roof = pal[3];
        int doorX = w / 2;

        // Warm glowing interior + real GLASS_PANE windows of varied heights & widths
        for (int dx = 0; dx < w; dx++) {
            for (int dz = 0; dz < d; dz++) {
                world.setBlockState(origin.add(dx, -1, dz), Blocks.SPRUCE_PLANKS.getDefaultState(), 2);
                for (int dy = 0; dy < h; dy++) {
                    boolean isWall = dx == 0 || dx == w - 1 || dz == 0 || dz == d - 1;
                    boolean isCorner = (dx == 0 || dx == w - 1) && (dz == 0 || dz == d - 1);
                    if (!isWall) {
                        world.setBlockState(origin.add(dx, dy, dz), Blocks.AIR.getDefaultState(), 2);
                    } else if (isCorner) {
                        world.setBlockState(origin.add(dx, dy, dz), trim.getDefaultState(), 2);
                    } else if (dz == d - 1 && dx == doorX && (dy == 0 || dy == 1)) {
                        world.setBlockState(origin.add(dx, dy, dz), Blocks.AIR.getDefaultState(), 2);
                    } else if ((dy == 1 || (h >= 5 && dy == 2)) && dx != doorX && (dx % 2 == 1 || dz % 2 == 1)) {
                        world.setBlockState(origin.add(dx, dy, dz), Blocks.GLASS_PANE.getDefaultState(), 2);
                    } else if (dy == h - 1) {
                        world.setBlockState(origin.add(dx, dy, dz), accent.getDefaultState(), 2);
                    } else {
                        world.setBlockState(origin.add(dx, dy, dz), wall.getDefaultState(), 2);
                    }
                }
            }
        }
        // Pitched snow-covered roof
        int steps = (d + 1) / 2;
        for (int step = 0; step < steps; step++) {
            for (int dx = -1; dx <= w; dx++) {
                for (int dz = step; dz < d - step; dz++) {
                    world.setBlockState(origin.add(dx, h + step, dz), roof.getDefaultState(), 2);
                    world.setBlockState(origin.add(dx, h + step + 1, dz), Blocks.SNOW_BLOCK.getDefaultState(), 2);
                }
            }
        }
        if (tallSpires) {
            for (int ty = h; ty <= h + 4; ty++) {
                world.setBlockState(origin.add(0, ty, d - 1), trim.getDefaultState(), 2);
                world.setBlockState(origin.add(w - 1, ty, d - 1), trim.getDefaultState(), 2);
            }
            world.setBlockState(origin.add(0, h + 5, d - 1), accent.getDefaultState(), 2);
            world.setBlockState(origin.add(w - 1, h + 5, d - 1), accent.getDefaultState(), 2);
        }
        // Warm lantern lighting up windows from inside + wreath over door
        world.setBlockState(origin.add(doorX, h - 1, d / 2), Blocks.SHROOMLIGHT.getDefaultState(), 2);
        world.setBlockState(origin.add(doorX, 2, d), Blocks.SPRUCE_LEAVES.getDefaultState(), 2);
        spawnChristmasElf(world, origin.add(doorX, 0, d / 2), residentName, redOutfit);
    }

    private static void buildFencedSkatingRink(ServerWorld world, BlockPos corner) {
        // 15x15 Snow-Free Checkered Blue/Packed Ice Rink with zero-gap fence & ONLY 1 entrance (West side at dz=7)
        for (int dx = 0; dx <= 15; dx++) {
            for (int dz = 0; dz <= 15; dz++) {
                boolean border = (dx == 0 || dx == 15 || dz == 0 || dz == 15);
                if (!border) {
                    boolean blue = (dx + dz) % 2 == 0;
                    world.setBlockState(corner.add(dx, 0, dz), (blue ? Blocks.BLUE_ICE : Blocks.PACKED_ICE).getDefaultState(), 2);
                    world.setBlockState(corner.add(dx, 1, dz), Blocks.AIR.getDefaultState(), 2);
                } else {
                    world.setBlockState(corner.add(dx, 0, dz), Blocks.STONE_BRICKS.getDefaultState(), 2);
                    boolean singleEntrance = (dx == 0 && (dz == 7 || dz == 8));
                    if (!singleEntrance) {
                        world.setBlockState(corner.add(dx, 1, dz), Blocks.BIRCH_FENCE.getDefaultState(), 2);
                    }
                }
            }
        }
        placeLamppost(world, corner.add(0, 1, 0));
        placeLamppost(world, corner.add(15, 1, 0));
        placeLamppost(world, corner.add(0, 1, 15));
        placeLamppost(world, corner.add(15, 1, 15));
    }

    private static void buildCenterpieceTree(ServerWorld world, BlockPos base) {
        for (int y = 0; y < 14; y++) world.setBlockState(base.up(y), Blocks.SPRUCE_LOG.getDefaultState(), 2);
        for (int y = 2; y <= 15; y++) {
            int r = Math.max(1, (16 - y) / 2);
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) <= r + 1 && !(dx == 0 && dz == 0 && y < 14)) {
                        int d = Math.abs(dx * 5 + dz * 9 + y * 3) % 9;
                        var b = (d == 0) ? Blocks.SHROOMLIGHT : (d == 1 ? Blocks.SEA_LANTERN : (d == 2 ? Blocks.RED_WOOL : Blocks.SPRUCE_LEAVES));
                        world.setBlockState(base.add(dx, y, dz), b.getDefaultState(), 2);
                    }
                }
            }
        }
        world.setBlockState(base.up(16), Blocks.GOLD_BLOCK.getDefaultState(), 2);
        world.setBlockState(base.up(17), Blocks.SEA_LANTERN.getDefaultState(), 2);
        world.setBlockState(base.add(3, 0, 3), Blocks.CHEST.getDefaultState(), 3);
        if (world.getBlockEntity(base.add(3, 0, 3)) instanceof ChestBlockEntity chest) {
            chest.setComponents(ComponentMap.builder().add(DataComponentTypes.CUSTOM_NAME, Text.literal("§c§lVillage Gift Chest")).build());
            chest.setStack(0, new ItemStack(Items.GOLDEN_APPLE, 3));
            chest.setStack(1, new ItemStack(Items.COOKIE, 16));
            chest.setStack(2, new ItemStack(Items.EMERALD, 5));
        }
    }

    private static void buildGiantSnowmanMonument(ServerWorld world, BlockPos base, int theme) {
        // Standalone Giant Snowman in its own snow courtyard so it stands out clearly
        var scarf = (theme == 2) ? Blocks.BLUE_ICE : (theme == 4 ? Blocks.BLUE_WOOL : Blocks.RED_WOOL);
        for (int y = 0; y < 9; y++) {
            int r = (y < 4) ? 2 : 1;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    world.setBlockState(base.add(dx, y, dz), (y == 5 ? scarf : Blocks.SNOW_BLOCK).getDefaultState(), 2);
                }
            }
        }
        world.setBlockState(base.add(0, 9, 0), Blocks.BLACK_WOOL.getDefaultState(), 2);
        world.setBlockState(base.add(0, 10, 0), Blocks.BLACK_WOOL.getDefaultState(), 2);
        world.setBlockState(base.add(0, 7, 2), Blocks.ORANGE_WOOL.getDefaultState(), 2);
    }

    private static void buildGiantBumble(ServerWorld world, BlockPos base) {
        for (int y = 0; y < 8; y++) {
            int r = (y < 5) ? 2 : 1;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) world.setBlockState(base.add(dx, y, dz), Blocks.SNOW_BLOCK.getDefaultState(), 2);
            }
        }
        for (int y = 4; y <= 7; y++) {
            world.setBlockState(base.add(-3, y, 0), Blocks.SNOW_BLOCK.getDefaultState(), 2);
            world.setBlockState(base.add(3, y, 0), Blocks.SNOW_BLOCK.getDefaultState(), 2);
        }
        world.setBlockState(base.add(-1, 6, 2), Blocks.BLUE_ICE.getDefaultState(), 2);
        world.setBlockState(base.add(1, 6, 2), Blocks.BLUE_ICE.getDefaultState(), 2);
        world.setBlockState(base.add(0, 5, 2), Blocks.RED_WOOL.getDefaultState(), 2);
        IronGolemEntity bumble = EntityType.IRON_GOLEM.create(world);
        if (bumble != null) {
            bumble.refreshPositionAndAngles(base.getX() + 0.5, 65, base.getZ() + 4.0, 0f, 0f);
            bumble.setCustomName(Text.literal("§b§lBumble"));
            bumble.setCustomNameVisible(true);
            world.spawnEntity(bumble);
        }
    }

    private static void buildReindeerStables(ServerWorld world, BlockPos origin) {
        for (int dx = 0; dx <= 16; dx++) {
            for (int dz = 0; dz <= 12; dz++) {
                boolean border = dx == 0 || dx == 16 || dz == 0 || dz == 12;
                boolean gate = (dz == 12 && dx >= 7 && dx <= 9);
                if (border && !gate) world.setBlockState(origin.add(dx, 0, dz), Blocks.BIRCH_FENCE.getDefaultState(), 2);
                if (dz <= 4 && (dx == 0 || dx == 8 || dx == 16 || dz == 0)) {
                    for (int y = 0; y <= 3; y++) world.setBlockState(origin.add(dx, y, dz), Blocks.SPRUCE_LOG.getDefaultState(), 2);
                }
                if (dz <= 5) {
                    world.setBlockState(origin.add(dx, 4, dz), Blocks.SPRUCE_PLANKS.getDefaultState(), 2);
                    world.setBlockState(origin.add(dx, 5, dz), Blocks.SNOW_BLOCK.getDefaultState(), 2);
                }
            }
        }
        world.setBlockState(origin.add(4, 3, 5), Blocks.LANTERN.getDefaultState(), 2);
        world.setBlockState(origin.add(12, 3, 5), Blocks.LANTERN.getDefaultState(), 2);

        String[] names = {"§c§lRudolph", "§aDasher", "§aDancer", "§aPrancer", "§aVixen", "§aComet", "§aCupid", "§aDonner", "§aBlitzen"};
        for (int i = 0; i < names.length; i++) {
            HorseEntity deer = EntityType.HORSE.create(world);
            if (deer != null) {
                deer.refreshPositionAndAngles(origin.getX() + 2.0 + (i % 5) * 3.0, 65, origin.getZ() + 2.5 + (i / 5) * 4.5, 0f, 0f);
                deer.setCustomName(Text.literal(names[i]));
                deer.setCustomNameVisible(true);
                ItemStack harness = new ItemStack(Items.LEATHER_HORSE_ARMOR);
                harness.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(i == 0 ? 0xD32F2F : 0x1B8A2E, true));
                deer.equipStack(EquipmentSlot.BODY, harness);
                world.spawnEntity(deer);
            }
        }
        HorseEntity clarice = EntityType.HORSE.create(world);
        if (clarice != null) {
            clarice.refreshPositionAndAngles(origin.getX() + 14.0, 65, origin.getZ() + 7.5, 0f, 0f);
            clarice.setCustomName(Text.literal("§d§lClarice"));
            clarice.setCustomNameVisible(true);
            ItemStack harness = new ItemStack(Items.LEATHER_HORSE_ARMOR);
            harness.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(0xFF69B4, true));
            clarice.equipStack(EquipmentSlot.BODY, harness);
            world.spawnEntity(clarice);
        }
        spawnChristmasElf(world, origin.add(3, 0, 9), "§a§lStable Elf", false);
        spawnChristmasElf(world, origin.add(11, 0, 9), "§c§lStable Elf", true);

        for (int i = 0; i < 3; i++) {
            SnowGolemEntity frosty = EntityType.SNOW_GOLEM.create(world);
            if (frosty != null) {
                frosty.refreshPositionAndAngles(origin.getX() + 3 + i * 4.5, 65, origin.getZ() + 14.5, 0f, 0f);
                frosty.setHasPumpkin(false);
                frosty.setCustomName(Text.literal(i == 1 ? "§b§lFrosty the Snowman" : "§fHappy Snowman"));
                frosty.setCustomNameVisible(true);
                world.spawnEntity(frosty);
            }
        }
    }

    private static void buildVillageTrainAndTracks(ServerWorld world, BlockPos origin) {
        // 3-wide double railroad bed (Z = -1..+1) with twin iron rails & wooden ties, leaving center road open
        for (int x = 0; x <= 68; x++) {
            for (int dz = -1; dz <= 1; dz++) {
                world.setBlockState(origin.add(x, -1, dz), Blocks.GRAVEL.getDefaultState(), 2);
            }
            world.setBlockState(origin.add(x, 0, -1), Blocks.RAIL.getDefaultState(), 2);
            world.setBlockState(origin.add(x, 0, 0), Blocks.SPRUCE_SLAB.getDefaultState(), 2);
            world.setBlockState(origin.add(x, 0, 1), Blocks.RAIL.getDefaultState(), 2);
        }

        // 3-Wide Black & Gold Steam Locomotive (x: 2..16)
        // Front Cowcatcher Plow (x = 16) + Glowing Headlight
        for (int dz = -1; dz <= 1; dz++) {
            world.setBlockState(origin.add(16, 1, dz), Blocks.RED_NETHER_BRICK_SLAB.getDefaultState(), 2);
        }
        world.setBlockState(origin.add(15, 3, 0), Blocks.GLOWSTONE.getDefaultState(), 2);

        // Rounded Boiler (x: 8..15) with Gold Brass Bands & Tall Smokestack
        for (int x = 8; x <= 15; x++) {
            boolean band = (x == 10 || x == 13);
            var sideBlk = band ? Blocks.GOLD_BLOCK : Blocks.BLACK_CONCRETE;
            for (int dz = -1; dz <= 1; dz++) {
                world.setBlockState(origin.add(x, 1, dz), (dz == 0 ? Blocks.BLACK_CONCRETE : Blocks.RED_WOOL).getDefaultState(), 2);
                world.setBlockState(origin.add(x, 2, dz), sideBlk.getDefaultState(), 2);
                if (dz == 0) world.setBlockState(origin.add(x, 3, dz), sideBlk.getDefaultState(), 2);
            }
        }
        world.setBlockState(origin.add(14, 4, 0), Blocks.GOLD_BLOCK.getDefaultState(), 2);
        world.setBlockState(origin.add(14, 5, 0), Blocks.BLACK_CONCRETE.getDefaultState(), 2);
        world.setBlockState(origin.add(14, 6, 0), Blocks.CAMPFIRE.getDefaultState(), 2);

        // Enclosed Engineer Cab (x: 2..7) with Windows & Red Roof
        for (int x = 2; x <= 7; x++) {
            for (int dz = -1; dz <= 1; dz++) {
                boolean outer = (x == 2 || x == 7 || dz == -1 || dz == 1);
                world.setBlockState(origin.add(x, 1, dz), Blocks.BLACK_CONCRETE.getDefaultState(), 2);
                if (!outer) {
                    world.setBlockState(origin.add(x, 2, dz), Blocks.AIR.getDefaultState(), 2);
                    world.setBlockState(origin.add(x, 3, dz), Blocks.AIR.getDefaultState(), 2);
                } else if (x >= 4 && x <= 5 && (dz == -1 || dz == 1)) {
                    world.setBlockState(origin.add(x, 2, dz), Blocks.GLASS_PANE.getDefaultState(), 2);
                    world.setBlockState(origin.add(x, 3, dz), Blocks.GOLD_BLOCK.getDefaultState(), 2);
                } else {
                    world.setBlockState(origin.add(x, 2, dz), Blocks.RED_NETHER_BRICKS.getDefaultState(), 2);
                    world.setBlockState(origin.add(x, 3, dz), Blocks.RED_NETHER_BRICKS.getDefaultState(), 2);
                }
                world.setBlockState(origin.add(x, 4, dz), Blocks.GOLD_BLOCK.getDefaultState(), 2);
            }
        }
        world.setBlockState(origin.add(4, 3, 0), Blocks.LANTERN.getDefaultState(), 2);

        // 3-Wide Red & Gold Passenger Coach (x: 19..30)
        for (int x = 19; x <= 30; x++) {
            for (int dz = -1; dz <= 1; dz++) {
                boolean outer = (x == 19 || x == 30 || dz == -1 || dz == 1);
                world.setBlockState(origin.add(x, 1, dz), Blocks.RED_NETHER_BRICKS.getDefaultState(), 2);
                if (!outer) {
                    world.setBlockState(origin.add(x, 2, dz), Blocks.AIR.getDefaultState(), 2);
                    world.setBlockState(origin.add(x, 3, dz), Blocks.AIR.getDefaultState(), 2);
                } else if (x % 2 == 0 && (dz == -1 || dz == 1)) {
                    world.setBlockState(origin.add(x, 2, dz), Blocks.GLASS_PANE.getDefaultState(), 2);
                    world.setBlockState(origin.add(x, 3, dz), Blocks.QUARTZ_BLOCK.getDefaultState(), 2);
                } else {
                    world.setBlockState(origin.add(x, 2, dz), Blocks.RED_WOOL.getDefaultState(), 2);
                    world.setBlockState(origin.add(x, 3, dz), Blocks.RED_NETHER_BRICKS.getDefaultState(), 2);
                }
                world.setBlockState(origin.add(x, 4, dz), Blocks.GOLD_BLOCK.getDefaultState(), 2);
            }
        }
        world.setBlockState(origin.add(24, 3, 0), Blocks.SHROOMLIGHT.getDefaultState(), 2);

        // 3-Wide Emerald & Gold Gift Caboose across the road (x: 39..54)
        for (int x = 39; x <= 54; x++) {
            for (int dz = -1; dz <= 1; dz++) {
                boolean outer = (x == 39 || x == 54 || dz == -1 || dz == 1);
                world.setBlockState(origin.add(x, 1, dz), Blocks.EMERALD_BLOCK.getDefaultState(), 2);
                if (!outer) {
                    world.setBlockState(origin.add(x, 2, dz), Blocks.AIR.getDefaultState(), 2);
                    world.setBlockState(origin.add(x, 3, dz), Blocks.AIR.getDefaultState(), 2);
                } else if (x % 2 == 0 && (dz == -1 || dz == 1)) {
                    world.setBlockState(origin.add(x, 2, dz), Blocks.GLASS_PANE.getDefaultState(), 2);
                    world.setBlockState(origin.add(x, 3, dz), Blocks.QUARTZ_BLOCK.getDefaultState(), 2);
                } else {
                    world.setBlockState(origin.add(x, 2, dz), Blocks.EMERALD_BLOCK.getDefaultState(), 2);
                    world.setBlockState(origin.add(x, 3, dz), Blocks.RED_WOOL.getDefaultState(), 2);
                }
                world.setBlockState(origin.add(x, 4, dz), Blocks.GOLD_BLOCK.getDefaultState(), 2);
            }
        }
        world.setBlockState(origin.add(46, 3, 0), Blocks.SHROOMLIGHT.getDefaultState(), 2);
        spawnChristmasElf(world, origin.add(17, 0, 2), "§6§lTrain Conductor", true);
    }

    private static void spawnChristmasElf(ServerWorld world, BlockPos pos, String name, boolean redOutfit) {
        VillagerEntity elf = EntityType.VILLAGER.create(world);
        if (elf != null) {
            elf.refreshPositionAndAngles(pos.getX() + 0.5, 65, pos.getZ() + 0.5, 0f, 0f);
            elf.setBaby(true);
            elf.setVillagerData(elf.getVillagerData().withProfession(VillagerProfession.SHEPHERD));
            elf.setCustomName(Text.literal(name));
            elf.setCustomNameVisible(true);
            int suitColor = redOutfit ? 0xC62828 : 0x1B8A2E;
            int trimColor = redOutfit ? 0x1B8A2E : 0xC62828;
            ItemStack hat = new ItemStack(Items.LEATHER_HELMET);
            hat.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(suitColor, true));
            ItemStack tunic = new ItemStack(Items.LEATHER_CHESTPLATE);
            tunic.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(suitColor, true));
            ItemStack pants = new ItemStack(Items.LEATHER_LEGGINGS);
            pants.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(trimColor, true));
            ItemStack boots = new ItemStack(Items.LEATHER_BOOTS);
            boots.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(0x212121, true));
            elf.equipStack(EquipmentSlot.HEAD, hat);
            elf.equipStack(EquipmentSlot.CHEST, tunic);
            elf.equipStack(EquipmentSlot.LEGS, pants);
            elf.equipStack(EquipmentSlot.FEET, boots);
            world.spawnEntity(elf);
        }
    }
}
