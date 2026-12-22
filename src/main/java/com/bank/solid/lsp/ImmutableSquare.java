package com.bank.solid.lsp;

/**
 * AFTER (LSP Compliant): Immutable square implementing {@link Shape} independently of rectangle.
 */
public final class ImmutableSquare implements Shape {

    private final int side;

    public ImmutableSquare(int side) {
        if (side <= 0) {
            throw new IllegalArgumentException("Side length must be positive");
        }
        this.side = side;
    }

    public int getSide() {
        return side;
    }

    @Override
    public int getArea() {
        return side * side;
    }
}
