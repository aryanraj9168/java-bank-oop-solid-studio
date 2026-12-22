package com.bank.solid.lsp;

/**
 * AFTER (LSP Compliant): Immutable rectangle implementing {@link Shape}.
 */
public final class ImmutableRectangle implements Shape {

    private final int width;
    private final int height;

    public ImmutableRectangle(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive");
        }
        this.width = width;
        this.height = height;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    @Override
    public int getArea() {
        return width * height;
    }
}
