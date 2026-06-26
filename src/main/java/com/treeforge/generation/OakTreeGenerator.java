package com.treeforge.generation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class OakTreeGenerator implements TreeGenerator {
    private static final Direction[] HORIZONTAL = {
        Direction.NORTH,
        Direction.EAST,
        Direction.SOUTH,
        Direction.WEST
    };

    @Override
    public GeneratedTree generate(TreeSettings settings, long seed) {
        for (int attempt = 0; attempt < 20; attempt++) {
            GeneratedTree tree = generateAttempt(settings, seed + attempt * 31L);
            if (isValid(tree, settings)) {
                return tree;
            }
        }
        return generateAttempt(settings, seed);
    }

    private static GeneratedTree generateAttempt(TreeSettings settings, long seed) {
        RandomSource random = RandomSource.create(seed);
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        List<BlockPos> trunk = generateTrunk(settings, random, blocks);
        List<BranchTip> branchTips = generateBranches(settings, random, blocks, trunk);
        generateCanopy(settings, random, blocks, trunk, branchTips);
        generateRoots(settings, random, blocks);
        reinforceOakFenceRuns(settings, blocks);
        resolveBranchConnections(settings, blocks);
        cleanupFloatingLeaves(settings, blocks);
        return new GeneratedTree(blocks, metadata(blocks, settings, seed));
    }

    private static List<BlockPos> generateTrunk(TreeSettings settings, RandomSource random, Map<BlockPos, BlockState> blocks) {
        List<BlockPos> trunk = new ArrayList<>();
        Direction leanDirection = randomHorizontal(random);
        Direction bendDirection = randomHorizontal(random);
        float phaseX = random.nextFloat() * 6.2831855F;
        float phaseZ = random.nextFloat() * 6.2831855F;
        float bendScale = settings.trunkBend() * Math.max(0.4F, settings.height() / 10.0F);

        for (int y = 0; y < settings.height(); y++) {
            float normalized = y / (float) Math.max(1, settings.height() - 1);
            float crownPull = easeInOut(normalized);
            float leanOffset = settings.trunkLean() * crownPull * 0.65F;
            float bendOffset = (float) Math.sin(normalized * 2.25F + phaseX) * bendScale * smoothStep(normalized);
            float noiseX = (float) Math.sin(normalized * 7.0F + phaseX) * settings.trunkNoise() * 0.65F;
            float noiseZ = (float) Math.cos(normalized * 6.3F + phaseZ) * settings.trunkNoise() * 0.65F;

            int x = Math.round(axisX(leanDirection) * leanOffset + axisX(bendDirection) * bendOffset + noiseX);
            int z = Math.round(axisZ(leanDirection) * leanOffset + axisZ(bendDirection) * bendOffset + noiseZ);
            BlockPos pos = new BlockPos(x, y, z);
            trunk.add(pos);
            addTrunkLayer(blocks, settings, pos, y);
        }

        return trunk;
    }

    private static void addTrunkLayer(Map<BlockPos, BlockState> blocks, TreeSettings settings, BlockPos center, int y) {
        float normalized = y / (float) Math.max(1, settings.height() - 1);
        float taper = clamp(settings.trunkTaper(), 0.0F, 1.0F);
        float heightScale = clamp(settings.height() / 12.0F, 0.55F, 1.55F);
        float baseDiameter = 1.0F + Math.max(0, settings.trunkThickness() - 1) * 0.48F * heightScale;
        float rootFlare = y < 3 ? settings.rootFlare() * 0.36F * (1.0F - y / 3.0F) : 0.0F;
        float crownTaper = smoothStep(normalized) * taper;
        float diameter = Math.max(1.0F, 1.0F + (baseDiameter - 1.0F) * (1.0F - crownTaper) + rootFlare);
        placeDiameterLayer(blocks, settings, center, diameter);
    }

    private static void placeDiameterLayer(Map<BlockPos, BlockState> blocks, TreeSettings settings, BlockPos center, float diameter) {
        blocks.put(center, settings.logBlock());
        if (diameter < 1.85F) {
            return;
        }

        if (diameter < 2.75F) {
            blocks.put(center.east(), settings.logBlock());
            blocks.put(center.south(), settings.logBlock());
            if (diameter > 2.25F) {
                blocks.put(center.east().south(), settings.logBlock());
            }
            return;
        }

        int radius = Math.max(1, Math.round((diameter - 1.0F) * 0.5F));
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = Math.sqrt(x * x + z * z);
                if (distance <= diameter * 0.5F + 0.05F) {
                    blocks.put(center.offset(x, 0, z), settings.logBlock());
                }
            }
        }
    }

    private static List<BranchTip> generateBranches(TreeSettings settings, RandomSource random, Map<BlockPos, BlockState> blocks, List<BlockPos> trunk) {
        List<BranchTip> tips = new ArrayList<>();
        int branchBudget = Math.max(0, settings.branchCount());
        if (branchBudget == 0 || trunk.size() < 4) {
            return tips;
        }

        int crownHeight = crownHeight(settings);
        int crownBaseY = Math.max(2, settings.height() - crownHeight);
        int startY = Math.max(2, Math.round(settings.height() * settings.branchStart()));
        startY = Math.min(Math.max(startY, crownBaseY - 2), Math.max(2, settings.height() - 2));
        int endY = Math.max(startY, settings.height() - 2);
        float heightScale = clamp(settings.height() / 10.0F, 0.55F, 1.45F);
        float branchReach = Math.max(1.5F, settings.crownWidth() * 0.32F);

        for (int used = 0; used < branchBudget; used++) {
            float slot = branchBudget == 1 ? 0.65F : (used + random.nextFloat() * 0.55F) / Math.max(1.0F, branchBudget - 0.25F);
            int y = startY + Math.round((endY - startY) * clamp(slot, 0.0F, 1.0F));
            y = Math.max(1, Math.min(trunk.size() - 2, y));

            Direction primary = HORIZONTAL[(used + random.nextInt(HORIZONTAL.length)) % HORIZONTAL.length];
            Direction side = random.nextBoolean() ? primary.getClockWise() : primary.getCounterClockWise();
            float normalizedY = y / (float) Math.max(1, settings.height() - 1);
            float lowerBranchBoost = 1.0F - smoothStep(normalizedY);
            int length = Math.max(1, Math.round(branchReach * settings.branchLength() * (0.55F + lowerBranchBoost * 0.55F) * heightScale * (0.85F + random.nextFloat() * 0.3F)));
            int sideStep = length > 3 && random.nextFloat() < 0.65F ? 1 + random.nextInt(Math.max(1, length - 1)) : -1;
            BlockPos current = trunk.get(y);
            float upwardStrength = settings.branchUpwardChance() * (1.0F - settings.branchAngle() / 110.0F);

            for (int step = 0; step < length; step++) {
                float progress = (step + 1) / (float) Math.max(1, length);
                Direction stepDirection = branchStepDirection(step, sideStep, primary, side);
                BlockPos horizontalStep = current.relative(stepDirection);

                BlockState branchState = branchStateForStep(settings, step, length);
                blocks.put(horizontalStep, branchState);
                current = horizontalStep;

                int verticalDelta = 0;
                float riseChance = upwardStrength * (1.0F - progress * 0.45F);
                if (random.nextFloat() < riseChance || progress > 0.55F && random.nextFloat() < upwardStrength * 0.22F) {
                    verticalDelta++;
                }
                if (progress > 0.62F && random.nextFloat() < settings.branchDroop() * progress * 0.85F) {
                    verticalDelta--;
                }

                if (verticalDelta != 0) {
                    current = current.offset(0, verticalDelta, 0);
                    blocks.put(current, settings.logBlock());
                }

                if (step < Math.max(1, length / 3) && settings.trunkThickness() >= 3 && random.nextFloat() < 0.35F) {
                    blocks.put(current.below(), settings.logBlock());
                }
            }

            int leafRadius = Math.max(1, Math.round((1.05F + leafClusterScale(settings) * 0.52F) * clamp(settings.height() / 8.0F, 0.75F, 1.35F)));
            tips.add(new BranchTip(current, leafRadius, normalizedY));
        }

        return tips;
    }

    private static Direction branchStepDirection(int step, int sideStep, Direction primary, Direction side) {
        if (step < sideStep) {
            return primary;
        }

        int bendProgress = step - sideStep;
        return bendProgress % 2 == 0 ? primary : side;
    }

    private static void generateCanopy(TreeSettings settings, RandomSource random, Map<BlockPos, BlockState> blocks, List<BlockPos> trunk, List<BranchTip> branchTips) {
        generateCrownEnvelope(settings, random, blocks, trunk);

        BlockPos top = trunk.get(trunk.size() - 1);
        int topRadius = Math.max(1, Math.round(leafClusterScale(settings) * clamp(settings.height() / 8.0F, 0.75F, 1.4F)));
        addLeafCluster(blocks, settings, random, top.above(), topRadius, Math.max(1, topRadius), topRadius, 0.92F);

        for (BranchTip tip : branchTips) {
            int radius = tip.radius();
            addLeafCluster(blocks, settings, random, tip.pos(), radius, Math.max(1, radius - 1), radius, 1.0F);
            if (random.nextFloat() < 0.75F) {
                BlockPos lifted = tip.pos().above().relative(randomHorizontal(random));
                addLeafCluster(blocks, settings, random, lifted, Math.max(1, radius - 1), 1, Math.max(1, radius - 1), 0.85F);
            }
        }

        int freeBlobs = Math.max(0, settings.leafBlobCount() - branchTips.size());
        for (int i = 0; i < freeBlobs; i++) {
            float t = random.nextFloat();
            int trunkIndex = Math.min(trunk.size() - 1, Math.max(0, settings.height() - 1 - random.nextInt(Math.max(1, crownHeight(settings)))));
            Direction direction = HORIZONTAL[(i + random.nextInt(HORIZONTAL.length)) % HORIZONTAL.length];
            int offset = 1 + random.nextInt(Math.max(1, Math.round(settings.crownWidth() * 0.16F * leafClusterScale(settings)) + 1));
            BlockPos center = trunk.get(trunkIndex).relative(direction, offset).above(t > 0.65F ? 1 : 0);
            int radius = Math.max(1, Math.round(leafClusterScale(settings) * (0.95F + random.nextFloat() * 0.35F)));
            addLeafCluster(blocks, settings, random, center, radius, Math.max(1, radius - 1), radius, 0.75F);
        }
    }

    private static void generateCrownEnvelope(TreeSettings settings, RandomSource random, Map<BlockPos, BlockState> blocks, List<BlockPos> trunk) {
        int crownHeight = crownHeight(settings);
        int crownBaseY = Math.max(1, settings.height() - crownHeight);
        float crownRadius = Math.max(1.4F, settings.crownWidth() * 0.30F * leafClusterScale(settings) * settings.leafFluffiness());
        float verticalSpread = clamp(settings.leafVerticalSpread(), 0.7F, 1.8F);
        int undersideExtension = Math.max(0, Math.round((verticalSpread - 1.0F) * crownHeight * 0.55F));
        int topExtension = Math.max(0, Math.round((verticalSpread - 1.0F) * crownHeight * 0.40F));
        BlockPos crownCenter = trunk.get(Math.min(trunk.size() - 1, crownBaseY + crownHeight / 2));

        for (int y = crownBaseY - 1 - undersideExtension; y <= settings.height() + 1 + topExtension; y++) {
            float vertical = (y - (crownBaseY + crownHeight * 0.48F)) / Math.max(1.0F, crownHeight * 0.62F * verticalSpread);
            float layerScale = (float) Math.sqrt(Math.max(0.0F, 1.0F - vertical * vertical));
            int layerRadius = Math.max(1, Math.round(crownRadius * layerScale));
            for (int x = -layerRadius; x <= layerRadius; x++) {
                for (int z = -layerRadius; z <= layerRadius; z++) {
                    double distance = Math.sqrt(x * x + z * z) / Math.max(1.0D, layerRadius);
                    if (distance > 1.0D) {
                        continue;
                    }

                    boolean edge = distance > 0.72D;
                    boolean lowUnderside = y <= crownBaseY + 1;
                    float undersideAllowance = settings.leafFluffiness() > 1.0F ? 0.10F * (settings.leafFluffiness() - 1.0F) : 0.0F;
                    if (lowUnderside && (distance > 0.68D + undersideAllowance || random.nextFloat() < 0.38F + settings.leafPruning() * 0.25F - undersideAllowance * 0.75F)) {
                        continue;
                    }

                    boolean interiorHole = distance < 0.38D && random.nextFloat() < settings.leafPruning() * 0.28F;
                    float upwardBias = y >= crownBaseY + crownHeight / 2 ? 0.12F : 0.0F;
                    float chance = settings.leafDensity() * (0.58F + settings.branchDensity() * 0.35F) + upwardBias;
                    if (!interiorHole && random.nextFloat() < chance && (!edge || random.nextFloat() > 0.18F + settings.leafPruning() * 0.42F)) {
                        blocks.putIfAbsent(new BlockPos(crownCenter.getX() + x, y, crownCenter.getZ() + z), settings.leafBlock());
                    }
                }
            }
        }
    }

    private static void generateRoots(TreeSettings settings, RandomSource random, Map<BlockPos, BlockState> blocks) {
        if (settings.rootFlare() <= 0.05F) {
            return;
        }

        generateRootButtress(settings, random, blocks);

        float flare = settings.rootFlare();
        int roots = Math.max(2, Math.min(6, Math.round(2.0F + flare * 1.15F)));
        int baseLength = flare < 0.8F ? 0 : flare < 1.8F ? 1 : flare < 2.6F ? 2 : 3;
        for (int i = 0; i < roots; i++) {
            Direction direction = HORIZONTAL[(i + random.nextInt(HORIZONTAL.length)) % HORIZONTAL.length];
            Direction side = random.nextBoolean() ? direction.getClockWise() : direction.getCounterClockWise();
            BlockPos current = BlockPos.ZERO;
            int length = Math.max(0, baseLength + (flare > 2.2F && random.nextFloat() < 0.35F ? 1 : 0));
            for (int step = 0; step < length; step++) {
                current = current.relative(direction);
                if (step > 0 && flare > 2.0F && random.nextFloat() < 0.22F) {
                    current = current.relative(side);
                }
                if (step > 1 && random.nextFloat() < 0.20F) {
                    current = current.below();
                }
                addRootSection(blocks, settings, current, direction, step, length);
            }
        }
    }

    private static void generateRootButtress(TreeSettings settings, RandomSource random, Map<BlockPos, BlockState> blocks) {
        float flare = settings.rootFlare();
        int tallSides = flare < 0.75F ? 1 : flare < 1.75F ? 2 : flare < 2.55F ? 3 : 4;
        int maxHeight = flare >= 2.15F ? 3 : 2;
        int start = random.nextInt(HORIZONTAL.length);

        for (int i = 0; i < HORIZONTAL.length; i++) {
            Direction direction = HORIZONTAL[(start + i) % HORIZONTAL.length];
            Direction clockwise = direction.getClockWise();
            int height = i < tallSides ? maxHeight : 1;
            if (height > 1 && random.nextFloat() < 0.25F) {
                height--;
            }

            BlockPos shoulder = BlockPos.ZERO.relative(direction);
            placeVerticalRoot(blocks, settings, shoulder, height);

            if (flare >= 1.1F && (height >= 2 || random.nextFloat() < 0.45F)) {
                blocks.put(shoulder.relative(direction), settings.logBlock());
            }
            if (flare >= 1.8F && height >= 2 && random.nextFloat() < 0.55F) {
                blocks.put(shoulder.relative(clockwise), settings.logBlock());
            }
            if (flare >= 2.65F && height >= 3) {
                blocks.put(shoulder.relative(direction).above(), settings.logBlock());
                if (random.nextBoolean()) {
                    blocks.put(shoulder.relative(clockwise).above(), settings.logBlock());
                }
            }
        }

        if (flare >= 2.2F) {
            for (Direction direction : HORIZONTAL) {
                BlockPos corner = BlockPos.ZERO.relative(direction).relative(direction.getClockWise());
                if (random.nextFloat() < 0.45F) {
                    placeVerticalRoot(blocks, settings, corner, flare >= 2.8F && random.nextBoolean() ? 2 : 1);
                }
            }
        }
    }

    private static void placeVerticalRoot(Map<BlockPos, BlockState> blocks, TreeSettings settings, BlockPos pos, int height) {
        for (int y = 0; y < height; y++) {
            blocks.put(pos.above(y), settings.logBlock());
        }
    }

    private static void addRootSection(Map<BlockPos, BlockState> blocks, TreeSettings settings, BlockPos center, Direction direction, int step, int length) {
        blocks.put(center, settings.logBlock());
        if (length <= 0) {
            return;
        }

        float remaining = 1.0F - step / (float) length;
        int flareRadius = Math.round(settings.rootFlare() * 0.45F * easeOut(remaining));
        if (flareRadius <= 0) {
            return;
        }

        Direction clockwise = direction.getClockWise();
        Direction counterClockwise = direction.getCounterClockWise();
        for (int i = 1; i <= Math.min(3, flareRadius); i++) {
            blocks.put(center.relative(clockwise, i), settings.logBlock());
            blocks.put(center.relative(counterClockwise, i), settings.logBlock());
            if (i >= 2 && step == 0) {
                blocks.put(center.relative(direction.getOpposite()).relative(clockwise, i - 1), settings.logBlock());
                blocks.put(center.relative(direction.getOpposite()).relative(counterClockwise, i - 1), settings.logBlock());
            }
        }
    }

    private static void addLeafCluster(Map<BlockPos, BlockState> blocks, TreeSettings settings, RandomSource random, BlockPos center, int radiusX, int radiusY, int radiusZ, float densityScale) {
        int spreadX = Math.max(1, Math.round(radiusX * settings.leafFluffiness()));
        int spreadY = Math.max(1, Math.round(radiusY * settings.leafVerticalSpread()));
        int spreadZ = Math.max(1, Math.round(radiusZ * settings.leafFluffiness()));
        float undersideReach = Math.max(0.0F, settings.leafVerticalSpread() - 1.0F);

        for (int x = -spreadX; x <= spreadX; x++) {
            for (int y = -spreadY; y <= spreadY; y++) {
                for (int z = -spreadZ; z <= spreadZ; z++) {
                    double value = (x * x) / (double) Math.max(1, spreadX * spreadX)
                        + (y * y) / (double) Math.max(1, spreadY * spreadY)
                        + (z * z) / (double) Math.max(1, spreadZ * spreadZ);
                    if (value > 1.0D) {
                        continue;
                    }

                    boolean edge = value > 0.70D;
                    boolean flatBottom = y <= -spreadY + 1 && (edge || random.nextFloat() < 0.45F + settings.leafPruning() * 0.25F - undersideReach * 0.12F);
                    if (flatBottom) {
                        continue;
                    }

                    boolean interiorHole = value < 0.30D && random.nextFloat() < settings.leafPruning() * 0.20F;
                    float chance = settings.leafDensity() * densityScale;
                    if (!interiorHole && random.nextFloat() < chance && (!edge || random.nextFloat() > 0.18F + settings.leafPruning() * 0.45F)) {
                        blocks.putIfAbsent(center.offset(x, y, z), settings.leafBlock());
                    }
                }
            }
        }
    }

    private static void cleanupFloatingLeaves(TreeSettings settings, Map<BlockPos, BlockState> blocks) {
        Set<BlockPos> visited = new HashSet<>();
        List<Set<BlockPos>> floatingComponents = new ArrayList<>();

        for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
            if (!isLeaf(settings, entry.getValue()) || visited.contains(entry.getKey())) {
                continue;
            }

            Set<BlockPos> component = new HashSet<>();
            boolean supported = collectLeafComponent(settings, blocks, entry.getKey(), visited, component);
            if (!supported || component.size() < 3) {
                floatingComponents.add(component);
            }
        }

        for (Set<BlockPos> component : floatingComponents) {
            for (BlockPos pos : component) {
                blocks.remove(pos);
            }
        }

        for (int pass = 0; pass < 2; pass++) {
            Iterator<Map.Entry<BlockPos, BlockState>> iterator = blocks.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<BlockPos, BlockState> entry = iterator.next();
                if (isLeaf(settings, entry.getValue()) && leafNeighborCount(settings, blocks, entry.getKey()) <= 1 && !nearLog(settings, blocks, entry.getKey(), 2)) {
                    iterator.remove();
                }
            }
        }
    }

    private static boolean collectLeafComponent(TreeSettings settings, Map<BlockPos, BlockState> blocks, BlockPos start, Set<BlockPos> visited, Set<BlockPos> component) {
        boolean supported = false;
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            BlockPos pos = queue.removeFirst();
            component.add(pos);
            if (nearLog(settings, blocks, pos, 2)) {
                supported = true;
            }

            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (!visited.contains(next) && isLeaf(settings, blocks.get(next))) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }

        return supported;
    }

    private static int leafNeighborCount(TreeSettings settings, Map<BlockPos, BlockState> blocks, BlockPos pos) {
        int count = 0;
        for (Direction direction : Direction.values()) {
            if (isLeaf(settings, blocks.get(pos.relative(direction)))) {
                count++;
            }
        }
        return count;
    }

    private static boolean nearLog(TreeSettings settings, Map<BlockPos, BlockState> blocks, BlockPos pos, int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockState state = blocks.get(pos.offset(x, y, z));
                    if (isWoodLike(settings, state)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isLeaf(TreeSettings settings, BlockState state) {
        return state != null && state.is(settings.leafBlock().getBlock());
    }

    private static boolean isLog(TreeSettings settings, BlockState state) {
        return state != null && state.is(settings.logBlock().getBlock());
    }

    private static boolean isWoodLike(TreeSettings settings, BlockState state) {
        return isLog(settings, state) || state != null && state.is(Blocks.SPRUCE_FENCE);
    }

    private static boolean isValid(GeneratedTree tree, TreeSettings settings) {
        return tree.logCount() >= settings.height()
            && tree.leafCount() >= Math.max(0, settings.height() * 2 * settings.leafDensity())
            && tree.metadata().width() <= Math.max(10, settings.height() + Math.round(leafClusterScale(settings) * 8.0F))
            && tree.leafCount() <= tree.logCount() * 20;
    }

    private static TreeMetadata metadata(Map<BlockPos, BlockState> blocks, TreeSettings settings, long seed) {
        int minX = 0;
        int maxX = 0;
        int minZ = 0;
        int maxZ = 0;
        int logs = 0;
        int leaves = 0;

        for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
            BlockPos pos = entry.getKey();
            minX = Math.min(minX, pos.getX());
            maxX = Math.max(maxX, pos.getX());
            minZ = Math.min(minZ, pos.getZ());
            maxZ = Math.max(maxZ, pos.getZ());

            if (isWoodLike(settings, entry.getValue())) {
                logs++;
            } else if (entry.getValue().is(settings.leafBlock().getBlock())) {
                leaves++;
            }
        }

        int width = Math.max(maxX - minX + 1, maxZ - minZ + 1);
        return new TreeMetadata(logs, leaves, width, settings.height(), seed);
    }

    private static int crownHeight(TreeSettings settings) {
        return Math.max(2, Math.round(settings.height() * clamp(settings.crownDepth(), 0.15F, 0.95F)));
    }

    private static Direction randomHorizontal(RandomSource random) {
        return HORIZONTAL[random.nextInt(HORIZONTAL.length)];
    }

    private static int axisX(Direction direction) {
        return direction.getStepX();
    }

    private static int axisZ(Direction direction) {
        return direction.getStepZ();
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float smoothStep(float value) {
        float clamped = clamp(value, 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private static float easeOut(float value) {
        float clamped = clamp(value, 0.0F, 1.0F);
        return 1.0F - (1.0F - clamped) * (1.0F - clamped);
    }

    private static float easeInOut(float value) {
        float clamped = clamp(value, 0.0F, 1.0F);
        return clamped < 0.5F
            ? 2.0F * clamped * clamped
            : 1.0F - (float) Math.pow(-2.0F * clamped + 2.0F, 2.0D) * 0.5F;
    }

    private static float leafClusterScale(TreeSettings settings) {
        return clamp(1.0F + (settings.canopySize() - 1.0F) * 0.45F, 0.65F, 1.70F);
    }

    private static BlockState branchStateForStep(TreeSettings settings, int step, int length) {
        if (settings.style() != TreeStyle.OAK || length < 3) {
            return settings.logBlock();
        }

        int fenceStartStep = Math.max(1, Math.round(length * 0.25F));
        return step >= fenceStartStep ? Blocks.SPRUCE_FENCE.defaultBlockState() : settings.logBlock();
    }

    private static void reinforceOakFenceRuns(TreeSettings settings, Map<BlockPos, BlockState> blocks) {
        if (settings.style() != TreeStyle.OAK) {
            return;
        }

        Map<BlockPos, BlockState> additions = new LinkedHashMap<>();
        for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
            if (!entry.getValue().is(Blocks.SPRUCE_FENCE)) {
                continue;
            }

            BlockPos pos = entry.getKey();
            List<Direction> horizontalNeighbors = horizontalWoodNeighbors(settings, blocks, pos);
            if (horizontalNeighbors.size() >= 2) {
                continue;
            }

            if (horizontalNeighbors.size() == 1) {
                tryAddFenceBridge(settings, blocks, additions, pos.relative(horizontalNeighbors.get(0).getOpposite()));
                continue;
            }

            Direction hangingBridge = hangingFenceBridgeDirection(settings, blocks, pos);
            if (hangingBridge != null) {
                tryAddFenceBridge(settings, blocks, additions, pos.relative(hangingBridge));
            }
        }

        for (Map.Entry<BlockPos, BlockState> addition : additions.entrySet()) {
            blocks.put(addition.getKey(), addition.getValue());
        }
    }

    private static void resolveBranchConnections(TreeSettings settings, Map<BlockPos, BlockState> blocks) {
        if (settings.style() != TreeStyle.OAK) {
            return;
        }

        Map<BlockPos, BlockState> resolved = new LinkedHashMap<>(blocks.size());
        for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState state = entry.getValue();
            if (state.is(Blocks.SPRUCE_FENCE)) {
                state = state
                    .setValue(CrossCollisionBlock.NORTH, connectsFenceTo(settings, blocks.get(pos.north())))
                    .setValue(CrossCollisionBlock.EAST, connectsFenceTo(settings, blocks.get(pos.east())))
                    .setValue(CrossCollisionBlock.SOUTH, connectsFenceTo(settings, blocks.get(pos.south())))
                    .setValue(CrossCollisionBlock.WEST, connectsFenceTo(settings, blocks.get(pos.west())))
                    .setValue(CrossCollisionBlock.WATERLOGGED, false);
            }
            resolved.put(pos, state);
        }

        blocks.clear();
        blocks.putAll(resolved);
    }

    private static boolean connectsFenceTo(TreeSettings settings, BlockState neighbor) {
        return neighbor != null && isWoodLike(settings, neighbor);
    }

    private static List<Direction> horizontalWoodNeighbors(TreeSettings settings, Map<BlockPos, BlockState> blocks, BlockPos pos) {
        List<Direction> neighbors = new ArrayList<>(4);
        for (Direction direction : HORIZONTAL) {
            if (isWoodLike(settings, blocks.get(pos.relative(direction)))) {
                neighbors.add(direction);
            }
        }
        return neighbors;
    }

    private static Direction hangingFenceBridgeDirection(TreeSettings settings, Map<BlockPos, BlockState> blocks, BlockPos pos) {
        BlockPos[] anchors = {pos.above(), pos.below()};
        for (BlockPos anchor : anchors) {
            if (!isWoodLike(settings, blocks.get(anchor))) {
                continue;
            }

            for (Direction direction : HORIZONTAL) {
                if (isWoodLike(settings, blocks.get(anchor.relative(direction)))) {
                    return direction;
                }
            }
        }

        return null;
    }

    private static void tryAddFenceBridge(TreeSettings settings, Map<BlockPos, BlockState> blocks, Map<BlockPos, BlockState> additions, BlockPos target) {
        BlockState existing = blocks.get(target);
        if (existing == null || isLeaf(settings, existing)) {
            additions.put(target, Blocks.SPRUCE_FENCE.defaultBlockState());
        }
    }

    private record BranchTip(BlockPos pos, int radius, float height) {
    }
}
