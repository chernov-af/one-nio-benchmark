package ru.chernovaf.one.nio.benchmark.dto;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class PoJoGenerator {

    private static final List<Integer> CLASS_NUMBERS = List.of(
            0, 1, 2, 3, 4, 5, 6, 7, 8, 9,
            10, 20, 30, 40, 50, 60, 70, 80, 90,
            100, 200, 300, 400, 500, 600, 700, 800, 900, 1000 );

    public static void main( String... args ) throws IOException {
        String path = getPathOfClassFile( PoJoGenerator.class );
        path = Paths.get( path, "../../", "src", "main", "java", "ru", "chernovaf", "one", "nio", "benchmark", "dto" )
                    .toAbsolutePath().toString();
        for ( int fieldsCount : CLASS_NUMBERS ) {
            createPoJoClass( path, fieldsCount );
            createPoJoCustomizedClass( path, fieldsCount );
        }
    }

    public static String getPathOfClassFile( Class<?> aClass ) {
        URL classLocation = aClass.getProtectionDomain().getCodeSource().getLocation();
        String classPath = classLocation.getPath();           // На Windows этот путь начинается со слеша
                                                              // и использует прямые слеши, как на Linux.
                                                              // Например: /D:/work/bla/bla/...
        classPath = new File( classPath ).getAbsolutePath();  // Данное преобразование на Windows приводит к следующему:
                                                              // D:\work\bla\bla\...
                                                              // На Linux же это преобразование путь не изменяет.
        classPath = classPath.replace("%28", "(");  // На JDK21 скобки в пути указаны числовыми ...
        classPath = classPath.replace("%29", ")");  // ... кодами с % перед ними - возвращаем скобки
        if ( !classPath.endsWith( File.separator ) )
            classPath += File.separator;
        return classPath;
    }

    private static void createPoJoClass( String path, int fieldsCount ) throws IOException {
        String className = "PoJo" + fieldsCount;
        try ( BufferedWriter writer = new BufferedWriter( new OutputStreamWriter(
                Files.newOutputStream( Path.of( path, className + ".java" ) ),
                StandardCharsets.UTF_8 ) ) )
        {
            writer.write( "package ru.chernovaf.one.nio.benchmark.dto;" ); writer.newLine();
            writer.newLine();
            writer.write( "public class " + className + " {" ); writer.newLine();
            if ( fieldsCount > 0 ) {
                writer.newLine();
                writeFieldsTo( writer, fieldsCount );
            }
            writer.write( "}" ); writer.newLine();
        }
    }

    private static void writeFieldsTo( BufferedWriter writer, int fieldsCount ) throws IOException {
        for ( int i = 0; i < fieldsCount; ++i ) {
            writer.write( "    private String field" + (i + 1) + ";" ); writer.newLine();
        }
        writer.newLine();
        for ( int i = 0; i < fieldsCount; ++i ) {
            writer.write( "    public String getField" + (i + 1) + "() {" ); writer.newLine();
            writer.write( "        return field" + (i + 1) + ";" ); writer.newLine();
            writer.write( "    }" ); writer.newLine();
            writer.newLine();
            writer.write( "    public void setField" + (i + 1) + "( String field" + (i + 1) + " ) {" ); writer.newLine();
            writer.write( "        this.field" + (i + 1) + " = field" + (i + 1) + ";" ); writer.newLine();
            writer.write( "    }" ); writer.newLine();
            if ( i < fieldsCount - 1 )
                writer.newLine();
        }
    }

    private static void createPoJoCustomizedClass( String path, int fieldsCount ) throws IOException {
        String className = "PoJoCustomized" + fieldsCount;
        try ( BufferedWriter writer = new BufferedWriter( new OutputStreamWriter(
                Files.newOutputStream( Path.of( path, className + ".java" ) ),
                StandardCharsets.UTF_8 ) ) )
        {
            writer.write( "package ru.chernovaf.one.nio.benchmark.dto;" ); writer.newLine();
            writer.newLine();
            writer.write( "import java.io.*;" ); writer.newLine();
            writer.newLine();
            writer.write( "public class " + className + " implements Serializable {" ); writer.newLine();
            writer.newLine();
            if ( fieldsCount > 0 ) {
                writeFieldsTo( writer, fieldsCount );
                writer.newLine();
            }
            writer.write( "    @Serial" ); writer.newLine();
            writer.write( "    private void writeObject( ObjectOutputStream out ) throws IOException {" ); writer.newLine();
            writer.write( "        out.defaultWriteObject();" ); writer.newLine();
            writer.write( "    }" ); writer.newLine();
            writer.newLine();
            writer.write( "    @Serial" ); writer.newLine();
            writer.write( "    private void readObject( ObjectInputStream in ) throws IOException, ClassNotFoundException {" ); writer.newLine();
            writer.write( "        in.defaultReadObject();" ); writer.newLine();
            writer.write( "    }" ); writer.newLine();
            writer.write( "}" ); writer.newLine();
        }
    }
}
