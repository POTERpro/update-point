package com.example.simplewaypoints;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/** Запоминает позицию и взгляд игрока на каждом тике и плавно интерполирует их между тиками. */
public final class ViewTracker {
	private static double x0, y0, z0, x1, y1, z1;
	private static float yaw0, yaw1, pitch0, pitch1;
	private static long tickNanos;
	private static boolean ready;

	private ViewTracker() {}

	public static void reset() {
		ready = false;
	}

	public static boolean ready() {
		return ready;
	}

	public static void tick(LocalPlayer p) {
		double nx = p.getX(), ny = p.getEyeY(), nz = p.getZ();
		float nyaw = p.getYRot(), npitch = p.getXRot();
		boolean jump = ready && (Math.abs(nx - x1) > 8 || Math.abs(ny - y1) > 8 || Math.abs(nz - z1) > 8);
		if (!ready || jump) {
			x0 = nx; y0 = ny; z0 = nz; yaw0 = nyaw; pitch0 = npitch;
		} else {
			x0 = x1; y0 = y1; z0 = z1; yaw0 = yaw1; pitch0 = pitch1;
		}
		x1 = nx; y1 = ny; z1 = nz; yaw1 = nyaw; pitch1 = npitch;
		tickNanos = System.nanoTime();
		ready = true;
	}

	private static double a() {
		return Math.clamp((System.nanoTime() - tickNanos) / 50_000_000.0, 0.0, 1.0);
	}

	public static double x() { return x0 + (x1 - x0) * a(); }
	public static double y() { return y0 + (y1 - y0) * a(); }
	public static double z() { return z0 + (z1 - z0) * a(); }
	public static float yaw() { return yaw0 + Mth.wrapDegrees(yaw1 - yaw0) * (float) a(); }
	public static float pitch() { return pitch0 + (pitch1 - pitch0) * (float) a(); }
}
