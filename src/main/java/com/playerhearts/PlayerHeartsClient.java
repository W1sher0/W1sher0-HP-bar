package com.playerhearts;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.playerhearts.config.PlayerHeartsConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;

public class PlayerHeartsClient implements ClientModInitializer {
	public static final String MOD_ID = "playerhearts";

	private static final KeyMapping.Category KEY_CATEGORY =
			KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

	private static KeyMapping toggleKey;

	@Override
	public void onInitializeClient() {
		PlayerHeartsConfig.load();

		toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.playerhearts.toggle",
				InputConstants.Type.KEYSYM,
				InputConstants.KEY_K,
				KEY_CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleKey.consumeClick()) {
				PlayerHeartsConfig config = PlayerHeartsConfig.get();
				config.enabled = !config.enabled;
				PlayerHeartsConfig.save();
				if (client.player != null) {
					String key = config.enabled ? "message.playerhearts.enabled" : "message.playerhearts.disabled";
					client.player.displayClientMessage(Component.translatable(key), true);
				}
			}
		});

		registerCommands();
	}

	private static void registerCommands() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
				dispatcher.register(ClientCommandManager.literal("playerhearts")
						.then(ClientCommandManager.literal("toggle").executes(ctx -> {
							PlayerHeartsConfig config = PlayerHeartsConfig.get();
							config.enabled = !config.enabled;
							PlayerHeartsConfig.save();
							String key = config.enabled ? "message.playerhearts.enabled" : "message.playerhearts.disabled";
							ctx.getSource().sendFeedback(Component.translatable(key));
							return 1;
						}))
						.then(ClientCommandManager.literal("reload").executes(ctx -> {
							PlayerHeartsConfig.load();
							ctx.getSource().sendFeedback(Component.translatable("message.playerhearts.reloaded"));
							return 1;
						}))
						.then(ClientCommandManager.literal("status").executes(ctx -> {
							PlayerHeartsConfig c = PlayerHeartsConfig.get();
							ctx.getSource().sendFeedback(Component.translatable(
									"message.playerhearts.status",
									c.enabled,
									c.showSelf,
									c.showWhenSneaking,
									c.showEmptyHearts,
									c.showAbsorption,
									c.seeThrough,
									c.fullBright,
									String.format("%.1f", c.maxDistance),
									String.format("%.2f", c.scale),
									String.format("%.2f", c.yOffset),
									c.heartsPerRow
							));
							return 1;
						}))
						.then(ClientCommandManager.literal("set")
								.then(boolSetting("enabled", v -> PlayerHeartsConfig.get().enabled = v))
								.then(boolSetting("showSelf", v -> PlayerHeartsConfig.get().showSelf = v))
								.then(boolSetting("showWhenSneaking", v -> PlayerHeartsConfig.get().showWhenSneaking = v))
								.then(boolSetting("showEmptyHearts", v -> PlayerHeartsConfig.get().showEmptyHearts = v))
								.then(boolSetting("showAbsorption", v -> PlayerHeartsConfig.get().showAbsorption = v))
								.then(boolSetting("seeThrough", v -> PlayerHeartsConfig.get().seeThrough = v))
								.then(boolSetting("fullBright", v -> PlayerHeartsConfig.get().fullBright = v))
								.then(ClientCommandManager.literal("maxDistance")
										.then(ClientCommandManager.argument("value", DoubleArgumentType.doubleArg(4.0, 128.0))
												.executes(ctx -> {
													double value = DoubleArgumentType.getDouble(ctx, "value");
													PlayerHeartsConfig.get().maxDistance = value;
													PlayerHeartsConfig.save();
													ctx.getSource().sendFeedback(Component.translatable("message.playerhearts.updated", "maxDistance", value));
													return 1;
												})))
								.then(ClientCommandManager.literal("scale")
										.then(ClientCommandManager.argument("value", FloatArgumentType.floatArg(0.25f, 3.0f))
												.executes(ctx -> {
													float value = FloatArgumentType.getFloat(ctx, "value");
													PlayerHeartsConfig.get().scale = value;
													PlayerHeartsConfig.save();
													ctx.getSource().sendFeedback(Component.translatable("message.playerhearts.updated", "scale", value));
													return 1;
												})))
								.then(ClientCommandManager.literal("yOffset")
										.then(ClientCommandManager.argument("value", FloatArgumentType.floatArg(-1.0f, 2.5f))
												.executes(ctx -> {
													float value = FloatArgumentType.getFloat(ctx, "value");
													PlayerHeartsConfig.get().yOffset = value;
													PlayerHeartsConfig.save();
													ctx.getSource().sendFeedback(Component.translatable("message.playerhearts.updated", "yOffset", value));
													return 1;
												})))
								.then(ClientCommandManager.literal("heartsPerRow")
										.then(ClientCommandManager.argument("value", IntegerArgumentType.integer(5, 20))
												.executes(ctx -> {
													int value = IntegerArgumentType.getInteger(ctx, "value");
													PlayerHeartsConfig.get().heartsPerRow = value;
													PlayerHeartsConfig.save();
													ctx.getSource().sendFeedback(Component.translatable("message.playerhearts.updated", "heartsPerRow", value));
													return 1;
												})))
						)
				)
		);
	}

	private static com.mojang.brigadier.builder.LiteralArgumentBuilder<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource> boolSetting(
			String name,
			Consumer<Boolean> setter
	) {
		return ClientCommandManager.literal(name)
				.then(ClientCommandManager.argument("value", BoolArgumentType.bool())
						.executes(ctx -> {
							boolean value = BoolArgumentType.getBool(ctx, "value");
							setter.accept(value);
							PlayerHeartsConfig.save();
							ctx.getSource().sendFeedback(Component.translatable("message.playerhearts.updated", name, value));
							return 1;
						}));
	}
}
