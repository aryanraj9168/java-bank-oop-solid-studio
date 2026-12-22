package com.bank.solid.lsp;

/**
 * BEFORE (LSP Violation): Extending mutable {@link Rectangle} forces {@code setWidth}/{@code setHeight}
 * to mutate both sides, breaking the Rectangle behavioral contract.
 */
public class Square extends Rectangle {

    @Override
    public void setWidth(int width) {
        this.width = width;
        this.height = width;
    }

    @Override
    public void setHeight(int height) {
        this.height = height;
        this.width = height;
    }
}
