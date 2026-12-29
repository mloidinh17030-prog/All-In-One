package com.example.cleanbright.mixin;

import com.example.cleanbright.CleanBrightClient;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightmapTextureManager.class)
public abstract class LightmapTextureManagerMixin {
    /**
     * The lightmap shader blends toward a brighter curve by this factor (vanilla: 0 to 1).
     * The darkest texel needs about 11.4 to reach full white, so 16 leaves some margin.
     */
    private static final double FULLBRIGHT_GAMMA = 16.0D;

    @Shadow @Final private MinecraftClient client;

    /** Only changes the value the lightmap reads. options.txt is never touched. */
    @WrapOperation(
            method = "update",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;"))
    private Object cleanbright$overrideGamma(SimpleOption<?> option, Operation<Object> original) {
        if (CleanBrightClient.isEnabled()
                && option == this.client.options.getGamma()
                // Leave the Darkness effect (Warden, shriekers) working as in vanilla.
                && (this.client.player == null || !this.client.player.hasStatusEffect(StatusEffects.DARKNESS))) {
            return FULLBRIGHT_GAMMA;
        }
        return original.call(option);
    }
}
