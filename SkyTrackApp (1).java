import java.util.ArrayList;
import java.util.Scanner;

/**
 * SkyTrack Aviation Training Academy - console application.
 * Registers PPL/CPL students, logs flight hours and theory scores,
 * and reports each student's Certification Readiness Index (CRI).
 */
public class SkyTrackApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final ArrayList<Student> students = new ArrayList<>();

    // ------------------------------------------------------------------
    // Program entry point
    // ------------------------------------------------------------------
    public static void main(String[] args) {
        String userName = readName("Enter your name to continue: ",
                "Name must contain letters and spaces only.");
        System.out.println("Welcome, " + userName + ".");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Select an option: ");

            switch (choice) {
                case "1": registerStudent();   break;
                case "2": viewProfile();       break;
                case "3": logFlightHours();    break;
                case "4": updateTheoryScore(); break;
                case "5": viewProgressReport(); break;
                case "6": viewRemainingHours(); break;
                case "7": running = false;     break;
                default:  System.out.println("Invalid option.");
            }
        }

        System.out.println("Goodbye.");
        scanner.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("--- SkyTrack Aviation Training Academy ---");
        System.out.println("1. Register Student");
        System.out.println("2. View Student Profile");
        System.out.println("3. Log Flight Hours");
        System.out.println("4. Update Theory Score");
        System.out.println("5. View Progress Report");
        System.out.println("6. View Remaining Flight Hours");
        System.out.println("7. Exit");
    }

    // ------------------------------------------------------------------
    // Input helpers (one place for reading + validating input)
    // ------------------------------------------------------------------

    /** Prints a prompt and returns the trimmed line. Exits cleanly if input ends. */
    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.out.println("Input closed. Goodbye.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    /** Keeps asking until the person enters letters and spaces only. */
    private static String readName(String prompt, String errorMessage) {
        while (true) {
            String input = readLine(prompt);
            if (input.matches("[A-Za-z ]+")) {
                return input.replaceAll("\\s+", " "); // tidy repeated spaces
            }
            System.out.println(errorMessage);
        }
    }

    /** Keeps asking until the person enters a whole number above zero. */
    private static int readPositiveInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                int value = Integer.parseInt(input);
                if (value > 0) {
                    return value;
                }
                System.out.println("Must be a positive whole number.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number.");
            }
        }
    }

    /**
     * Keeps asking until the person enters a plain decimal number between min and max.
     * The pattern check stops Java's parseDouble from accepting things like
     * "NaN", "Infinity" or "5d".
     */
    private static double readDouble(String prompt, double min, double max, String rangeMessage) {
        while (true) {
            String input = readLine(prompt);
            if (!input.matches("-?\\d+(\\.\\d+)?")) {
                System.out.println("Invalid number.");
                continue;
            }
            double value = Double.parseDouble(input);
            if (Double.isInfinite(value)) {
                System.out.println("Invalid number.");
            } else if (value < min || value > max) {
                System.out.println(rangeMessage);
            } else {
                return value;
            }
        }
    }

    // ------------------------------------------------------------------
    // Student lookup
    // ------------------------------------------------------------------
    private static Student findStudent(String name) {
        for (Student s : students) {
            if (s.getName().equalsIgnoreCase(name)) {
                return s;
            }
        }
        return null;
    }

    private static Student selectStudent() {
        String name = readLine("Enter student name: ").replaceAll("\\s+", " ");
        Student student = findStudent(name);
        if (student == null) {
            System.out.println("Student not found.");
        }
        return student;
    }

    // ------------------------------------------------------------------
    // Menu actions
    // ------------------------------------------------------------------
    private static void registerStudent() {
        String name = readName("Student name: ", "Invalid name. Letters and spaces only.");

        if (findStudent(name) != null) {
            System.out.println("A student with that name is already registered.");
            return;
        }

        int age = readPositiveInt("Age: ");

        String contact;
        while (true) {
            contact = readLine("Contact number (digits only): ");
            if (contact.matches("\\d+")) {
                break;
            }
            System.out.println("Invalid contact number.");
        }

        String programme;
        while (true) {
            programme = readLine("Programme (PPL/CPL): ").toUpperCase();
            if (programme.equals("PPL") || programme.equals("CPL")) {
                break;
            }
            System.out.println("Enter PPL or CPL.");
        }

        double flightHours = readDouble("Flight hours completed: ", 0, Double.MAX_VALUE,
                "Flight hours cannot be negative.");
        double theoryScore = readDouble("Theory exam score (0-100): ", 0, 100,
                "Score must be between 0 and 100.");

        Student student = programme.equals("PPL")
                ? new PPLStudent(name, age, contact, flightHours, theoryScore)
                : new CPLStudent(name, age, contact, flightHours, theoryScore);

        students.add(student);
        System.out.println(name + " registered successfully.");
    }

    private static void viewProfile() {
        Student student = selectStudent();
        if (student != null) {
            student.displayProfile();
        }
    }

    private static void logFlightHours() {
        Student student = selectStudent();
        if (student == null) {
            return;
        }
        double hours = readDouble("Hours to add: ", 0, Double.MAX_VALUE,
                "Flight hours cannot be negative.");
        student.addFlightHours(hours);
        System.out.printf("Updated flight hours: %.1f%n", student.getFlightHours());
    }

    private static void updateTheoryScore() {
        Student student = selectStudent();
        if (student == null) {
            return;
        }
        double score = readDouble("New theory score: ", 0, 100,
                "Score must be between 0 and 100.");
        student.setTheoryScore(score);
        System.out.printf("Updated theory score: %.1f%%%n", student.getTheoryScore());
    }

    private static void viewProgressReport() {
        Student student = selectStudent();
        if (student == null) {
            return;
        }
        student.displayProgress();
        System.out.println(getStatusMessage(student.getReadinessStatus()));
    }

    private static String getStatusMessage(String status) {
        switch (status) {
            case Student.NOT_READY:
                return "Focus on accumulating flight hours and revising theory.";
            case Student.IN_PROGRESS:
                return "Good progress. Continue practising and preparing for your certification.";
            case Student.EXAM_READY:
                return "Congratulations! You are ready to book your certification examination.";
            default:
                return "";
        }
    }

    private static void viewRemainingHours() {
        Student student = selectStudent();
        if (student == null) {
            return;
        }
        double remaining = student.getRequiredHours() - student.getFlightHours();
        if (remaining <= 0) {
            System.out.println("Minimum flight hour requirement already met.");
        } else {
            System.out.printf("%.1f hours remaining to meet the minimum requirement.%n", remaining);
        }
    }
}

