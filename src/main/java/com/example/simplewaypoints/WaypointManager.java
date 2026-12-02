package com.example.simplewaypoints;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class WaypointManager {
	private static final Logger LOGGER = LoggerFactory.getLogger("simplewaypoints");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final List<Waypoint> LIST = new ArrayList<>();

	public static final int[] PALETTE = {
			0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x00AA00, 0x55FFFF, 0x00AAAA, 0x5555FF,
			0xAA00AA, 0xFF55FF, 0xFFFFFF, 0x8B4513
	};

	private WaypointManager() {}

	/** Следующий цвет из палитры (по кругу) для автоматически созданных меток. */
	public static int nextColor() {
		return PALETTE[LIST.size() % PALETTE.length];
	}

	/** Добавляет метку в текущей позиции игрока. */
	public static void addAtPlayer(net.minecraft.client.Minecraft mc, String name, int color, boolean death) {
		var p = mc.player;
		if (p == null || mc.level == null) return;
		String dim = mc.level.dimension().toString();
		if (death) {
			LIST.removeIf(w -> w.death);
		}
		Waypoint wp = new Waypoint();
		wp.name = name;
		wp.x = (int) Math.floor(p.getX());
		wp.y = (int) Math.floor(p.getY());
		wp.z = (int) Math.floor(p.getZ());
		wp.color = color;
		wp.dimension = dim;
		wp.death = death;
		LIST.add(wp);
		save();
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("simplewaypoints.json");
	}

	public static List<Waypoint> all() {
		return LIST;
	}

	public static void load() {
		Path f = file();
		if (!Files.exists(f)) return;
		try (Reader r = Files.newBufferedReader(f)) {
			List<Waypoint> l = GSON.fromJson(r, new TypeToken<List<Waypoint>>() {}.getType());
			LIST.clear();
			if (l != null) LIST.addAll(l);
		} catch (Exception e) {
			LOGGER.error("Failed to load waypoints", e);
		}
	}

	public static void save() {
		try (Writer w = Files.newBufferedWriter(file())) {
			GSON.toJson(LIST, w);
		} catch (Exception e) {
			LOGGER.error("Failed to save waypoints", e);
		}
	}
}
