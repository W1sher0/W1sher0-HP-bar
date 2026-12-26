package com.playerhearts.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.playerhearts.config.PlayerHeartsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class HeartBarRenderer {
	private static final float BASE_NAMETAG_SCALE = 0.025f;
	private static final float HEART_SIZE = 9.0f;
	private static final float HEART_STEP_X = 8.0f;
	private static final float HEART_STEP_Y = 9.0f;
	private static final float NAMETAG_HEIGHT = 10.5f;
	private static final float SCORE_TEXT_HEIGHT = 9.0f * 1.15f;
	private static final float EXTRA_EARS_OFFSET = 10.0f;
	private static final float NAMETAG_GAP = 2.0f;
	private static final float FOREGROUND_Z = 0.05f;
	private static final int MAX_RENDERED_HEALTH_HEARTS = 40;
	private static final int MAX_RENDERED_ABSORPTION_HEARTS = 20;
	private static final int SEE_THROUGH_ALPHA = 90;
	private static final int SNEAK_ALPHA = 180;

	private HeartBarRenderer() {
	}

	public static void submit(
			AvatarRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			CameraRenderState cameraState
	) {
		HeartRenderStateExt ext = (HeartRenderStateExt) state;
		if (!ext.playerhearts$shouldRender()) {
			return;
		}
		Vec3 anchor = ext.playerhearts$getAnchor();
		if (anchor == null) {
			return;
		}

		PlayerHeartsConfig config = PlayerHeartsConfig.get();
		int healthHalves = (int) Math.ceil(ext.playerhearts$getHealth());
		int maxHealthHalves = (int) Math.ceil(ext.playerhearts$getMaxHealth());
		int maxHealthSlots = Math.min(Math.max((maxHealthHalves + 1) / 2, (healthHalves + 1) / 2), MAX_RENDERED_HEALTH_HEARTS);
		int absorptionHalves = config.showAbsorption ? (int) Math.ceil(ext.playerhearts$getAbsorption()) : 0;
		int absorptionSlots = Math.min((absorptionHalves + 1) / 2, MAX_RENDERED_ABSORPTION_HEARTS);

		if (maxHealthSlots <= 0 && absorptionSlots <= 0) {
			return;
		}

		int heartsPerRow = Math.max(1, config.heartsPerRow);
		int healthRows = maxHealthSlots > 0 ? (maxHealthSlots + heartsPerRow - 1) / heartsPerRow : 0;
		int absorptionRows = absorptionSlots > 0 ? (absorptionSlots + heartsPerRow - 1) / heartsPerRow : 0;

		if (!config.showEmptyHearts && healthHalves <= 0 && absorptionSlots <= 0) {
			return;
		}

		TextureAtlas guiAtlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.GUI);
		TextureAtlasSprite containerSprite = guiAtlas.getSprite(HeartStyle.CONTAINER);
		HeartStyle style = ext.playerhearts$getStyle();
		TextureAtlasSprite fullSprite = guiAtlas.getSprite(style.fullSprite());
		TextureAtlasSprite halfSprite = guiAtlas.getSprite(style.halfSprite());
		TextureAtlasSprite absorbFullSprite = guiAtlas.getSprite(HeartStyle.ABSORBING_FULL);
		TextureAtlasSprite absorbHalfSprite = guiAtlas.getSprite(HeartStyle.ABSORBING_HALF);

		float heartScale = BASE_NAMETAG_SCALE * config.scale;
		float worldOffsetY = 0.5f + config.yOffset + (state.scoreText != null ? SCORE_TEXT_HEIGHT * BASE_NAMETAG_SCALE : 0.0f);
		float billboardOffsetY = computeBillboardOffsetPixels(state) * BASE_NAMETAG_SCALE;

		int light = config.fullBright ? LightTexture.FULL_BRIGHT : state.lightCoords;
		int normalAlpha = state.isDiscrete ? SNEAK_ALPHA : 255;

		poseStack.pushPose();
		poseStack.translate(anchor.x, anchor.y + worldOffsetY, anchor.z);
		poseStack.mulPose(cameraState.orientation);
		poseStack.translate(0.0f, billboardOffsetY, 0.0f);
		poseStack.scale(heartScale, -heartScale, heartScale);

		// Bottom of the lowest heart row sits just above the nametag/head anchor (negative Y is upward in billboard space).
		float bottomRowTopY = -(HEART_SIZE + NAMETAG_GAP);

		RenderType normalType = RenderTypes.text(guiAtlas.location());
		final int fHealthHalves = healthHalves;
		final int fMaxHealthSlots = maxHealthSlots;
		final int fAbsorptionHalves = absorptionHalves;
		final int fAbsorptionSlots = absorptionSlots;
		final int fHeartsPerRow = heartsPerRow;
		final int fHealthRows = healthRows;
		final boolean showEmpty = config.showEmptyHearts;

		if (config.seeThrough && !state.isDiscrete) {
			RenderType seeThroughType = RenderTypes.textSeeThrough(guiAtlas.location());
			collector.order(0).submitCustomGeometry(poseStack, seeThroughType, (pose, consumer) ->
					emitHeartBar(
							pose.pose(), consumer, light, SEE_THROUGH_ALPHA,
							bottomRowTopY, fHeartsPerRow, fHealthRows,
							fHealthHalves, fMaxHealthSlots, fAbsorptionHalves, fAbsorptionSlots, showEmpty,
							containerSprite, fullSprite, halfSprite, absorbFullSprite, absorbHalfSprite
					)
			);
			collector.order(1).submitCustomGeometry(poseStack, normalType, (pose, consumer) ->
					emitHeartBar(
							pose.pose(), consumer, light, normalAlpha,
							bottomRowTopY, fHeartsPerRow, fHealthRows,
							fHealthHalves, fMaxHealthSlots, fAbsorptionHalves, fAbsorptionSlots, showEmpty,
							containerSprite, fullSprite, halfSprite, absorbFullSprite, absorbHalfSprite
					)
			);
		} else {
			collector.order(0).submitCustomGeometry(poseStack, normalType, (pose, consumer) ->
					emitHeartBar(
							pose.pose(), consumer, light, normalAlpha,
							bottomRowTopY, fHeartsPerRow, fHealthRows,
							fHealthHalves, fMaxHealthSlots, fAbsorptionHalves, fAbsorptionSlots, showEmpty,
							containerSprite, fullSprite, halfSprite, absorbFullSprite, absorbHalfSprite
					)
			);
		}

		poseStack.popPose();
	}

	private static float computeBillboardOffsetPixels(AvatarRenderState state) {
		float offset = 0.0f;
		if (state.showExtraEars) {
			offset += EXTRA_EARS_OFFSET;
		}
		if (state.nameTag != null) {
			offset += NAMETAG_HEIGHT;
		}
		return offset;
	}

	private static void emitHeartBar(
			Matrix4f matrix,
			VertexConsumer consumer,
			int light,
			int alpha,
			float bottomRowTopY,
			int heartsPerRow,
			int healthRows,
			int healthHalves,
			int maxHealthSlots,
			int absorptionHalves,
			int absorptionSlots,
			boolean showEmpty,
			TextureAtlasSprite containerSprite,
			TextureAtlasSprite fullSprite,
			TextureAtlasSprite halfSprite,
			TextureAtlasSprite absorbFullSprite,
			TextureAtlasSprite absorbHalfSprite
	) {
		// Pass 1: emit all container backgrounds first so draw order is deterministic even without depth testing.
		for (int i = 0; i < maxHealthSlots; i++) {
			if (!showEmpty && healthHalves <= i * 2) {
				continue;
			}
			int row = i / heartsPerRow;
			int col = i % heartsPerRow;
			int rowCount = Math.min(heartsPerRow, maxHealthSlots - row * heartsPerRow);
			float x = getHeartX(col, rowCount);
			float y = bottomRowTopY - row * HEART_STEP_Y;
			emitQuad(matrix, consumer, x, y, 0.0f, containerSprite, light, alpha);
		}

		for (int j = 0; j < absorptionSlots; j++) {
			int row = healthRows + (j / heartsPerRow);
			int col = j % heartsPerRow;
			int rowCount = Math.min(heartsPerRow, absorptionSlots - (j / heartsPerRow) * heartsPerRow);
			float x = getHeartX(col, rowCount);
			float y = bottomRowTopY - row * HEART_STEP_Y;
			emitQuad(matrix, consumer, x, y, 0.0f, containerSprite, light, alpha);
		}

		// Pass 2: emit filled/half hearts and golden absorption hearts slightly closer along +Z (toward the camera).
		for (int i = 0; i < maxHealthSlots; i++) {
			int heartValue = healthHalves - i * 2;
			if (heartValue <= 0) {
				continue;
			}
			TextureAtlasSprite sprite = heartValue >= 2 ? fullSprite : halfSprite;
			int row = i / heartsPerRow;
			int col = i % heartsPerRow;
			int rowCount = Math.min(heartsPerRow, maxHealthSlots - row * heartsPerRow);
			float x = getHeartX(col, rowCount);
			float y = bottomRowTopY - row * HEART_STEP_Y;
			emitQuad(matrix, consumer, x, y, FOREGROUND_Z, sprite, light, alpha);
		}

		for (int j = 0; j < absorptionSlots; j++) {
			int absorbValue = absorptionHalves - j * 2;
			if (absorbValue <= 0) {
				continue;
			}
			TextureAtlasSprite sprite = absorbValue >= 2 ? absorbFullSprite : absorbHalfSprite;
			int row = healthRows + (j / heartsPerRow);
			int col = j % heartsPerRow;
			int rowCount = Math.min(heartsPerRow, absorptionSlots - (j / heartsPerRow) * heartsPerRow);
			float x = getHeartX(col, rowCount);
			float y = bottomRowTopY - row * HEART_STEP_Y;
			emitQuad(matrix, consumer, x, y, FOREGROUND_Z, sprite, light, alpha);
		}
	}

	private static float getHeartX(int col, int rowCount) {
		float rowWidth = (rowCount - 1) * HEART_STEP_X + HEART_SIZE;
		return -rowWidth * 0.5f + col * HEART_STEP_X;
	}

	private static void emitQuad(
			Matrix4f matrix,
			VertexConsumer consumer,
			float x,
			float y,
			float z,
			TextureAtlasSprite sprite,
			int light,
			int alpha
	) {
		float x1 = x + HEART_SIZE;
		float y1 = y + HEART_SIZE;
		float u0 = sprite.getU0();
		float u1 = sprite.getU1();
		float v0 = sprite.getV0();
		float v1 = sprite.getV1();
		int color = (alpha << 24) | 0x00FFFFFF;

		// Winding matches BakedSheetGlyph so backface culling keeps hearts visible from the camera side.
		consumer.addVertex(matrix, x, y, z).setColor(color).setUv(u0, v0).setLight(light);
		consumer.addVertex(matrix, x, y1, z).setColor(color).setUv(u0, v1).setLight(light);
		consumer.addVertex(matrix, x1, y1, z).setColor(color).setUv(u1, v1).setLight(light);
		consumer.addVertex(matrix, x1, y, z).setColor(color).setUv(u1, v0).setLight(light);
	}
}