// ----------------------------------------------------------------------
// Interface: anything that can be scored and given a readiness status
// ----------------------------------------------------------------------
interface ProgressTracker {
    double calculateCRI();
    String getReadinessStatus();
}

// ----------------------------------------------------------------------
// Base class shared by PPL and CPL students
// ----------------------------------------------------------------------
abstract class Student implements ProgressTracker {

    static final String NOT_READY   = "Not Ready";
    static final String IN_PROGRESS = "In Progress";
    static final String EXAM_READY  = "Exam Ready";

    private static final double HOURS_WEIGHT = 50;
    private static final double THEORY_WEIGHT = 50;
    private static final double IN_PROGRESS_THRESHOLD = 40;
    private static final double EXAM_READY_THRESHOLD = 75;

    private String name;
    private int age;
    private String contact;
    private final String programme;
    private double flightHours;
    private double theoryScore;

    public Student(String name, int age, String contact, String programme,
                   double flightHours, double theoryScore) {
        setName(name);
        setAge(age);
        setContact(contact);
        this.programme = programme;
        setFlightHours(flightHours);
        setTheoryScore(theoryScore);
    }

    // Setters are final because the constructor calls them; a subclass must
    // not be able to override them and break validation.
    public final void setName(String name) {
        if (name == null || !name.matches("[A-Za-z ]+")) {
            throw new IllegalArgumentException("Name must contain letters and spaces only");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public final void setAge(int age) {
        if (age <= 0) {
            throw new IllegalArgumentException("Age must be a positive whole number");
        }
        this.age = age;
    }

    public int getAge() {
        return age;
    }

    public final void setContact(String contact) {
        if (contact == null || !contact.matches("\\d+")) {
            throw new IllegalArgumentException("Contact number must contain digits only");
        }
        this.contact = contact;
    }

    public String getContact() {
        return contact;
    }

    public String getProgramme() {
        return programme;
    }

    public final void setFlightHours(double hours) {
        if (Double.isNaN(hours) || Double.isInfinite(hours) || hours < 0) {
            throw new IllegalArgumentException("Flight hours must be a number that is not negative");
        }
        this.flightHours = hours;
    }

    public double getFlightHours() {
        return flightHours;
    }

    public void addFlightHours(double hours) {
        setFlightHours(flightHours + validateHoursToAdd(hours));
    }

    private double validateHoursToAdd(double hours) {
        if (Double.isNaN(hours) || Double.isInfinite(hours) || hours < 0) {
            throw new IllegalArgumentException("Flight hours must be a number that is not negative");
        }
        return hours;
    }

    public final void setTheoryScore(double score) {
        if (Double.isNaN(score) || score < 0 || score > 100) {
            throw new IllegalArgumentException("Theory score must be between 0 and 100");
        }
        this.theoryScore = score;
    }

    public double getTheoryScore() {
        return theoryScore;
    }

    /** Minimum flight hours needed for this programme. */
    public abstract int getRequiredHours();

    /**
     * CRI = (hours / required hours) x 50 + (theory / 100) x 50.
     * The hours part is capped at its full 50 points so extra hours
     * can never push the CRI above 100.
     */
    @Override
    public double calculateCRI() {
        double hoursRatio = Math.min(flightHours / getRequiredHours(), 1.0);
        double hoursComponent = hoursRatio * HOURS_WEIGHT;
        double theoryComponent = (theoryScore / 100) * THEORY_WEIGHT;
        return hoursComponent + theoryComponent;
    }

    @Override
    public String getReadinessStatus() {
        double cri = calculateCRI();
        if (cri < IN_PROGRESS_THRESHOLD) {
            return NOT_READY;
        } else if (cri < EXAM_READY_THRESHOLD) {
            return IN_PROGRESS;
        } else {
            return EXAM_READY;
        }
    }

    /** One-line summary: name, CRI and status. */
    public void displayProgress() {
        System.out.printf("%n%s - CRI: %.2f - Status: %s%n", name, calculateCRI(), getReadinessStatus());
    }

    /** Summary plus all personal and training details. */
    public void displayProfile() {
        displayProgress();
        System.out.println("Age: " + age);
        System.out.println("Contact: " + contact);
        System.out.println("Programme: " + programme);
        System.out.printf("Flight Hours: %.1f / %d%n", flightHours, getRequiredHours());
        System.out.printf("Theory Score: %.1f%%%n", theoryScore);
    }
}

class PPLStudent extends Student {

    public PPLStudent(String name, int age, String contact, double flightHours, double theoryScore) {
        super(name, age, contact, "PPL", flightHours, theoryScore);
    }

    @Override
    public int getRequiredHours() {
        return 45;
    }
}

class CPLStudent extends Student {

    public CPLStudent(String name, int age, String contact, double flightHours, double theoryScore) {
        super(name, age, contact, "CPL", flightHours, theoryScore);
    }

    @Override
    public int getRequiredHours() {
        return 200;
    }
}
