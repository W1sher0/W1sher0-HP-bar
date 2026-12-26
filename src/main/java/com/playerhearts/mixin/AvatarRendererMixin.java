package com.playerhearts.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.playerhearts.config.PlayerHeartsConfig;
import com.playerhearts.render.HeartBarRenderer;
import com.playerhearts.render.HeartRenderStateExt;
import com.playerhearts.render.HeartStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
	@Inject(
			method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
			at = @At("TAIL")
	)
	private void playerhearts$extractHearts(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
		HeartRenderStateExt ext = (HeartRenderStateExt) state;
		ext.playerhearts$setShouldRender(false);

		PlayerHeartsConfig config = PlayerHeartsConfig.get();
		if (!config.enabled || !Minecraft.renderNames()) {
			return;
		}
		if (!(avatar instanceof Player player)) {
			return;
		}

		Minecraft mc = Minecraft.getInstance();
		Player viewer = mc.player;
		if (viewer == null) {
			return;
		}
		if (player == viewer && !config.showSelf) {
			return;
		}
		if (player.isSpectator() || player.isDeadOrDying() || player.isInvisibleTo(viewer)) {
			return;
		}
		if (player.isDiscrete() && !config.showWhenSneaking) {
			return;
		}

		double maxDistSq = config.maxDistance * config.maxDistance;
		if (state.distanceToCameraSq > maxDistSq) {
			return;
		}

		float maxHealth = Math.clamp(player.getMaxHealth(), 0.0f, 1000.0f);
		float health = Math.clamp(player.getHealth(), 0.0f, 1000.0f);
		float absorption = Math.clamp(player.getAbsorptionAmount(), 0.0f, 1000.0f);
		if (maxHealth <= 0.0f && health <= 0.0f && absorption <= 0.0f) {
			return;
		}

		Vec3 anchor = state.nameTagAttachment;
		if (anchor == null) {
			anchor = avatar.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, avatar.getYRot(partialTick));
		}
		if (anchor == null) {
			anchor = new Vec3(0.0, state.boundingBoxHeight + 0.5, 0.0);
		}

		ext.playerhearts$setHealth(health);
		ext.playerhearts$setMaxHealth(maxHealth);
		ext.playerhearts$setAbsorption(absorption);
		ext.playerhearts$setStyle(playerhearts$resolveStyle(player));
		ext.playerhearts$setAnchor(anchor);
		ext.playerhearts$setShouldRender(true);
	}

	@Inject(
			method = "submitNameTag(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
			at = @At("TAIL")
	)
	private void playerhearts$submitHearts(
			AvatarRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			CameraRenderState cameraState,
			CallbackInfo ci
	) {
		HeartBarRenderer.submit(state, poseStack, collector, cameraState);
	}

	@Unique
	private static HeartStyle playerhearts$resolveStyle(Player player) {
		if (player.hasEffect(MobEffects.POISON)) {
			return HeartStyle.POISONED;
		}
		if (player.hasEffect(MobEffects.WITHER)) {
			return HeartStyle.WITHERED;
		}
		if (player.isFullyFrozen()) {
			return HeartStyle.FROZEN;
		}
		return HeartStyle.NORMAL;
	}
}
