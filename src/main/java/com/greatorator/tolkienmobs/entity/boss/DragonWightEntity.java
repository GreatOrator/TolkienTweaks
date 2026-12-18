package com.greatorator.tolkienmobs.entity.boss;

import com.greatorator.tolkienmobs.init.TolkienEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.BinaryHeap;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;

/**
 * The Dragon Wight: the dragon corpse raised in the Withered Heath, built on the vanilla Ender Dragon
 * model and flight. The Ender Dragon hard-codes its own entity type and builds its flight ring
 * around the world origin, so this subclass restores the custom type, keeps the ring around its
 * own ground in the heath, and saves that origin with the body.
 */
public class DragonWightEntity extends EnderDragon {
    private static final String FIGHT_ORIGIN_KEY = "FightOrigin";
    private static final ResourceKey<LootTable> LOOT_TABLE = ResourceKey.create(Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath(MODID, "entities/entityttmdragonwight"));

    /** The Ender Dragon's own ring adjacency, in node order. */
    private static final int[] ADJACENCY = {
            6146, 8197, 8202, 16404, 32808, 32848, 65696, 131392,
            131712, 263424, 526848, 525313, 1581057, 3166214, 2138120, 6373424,
            4358208, 12910976, 9044480, 9706496, 15216640, 13688832, 11763712, 8257536
    };

    private final Node[] pathNodes = new Node[24];
    private final BinaryHeap openSet = new BinaryHeap();
    private @Nullable BlockPos pathOrigin;
    private boolean originAnchored;

