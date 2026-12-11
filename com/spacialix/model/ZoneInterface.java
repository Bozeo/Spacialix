package com.spacialix.model;

public class ZoneInterface {

    private final float x;
    private final float y;
    private final float width;
    private final float height;

    public ZoneInterface(float x, float y, float width, float height) {
        this.x = x; // horizontal position in pixels
        this.y = y; // vertical position in pixels
        this.width = width;
        this.height = height;
    }

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
    }

    public float getWidth() {
        return this.width;
    }

    public float getHeight() {
        return this.height;
    }
}
