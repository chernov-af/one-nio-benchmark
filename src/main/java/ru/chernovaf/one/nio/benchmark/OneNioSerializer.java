package ru.chernovaf.one.nio.benchmark;

import one.nio.serial.DeserializeStream;
import one.nio.serial.PersistStream;
import one.nio.serial.Repository;
import one.nio.serial.SerializeStream;

import java.io.IOException;

/**
 * Сериализатор объектов в массив байтов, используя библиотеку One Nio
 */
public final class OneNioSerializer {

    static {
        // Выключаем дефолтные stub-ы, возвращаемые при десериализации массивов/enum-ов при ClassNotFoundException-е
        // (такими stub-ами являются сгенерированные из bytecode-а классы-заглушки взамен отсутствующих в classpath).
        // При этом дефолтные stub-ы остаются включенными для Collection/Map/custom-классов.
        // То есть при десериализации перечисленного в случае ClassNotFoundException-а будет возвращаться:
        // ArrayList/HashMap/сгенерированный из bytecode-а stub-класс, умеющий обратно сериализовываться в те же байты.
        Repository.setOptions( Repository.getOptions() &
                               ~( Repository.ARRAY_STUBS | Repository.ENUM_STUBS ) );
    }

    private OneNioSerializer() {
    }

    public static <T> byte[] serialize( T object ) throws IOException {
        return serialize( object, true, true );
    }

    public static <T> byte[] serialize( T object, boolean allowAutoFieldSerialization )
            throws IOException
    {
        return serialize( object, true, allowAutoFieldSerialization );
    }

    public static <T> byte[] serialize( T object, boolean allowCustomizedSerialization,
                                        boolean allowAutoFieldSerialization ) throws IOException {
        return serializeOnlyObject( object, allowCustomizedSerialization, allowAutoFieldSerialization );
    }

    private static <T> byte[] serializeOnlyObject( T object, boolean allowCustomizedSerialization,
                                                   boolean allowAutoFieldSerialization ) throws IOException {
        byte[] bufForOnlyObject = new byte[getBufferSize( object )];  // minimum 500 B
        try ( SerializeStream out = new SerializeStream( bufForOnlyObject )
                                            .allowCustomizedSerialization( allowCustomizedSerialization )
                                            .allowAutoFieldSerialization( allowAutoFieldSerialization ) )
        {
            out.writeObject( object );
            return out.toByteArray();  // buffer with exact length
        }
    }

    /**
     * @return Размер буфера, необходимый для сериализации объекта {@code object}, используя One-Nio.
     *         Для неизвестного размера возвращается 500 по умолчанию.
     */
    @SuppressWarnings( "Duplicates" )
    private static <T> int getBufferSize( T object ) {
        if ( object == null )         return 1;
        Class<?> cls = object.getClass();
        if ( cls == Boolean.class )   return 2;
        if ( cls == Byte.class )      return 2;
        if ( cls == Short.class )     return 3;
        if ( cls == Character.class ) return 3;
        if ( cls == Integer.class )   return 5;
        if ( cls == Long.class )      return 9;
        if ( cls == Float.class )     return 5;
        if ( cls == Double.class )    return 9;
        if ( cls == byte[].class )    return 5 + ( ( byte[] )object ).length;
        return 500;
    }

    public static <T> byte[] serializeForPersist( T object ) throws IOException {
        return serializeForPersist( object, true, true );
    }

    public static <T> byte[] serializeForPersist( T object, boolean allowAutoFieldSerialization )
            throws IOException
    {
        return serializeForPersist( object, true, allowAutoFieldSerialization );
    }

    public static <T> byte[] serializeForPersist( T object, boolean allowCustomizedSerialization,
                                                  boolean allowAutoFieldSerialization ) throws IOException {
        return serializeObjectAndItsMeta( object, allowCustomizedSerialization, allowAutoFieldSerialization );
    }

    private static <T> byte[] serializeObjectAndItsMeta( T object, boolean allowCustomizedSerialization,
                                                         boolean allowAutoFieldSerialization ) throws IOException {
        byte[] bufForObjectAndMeta = new byte[getBufferSize( object )];  // minimum 500 B
        try ( PersistStream out = new PersistStream( bufForObjectAndMeta ) ) {
            out.allowCustomizedSerialization( allowCustomizedSerialization );
            out.allowAutoFieldSerialization( allowAutoFieldSerialization );
            out.writeObject( object );
            return out.toByteArray();  // buffer with exact length
        }
    }

    public static <T> T deserialize( byte[] bytes ) throws IOException, ClassNotFoundException {
        try ( DeserializeStream stream = new DeserializeStream( bytes ) ) {
            return ( T )stream.readObject();
        }
    }
}
