package com.playerhearts.render;

import net.minecraft.resources.Identifier;

public enum HeartStyle {
	NORMAL("hud/heart/full", "hud/heart/half"),
	POISONED("hud/heart/poisoned_full", "hud/heart/poisoned_half"),
	WITHERED("hud/heart/withered_full", "hud/heart/withered_half"),
	FROZEN("hud/heart/frozen_full", "hud/heart/frozen_half");

	public static final Identifier CONTAINER = Identifier.withDefaultNamespace("hud/heart/container");
	public static final Identifier ABSORBING_FULL = Identifier.withDefaultNamespace("hud/heart/absorbing_full");
	public static final Identifier ABSORBING_HALF = Identifier.withDefaultNamespace("hud/heart/absorbing_half");

	private final Identifier fullSprite;
	private final Identifier halfSprite;

	HeartStyle(String fullPath, String halfPath) {
		this.fullSprite = Identifier.withDefaultNamespace(fullPath);
		this.halfSprite = Identifier.withDefaultNamespace(halfPath);
	}

	public Identifier fullSprite() {
		return fullSprite;
	}

	public Identifier halfSprite() {
		return halfSprite;
	}
}
