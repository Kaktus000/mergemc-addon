package dev.xneednoname.mergemcaddon.modules;
import baritone.api.Settings;
import baritone.api.schematic.FillSchematic;
import baritone.api.schematic.ISchematic;
import baritone.api.utils.BlockOptionalMeta;
import dev.xneednoname.mergemcaddon.Addon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.systems.modules.Module;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ChunkMiner extends Module {
    public ChunkMiner() {
        super(Addon.CATEGORY, "chunkminer", "A Module to Mine out a Chunk using Baritone.");
    }

    public BlockPos bottomLeft;
    public BlockPos topRight;
    private boolean doingwater = false;
    @Override
    public void onActivate() {
        Settings settings = BaritoneAPI.getSettings();
        settings.buildInLayers.value = true;
        settings.layerOrder.value = true;
        settings.layerHeight.value = 1;
        settings.walkWhileBreaking.value = true;
        settings.blockReachDistance.value = 2.5F;
        settings.breakFromAbove.value = true;
        settings.blockBreakAdditionalPenalty.value = (double) 0;
        BaritoneAPI.getProvider()
            .getPrimaryBaritone()
            .getPathingBehavior()
            .cancelEverything();
        assert mc.player != null;
        BlockPos playerPos = mc.player.getOnPos();
        ChunkPos chunkPos = new ChunkPos(
            SectionPos.blockToSectionCoord(playerPos.getX()),
            SectionPos.blockToSectionCoord(playerPos.getZ())
        );
        assert mc.level != null;
        bottomLeft = new BlockPos(chunkPos.getMinBlockX(), mc.level.getMinY(), chunkPos.getMaxBlockZ());
        topRight = new BlockPos(chunkPos.getMaxBlockX(), mc.level.getMaxY(), chunkPos.getMinBlockZ());
        IBaritone baritone = BaritoneAPI.getProvider().getPrimaryBaritone();
        baritone.getBuilderProcess().clearArea(bottomLeft, topRight);
    }

    @Override
    public void onDeactivate() {
        mc.options.keyAttack.setDown(false);
        BaritoneAPI.getProvider()
            .getPrimaryBaritone()
            .getPathingBehavior()
            .cancelEverything();
    }
    public boolean hasLineOfSight(BlockPos targetPos) {
        assert mc.player != null;
        Vec3 eyePos = mc.player.getEyePosition();
        Vec3 targetCenter = Vec3.atCenterOf(targetPos);
        ClipContext context = new ClipContext(
            eyePos,
            targetCenter,
            ClipContext.Block.VISUAL,
            ClipContext.Fluid.NONE,
            mc.player
        );
        assert mc.level != null;
        BlockHitResult hit = mc.level.clip(context);
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(targetPos);
    }
    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.hitResult instanceof BlockHitResult blockHit && mc.hitResult.getType() == HitResult.Type.BLOCK) {
            assert mc.player != null;
            ChunkPos playerChunk = mc.player.chunkPosition();
            ChunkPos targetChunk = new ChunkPos(SectionPos.blockToSectionCoord(blockHit.getBlockPos().getX()),
                SectionPos.blockToSectionCoord(blockHit.getBlockPos().getZ()));
            boolean isSameChunk = playerChunk.equals(targetChunk);
            mc.options.keyAttack.setDown(isSameChunk);
        }
        //check for water
        assert mc.player != null;
        BlockPos feet = mc.player.blockPosition();
        int radius = (int) mc.player.blockInteractionRange();
        boolean waterhit = false;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z <= radius * radius) {
                    for (int y = 0; y <= 1; y++) {
                        BlockPos pos = feet.offset(x, y, z);
                        if (hasLineOfSight(pos)) {
                        assert mc.level != null;
                        if (mc.level.getFluidState(pos).isSource()) {
                            waterhit = true;
                            if (!doingwater) {
                                ISchematic fillSchematic = new FillSchematic(1, 1, 1, new BlockOptionalMeta(Blocks.DIRT));
                                BaritoneAPI.getProvider()
                                    .getPrimaryBaritone()
                                    .getPathingBehavior()
                                    .cancelEverything();
                                BaritoneAPI.getProvider().getPrimaryBaritone().getBuilderProcess().build("a", fillSchematic, pos);
                                doingwater = true;
                            }
                            break;
                        }
                        }
                    }
                }
            }
        }
        if (doingwater && !waterhit) {
            BaritoneAPI.getProvider().getPrimaryBaritone().getBuilderProcess().clearArea(bottomLeft, topRight);
            doingwater = false;
        }
    }
}
