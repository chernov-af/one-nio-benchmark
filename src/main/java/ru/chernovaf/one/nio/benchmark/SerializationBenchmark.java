package ru.chernovaf.one.nio.benchmark;

import org.openjdk.jmh.annotations.*;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SerializationBenchmark {

    @State( Scope.Benchmark )
    public static class Parameters {

        private static final Map<Integer, String> VALUES = Map.of( 1, "one",
                                                                   2, "two",
                                                                   3, "three",
                                                                   4, "four",
                                                                   5, "five",
                                                                   6, "six",
                                                                   7, "seven",
                                                                   8, "eight",
                                                                   9, "nine",
                                                                   10, "ten" );
        @Param( { "0", "1", "2", "3", "4", "5", "6", "7", "8", "9",
                  "10", "20", "30", "40", "50", "60", "70", "80", "90",
                  "100", "200", "300", "400", "500", "600", "700", "800", "900", "1000" } )
        public int size;

        public List<String> list;
        public Object pojo;
        public Object pojoCustomized;
        public byte[] listSerializedByGenerated;
        public byte[] listSerializedForPersistByGenerated;
        public byte[] listSerializedByCustomized;
        public byte[] listSerializedForPersistByCustomized;
        public byte[] listSerializedByStandard;
        public byte[] poJoSerializedByGenerated;
        public byte[] poJoSerializedForPersistByGenerated;
        public byte[] poJoSerializedByCustomized;
        public byte[] poJoSerializedForPersistByCustomized;
        public byte[] poJoSerializedByStandard;

        @Setup( Level.Trial )
        public void setup() throws IOException, ReflectiveOperationException {
            list = createList( size );
            pojo = createPoJo( "PoJo", size );
            pojoCustomized = createPoJo( "PoJoCustomized", size );
            // ~ после 145 элементов размер переваливает за 500 байтов, а на 1000 элементов достигает 3073 байта
            listSerializedByGenerated = OneNioSerializerOld.serialize( list, false, true );
            // ~ после 115 элементов размер переваливает за 500 байтов, а на 1000 элементов достигает 3168 байтов
            listSerializedForPersistByGenerated = OneNioSerializerOld.serializeForPersist( list, false, true );
            // ~ после 140 элементов размер переваливает за 500 байтов, а на 1000 элементов достигает 3086 байтов
            listSerializedByCustomized = OneNioSerializerOld.serialize( list, true, true );
            // ~ после 35 элементов размер переваливает за 500 байтов, а на 1000 элементов достигает 3401 байт
            listSerializedForPersistByCustomized = OneNioSerializerOld.serializeForPersist( list, true, true );
            // ~ после 85 элементов размер переваливает за 500 байтов, а на 1000 элементов достигает 5074 байта
            listSerializedByStandard = StandardSerializer.serialize( ( Serializable )list );
            // ~ после 180 элементов размер переваливает за 500 байтов, а на 1000 элементов достигает 3067 байтов
            poJoSerializedByGenerated = OneNioSerializerOld.serialize( pojo, true, true );
            // ~ после 12 элементов размер переваливает за 500 байтов, а на 1000 элементов достигает 36011 байтов
            poJoSerializedForPersistByGenerated = OneNioSerializerOld.serializeForPersist( pojo, true, true );
            // ~ после 150 элементов размер переваливает за 500 байтов, а на 1000 элементов достигает 3069 байтов
            poJoSerializedByCustomized = OneNioSerializerOld.serialize( pojoCustomized, true, true );
            // ~ после 7 элементов размер переваливает за 500 байтов, а на 1000 элементов достигает 36191 байта
            poJoSerializedForPersistByCustomized = OneNioSerializerOld.serializeForPersist( pojoCustomized, true, true );
            // ~ после 20 элементов размер переваливает за 500 байтов, а на 1000 элементов достигает 21003 байтов
            poJoSerializedByStandard = StandardSerializer.serialize( ( Serializable )pojoCustomized );
        }

        private List<String> createList( int elementsCount ) {
            String[] values = new String[ elementsCount ];
            for ( int i = 0; i < elementsCount; ++i ) {
                values[i] = Objects.requireNonNull( VALUES.get( i % 10 + 1 ) );
            }
            return List.of( values );
        }

        private Object createPoJo( String classNamePrefix, int fieldsCount ) throws ReflectiveOperationException {
            Class<?> cls = Class.forName( "ru.chernovaf.one.nio.benchmark.dto." + classNamePrefix + fieldsCount );
            Constructor<?> constructor = cls.getConstructor();
            Object pojo = constructor.newInstance();
            for ( int i = 0; i < fieldsCount; ++i ) {
                Method setter = pojo.getClass().getMethod( "setField" + ( i + 1 ), String.class );
                setter.invoke( pojo, Objects.requireNonNull( VALUES.get( i % 10 + 1 ) ) );
            }
            return pojo;
        }

        @TearDown( Level.Trial )
        public void tearDown() {
            list = null;
            pojo = null;
            pojoCustomized = null;
            listSerializedByGenerated = null;
            listSerializedForPersistByGenerated = null;
            listSerializedByCustomized = null;
            listSerializedForPersistByCustomized = null;
            listSerializedByStandard = null;
            poJoSerializedByGenerated = null;
            poJoSerializedForPersistByGenerated = null;
            poJoSerializedByCustomized = null;
            poJoSerializedForPersistByCustomized = null;
            poJoSerializedByStandard = null;
        }
    }

    @Benchmark
    public byte[] listSerializationByGenerated( Parameters parameters ) throws IOException {
        return OneNioSerializerOld.serialize( parameters.list, false, true );
    }

    @Benchmark
    public List<String> listDeserializationByGenerated( Parameters parameters ) throws IOException, ClassNotFoundException {
        return OneNioSerializerOld.deserialize( parameters.listSerializedByGenerated );
    }

    @Benchmark
    public byte[] listSerializationForPersistByGenerated( Parameters parameters ) throws IOException {
        return OneNioSerializerOld.serializeForPersist( parameters.list, false, true );
    }

    @Benchmark
    public List<String> listDeserializationForPersistByGenerated( Parameters parameters ) throws IOException, ClassNotFoundException {
        return OneNioSerializerOld.deserialize( parameters.listSerializedForPersistByGenerated );
    }

    @Benchmark
    public byte[] listSerializationByCustomized( Parameters parameters ) throws IOException {
        return OneNioSerializerOld.serialize( parameters.list, true, true );
    }

    @Benchmark
    public List<String> listDeserializationByCustomized( Parameters parameters ) throws IOException, ClassNotFoundException {
        return OneNioSerializerOld.deserialize( parameters.listSerializedByCustomized );
    }

    @Benchmark
    public byte[] listSerializationForPersistByCustomized( Parameters parameters ) throws IOException {
        return OneNioSerializerOld.serializeForPersist( parameters.list, true, true );
    }

    @Benchmark
    public List<String> listDeserializationForPersistByCustomized( Parameters parameters ) throws IOException, ClassNotFoundException {
        return OneNioSerializerOld.deserialize( parameters.listSerializedForPersistByCustomized );
    }

    @Benchmark
    public byte[] listSerializationByStandard( Parameters parameters ) throws IOException {
        return StandardSerializer.serialize( ( Serializable )parameters.list );
    }

    @Benchmark
    public List<String> listDeserializationByStandard( Parameters parameters ) throws IOException, ClassNotFoundException {
        return StandardSerializer.deserialize( parameters.listSerializedByStandard );
    }

    @Benchmark
    public byte[] poJoSerializationByGenerated( Parameters parameters ) throws IOException {
        return OneNioSerializerOld.serialize( parameters.pojo, true, true );
    }

    @Benchmark
    public Object poJoDeserializationByGenerated( Parameters parameters ) throws IOException, ClassNotFoundException {
        return OneNioSerializerOld.deserialize( parameters.poJoSerializedByGenerated );
    }

    @Benchmark
    public byte[] poJoSerializationForPersistByGenerated( Parameters parameters ) throws IOException {
        return OneNioSerializerOld.serializeForPersist( parameters.pojo, true, true );
    }

    @Benchmark
    public Object poJoDeserializationForPersistByGenerated( Parameters parameters ) throws IOException, ClassNotFoundException {
        return OneNioSerializerOld.deserialize( parameters.poJoSerializedForPersistByGenerated );
    }

    @Benchmark
    public byte[] poJoSerializationByCustomized( Parameters parameters ) throws IOException {
        return OneNioSerializerOld.serialize( parameters.pojoCustomized, true, true );
    }

    @Benchmark
    public Object poJoDeserializationByCustomized( Parameters parameters ) throws IOException, ClassNotFoundException {
        return OneNioSerializerOld.deserialize( parameters.poJoSerializedByCustomized );
    }

    @Benchmark
    public byte[] poJoSerializationForPersistByCustomized( Parameters parameters ) throws IOException {
        return OneNioSerializerOld.serializeForPersist( parameters.pojoCustomized, true, true );
    }

    @Benchmark
    public Object poJoDeserializationForPersistByCustomized( Parameters parameters ) throws IOException, ClassNotFoundException {
        return OneNioSerializerOld.deserialize( parameters.poJoSerializedForPersistByCustomized );
    }

    @Benchmark
    public byte[] poJoSerializationByStandard( Parameters parameters ) throws IOException {
        return StandardSerializer.serialize( ( Serializable )parameters.pojoCustomized );
    }

    @Benchmark
    public Object poJoDeserializationByStandard( Parameters parameters ) throws IOException, ClassNotFoundException {
        return StandardSerializer.deserialize( parameters.poJoSerializedByStandard );
    }
}