    /** BOSS BAR */
    private final ServerBossEvent bossEvent =
            new ServerBossEvent(Mth.createInsecureUUID(this.random), Component.translatable("entity.tolkienmobs.entityttmdragonwight"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);

    public DragonWightEntity(EntityType<? extends EnderDragon> type, Level level) {
        super(type, level);
        this.copyRegisteredAttributes();
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EnderDragon.createAttributes();
    }

    /**
     * The Ender Dragon constructor passes {@code EntityType.ENDER_DRAGON} to its own super call,
     * so {@code LivingEntity} builds this body's attribute map from the vanilla dragon supplier.
     * Copy the registered Dragon Wight supplier over it so {@code createAttributes} sets the stats.
     */
    private void copyRegisteredAttributes() {
        AttributeSupplier custom = DefaultAttributes.getSupplier(TolkienEntities.ENTITY_DRAGON_WIGHT.get());
        if (custom == null) {
            custom = createAttributes().build();
        }
        AttributeMap customAttributes = new AttributeMap(custom);
        BuiltInRegistries.ATTRIBUTE.listElements()
                .filter(custom::hasAttribute)
                .forEach(customAttributes::getInstance);
        this.getAttributes().assignAllValues(customAttributes);
        this.setHealth(this.getMaxHealth());
    }

    /**
     * {@code Mob#getLootTable} is final and reads {@code Entity#type}, which the Ender Dragon
     * constructor pins to the vanilla dragon. Drop from our own table instead so it is the one used.
     */
    @Override
    protected void dropFromLootTable(ServerLevel level, DamageSource source, boolean playerKilled) {
        super.dropFromLootTable(level, source, playerKilled, LOOT_TABLE);
    }

    @Override
    public EntityType<?> getType() {
        return TolkienEntities.ENTITY_DRAGON_WIGHT.get();
    }

    @Override
    public Holder<EntityType<?>> typeHolder() {
        return getType().builtInRegistryHolder();
    }

    @Override
    public void setFightOrigin(BlockPos fightOrigin) {
        super.setFightOrigin(fightOrigin);
        this.pathOrigin = null;
        this.originAnchored = true;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer serverPlayer) {
        super.startSeenByPlayer(serverPlayer);
        this.bossEvent.addPlayer(serverPlayer);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer serverPlayer) {
        super.stopSeenByPlayer(serverPlayer);
        this.bossEvent.removePlayer(serverPlayer);
    }

    @Override
    public void tick() {
        // A wight spawned by egg or by a command with no origin of its own circles where it was put.
        if (!this.originAnchored) {
            this.setFightOrigin(this.blockPosition());
        }
        super.tick();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store(FIGHT_ORIGIN_KEY, BlockPos.CODEC, this.getFightOrigin());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read(FIGHT_ORIGIN_KEY, BlockPos.CODEC).ifPresent(this::setFightOrigin);
    }

    @Override
    public int findClosestNode() {
        this.ensurePathNodes();
        return this.findClosestNode(this.getX(), this.getY(), this.getZ());
    }

    @Override
    public int findClosestNode(double tX, double tY, double tZ) {
        this.ensurePathNodes();
        float closestDist = 10000.0F;
        int closestIndex = 0;
        Node currentPos = new Node(Mth.floor(tX), Mth.floor(tY), Mth.floor(tZ));
        int startIndex = this.getDragonFight() == null || this.getDragonFight().aliveCrystals() == 0 ? 12 : 0;
        for (int i = startIndex; i < 24; i++) {
            if (this.pathNodes[i] != null) {
                float dist = this.pathNodes[i].distanceToSqr(currentPos);
                if (dist < closestDist) {
                    closestDist = dist;
                    closestIndex = i;
                }
            }
        }
        return closestIndex;
    }

    @Override
    public @Nullable Path findPath(int startIndex, int endIndex, @Nullable Node finalNode) {
        this.ensurePathNodes();
        for (int i = 0; i < 24; i++) {
            Node node = this.pathNodes[i];
            node.closed = false;
            node.f = 0.0F;
            node.g = 0.0F;
            node.h = 0.0F;
            node.cameFrom = null;
            node.heapIdx = -1;
        }
        Node from = this.pathNodes[startIndex];
        Node to = this.pathNodes[endIndex];
        from.g = 0.0F;
        from.h = from.distanceTo(to);
        from.f = from.h;
        this.openSet.clear();
        this.openSet.insert(from);
        Node closest = from;
        int minimumNodeIndex = this.getDragonFight() == null || this.getDragonFight().aliveCrystals() == 0 ? 12 : 0;

        while (!this.openSet.isEmpty()) {
            Node openNode = this.openSet.pop();
            if (openNode.equals(to)) {
                if (finalNode != null) {
                    finalNode.cameFrom = to;
                    to = finalNode;
                }
                return this.reconstructPath(from, to);
            }
            if (openNode.distanceTo(to) < closest.distanceTo(to)) {
                closest = openNode;
            }
            openNode.closed = true;
            int xIndex = 0;
            for (int i = 0; i < 24; i++) {
                if (this.pathNodes[i] == openNode) {
                    xIndex = i;
                    break;
                }
            }
            for (int ix = minimumNodeIndex; ix < 24; ix++) {
                if ((ADJACENCY[xIndex] & 1 << ix) > 0) {
                    Node adjacentNode = this.pathNodes[ix];
                    if (!adjacentNode.closed) {
                        float tentativeGScore = openNode.g + openNode.distanceTo(adjacentNode);
                        if (!adjacentNode.inOpenSet() || tentativeGScore < adjacentNode.g) {
                            adjacentNode.cameFrom = openNode;
                            adjacentNode.g = tentativeGScore;
                            adjacentNode.h = adjacentNode.distanceTo(to);
                            if (adjacentNode.inOpenSet()) {
                                this.openSet.changeCost(adjacentNode, adjacentNode.g + adjacentNode.h);
                            } else {
                                adjacentNode.f = adjacentNode.g + adjacentNode.h;
                                this.openSet.insert(adjacentNode);
                            }
                        }
                    }
                }
            }
        }

        if (closest == from) {
            return null;
        }
        if (finalNode != null) {
            finalNode.cameFrom = closest;
            closest = finalNode;
        }
        return this.reconstructPath(from, closest);
    }

    private Path reconstructPath(Node from, Node to) {
        List<Node> nodes = new ArrayList<>();
        Node node = to;
        nodes.add(0, to);
        while (node.cameFrom != null) {
            node = node.cameFrom;
            nodes.add(0, node);
        }
        return new Path(nodes, new BlockPos(to.x, to.y, to.z), true);
    }

    /**
     * Builds the Ender Dragon's 24-node flight ring around this wight's own origin rather than the
     * world origin, so it circles its own ground in the Withered Heath instead of flying across the map to 0, 0.
     */
    private void ensurePathNodes() {
        BlockPos origin = this.getFightOrigin();
        if (origin.equals(this.pathOrigin) && this.pathNodes[0] != null) return;
        this.pathOrigin = origin;
        int baseX = origin.getX();
        int baseZ = origin.getZ();
        for (int i = 0; i < 24; i++) {
            int yAdjustment = 5;
            int nodeX;
            int nodeZ;
            if (i < 12) {
                nodeX = Mth.floor(60.0F * Mth.cos(2.0F * ((float) -Math.PI + (float) (Math.PI / 12) * i)));
                nodeZ = Mth.floor(60.0F * Mth.sin(2.0F * ((float) -Math.PI + (float) (Math.PI / 12) * i)));
            } else if (i < 20) {
                int multiplier = i - 12;
                nodeX = Mth.floor(40.0F * Mth.cos(2.0F * ((float) -Math.PI + (float) (Math.PI / 8) * multiplier)));
                nodeZ = Mth.floor(40.0F * Mth.sin(2.0F * ((float) -Math.PI + (float) (Math.PI / 8) * multiplier)));
                yAdjustment += 10;
            } else {
                int multiplier = i - 20;
                nodeX = Mth.floor(20.0F * Mth.cos(2.0F * ((float) -Math.PI + (float) (Math.PI / 4) * multiplier)));
                nodeZ = Mth.floor(20.0F * Mth.sin(2.0F * ((float) -Math.PI + (float) (Math.PI / 4) * multiplier)));
            }
            int nodeY = Math.max(origin.getY() + 10,
                    this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            new BlockPos(baseX + nodeX, 0, baseZ + nodeZ)).getY() + yAdjustment);
            this.pathNodes[i] = new Node(baseX + nodeX, nodeY, baseZ + nodeZ);
        }
    }
}
