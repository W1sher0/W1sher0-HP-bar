package com.playerhearts.render;

import net.minecraft.world.phys.Vec3;

public interface HeartRenderStateExt {
	boolean playerhearts$shouldRender();

	void playerhearts$setShouldRender(boolean shouldRender);

	float playerhearts$getHealth();

	void playerhearts$setHealth(float health);

	float playerhearts$getMaxHealth();

	void playerhearts$setMaxHealth(float maxHealth);

	float playerhearts$getAbsorption();

	void playerhearts$setAbsorption(float absorption);

	HeartStyle playerhearts$getStyle();

	void playerhearts$setStyle(HeartStyle style);

	Vec3 playerhearts$getAnchor();

	void playerhearts$setAnchor(Vec3 anchor);
}
