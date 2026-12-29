package dev.xneednoname.mergemcaddon.modules;
import baritone.api.Settings;
import dev.xneednoname.mergemcaddon.Addon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BlockPosSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class ChunkMiner extends Module {
    public ChunkMiner() {
        super(Addon.CATEGORY, "chunkminer", "A Module to Mine out a Chunk using Baritone.");
    }
    @Override
    public void onActivate() {
        Settings settings = BaritoneAPI.getSettings();
        settings.buildInLayers.value = true;
        settings.layerOrder.value = true;
        settings.layerHeight.value = 1;
        settings.breakFromAbove.value = true;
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
        BlockPos bottomLeft = new BlockPos(chunkPos.getMinBlockX(), mc.level.getMinY(), chunkPos.getMaxBlockZ());
        BlockPos topRight = new BlockPos(chunkPos.getMaxBlockX(), mc.level.getMaxY(), chunkPos.getMinBlockZ());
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
    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.hitResult instanceof BlockHitResult blockHit && mc.hitResult.getType() == HitResult.Type.BLOCK) {
            ChunkPos playerChunk = mc.player.chunkPosition();
            ChunkPos targetChunk = new ChunkPos(SectionPos.blockToSectionCoord(blockHit.getBlockPos().getX()),
                SectionPos.blockToSectionCoord(blockHit.getBlockPos().getZ()));
            boolean isSameChunk = playerChunk.equals(targetChunk);
            mc.options.keyAttack.setDown(!isSameChunk);
        }
    }
}
