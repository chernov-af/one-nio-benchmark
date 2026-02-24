package ru.chernovaf.one.nio.benchmark.dto;

import java.io.*;

public class PoJoCustomized0 implements Serializable {

    @Serial
    private void writeObject( ObjectOutputStream ignored ) throws IOException {
        // do nothing
    }

    @Serial
    private void readObject( ObjectInputStream ignored ) throws IOException, ClassNotFoundException {
        // do nothing
    }
}
