import java.util.*;

public class Main {

    private static final String[] NAMES = {
        "Олексій", "Марія", "Дмитро", "Анна", "Богдан",
        "Катерина", "Іван", "Юлія", "Сергій", "Ольга",
        "Андрій", "Наталія", "Віктор", "Тетяна", "Михайло",
        "Ірина", "Павло", "Людмила", "Олег", "Софія",
        "Роман", "Вікторія", "Артем", "Дарина", "Максим",
        "Євгенія", "Тарас", "Аліна", "Ярослав", "Діана",
        "Василь", "Христина", "Денис", "Валерія", "Назар"
    };

    public static void main(String[] args) {
        int n = 35;

        System.out.println("=== Лабораторна робота 5: Java Collections Framework ===");
        System.out.println("=== Варіант 4 (кількість елементів: " + n + ") ===\n");

        List<Student> students = new ArrayList<>();
        Random random = new Random(42);
        for (int i = 0; i < n; i++) {
            students.add(new Student(i + 1, NAMES[i], 60 + random.nextInt(41)));
        }

        System.out.println("--- 1. ArrayList: початковий список ---");
        for (Student s : students) {
            System.out.println(s);
        }

        List<Student> naturalSorted = new ArrayList<>(students);
        Collections.sort(naturalSorted);
        System.out.println("\n--- 5. Сортування за природним порядком (за name, Comparable) ---");
        for (Student s : naturalSorted) {
            System.out.println(s);
        }

        List<Student> comparatorSorted = new ArrayList<>(students);
        comparatorSorted.sort(new StudentIdComparator());
        System.out.println("\n--- 6. Альтернативне сортування (за id, Comparator) ---");
        for (Student s : comparatorSorted) {
            System.out.println(s);
        }

        System.out.println("\n--- 7. HashSet: перевірка унікальності ---");
        Set<Student> studentSet = new HashSet<>(students);
        System.out.println("Кількість елементів у ArrayList: " + students.size());
        System.out.println("Кількість елементів у HashSet:   " + studentSet.size());

        Student duplicate = new Student(1, "Дублікат", 99);
        boolean added = studentSet.add(duplicate);
        System.out.println("Спроба додати студента з id=1 (дублікат): " + (added ? "додано" : "не додано (дублікат)"));
        System.out.println("Кількість елементів у HashSet після спроби: " + studentSet.size());

        System.out.println("\n--- 8. HashMap ---");
        Map<Integer, Student> studentMap = new HashMap<>();
        for (Student s : students) {
            studentMap.put(s.getId(), s);
        }
        System.out.println("Кількість елементів у HashMap: " + studentMap.size());
        System.out.println("Пошук за ключем 5: " + studentMap.get(5));
        System.out.println("Пошук за ключем 20: " + studentMap.get(20));

        System.out.println("\n--- 9-10. Продуктивність HashMap (нормальний hashCode) ---");
        int[] sizes = {50, 1000, 10000};
        for (int size : sizes) {
            benchmarkNormalHashMap(size);
        }

        System.out.println("\n--- 11-12. Експеримент із колізіями (деградований hashCode) ---");
        for (int size : sizes) {
            benchmarkDegradedHashMap(size);
        }

        System.out.println("\n--- Порівняльна таблиця ---");
        System.out.printf("%-12s | %-30s | %-30s%n", "Розмір", "Нормальний hashCode (нс)", "Деградований hashCode (нс)");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 76; i++) sb.append("-");
        System.out.println(sb.toString());
        for (int size : sizes) {
            long normalTime = measureNormalGet(size);
            long degradedTime = measureDegradedGet(size);
            System.out.printf("%-12d | %-30d | %-30d%n", size, normalTime, degradedTime);
        }

        System.out.println("\n--- Висновок ---");
        System.out.println("При нормальному hashCode() пошук у HashMap відбувається за O(1).");
        System.out.println("При деградованому hashCode() (return 1) всі елементи потрапляють в один бакет,");
        System.out.println("що перетворює пошук на O(n) і суттєво знижує продуктивність.");
    }

    private static void benchmarkNormalHashMap(int size) {
        Map<Student, String> map = new HashMap<>();
        Random rnd = new Random(123);
        Student searchStudent = null;
        for (int i = 0; i < size; i++) {
            Student s = new Student(i, "Student" + i, 60 + rnd.nextInt(41));
            map.put(s, "value" + i);
            if (i == size / 2) searchStudent = s;
        }

        for (int i = 0; i < 1000; i++) map.get(searchStudent);

        int iterations = 10000;
        long start = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            map.get(searchStudent);
        }
        long end = System.nanoTime();
        long avgTime = (end - start) / iterations;

        System.out.printf("  Розмір: %-6d | Середній час get(): %d нс%n", size, avgTime);
    }

    private static void benchmarkDegradedHashMap(int size) {
        Map<StudentDegraded, String> map = new HashMap<>();
        Random rnd = new Random(123);
        StudentDegraded searchStudent = null;
        for (int i = 0; i < size; i++) {
            StudentDegraded s = new StudentDegraded(i, "Student" + i, 60 + rnd.nextInt(41));
            map.put(s, "value" + i);
            if (i == size / 2) searchStudent = s;
        }

        for (int i = 0; i < 1000; i++) map.get(searchStudent);

        int iterations = 10000;
        long start = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            map.get(searchStudent);
        }
        long end = System.nanoTime();
        long avgTime = (end - start) / iterations;

        System.out.printf("  Розмір: %-6d | Середній час get(): %d нс%n", size, avgTime);
    }

    private static long measureNormalGet(int size) {
        Map<Student, String> map = new HashMap<>();
        Random rnd = new Random(123);
        Student searchStudent = null;
        for (int i = 0; i < size; i++) {
            Student s = new Student(i, "Student" + i, 60 + rnd.nextInt(41));
            map.put(s, "value" + i);
            if (i == size / 2) searchStudent = s;
        }
        for (int i = 0; i < 1000; i++) map.get(searchStudent);

        int iterations = 10000;
        long start = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            map.get(searchStudent);
        }
        return (System.nanoTime() - start) / iterations;
    }

    private static long measureDegradedGet(int size) {
        Map<StudentDegraded, String> map = new HashMap<>();
        Random rnd = new Random(123);
        StudentDegraded searchStudent = null;
        for (int i = 0; i < size; i++) {
            StudentDegraded s = new StudentDegraded(i, "Student" + i, 60 + rnd.nextInt(41));
            map.put(s, "value" + i);
            if (i == size / 2) searchStudent = s;
        }
        for (int i = 0; i < 1000; i++) map.get(searchStudent);

        int iterations = 10000;
        long start = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            map.get(searchStudent);
        }
        return (System.nanoTime() - start) / iterations;
    }
}
