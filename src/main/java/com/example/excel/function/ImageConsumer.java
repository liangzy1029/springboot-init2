package com.example.excel.function;

@FunctionalInterface
public interface ImageConsumer {

    void accept(int row, int col, byte[] imageBytes, String suffix);

}
