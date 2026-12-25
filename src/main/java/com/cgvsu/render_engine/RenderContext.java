package com.cgvsu.render_engine;

import java.util.Arrays;

public class RenderContext {
    public final int width;
    public final int height;
    public final float[] zBuffer;
    public final int[] colorBuffer;

    public RenderContext(int width, int height) {
        this.width = width;
        this.height = height;
        this.zBuffer = new float[width * height];
        this.colorBuffer = new int[width * height];
        clear();
    }

    public void clear() {
        Arrays.fill(zBuffer, Float.POSITIVE_INFINITY);
        Arrays.fill(colorBuffer, 0);
    }
}
