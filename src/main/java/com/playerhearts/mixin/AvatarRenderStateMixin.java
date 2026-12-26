package com.playerhearts.mixin;

import com.playerhearts.render.HeartRenderStateExt;
import com.playerhearts.render.HeartStyle;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public abstract class AvatarRenderStateMixin implements HeartRenderStateExt {
	@Unique
	private boolean playerhearts$shouldRender;
	@Unique
	private float playerhearts$health;
	@Unique
	private float playerhearts$maxHealth;
	@Unique
	private float playerhearts$absorption;
	@Unique
	private HeartStyle playerhearts$style = HeartStyle.NORMAL;
	@Unique
	private Vec3 playerhearts$anchor;

	@Override
	public boolean playerhearts$shouldRender() {
		return playerhearts$shouldRender;
	}

	@Override
	public void playerhearts$setShouldRender(boolean shouldRender) {
		this.playerhearts$shouldRender = shouldRender;
	}

	@Override
	public float playerhearts$getHealth() {
		return playerhearts$health;
	}

	@Override
	public void playerhearts$setHealth(float health) {
		this.playerhearts$health = health;
	}

	@Override
	public float playerhearts$getMaxHealth() {
		return playerhearts$maxHealth;
	}

	@Override
	public void playerhearts$setMaxHealth(float maxHealth) {
		this.playerhearts$maxHealth = maxHealth;
	}

	@Override
	public float playerhearts$getAbsorption() {
		return playerhearts$absorption;
	}

	@Override
	public void playerhearts$setAbsorption(float absorption) {
		this.playerhearts$absorption = absorption;
	}

	@Override
	public HeartStyle playerhearts$getStyle() {
		return playerhearts$style;
	}

	@Override
	public void playerhearts$setStyle(HeartStyle style) {
		this.playerhearts$style = style;
	}

	@Override
	public Vec3 playerhearts$getAnchor() {
		return playerhearts$anchor;
	}

	@Override
	public void playerhearts$setAnchor(Vec3 anchor) {
		this.playerhearts$anchor = anchor;
	}
}
