import java.lang.annotation.*;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.lang.reflect.Method;

// Аннотация с целочисленным параметром
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface RepeatCall {
    int value();
}

// Класс с аннотированными методами
class AnnotatedClass {
    // Публичные методы
    public void publicMethod1(String message) {
        System.out.println("Public Method 1: " + message);
    }

    public void publicMethod2(int number) {
        System.out.println("Public Method 2: " + number);
    }

    // Защищенные аннотированные методы
    @RepeatCall(3)
    protected void protectedMethod1(String text) {
        System.out.println("Protected Method 1: " + text);
    }

    @RepeatCall(2)
    protected void protectedMethod2(int x, int y) {
        System.out.println("Protected Method 2: " + (x + y));
    }

    protected void protectedMethod3() {
        System.out.println("Protected Method 3 (without annotation)");
    }

    // Приватные аннотированные методы
    @RepeatCall(4)
    private void privateMethod1(String name) {
        System.out.println("Private Method 1: " + name);
    }

    @RepeatCall(1)
    private void privateMethod2(double value) {
        System.out.println("Private Method 2: " + value);
    }

    private void privateMethod3() {
        System.out.println("Private Method 3 (without annotation)");
    }
}

// Класс для вызова аннотированных методов
class MethodCaller {
    public void callAnnotatedMethods() throws Exception {
        AnnotatedClass obj = new AnnotatedClass();
        Class<?> clazz = obj.getClass();

        // Получаем все методы класса
        Method[] methods = clazz.getDeclaredMethods();

        for (Method method : methods) {
            // Проверяем наличие аннотации @RepeatCall
            if (method.isAnnotationPresent(RepeatCall.class)) {
                RepeatCall annotation = method.getAnnotation(RepeatCall.class);
                int repeatCount = annotation.value();

                // Делаем метод доступным, если он приватный
                method.setAccessible(true);

                // Вызываем метод указанное количество раз
                System.out.println("Calling method: " + method.getName() + " " + repeatCount + " time(s)");

                for (int i = 0; i < repeatCount; i++) {
                    // Определяем параметры метода и передаем соответствующие значения
                    Class<?>[] paramTypes = method.getParameterTypes();
                    Object[] params = new Object[paramTypes.length];

                    for (int j = 0; j < paramTypes.length; j++) {
                        if (paramTypes[j] == String.class) {
                            params[j] = "call " + (i + 1);
                        } else if (paramTypes[j] == int.class) {
                            params[j] = i + 1;
                        } else if (paramTypes[j] == double.class) {
                            params[j] = (double) (i + 1) * 1.5;
                        }
                    }

                    method.invoke(obj, params);
                }
                System.out.println();
            }
        }
    }
}

// Класс для работы с файловой системой
class FileSystemOperations {

    public void performFileOperations() throws IOException {
        String surname = "Ivanov"; // Замените на вашу фамилию
        String name = "Alex";      // Замените на ваше имя

        // a. Создайте директорию <surname>
        Path surnameDir = Paths.get(surname);
        if (!Files.exists(surnameDir)) {
            Files.createDirectories(surnameDir);
            System.out.println("Created directory: " + surnameDir.toAbsolutePath());
        } else {
            System.out.println("Directory already exists: " + surnameDir.toAbsolutePath());
        }

        // b. Внутри директории <surname> создайте файл с названием <name>
        Path nameFile = surnameDir.resolve(name);
        if (!Files.exists(nameFile)) {
            Files.createFile(nameFile);
            Files.write(nameFile, "This is file with my name".getBytes());
            System.out.println("Created file: " + nameFile);
        } else {
            System.out.println("File already exists: " + nameFile);
        }

        // c. Создайте вложенные директории dir1/dir2/dir3 и скопируйте туда ваш файл <name>
        Path dir1 = surnameDir.resolve("dir1");
        Path dir2 = dir1.resolve("dir2");
        Path dir3 = dir2.resolve("dir3");

        if (!Files.exists(dir3)) {
            Files.createDirectories(dir3);
            System.out.println("Created nested directories: " + dir3);
        } else {
            System.out.println("Nested directories already exist: " + dir3);
        }

        Path copiedFile = dir3.resolve(name);
        if (!Files.exists(copiedFile)) {
            Files.copy(nameFile, copiedFile, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Copied file to: " + copiedFile);
        } else {
            System.out.println("File already exists in dir3: " + copiedFile);
        }

        // d. Внутри директории dir1 создайте файл file1
        Path file1 = dir1.resolve("file1");
        if (!Files.exists(file1)) {
            Files.createFile(file1);
            Files.write(file1, "Content of file1".getBytes());
            System.out.println("Created file: " + file1);
        } else {
            System.out.println("File already exists: " + file1);
        }

        // e. Внутри директории dir2 создайте файл file2
        Path file2 = dir2.resolve("file2");
        if (!Files.exists(file2)) {
            Files.createFile(file2);
            Files.write(file2, "Content of file2".getBytes());
            System.out.println("Created file: " + file2);
        } else {
            System.out.println("File already exists: " + file2);
        }

        // f. Рекурсивный обход директории <surname>
        System.out.println("\nRecursive directory traversal:");
        Files.walkFileTree(surnameDir, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                // Вычисляем отступ для вложенности
                int depth = surnameDir.relativize(dir).getNameCount();
                String indent = "  ".repeat(depth);
                System.out.println(indent + "D " + dir.getFileName());
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                int depth = surnameDir.relativize(file).getNameCount();
                String indent = "  ".repeat(depth);
                System.out.println(indent + "F " + file.getFileName());
                return FileVisitResult.CONTINUE;
            }
        });

        // g. Удалите директорию dir1 со всем ее содержимым
        System.out.println("\nDeleting directory dir1 with all contents...");
        if (Files.exists(dir1)) {
            Files.walkFileTree(dir1, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.delete(file);
                    System.out.println("Deleted file: " + file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                    Files.delete(dir);
                    System.out.println("Deleted directory: " + dir);
                    return FileVisitResult.CONTINUE;
                }
            });
            System.out.println("Directory dir1 successfully deleted with all contents");
        } else {
            System.out.println("Directory dir1 does not exist (already deleted)");
        }
    }
}

// Главный класс
public class Main {
    public static void main(String[] args) {
        try {
            // Выполнение задания 1
            System.out.println("=== TASK 1: Annotation and Method Calls ===");
            MethodCaller caller = new MethodCaller();
            caller.callAnnotatedMethods();

            // Выполнение задания 2
            System.out.println("=== TASK 2: File System Operations ===");
            FileSystemOperations fsOps = new FileSystemOperations();
            fsOps.performFileOperations();

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}