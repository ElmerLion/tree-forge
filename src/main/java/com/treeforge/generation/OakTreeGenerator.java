package com.treeforge.generation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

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

    private static final BlockState SPRUCE_FENCE = Blocks.SPRUCE_FENCE.defaultBlockState();
    private static final BlockState SPRUCE_SLAB = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);

    @Override
    public GeneratedTree generate(TreeSettings settings, long seed) {
        for (int attempt = 0; attempt < 24; attempt++) {
            GeneratedTree tree = generateAttempt(settings, seed + attempt * 37L);
            if (isValid(tree, settings)) {
                return tree;
            }
        }
        return generateAttempt(settings, seed);
    }

    private static GeneratedTree generateAttempt(TreeSettings settings, long seed) {
        RandomSource random = RandomSource.create(seed);
        OakSizeProfile profile = OakSizeProfile.fromHeight(settings.height());
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        List<BlockPos> trunk = generateTrunk(settings, profile, random, blocks);
        generateRootBase(settings, profile, random, blocks);
        List<LeafAnchor> leafAnchors = new ArrayList<>();
        leafAnchors.addAll(generatePrimaryBranches(settings, profile, random, blocks, trunk));
        leafAnchors.addAll(generateTopAnchors(settings, profile, random, trunk));
        generateCanopy(settings, profile, random, blocks, trunk, leafAnchors);
        addDecorativeSlabs(settings, profile, random, blocks, trunk);
        reinforceOakFenceRuns(settings, blocks);
        resolveBranchConnections(settings, blocks);
        cleanupLeaves(settings, blocks);
        return new GeneratedTree(blocks, metadata(blocks, settings, seed));
    }

    private static List<BlockPos> generateTrunk(TreeSettings settings, OakSizeProfile profile, RandomSource random, Map<BlockPos, BlockState> blocks) {
        List<BlockPos> trunk = new ArrayList<>();
        Direction leanDirection = randomHorizontal(random);
        Direction bendDirection = randomHorizontal(random);
        float phase = random.nextFloat() * 6.2831855F;
        float leanScale = settings.trunkLean() * profile.leanScale;
        float bendScale = settings.trunkBend() * profile.bendScale;

        for (int y = 0; y < settings.height(); y++) {
            float normalized = y / (float) Math.max(1, settings.height() - 1);
            float lean = leanScale * easeInOut(normalized);
            float bend = (float) Math.sin(normalized * 2.35F + phase) * bendScale * smoothStep(normalized);
            float noise = (float) Math.sin(normalized * 6.0F + phase * 0.7F) * settings.trunkNoise() * profile.noiseScale;
            BlockPos center = new BlockPos(
                Math.round(axisX(leanDirection) * lean + axisX(bendDirection) * bend + noise),
                y,
                Math.round(axisZ(leanDirection) * lean + axisZ(bendDirection) * bend - noise * 0.45F)
            );

            trunk.add(center);
            addTrunkLayer(settings, profile, blocks, center, y);
        }

        return trunk;
    }

    private static void addTrunkLayer(TreeSettings settings, OakSizeProfile profile, Map<BlockPos, BlockState> blocks, BlockPos center, int y) {
        float normalized = y / (float) Math.max(1, settings.height() - 1);
        float baseDiameter = 1.0F + Math.max(0, settings.trunkThickness() - 1) * profile.trunkScale;
        float flare = y < profile.rootShoulderHeight + 1 ? settings.rootFlare() * profile.rootTrunkFlare * (1.0F - y / (float) (profile.rootShoulderHeight + 1)) : 0.0F;
        float diameter = Math.max(1.0F, 1.0F + (baseDiameter - 1.0F) * (1.0F - smoothStep(normalized) * clamp(settings.trunkTaper(), 0.0F, 1.0F)) + flare);
        placeDiameterLayer(blocks, settings.logBlock(), center, diameter);
    }

    private static void placeDiameterLayer(Map<BlockPos, BlockState> blocks, BlockState state, BlockPos center, float diameter) {
        blocks.put(center, state);
        if (diameter < 1.85F) {
            return;
        }

        if (diameter < 2.75F) {
            blocks.put(center.east(), state);
            blocks.put(center.south(), state);
            if (diameter > 2.35F) {
                blocks.put(center.east().south(), state);
            }
            return;
        }

        int radius = Math.max(1, Math.round((diameter - 1.0F) * 0.5F));
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (Math.sqrt(x * x + z * z) <= diameter * 0.5F + 0.08F) {
                    blocks.put(center.offset(x, 0, z), state);
                }
            }
        }
    }

    private static List<LeafAnchor> generatePrimaryBranches(TreeSettings settings, OakSizeProfile profile, RandomSource random, Map<BlockPos, BlockState> blocks, List<BlockPos> trunk) {
        List<LeafAnchor> anchors = new ArrayList<>();
        int budget = profile.primaryBranchCount(settings);
        int minY = Math.max(2, Math.round(settings.height() * profile.branchStart));
        int maxY = Math.max(minY, settings.height() - profile.topMargin);
        float reachBase = Math.max(1.0F, settings.crownWidth() * profile.branchReachScale * settings.branchLength());
        int directionOffset = random.nextInt(HORIZONTAL.length);

        for (int i = 0; i < budget; i++) {
            float slot = budget == 1 ? 0.65F : (i + random.nextFloat() * 0.62F) / Math.max(1.0F, budget - 0.18F);
            int trunkIndex = clampInt(minY + Math.round((maxY - minY) * slot), 1, trunk.size() - 2);
            Direction direction = HORIZONTAL[(directionOffset + i) % HORIZONTAL.length];
            Direction side = random.nextBoolean() ? direction.getClockWise() : direction.getCounterClockWise();
            float heightNorm = trunkIndex / (float) Math.max(1, settings.height() - 1);
            int length = Math.max(profile.minBranchLength(), Math.round(reachBase * (profile.lowerBranchBoost + (1.0F - heightNorm) * profile.heightReachBoost) * (0.84F + random.nextFloat() * 0.32F)));
            length = Math.min(length, profile.maxBranchLength(settings));

            BranchNode node = traceBranch(settings, profile, random, blocks, trunk.get(trunkIndex), direction, side, length, trunkIndex, false);
            anchors.add(new LeafAnchor(node.end(), node.radius(), profile.anchorWeight, direction));

            if (profile.secondaryBranches && length >= 4 && random.nextFloat() < 0.72F) {
                Direction secondaryDirection = random.nextBoolean() ? direction.getClockWise() : direction.getCounterClockWise();
                int secondaryLength = Math.max(2, Math.round(length * (0.38F + random.nextFloat() * 0.18F)));
                BranchNode secondary = traceBranch(settings, profile, random, blocks, node.mid(), secondaryDirection, direction, secondaryLength, trunkIndex, true);
                anchors.add(new LeafAnchor(secondary.end(), Math.max(1, node.radius() - 1), profile.anchorWeight * 0.72F, secondaryDirection));
            }

            if (node.mid() != node.end() && random.nextFloat() < profile.midLeafAnchorChance) {
                anchors.add(new LeafAnchor(node.mid().above(random.nextBoolean() ? 1 : 0), Math.max(1, node.radius() - 1), profile.anchorWeight * 0.58F, direction));
            }
        }

        return anchors;
    }

    private static BranchNode traceBranch(TreeSettings settings, OakSizeProfile profile, RandomSource random, Map<BlockPos, BlockState> blocks, BlockPos start, Direction direction, Direction side, int length, int trunkIndex, boolean secondary) {
        BlockPos current = start;
        BlockPos mid = start;
        int sideStep = length > 3 ? 1 + random.nextInt(Math.max(1, length - 2)) : length + 1;
        float upwardBias = settings.branchUpwardChance() * (1.0F - settings.branchAngle() / 115.0F);

        for (int step = 0; step < length; step++) {
            float progress = (step + 1) / (float) Math.max(1, length);
            Direction stepDirection = step >= sideStep ? side : direction;
            current = current.relative(stepDirection);

            if (random.nextFloat() < upwardBias * (secondary ? 0.55F : 0.85F) * (1.0F - progress * 0.35F)) {
                current = current.above();
            } else if (progress > 0.62F && random.nextFloat() < settings.branchDroop() * progress * profile.droopScale) {
                current = current.below();
            }

            BlockState branchState = branchStateForStep(settings, profile, step, length, secondary);
            blocks.put(current, branchState);
            if (!secondary && step < Math.max(1, length / 3) && settings.trunkThickness() >= 3 && random.nextFloat() < 0.45F) {
                blocks.put(current.below(), settings.logBlock());
            }
            if (step == length / 2) {
                mid = current;
            }
        }

        int radius = Math.max(1, Math.round(profile.leafAnchorRadius(settings, trunkIndex)));
        return new BranchNode(current, mid, radius);
    }

    private static List<LeafAnchor> generateTopAnchors(TreeSettings settings, OakSizeProfile profile, RandomSource random, List<BlockPos> trunk) {
        List<LeafAnchor> anchors = new ArrayList<>();
        BlockPos top = trunk.get(trunk.size() - 1);
        anchors.add(new LeafAnchor(top.above(), profile.topLeafRadius(settings), 0.86F, randomHorizontal(random)));

        int extras = profile == OakSizeProfile.SMALL ? 1 : profile == OakSizeProfile.MEDIUM ? 2 : 3;
        for (int i = 0; i < extras; i++) {
            Direction direction = HORIZONTAL[(i + random.nextInt(HORIZONTAL.length)) % HORIZONTAL.length];
            int y = clampInt(settings.height() - 2 - random.nextInt(Math.max(1, profile.topMargin + 1)), 1, trunk.size() - 1);
            anchors.add(new LeafAnchor(trunk.get(y).relative(direction, 1 + random.nextInt(profile.topAnchorOffset)).above(random.nextBoolean() ? 1 : 0), Math.max(1, profile.topLeafRadius(settings) - 1), 0.72F, direction));
        }

        return anchors;
    }

    private static void generateCanopy(TreeSettings settings, OakSizeProfile profile, RandomSource random, Map<BlockPos, BlockState> blocks, List<BlockPos> trunk, List<LeafAnchor> anchors) {
        for (LeafAnchor anchor : anchors) {
            addLayeredLeafClump(settings, profile, random, blocks, anchor);
        }

        addLightCrownFiller(settings, profile, random, blocks, trunk);
        addHangingLeaves(settings, profile, random, blocks);
    }

    private static void addLayeredLeafClump(TreeSettings settings, OakSizeProfile profile, RandomSource random, Map<BlockPos, BlockState> blocks, LeafAnchor anchor) {
        int baseRadius = Math.max(1, Math.round(anchor.radius() * settings.leafFluffiness()));
        int vertical = Math.max(1, Math.round(profile.leafVerticalBase * settings.leafVerticalSpread()));

        for (int layer = -vertical; layer <= vertical; layer++) {
            float layerFalloff = Math.abs(layer) / (float) Math.max(1, vertical + 1);
            int radiusX = Math.max(1, Math.round(baseRadius * (1.0F - layerFalloff * 0.38F)));
            int radiusZ = Math.max(1, Math.round((baseRadius + (anchor.direction().getAxis() == Direction.Axis.X ? 1 : 0)) * (1.0F - layerFalloff * 0.34F)));
            if (layer == vertical && random.nextFloat() < 0.65F) {
                radiusX = Math.max(1, radiusX - 1);
                radiusZ = Math.max(1, radiusZ - 1);
            }

            BlockPos center = anchor.pos().above(layer);
            for (int x = -radiusX; x <= radiusX; x++) {
                for (int z = -radiusZ; z <= radiusZ; z++) {
                    double shaped = Math.max(Math.abs(x) / (double) Math.max(1, radiusX), Math.abs(z) / (double) Math.max(1, radiusZ));
                    boolean corner = Math.abs(x) == radiusX && Math.abs(z) == radiusZ;
                    boolean edge = shaped > 0.78D;
                    boolean underside = layer < 0;
                    float chance = settings.leafDensity() * anchor.weight() - (edge ? settings.leafPruning() * 0.35F : 0.0F) - (corner ? 0.25F : 0.0F);
                    if (underside) {
                        chance -= 0.14F + settings.leafPruning() * 0.14F;
                    }
                    if (shaped <= 1.0D && random.nextFloat() < chance && !interiorAirPocket(settings, random, shaped, layer)) {
                        blocks.putIfAbsent(center.offset(x, 0, z), settings.leafBlock());
                    }
                }
            }
        }

        int shelfCount = profile == OakSizeProfile.SMALL ? 1 : 2;
        for (int i = 0; i < shelfCount; i++) {
            Direction shelfDirection = i == 0 ? anchor.direction() : anchor.direction().getClockWise();
            BlockPos shelf = anchor.pos().relative(shelfDirection, baseRadius + random.nextInt(2)).below(random.nextInt(2));
            blocks.putIfAbsent(shelf, settings.leafBlock());
            if (random.nextBoolean()) {
                blocks.putIfAbsent(shelf.relative(shelfDirection.getClockWise()), settings.leafBlock());
            }
        }
    }

    private static boolean interiorAirPocket(TreeSettings settings, RandomSource random, double shaped, int layer) {
        if (shaped < 0.35D && layer <= 0) {
            return random.nextFloat() < settings.leafPruning() * 0.20F;
        }
        if (shaped > 0.58D && shaped < 0.82D) {
            return random.nextFloat() < settings.leafPruning() * 0.08F;
        }
        return false;
    }

    private static void addLightCrownFiller(TreeSettings settings, OakSizeProfile profile, RandomSource random, Map<BlockPos, BlockState> blocks, List<BlockPos> trunk) {
        int filler = profile == OakSizeProfile.SMALL ? 1 : profile == OakSizeProfile.MEDIUM ? 2 : 4;
        int crownHeight = Math.max(2, Math.round(settings.height() * settings.crownDepth() * 0.55F));
        for (int i = 0; i < filler; i++) {
            int trunkIndex = clampInt(settings.height() - 1 - random.nextInt(crownHeight), 1, trunk.size() - 1);
            Direction direction = randomHorizontal(random);
            BlockPos center = trunk.get(trunkIndex).relative(direction, 1 + random.nextInt(Math.max(1, profile.topAnchorOffset))).above(random.nextBoolean() ? 1 : 0);
            LeafAnchor fillerAnchor = new LeafAnchor(center, Math.max(1, profile.topLeafRadius(settings) - 1), 0.48F, direction);
            addLayeredLeafClump(settings, profile, random, blocks, fillerAnchor);
        }
    }

    private static void addHangingLeaves(TreeSettings settings, OakSizeProfile profile, RandomSource random, Map<BlockPos, BlockState> blocks) {
        if (profile == OakSizeProfile.SMALL && settings.leafVerticalSpread() < 1.05F) {
            return;
        }

        List<BlockPos> additions = new ArrayList<>();
        for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
            if (!isLeaf(settings, entry.getValue())) {
                continue;
            }
            BlockPos pos = entry.getKey();
            if (!isLeaf(settings, blocks.get(pos.below())) && leafNeighborCount(settings, blocks, pos) >= 3 && random.nextFloat() < profile.hangingLeafChance * settings.leafVerticalSpread()) {
                additions.add(pos.below());
            }
        }

        for (BlockPos pos : additions) {
            blocks.putIfAbsent(pos, settings.leafBlock());
        }
    }

    private static void generateRootBase(TreeSettings settings, OakSizeProfile profile, RandomSource random, Map<BlockPos, BlockState> blocks) {
        float flare = settings.rootFlare();
        if (flare <= 0.05F) {
            return;
        }

        int tallSides = flare < 0.75F ? 1 : flare < 1.65F ? 2 : flare < 2.45F ? 3 : 4;
        int maxHeight = flare > 2.25F ? Math.min(3, profile.rootShoulderHeight + 1) : Math.min(2, profile.rootShoulderHeight);
        int start = random.nextInt(HORIZONTAL.length);

        for (int i = 0; i < HORIZONTAL.length; i++) {
            Direction direction = HORIZONTAL[(start + i) % HORIZONTAL.length];
            Direction side = direction.getClockWise();
            int height = i < tallSides ? maxHeight : 1;
            BlockPos shoulder = BlockPos.ZERO.relative(direction);
            for (int y = 0; y < height; y++) {
                blocks.put(shoulder.above(y), settings.logBlock());
            }

            if (flare > 0.75F || height > 1) {
                blocks.put(shoulder.relative(direction), settings.logBlock());
                addRootFoot(blocks, shoulder.relative(direction).relative(direction), random.nextFloat() < 0.65F);
            }
            if (flare > 1.65F && random.nextFloat() < 0.62F) {
                blocks.put(shoulder.relative(side), settings.logBlock());
            }
            if (flare > 2.35F && random.nextFloat() < 0.55F) {
                addRootFoot(blocks, shoulder.relative(side).relative(direction), true);
            }
        }
    }

    private static void addRootFoot(Map<BlockPos, BlockState> blocks, BlockPos pos, boolean slab) {
        blocks.putIfAbsent(pos, slab ? SPRUCE_SLAB : Blocks.OAK_WOOD.defaultBlockState());
    }

    private static void addDecorativeSlabs(TreeSettings settings, OakSizeProfile profile, RandomSource random, Map<BlockPos, BlockState> blocks, List<BlockPos> trunk) {
        if (profile == OakSizeProfile.SMALL || random.nextFloat() > 0.55F) {
            return;
        }

        int count = profile == OakSizeProfile.MEDIUM ? 1 : 2;
        for (int i = 0; i < count; i++) {
            int trunkIndex = clampInt(Math.round(settings.height() * (0.30F + random.nextFloat() * 0.28F)), 2, trunk.size() - 2);
            BlockPos pos = trunk.get(trunkIndex).relative(randomHorizontal(random));
            if (!blocks.containsKey(pos)) {
                blocks.put(pos, SPRUCE_SLAB);
            }
        }
    }

    private static BlockState branchStateForStep(TreeSettings settings, OakSizeProfile profile, int step, int length, boolean secondary) {
        if (settings.style() != TreeStyle.OAK || length < 3) {
            return settings.logBlock();
        }

        float fenceStart = secondary ? 0.25F : profile.fenceStart;
        return step >= Math.max(1, Math.round(length * fenceStart)) ? SPRUCE_FENCE : settings.logBlock();
    }

    private static void cleanupLeaves(TreeSettings settings, Map<BlockPos, BlockState> blocks) {
        Set<BlockPos> visited = new HashSet<>();
        List<Set<BlockPos>> removals = new ArrayList<>();

        for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
            if (!isLeaf(settings, entry.getValue()) || visited.contains(entry.getKey())) {
                continue;
            }

            Set<BlockPos> component = new HashSet<>();
            boolean supported = collectLeafComponent(settings, blocks, entry.getKey(), visited, component);
            if (!supported || component.size() < 4) {
                removals.add(component);
            }
        }

        for (Set<BlockPos> component : removals) {
            for (BlockPos pos : component) {
                blocks.remove(pos);
            }
        }

        for (int pass = 0; pass < 2; pass++) {
            Iterator<Map.Entry<BlockPos, BlockState>> iterator = blocks.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<BlockPos, BlockState> entry = iterator.next();
                if (isLeaf(settings, entry.getValue()) && leafNeighborCount(settings, blocks, entry.getKey()) <= 1 && !nearWood(settings, blocks, entry.getKey(), 2)) {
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
            if (nearWood(settings, blocks, pos, 2)) {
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

    private static boolean nearWood(TreeSettings settings, Map<BlockPos, BlockState> blocks, BlockPos pos, int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (isWoodLike(settings, blocks.get(pos.offset(x, y, z)))) {
                        return true;
                    }
                }
            }
        }
        return false;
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

    private static boolean isValid(GeneratedTree tree, TreeSettings settings) {
        return tree.logCount() >= settings.height()
            && tree.leafCount() >= Math.max(0, settings.height() * 2 * settings.leafDensity())
            && tree.metadata().width() <= Math.max(9, settings.height() + Math.round(settings.canopySize() * 8.0F))
            && tree.leafCount() <= Math.max(24, tree.logCount() * 24);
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
            } else if (isLeaf(settings, entry.getValue())) {
                leaves++;
            }
        }

        return new TreeMetadata(logs, leaves, Math.max(maxX - minX + 1, maxZ - minZ + 1), settings.height(), seed);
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
            List<Direction> neighbors = horizontalWoodNeighbors(settings, blocks, pos);
            if (neighbors.size() == 1) {
                tryAddFenceBridge(settings, blocks, additions, pos.relative(neighbors.get(0).getOpposite()));
            } else if (neighbors.isEmpty()) {
                Direction bridge = hangingFenceBridgeDirection(settings, blocks, pos);
                if (bridge != null) {
                    tryAddFenceBridge(settings, blocks, additions, pos.relative(bridge));
                }
            }
        }

        blocks.putAll(additions);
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
        for (BlockPos anchor : new BlockPos[]{pos.above(), pos.below()}) {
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
            additions.put(target, SPRUCE_FENCE);
        }
    }

    private static boolean isLeaf(TreeSettings settings, BlockState state) {
        return state != null && state.is(settings.leafBlock().getBlock());
    }

    private static boolean isWoodLike(TreeSettings settings, BlockState state) {
        return state != null && (state.is(settings.logBlock().getBlock()) || state.is(Blocks.SPRUCE_FENCE) || state.is(Blocks.SPRUCE_SLAB));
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

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float smoothStep(float value) {
        float clamped = clamp(value, 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private static float easeInOut(float value) {
        float clamped = clamp(value, 0.0F, 1.0F);
        return clamped < 0.5F
            ? 2.0F * clamped * clamped
            : 1.0F - (float) Math.pow(-2.0F * clamped + 2.0F, 2.0D) * 0.5F;
    }

    private enum OakSizeProfile {
        SMALL(1.0F, 0.45F, 0.42F, 0.45F, 0.34F, 0.34F, 0.78F, 0.42F, 0.42F, 0.26F, 0.55F, 0.22F, 1, 1, 1, 2, 0.30F, 0.16F, false),
        MEDIUM(1.0F, 0.55F, 0.62F, 0.60F, 0.37F, 0.40F, 0.72F, 0.52F, 0.50F, 0.30F, 0.80F, 0.30F, 2, 2, 2, 3, 0.36F, 0.26F, false),
        LARGE(1.12F, 0.65F, 0.84F, 0.78F, 0.40F, 0.46F, 0.64F, 0.58F, 0.58F, 0.34F, 1.0F, 0.38F, 3, 3, 3, 5, 0.42F, 0.34F, true);

        private final float trunkScale;
        private final float rootTrunkFlare;
        private final float leanScale;
        private final float bendScale;
        private final float noiseScale;
        private final float branchReachScale;
        private final float branchStart;
        private final float lowerBranchBoost;
        private final float heightReachBoost;
        private final float droopScale;
        private final float anchorWeight;
        private final float midLeafAnchorChance;
        private final int rootShoulderHeight;
        private final int leafVerticalBase;
        private final int topAnchorOffset;
        private final int topMargin;
        private final float fenceStart;
        private final float hangingLeafChance;
        private final boolean secondaryBranches;

        OakSizeProfile(float trunkScale, float rootTrunkFlare, float leanScale, float bendScale, float noiseScale, float branchReachScale, float branchStart, float lowerBranchBoost, float heightReachBoost, float droopScale, float anchorWeight, float midLeafAnchorChance, int rootShoulderHeight, int leafVerticalBase, int topAnchorOffset, int topMargin, float fenceStart, float hangingLeafChance, boolean secondaryBranches) {
            this.trunkScale = trunkScale;
            this.rootTrunkFlare = rootTrunkFlare;
            this.leanScale = leanScale;
            this.bendScale = bendScale;
            this.noiseScale = noiseScale;
            this.branchReachScale = branchReachScale;
            this.branchStart = branchStart;
            this.lowerBranchBoost = lowerBranchBoost;
            this.heightReachBoost = heightReachBoost;
            this.droopScale = droopScale;
            this.anchorWeight = anchorWeight;
            this.midLeafAnchorChance = midLeafAnchorChance;
            this.rootShoulderHeight = rootShoulderHeight;
            this.leafVerticalBase = leafVerticalBase;
            this.topAnchorOffset = topAnchorOffset;
            this.topMargin = topMargin;
            this.fenceStart = fenceStart;
            this.hangingLeafChance = hangingLeafChance;
            this.secondaryBranches = secondaryBranches;
        }

        private static OakSizeProfile fromHeight(int height) {
            if (height <= 8) {
                return SMALL;
            }
            if (height <= 15) {
                return MEDIUM;
            }
            return LARGE;
        }

        private int primaryBranchCount(TreeSettings settings) {
            int slider = Math.max(0, settings.branchCount());
            return switch (this) {
                case SMALL -> clampInt(Math.round(slider * 0.35F), 1, 2);
                case MEDIUM -> clampInt(Math.round(slider * 0.62F), 3, 5);
                case LARGE -> clampInt(Math.round(slider * 0.62F), 5, 8);
            };
        }

        private int minBranchLength() {
            return switch (this) {
                case SMALL -> 1;
                case MEDIUM -> 2;
                case LARGE -> 3;
            };
        }

        private int maxBranchLength(TreeSettings settings) {
            return switch (this) {
                case SMALL -> Math.max(2, Math.round(settings.height() * 0.45F));
                case MEDIUM -> Math.max(4, Math.round(settings.height() * 0.62F));
                case LARGE -> Math.max(6, Math.round(settings.height() * 0.78F));
            };
        }

        private float leafAnchorRadius(TreeSettings settings, int trunkIndex) {
            float heightFactor = clamp(trunkIndex / (float) Math.max(1, settings.height()), 0.45F, 1.0F);
            return switch (this) {
                case SMALL -> 1.45F * settings.canopySize();
                case MEDIUM -> (1.75F + heightFactor * 0.45F) * settings.canopySize();
                case LARGE -> (2.1F + heightFactor * 0.65F) * settings.canopySize();
            };
        }

        private int topLeafRadius(TreeSettings settings) {
            return switch (this) {
                case SMALL -> Math.max(1, Math.round(1.25F * settings.canopySize()));
                case MEDIUM -> Math.max(2, Math.round(1.75F * settings.canopySize()));
                case LARGE -> Math.max(2, Math.round(2.1F * settings.canopySize()));
            };
        }
    }

    private record BranchNode(BlockPos end, BlockPos mid, int radius) {
    }

    private record LeafAnchor(BlockPos pos, int radius, float weight, Direction direction) {
    }
}
