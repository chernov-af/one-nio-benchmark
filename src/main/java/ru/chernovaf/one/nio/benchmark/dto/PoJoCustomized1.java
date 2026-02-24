package ru.chernovaf.one.nio.benchmark.dto;

import java.io.*;

public class PoJoCustomized1 implements Serializable {

    private String field1;

    public String getField1() {
        return field1;
    }

    public void setField1( String field1 ) {
        this.field1 = field1;
    }

    @Serial
    private void writeObject( ObjectOutputStream out ) throws IOException {
        out.defaultWriteObject();
    }

    @Serial
    private void readObject( ObjectInputStream in ) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
    }
}
