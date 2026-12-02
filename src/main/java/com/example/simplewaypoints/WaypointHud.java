package com.example.simplewaypoints;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** Рисует метки: ромбик + название + расстояние. Размер зависит от расстояния. */
public final class WaypointHud {
	/** На этом расстоянии (и дальше) метка минимального размера. */
	public static final double FAR = 300.0;
	/** На этом расстоянии (и ближе) метка максимального размера. */
	public static final double NEAR = 5.0;
	public static final float MIN_SCALE = 0.5f;
	public static final float MAX_SCALE = 2.0f;

	private WaypointHud() {}

	public static void extract(GuiGraphicsExtractor g) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || !ViewTracker.ready()) return;

		String dim = mc.level.dimension().toString();
		double px = ViewTracker.x(), py = ViewTracker.y(), pz = ViewTracker.z();
		float yaw = ViewTracker.yaw(), pitch = ViewTracker.pitch();

		int w = g.guiWidth(), h = g.guiHeight();
		double tanV = Math.tan(Math.toRadians(mc.options.fov().get()) / 2.0);
		double tanH = tanV * w / (double) h;

		for (Waypoint wp : WaypointManager.all()) {
			if (!wp.visible || !dim.equals(wp.dimension)) continue;

			double dx = wp.x + 0.5 - px, dy = wp.y + 0.5 - py, dz = wp.z + 0.5 - pz;
			double horiz = Math.sqrt(dx * dx + dz * dz);
			double dist = Math.sqrt(horiz * horiz + dy * dy);

			float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
			float relYaw = Mth.wrapDegrees(targetYaw - yaw);
			float targetPitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));
			float relPitch = Math.clamp(targetPitch - pitch, -85f, 85f);

			// размер: чем дальше, тем меньше; от NEAR до FAR, дальше FAR не уменьшается
			double t = Math.clamp((FAR - dist) / (FAR - NEAR), 0.0, 1.0);
			float scale = MIN_SCALE + (MAX_SCALE - MIN_SCALE) * (float) t;

			boolean behind = Math.abs(relYaw) >= 85f;
			double sx = behind ? (relYaw > 0 ? w : 0)
					: w / 2.0 + Math.tan(Math.toRadians(relYaw)) / tanH * (w / 2.0);
			double sy = h / 2.0 + Math.tan(Math.toRadians(relPitch)) / tanV * (h / 2.0);

			int mx = (int) (16 * scale);
			int mTop = (int) (26 * scale);
			int mBottom = (int) (16 * scale);
			int ix = (int) Math.clamp(sx, (double) mx, (double) Math.max(mx, w - mx));
			int iy = (int) Math.clamp(sy, (double) mTop, (double) Math.max(mTop, h - mBottom));
			int col = 0xFF000000 | wp.color;

			var pose = g.pose();
			pose.pushMatrix();
			pose.translate((float) ix, (float) iy);
			pose.scale(scale, scale);

			diamond(g, 5, 0xFF000000);
			diamond(g, 4, col);

			Component name = Component.literal(wp.name);
			Component d = Component.literal(formatDist(dist));
			g.text(mc.font, name, -mc.font.width(name) / 2, -20, 0xFFFFFFFF);
			g.text(mc.font, d, -mc.font.width(d) / 2, 8, col);

			pose.popMatrix();
		}
	}

	private static void diamond(GuiGraphicsExtractor g, int r, int color) {
		for (int dy = -r; dy <= r; dy++) {
			int half = r - Math.abs(dy);
			g.fill(-half, dy, half + 1, dy + 1, color);
		}
	}

	private static String formatDist(double d) {
		return d >= 1000 ? String.format("%.1f km", d / 1000.0) : Math.round(d) + " m";
	}
}
