package com.playerhearts.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PlayerHeartsConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("playerhearts");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("playerhearts.json");

	private static PlayerHeartsConfig instance = new PlayerHeartsConfig();

	public boolean enabled = true;
	public boolean showSelf = false;
	public boolean showWhenSneaking = true;
	public boolean showEmptyHearts = true;
	public boolean showAbsorption = true;
	public boolean seeThrough = false;
	public boolean fullBright = true;
	public double maxDistance = 48.0;
	public float scale = 0.75f;
	public float yOffset = 0.08f;
	public int heartsPerRow = 10;

	public static PlayerHeartsConfig get() {
		return instance;
	}

	public static void load() {
		if (!Files.exists(CONFIG_PATH)) {
			instance = new PlayerHeartsConfig();
			save();
			return;
		}
		try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
			PlayerHeartsConfig loaded = GSON.fromJson(reader, PlayerHeartsConfig.class);
			instance = loaded != null ? loaded : new PlayerHeartsConfig();
			instance.sanitize();
		} catch (IOException | JsonParseException e) {
			LOGGER.warn("Failed to load playerhearts.json, resetting to defaults", e);
			instance = new PlayerHeartsConfig();
			save();
		}
	}

	public static void save() {
		instance.sanitize();
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			LOGGER.warn("Failed to save playerhearts.json", e);
		}
	}

	public void sanitize() {
		if (!Double.isFinite(maxDistance)) {
			maxDistance = 48.0;
		}
		maxDistance = Math.clamp(maxDistance, 4.0, 128.0);

		if (!Float.isFinite(scale)) {
			scale = 0.75f;
		}
		scale = Math.clamp(scale, 0.25f, 3.0f);

		if (!Float.isFinite(yOffset)) {
			yOffset = 0.08f;
		}
		yOffset = Math.clamp(yOffset, -1.0f, 2.5f);

		heartsPerRow = Math.clamp(heartsPerRow, 5, 20);
	}
}
