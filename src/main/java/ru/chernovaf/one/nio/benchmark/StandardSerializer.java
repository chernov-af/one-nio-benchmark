package ru.chernovaf.one.nio.benchmark;

import java.io.*;

/**
 * Сериализатор объектов в массив байтов, используя стандартную Java-сериализацию
 */
public final class StandardSerializer {

    private StandardSerializer() {
    }

    public static <T extends Serializable> byte[] serialize( T object ) throws IOException {
        try ( ByteArrayOutputStream bytesOut = new ByteArrayOutputStream();
              ObjectOutputStream out = new ObjectOutputStream( bytesOut ) ) {
            out.writeObject( object );
            return bytesOut.toByteArray();
        }
    }

    public static <T extends Serializable> T deserialize( byte[] bytes ) throws IOException, ClassNotFoundException {
        try ( ByteArrayInputStream bytesIn = new ByteArrayInputStream( bytes );
              ObjectInputStream in = new ObjectInputStream( bytesIn ) ) {
            return ( T )in.readObject();
        }
    }
}
