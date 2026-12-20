package net.uku3lig.betterhurtcam.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.uku3lig.betterhurtcam.BetterHurtCam;
import net.uku3lig.betterhurtcam.HurtCamType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
	@Inject(method = "handleEntityVelocity", at = @At("TAIL"))
	private void betterhurtcam$setHurtDirection(EntityVelocityS2CPacket packet, CallbackInfo ci) {
		if (!BetterHurtCam.isEnabled() || BetterHurtCam.getType() != HurtCamType.YAW_BASED) {
			return;
		}
		LocalClientPlayerEntity player = Minecraft.getInstance().player;
		if (player == null || packet.getId() != player.getNetworkId() || player.damagedTimer == 0) {
			return;
		}
		if (player.damagedSwingDir != 0.0F) {
			return;
		}

		double pushX = packet.getVelocityX() / 8000.0D;
		double pushZ = packet.getVelocityZ() / 8000.0D;
		if (pushX * pushX + pushZ * pushZ > 0.2D * 0.2D) {
			player.damagedSwingDir = (float) (Math.toDegrees(Math.atan2(-pushZ, -pushX)) - player.yaw);
		}
	}
}
