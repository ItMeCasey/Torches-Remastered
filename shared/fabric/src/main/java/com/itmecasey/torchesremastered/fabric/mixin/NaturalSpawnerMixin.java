package com.itmecasey.torchesremastered.fabric.mixin;

import com.itmecasey.torchesremastered.platform.VersionBridge;
import com.itmecasey.torchesremastered.world.TorchWorldTracker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.NaturalSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.class)
public final class NaturalSpawnerMixin {

    @Inject(method = "isValidPositionForMob", at = @At("HEAD"), cancellable = true)
    private static void torchesremastered$blockNaturalSpawn(
        ServerLevel level,
        Mob mob,
        double distanceSqr,
        CallbackInfoReturnable<Boolean> cir
    ) {
        String entityId = VersionBridge.Holder.get().getEntityTypeId(mob.getType());
        if (TorchWorldTracker.shouldBlockNaturalSpawn(
            level,
            mob.getType().getCategory(),
            entityId,
            mob.getX(),
            mob.getY(),
            mob.getZ()
        )) {
            cir.setReturnValue(false);
        }
    }
}
