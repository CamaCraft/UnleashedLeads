package net.camacraft.unleashedlead.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.camacraft.unleashedlead.UlBlocks;
import net.camacraft.unleashedlead.block.LeadCleatBlock;
import net.minecraft.core.SectionPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A lead's knot on a lead cleat: it holds there as on a fence ({@code survives}), and it sits on the
 * cleat's horn rather than halfway up a fence post that isn't there ({@code LeadCleatBlock.knotPosition}:
 * inside the cleat's cell, so a client reading the knot's block from its position finds the cleat).
 *
 * <p>The block under the knot is read only from a chunk that is already there ({@code getChunkNow}).
 * {@code Level.isLoaded} also says yes to a chunk that is still being loaded, and {@code getBlockState}
 * then waits for it on the server thread: a knot made while its own chunk loads (a structure or schematic
 * placed from a chunk-load callback) waited for the chunk that was waiting for it, until the watchdog
 * stopped the server. A knot whose chunk is not there yet is looked at once more on the next tick.
 */
@Mixin(LeashFenceKnotEntity.class)
public abstract class LeashKnotMixin extends HangingEntity {
    protected LeashKnotMixin(EntityType<? extends HangingEntity> type, Level level) {
        super(type, level);
    }

    @WrapOperation(method = "survives",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean unleashedlead$holdsOnCleats(BlockState state, TagKey<Block> tag, Operation<Boolean> original) {
        return original.call(state, tag) || UlBlocks.isAnchor(state);
    }

    @Unique
    private boolean unleashedlead$hornRetried;

    @Inject(method = "recalculateBoundingBox", at = @At("TAIL"))
    private void unleashedlead$sitOnTheHorn(CallbackInfo ci) {
        Level level = level();
        if (level == null || pos == null) return;
        LevelChunk chunk = level.getChunkSource().getChunkNow(
                SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        if (chunk == null) {
            if (!unleashedlead$hornRetried && level instanceof ServerLevel serverLevel) {
                unleashedlead$hornRetried = true;
                MinecraftServer server = serverLevel.getServer();
                // tell, not execute: on the server thread execute would run it here and now
                server.tell(new TickTask(server.getTickCount(), () -> {
                    if (!isRemoved()) recalculateBoundingBox();
                }));
            }
            return;
        }
        Vec3 at = LeadCleatBlock.knotPosition(pos, chunk.getBlockState(pos));
        if (at == null) return;
        // the knot's box rests on the horn (floor), hangs under it (ceiling) or sits level with it (wall)
        double halfWidth = getType().getWidth() / 2.0, height = getType().getHeight();
        double x = at.x, y = at.y, z = at.z;
        setPosRaw(x, y, z);
        setBoundingBox(new AABB(x - halfWidth, y, z - halfWidth, x + halfWidth, y + height, z + halfWidth));
    }
}
