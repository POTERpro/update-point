package com.example.simplewaypoints;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.Iterator;

public final class WaypointCommands {
	private WaypointCommands() {}

	public static void register() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
				dispatcher.register(ClientCommands.literal("wp")
						.then(ClientCommands.literal("add")
								.then(ClientCommands.argument("name", StringArgumentType.string())
										.executes(c -> addHere(c, StringArgumentType.getString(c, "name")))
										.then(ClientCommands.argument("x", IntegerArgumentType.integer())
												.then(ClientCommands.argument("y", IntegerArgumentType.integer())
														.then(ClientCommands.argument("z", IntegerArgumentType.integer())
																.executes(c -> addAt(c,
																		StringArgumentType.getString(c, "name"),
																		IntegerArgumentType.getInteger(c, "x"),
																		IntegerArgumentType.getInteger(c, "y"),
																		IntegerArgumentType.getInteger(c, "z"))))))))
						.then(ClientCommands.literal("remove")
								.then(ClientCommands.argument("name", StringArgumentType.string())
										.executes(c -> remove(c, StringArgumentType.getString(c, "name")))))
						.then(ClientCommands.literal("list").executes(WaypointCommands::list))));
	}

	private static int addHere(CommandContext<FabricClientCommandSource> c, String name) {
		var p = Minecraft.getInstance().player;
		if (p == null) return 0;
		return addAt(c, name, (int) Math.floor(p.getX()), (int) Math.floor(p.getY()), (int) Math.floor(p.getZ()));
	}

	private static int addAt(CommandContext<FabricClientCommandSource> c, String name, int x, int y, int z) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return 0;
		Waypoint wp = new Waypoint();
		wp.name = name;
		wp.x = x;
		wp.y = y;
		wp.z = z;
		wp.color = WaypointManager.nextColor();
		wp.dimension = mc.level.dimension().toString();
		WaypointManager.all().add(wp);
		WaypointManager.save();
		c.getSource().sendFeedback(Component.translatable("simplewaypoints.cmd.added", name, x, y, z));
		return 1;
	}

	private static int remove(CommandContext<FabricClientCommandSource> c, String name) {
		Iterator<Waypoint> it = WaypointManager.all().iterator();
		while (it.hasNext()) {
			Waypoint wp = it.next();
			if (wp.name.equalsIgnoreCase(name)) {
				it.remove();
				WaypointManager.save();
				c.getSource().sendFeedback(Component.translatable("simplewaypoints.cmd.removed", wp.name));
				return 1;
			}
		}
		c.getSource().sendFeedback(Component.translatable("simplewaypoints.cmd.notfound", name));
		return 0;
	}

	private static int list(CommandContext<FabricClientCommandSource> c) {
		if (WaypointManager.all().isEmpty()) {
			c.getSource().sendFeedback(Component.translatable("simplewaypoints.empty"));
			return 1;
		}
		for (Waypoint wp : WaypointManager.all()) {
			c.getSource().sendFeedback(Component.literal("\u25A0 ").withColor(wp.color)
					.append(Component.literal(wp.name + "  " + wp.x + " " + wp.y + " " + wp.z)));
		}
		return 1;
	}
}
