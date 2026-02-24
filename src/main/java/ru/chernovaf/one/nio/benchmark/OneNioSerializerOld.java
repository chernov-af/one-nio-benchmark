package ru.chernovaf.one.nio.benchmark;

import one.nio.serial.*;

import java.io.IOException;

/**
 * Сериализатор объектов в массив байтов, используя библиотеку One Nio
 * <p>
 * <b>(!)</b> Старая версия, ещё использующая {@link one.nio.serial.CalcSizeStream}, утяжеляющий сериализацию
 * (соответствует версии One Nio 2.1.0-sbt).
 */
public final class OneNioSerializerOld {

    static {
        // Выключаем дефолтные stub-ы, возвращаемые при десериализации массивов/enum-ов при ClassNotFoundException-е
        // (такими stub-ами являются сгенерированные из bytecode-а классы-заглушки взамен отсутствующих в classpath).
        // При этом дефолтные stub-ы остаются включенными для Collection/Map/custom-классов.
        // То есть при десериализации перечисленного в случае ClassNotFoundException-а будет возвращаться:
        // ArrayList/HashMap/сгенерированный из bytecode-а stub-класс, умеющий обратно сериализовываться в те же байты.
        Repository.setOptions( Repository.getOptions() &
                               ~( Repository.ARRAY_STUBS | Repository.ENUM_STUBS ) );
    }

    private OneNioSerializerOld() {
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
        return serializeOnlyObject( object, allowCustomizedSerialization, allowAutoFieldSerialization,
                calcBufferSizeForOnlyObject( object, allowCustomizedSerialization, allowAutoFieldSerialization ) );
    }

    private static <T> int calcBufferSizeForOnlyObject( T object, boolean allowCustomizedSerialization,
                                                        boolean allowAutoFieldSerialization ) throws IOException {
        try ( CalcSizeStream css = new CalcSizeStream( allowCustomizedSerialization, allowAutoFieldSerialization ) ) {
            css.writeObject( object );
            return css.count();
        }
    }

    private static <T> byte[] serializeOnlyObject( T object, boolean allowCustomizedSerialization,
                                                   boolean allowAutoFieldSerialization,
                                                   int bufferSize ) throws IOException {
        byte[] bufForOnlyObject = new byte[bufferSize];
        try ( SerializeStream out = new SerializeStream( bufForOnlyObject )
                                            .allowCustomizedSerialization( allowCustomizedSerialization )
                                            .allowAutoFieldSerialization( allowAutoFieldSerialization ) )
        {
            out.writeObject( object );
        }
        return bufForOnlyObject;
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
        int bufferSize = getBufferSizeIfScalar( object );
        if ( bufferSize == 0 )
            bufferSize = increaseBufferSizeForMeta(
                    calcBufferSizeForOnlyObject( object, allowCustomizedSerialization, allowAutoFieldSerialization ) );
        return serializeObjectAndItsMeta( object, allowCustomizedSerialization, allowAutoFieldSerialization, bufferSize );
    }

    /**
     * @return Размер буфера, необходимый для сериализации объекта {@code object}, используя One-Nio.
     *         Для неизвестного размера возвращается 0.
     */
    @SuppressWarnings( "Duplicates" )
    private static <T> int getBufferSizeIfScalar( T object ) {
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
        return 0;
    }

    private static int increaseBufferSizeForMeta( int bufSizeForOnlyObject ) {
        if ( bufSizeForOnlyObject < 200 )         return 500;  // minimum 500 B
        if ( bufSizeForOnlyObject < 500 )         return bufSizeForOnlyObject * 4;
        else if ( bufSizeForOnlyObject < 1000 )   return bufSizeForOnlyObject * 3;
        else if ( bufSizeForOnlyObject < 5000 )   return bufSizeForOnlyObject * 2;
        else if ( bufSizeForOnlyObject < 10000 )  return bufSizeForOnlyObject + bufSizeForOnlyObject / 2;   // + 50%
        else if ( bufSizeForOnlyObject < 50000 )  return bufSizeForOnlyObject + bufSizeForOnlyObject / 5;   // + 25%
        else if ( bufSizeForOnlyObject < 100000 ) return bufSizeForOnlyObject + bufSizeForOnlyObject / 10;  // + 10%
        else                                      return bufSizeForOnlyObject + bufSizeForOnlyObject / 20;  // +  5%
    }

    private static <T> byte[] serializeObjectAndItsMeta( T object, boolean allowCustomizedSerialization,
                                                         boolean allowAutoFieldSerialization,
                                                         int bufferSize ) throws IOException {
        byte[] bufForObjectAndMeta = new byte[bufferSize];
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
