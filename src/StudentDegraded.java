import java.util.Objects;

public class StudentDegraded implements Comparable<StudentDegraded> {
    private int id;
    private String name;
    private double grade;

    public StudentDegraded(int id, String name, double grade) {
        this.id = id;
        this.name = name;
        this.grade = grade;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getGrade() {
        return grade;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        StudentDegraded student = (StudentDegraded) o;
        return id == student.id;
    }

    @Override
    public int hashCode() {
        return 1;
    }

    @Override
    public int compareTo(StudentDegraded other) {
        return this.name.compareTo(other.name);
    }

    @Override
    public String toString() {
        return "StudentDegraded{id=" + id + ", name='" + name + "', grade=" + grade + "}";
    }
}
