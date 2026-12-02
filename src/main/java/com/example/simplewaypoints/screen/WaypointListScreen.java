package com.example.simplewaypoints.screen;

import com.example.simplewaypoints.Waypoint;
import com.example.simplewaypoints.WaypointManager;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class WaypointListScreen extends Screen {
	private static final int ROWS = 5;
	private static final int ROW_H = 28;
	private int page = 0;

	public WaypointListScreen() {
		super(Component.translatable("simplewaypoints.screen.list"));
	}

	private void label(Component c, int x, int y) {
		StringWidget w = new StringWidget(c, font);
		w.setPosition(x, y);
		addRenderableWidget(w);
	}

	@Override
	protected void init() {
		List<Waypoint> list = WaypointManager.all();
		int pages = Math.max(1, (list.size() + ROWS - 1) / ROWS);
		page = Math.min(page, pages - 1);
		int cx = width / 2;
		int top = 36;

		label(title, cx - font.width(title) / 2, 14);

		if (list.isEmpty()) {
			Component empty = Component.translatable("simplewaypoints.empty").withColor(0xAAAAAA);
			label(empty, cx - font.width(empty) / 2, 60);
		}

		for (int row = 0; row < ROWS; row++) {
			int idx = page * ROWS + row;
			if (idx >= list.size()) break;
			Waypoint wp = list.get(idx);
			int y = top + row * ROW_H;

			Component nameLine = Component.literal("\u25A0 ").withColor(wp.color)
					.append(Component.literal(wp.name).withColor(0xFFFFFF));
			label(nameLine, cx - 160, y + 5);
			label(Component.literal(wp.x + "  " + wp.y + "  " + wp.z).withColor(0xAAAAAA), cx - 148, y + 16);

			addRenderableWidget(Button.builder(
					Component.translatable(wp.visible ? "simplewaypoints.on" : "simplewaypoints.off"),
					b -> {
						wp.visible = !wp.visible;
						WaypointManager.save();
						rebuildWidgets();
					}).bounds(cx + 20, y + 4, 34, 20).build());

			addRenderableWidget(Button.builder(Component.translatable("simplewaypoints.edit"),
					b -> minecraft.gui.setScreen(new WaypointEditScreen(this, wp)))
					.bounds(cx + 58, y + 4, 50, 20).build());

			addRenderableWidget(Button.builder(Component.translatable("simplewaypoints.delete"), b -> {
				list.remove(wp);
				WaypointManager.save();
				rebuildWidgets();
			}).bounds(cx + 112, y + 4, 22, 20).build());
		}

		int by = top + ROWS * ROW_H + 8;
		addRenderableWidget(Button.builder(Component.literal("<"), b -> {
			page = Math.max(0, page - 1);
			rebuildWidgets();
		}).bounds(cx - 160, by, 24, 20).build());
		addRenderableWidget(Button.builder(Component.literal(">"), b -> {
			page = Math.min(pages - 1, page + 1);
			rebuildWidgets();
		}).bounds(cx + 136, by, 24, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("simplewaypoints.add"),
				b -> minecraft.gui.setScreen(new WaypointEditScreen(this, null)))
				.bounds(cx - 100, by, 200, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("simplewaypoints.done"),
				b -> onClose()).bounds(cx - 100, by + 24, 200, 20).build());
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(null);
	}
}
