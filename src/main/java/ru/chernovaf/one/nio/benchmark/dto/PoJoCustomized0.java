package ru.chernovaf.one.nio.benchmark.dto;

import java.io.*;

public class PoJoCustomized0 implements Serializable {

    @Serial
    private void writeObject( ObjectOutputStream out ) throws IOException {
        out.defaultWriteObject();
    }

    @Serial
    private void readObject( ObjectInputStream in ) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
    }
}
