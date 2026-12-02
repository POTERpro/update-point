package com.example.simplewaypoints.screen;

import com.example.simplewaypoints.Waypoint;
import com.example.simplewaypoints.WaypointManager;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class WaypointEditScreen extends Screen {
	private static final int[] PALETTE = {
			0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x00AA00, 0x55FFFF, 0x00AAAA, 0x5555FF,
			0x0000AA, 0xAA00AA, 0xFF55FF, 0xFFFFFF, 0xAAAAAA, 0x555555, 0xAA0000, 0x8B4513
	};

	private final Screen parent;
	private final Waypoint existing;
	private EditBox nameBox, xBox, yBox, zBox, hexBox;
	private StringWidget preview;
	private int color;
	private final String initName;
	private final int ix, iy, iz;

	public WaypointEditScreen(Screen parent, Waypoint wp) {
		super(Component.translatable("simplewaypoints.screen.edit"));
		this.parent = parent;
		this.existing = wp;
		if (wp != null) {
			initName = wp.name;
			ix = wp.x; iy = wp.y; iz = wp.z;
			color = wp.color;
		} else {
			var p = net.minecraft.client.Minecraft.getInstance().player;
			initName = "";
			ix = p == null ? 0 : Mth.floor(p.getX());
			iy = p == null ? 64 : Mth.floor(p.getY());
			iz = p == null ? 0 : Mth.floor(p.getZ());
			color = 0xFF5555;
		}
	}

	private void label(Component c, int x, int y) {
		StringWidget w = new StringWidget(c, font);
		w.setPosition(x, y);
		addRenderableWidget(w);
	}

	private Component swatch(int c) {
		return Component.literal("\u25A0\u25A0\u25A0").withColor(c);
	}

	private void applyColor(int c) {
		color = c;
		if (preview != null) preview.setMessage(swatch(c));
	}

	@Override
	protected void init() {
		int cx = width / 2;

		label(title, cx - font.width(title) / 2, 14);
		label(Component.translatable("simplewaypoints.name").withColor(0xAAAAAA), cx - 100, 30);
		label(Component.translatable("simplewaypoints.coords").withColor(0xAAAAAA), cx - 100, 72);
		label(Component.translatable("simplewaypoints.color").withColor(0xAAAAAA), cx - 100, 114);

		nameBox = new EditBox(font, cx - 100, 42, 200, 20, Component.translatable("simplewaypoints.name"));
		nameBox.setMaxLength(32);
		nameBox.setValue(initName);
		addRenderableWidget(nameBox);

		xBox = numBox(cx - 100, 84, ix);
		yBox = numBox(cx - 31, 84, iy);
		zBox = numBox(cx + 38, 84, iz);

		hexBox = new EditBox(font, cx - 100, 126, 70, 20, Component.translatable("simplewaypoints.color"));
		hexBox.setMaxLength(6);
		hexBox.setValue(String.format("%06X", color));
		hexBox.setResponder(s -> {
			if (s.length() == 6) {
				try {
					applyColor(Integer.parseInt(s, 16));
				} catch (NumberFormatException ignored) {
				}
			}
		});
		addRenderableWidget(hexBox);

		preview = new StringWidget(swatch(color), font);
		preview.setPosition(cx - 24, 132);
		addRenderableWidget(preview);

		for (int i = 0; i < PALETTE.length; i++) {
			int c = PALETTE[i];
			int bx = cx - 100 + (i % 8) * 25;
			int by = 154 + (i / 8) * 22;
			addRenderableWidget(Button.builder(Component.literal("\u25A0").withColor(c), b -> {
				hexBox.setValue(String.format("%06X", c));
				applyColor(c);
			}).bounds(bx, by, 22, 20).build());
		}

		addRenderableWidget(Button.builder(Component.translatable("simplewaypoints.here"), b -> {
			var p = minecraft.player;
			if (p != null) {
				xBox.setValue(String.valueOf(Mth.floor(p.getX())));
				yBox.setValue(String.valueOf(Mth.floor(p.getY())));
				zBox.setValue(String.valueOf(Mth.floor(p.getZ())));
			}
		}).bounds(cx - 100, 202, 200, 20).build());

		addRenderableWidget(Button.builder(Component.translatable("simplewaypoints.save"), b -> save())
				.bounds(cx - 100, 228, 98, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("simplewaypoints.cancel"), b -> onClose())
				.bounds(cx + 2, 228, 98, 20).build());
	}

	private EditBox numBox(int x, int y, int value) {
		EditBox b = new EditBox(font, x, y, 62, 20, Component.literal("coord"));
		b.setMaxLength(9);
		b.setValue(String.valueOf(value));
		addRenderableWidget(b);
		return b;
	}

	private static int parse(EditBox b) {
		try {
			return Integer.parseInt(b.getValue().trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private void save() {
		String n = nameBox.getValue().trim();
		if (n.isEmpty()) n = Component.translatable("simplewaypoints.default_name").getString();
		Waypoint wp = existing != null ? existing : new Waypoint();
		wp.name = n;
		wp.x = parse(xBox);
		wp.y = parse(yBox);
		wp.z = parse(zBox);
		wp.color = color;
		if (existing == null) {
			wp.dimension = minecraft.level != null ? minecraft.level.dimension().toString() : "";
			WaypointManager.all().add(wp);
		}
		WaypointManager.save();
		onClose();
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
