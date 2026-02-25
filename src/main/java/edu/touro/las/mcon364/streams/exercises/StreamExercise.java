package edu.touro.las.mcon364.streams.exercises;

import java.util.*;
import java.util.stream.*;
// Random: Lambda: s -> s.length() is equal to
//Method Reference: String::length
//order -> order.customerId(), AKA CustomerOrder::customerId
/**
 * In-Class Exercise: Working with Streams
 * Time: ~40 minutes
 * This exercise focuses on applying stream operations to analyze a gradebook
 * represented as a Map<String, List<Integer>> where:
 * - Key: Student name
 * - Value: List of grades (0-100)
 * Complete all methods marked with TODO.
 * Use stream operations - no explicit loops allowed!
 * 
 * See EXERCISES_README.md for detailed instructions.
 */
public class StreamExercise {
    // The gradebook: student name -> list of grades
    private final Map<String, List<Integer>> gradebook;
    /**
     * Constructor initializes the gradebook with sample data.
     */
    public StreamExercise() {
        gradebook = new LinkedHashMap<>();
        gradebook.put("Alice", List.of(95, 87, 92, 88, 91));
        gradebook.put("Bob", List.of(78, 82, 75, 80, 79));
        gradebook.put("Carol", List.of(92, 95, 98, 94, 100));
        gradebook.put("David", List.of(65, 70, 68, 72, 66));
        gradebook.put("Eva", List.of(88, 85, 90, 87, 89));
        gradebook.put("Frank", List.of(55, 60, 58, 62, 52));
        gradebook.put("Grace", List.of(100, 98, 95, 97, 99));
        gradebook.put("Henry", List.of(72, 75, 70, 78, 74));
    }
    
    // =========================================================================
    // PART 1: Basic Queries
    // =========================================================================
    
    /**
     * Task 1.1: Return a sorted list of all student names.
     * 
     * Expected output: [Alice, Bob, Carol, David, Eva, Frank, Grace, Henry]
     */
    public List<String> getAllStudentNames() {
        // TODO: Implement using streams
        // Hint: Use keySet().stream() and sorted()
        return gradebook.keySet().stream().sorted().toList();
    }
    
    /**
     * Task 1.2: Count the total number of students.
     * 
     * Expected output: 8
     */
    public long countStudents() {
        // TODO: Implement using streams
        return gradebook.keySet().stream().count();
    }

    /**
     * Task 1.3: Get grades for a specific student.
     * Return an empty list if the student is not found.
     *
     * Example:
     *   getStudentGrades("Alice")   -> [95, 87, 92, 88, 91]
     *   getStudentGrades("Unknown") -> []
     *
     * Implementation Requirements:
     *
     * 1. Do NOT return null.
     * 2. Use Optional to safely handle the possibility that the student
     *    may not exist in the map.
     */
    public List<Integer> getStudentGrades(String studentName) {

        // TODO:
        // 1. Retrieve the value from the map using gradebook.get(studentName)
        // 2. Wrap it in Optional.ofNullable(...)
        // 3. Use orElse(...) to return an empty list if null

        // we need the Optional.ofNullable to make the list on the right into an Optional
        Optional<List<Integer>>  gradeList = Optional.ofNullable(gradebook.get(studentName));

        return gradeList.orElse(new ArrayList<>());
    }
    // =========================================================================
    // PART 2: Grade Analysis
    // =========================================================================
    
    /**
     * Task 2.1: Calculate the average grade for a specific student.
     * Return 0.0 if student not found.
     * 
     * Example: calculateAverage("Alice") -> 90.6
     * Example: calculateAverage("Unknown") -> 0.0
     */
    /**
     * When you call .stream() on an Optional<List<Integer>>, you aren't getting a stream
     * of the grades. You are getting a stream of the list itself. It's a stream with one single
     * item in it: the List.
     * Because a List is not an Integer, you can't call intValue() on it.
     * To fix this, you need to "flatten" that list into a stream of its individual
     * numbers using flatMap.
     */
    public double calculateAverage(String studentName) {
        // TODO: Implement using streams
        // Hint: Use mapToInt() and average()
        Optional<List<Integer>>  gradeList = Optional.ofNullable(gradebook.get(studentName));

        return gradeList.stream()            // Stream<List<Integer>>
                .flatMap(List::stream)       // Stream<Integer>
                .mapToInt(Integer::intValue) // Unbox Integer to int
                .average()                   // Returns an OptionalDouble - so we NEED the orElse
                                             // so java knows what to do if there are no values in the list
                .orElse(0.0);                // Default to 0 if list is empty
    }
    /**
     * we could have simply done this also:
     * return getStudentGrades(studentName) // Reuse the method from Task 1.3 so we avoid nulls
     *         .stream()                    // we ensured name existed there so dont need to do it again
     *         .mapToInt(Integer::intValue)     // Convert Integer objects to primitive ints
     *         .average()
     *         .orElse(0.0);
     */
    
    /**
     * Task 2.2: Flatten all grades into a single sorted list.
     * 
     * Expected: A sorted list of all grades from all students
     */
    public List<Integer> getAllGradesFlattened() {
        // TODO: Implement using streams
        // Hint: Use flatMap() to flatten the lists
        return gradebook.values().stream()        // Stream<List<Integer>>
                .flatMap(List::stream)            // Stream<Integer>
                .sorted()                     // Sort the numbers while they are in the stream
                .toList();                   // Collect them into the final List
    }
    
    /**
     * Task 2.3: Find the highest grade across all students.
     * 
     * Expected output: 100 (Grace has perfect scores)
     *
     *
     * You use flatMap whenever you have a "Stream of Containers" (like a Stream of Lists, Sets,
     * or Optionals) but you actually want to work with the items inside those containers.
     * Without flatMap, you’re trying to sort or average the "boxes" themselves.
     * With flatMap, you’re dumping the contents of all those boxes onto a single conveyor belt.
     *
     */
    public int findHighestGrade() {
        // TODO: Implement using streams
        // Hint: Flatten first, then find max
        return gradebook.values().stream().    // we got the values (Collection of Lists)
                flatMap(List::stream).         // then we open the 'boxes' with flatMap
                max(Integer::compareTo).     // Integer::compareTo tells Java to use the standard numerical order. We can do Double::compareTo for Doubles
                orElse(0);             // max returns an Optional so we need to deal with it
                                             // if thees a value, we need to unbox it. If not, we return 0

    }
    
    /**
     * Task 2.4: Find the lowest grade across all students.
     * 
     * Expected output: 52 (Frank's lowest)
     */
    public int findLowestGrade() {
        // TODO: Implement using streams
        return gradebook.values().stream()
                .flatMap(List::stream)
                .min(Integer::compareTo)
                .orElse(0);
    }
    
    /**
     * Task 2.5: Count total number of grades across all students.
     * 
     * Expected output: 40 (8 students × 5 grades each)
     */
    public long getTotalGradeCount() {
        // TODO: Implement using streams
        // Hint: You can use flatMap and count, or sum the sizes
        return gradebook.values().stream()
                .flatMap(List::stream)
                .count(); // count() returns a 'long'
    }
    
    // =========================================================================
    // PART 3: Filtering and Grouping
    // =========================================================================
    
    /**
     * Task 3.1: Get names of students whose average is >= threshold.
     * 
     * Example: getPassingStudents(80) -> [Alice, Carol, Eva, Grace]
     *
     * SEE Task 3.2 for alternative way.
     */
    public List<String> getPassingStudents(double threshold) {
        // TODO: Implement using streams
        // Hint: Filter entries based on average of their grades
        // we first filter entries, then we collect keys

        return gradebook.entrySet().stream()
            // First we need to filter: calculate average of the list (value) and compare to threshold
            .filter(entry -> entry.getValue().stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0) >= threshold)
                // Then we will: Map: transform the Entry object into just the String (name)
                .map(Map.Entry::getKey)
                // and last we will collect - turn the stream of names into a List
                .toList();
    }
    
    /**
     * Task 3.2: Get names of students whose average is < threshold.
     * 
     * Example: getFailingStudents(70) -> [Frank]
     *
     * see Task 3.1 for alternative way
     */
    public List<String> getFailingStudents(double threshold) {
        // TODO: Implement using streams
        return gradebook.entrySet().stream()
                // we will use the student's name (the Key) to get their average
                .filter(entry -> calculateAverage(entry.getKey())<threshold)
                //if the filter passes we keep only the name
                .map(Map.Entry::getKey)
                .toList();
    }
    
    /**
     * Task 3.3: Group students by letter grade based on their average.
     * 
     * Grading scale:
     * - "A": 90+
     * - "B": 80-89
     * - "C": 70-79
     * - "D": 60-69
     * - "F": below 60
     * 
     * Expected output structure:
     * {
     *   "A" -> [Alice, Carol, Grace],
     *   "B" -> [Eva],
     *   "C" -> [Bob, Henry],
     *   "D" -> [David],
     *   "F" -> [Frank]
     * }
     */

    public Map<String, List<String>> groupByPerformance() {
        // TODO: Implement using streams
        // Hint: Use Collectors.groupingBy() with a classifier function
        // The sorter picks up a name- for example alice. Then the classifier (calculateAvg)
        // runs to determine which bucket alice should go into: A, B, C, D, or F.
        // Then the sorter goes to the next name
        // the groupingBy is automatically adding the items to their respective lists
        return gradebook.keySet().stream()
                .collect(Collectors.groupingBy(
                        name -> {
                            double avg = calculateAverage(name);
                            if (avg >= 90) return "A";
                            if (avg >= 80) return "B";
                            if (avg >= 70) return "C";
                            if (avg >= 60) return "D";
                            return "F";
                        }
                ));
    }
    
    /**
     * Task 3.4: Create a map of student name to their average grade.
     * 
     * Expected: {Alice=90.6, Bob=78.8, Carol=95.8, ...}
     */
    public Map<String, Double> getStudentAverages() {
        // TODO: Implement using streams
        // Hint: Use Collectors.toMap() with a value mapper that calculates average
        return gradebook.keySet().stream()
                .collect(Collectors.toMap(
                        name -> name,  //key mapper
                         name -> calculateAverage(name) //value mapper
                ));
    }
    
    /**
     * Task 3.5: Find the name of the student with the highest average.
     * 
     * Expected output: "Grace" (average 97.8)
     */
    public String findTopPerformer() {
        // TODO: Implement using streams
        // Hint: Use max() with a comparator based on average
        // B4 we used Integer::compareTo bc we already looking at the numbers..
        // Now- we are looking at Strings (names), but we don't want to sort them alphabetically,
        // we want to sort them by a derived value- their avg.
        // So the Comparator.comparingDouble tells Java: Don't look at the Strings themselves.
        // Instead, run this function on each String to get a double, and compare those doubles.
        // we are dealing with the keySet so we have a collection of Strings on our conveyor belt
        // so when we call max(), we are not getting the highest avg, rather we are getting
        // the highest name based on its average.

        return gradebook.keySet().stream()
                .max(Comparator.comparingDouble(name -> calculateAverage(name)))
                // Return the name, or an empty string if no students exist
                .orElse("");
    }

    // =========================================================================
    // BONUS CHALLENGES
    // =========================================================================

    /**
     * Bonus 1: Find all students who have at least one perfect score (100).
     * 
     * Expected: [Carol, Grace]
     */
    public List<String> getStudentsWithPerfectScore() {
        // TODO: Implement if time permits
        return null;
    }
    
    /**
     * Bonus 2: Calculate the class average (average of ALL grades).
     * 
     * Expected: approximately 81.275
     */
    public double calculateClassAverage() {
        // TODO: Implement if time permits
        return 0.0;
    }
    
    /**
     * Bonus 3: Find the student with the most consistent grades
     * (lowest standard deviation).
     * 
     * Hint: Standard deviation = sqrt(sum((x - mean)^2) / n)
     */
    public String findMostConsistentStudent() {
        // TODO: Implement if time permits
        return null;
    }
    
    // =========================================================================
    // HELPER METHOD - Letter grade classifier
    // =========================================================================
    
    /**
     * Helper method to convert numeric average to letter grade.
     * You may use this in your groupByPerformance() implementation.
     */
    private String getLetterGrade(double average) {
        if (average >= 90) return "A";
        if (average >= 80) return "B";
        if (average >= 70) return "C";
        if (average >= 60) return "D";
        return "F";
    }
    
    // =========================================================================
    // MAIN METHOD - Test your implementations
    // =========================================================================
    
    public static void main(String[] args) {
        StreamExercise exercise = new StreamExercise();
        
        System.out.println("=".repeat(60));
        System.out.println("STREAM EXERCISE - Testing Your Implementations");
        System.out.println("=".repeat(60));
        
        // Part 1: Basic Queries
        System.out.println("\n--- PART 1: Basic Queries ---");
        System.out.println("1.1 All student names: " + exercise.getAllStudentNames());
        // Expected: [Alice, Bob, Carol, David, Eva, Frank, Grace, Henry]
        
        System.out.println("1.2 Student count: " + exercise.countStudents());
        // Expected: 8
        
        System.out.println("1.3 Alice's grades: " + exercise.getStudentGrades("Alice"));
        // Expected: [95, 87, 92, 88, 91]
        
        System.out.println("1.3 Unknown's grades: " + exercise.getStudentGrades("Unknown"));
        // Expected: []
        
        // Part 2: Grade Analysis
        System.out.println("\n--- PART 2: Grade Analysis ---");
        System.out.println("2.1 Alice's average: " + exercise.calculateAverage("Alice"));
        // Expected: 90.6
        
        System.out.println("2.2 All grades flattened: " + exercise.getAllGradesFlattened());
        // Expected: Sorted list of all 40 grades
        
        System.out.println("2.3 Highest grade: " + exercise.findHighestGrade());
        // Expected: 100
        
        System.out.println("2.4 Lowest grade: " + exercise.findLowestGrade());
        // Expected: 52
        
        System.out.println("2.5 Total grade count: " + exercise.getTotalGradeCount());
        // Expected: 40
        
        // Part 3: Filtering and Grouping
        System.out.println("\n--- PART 3: Filtering and Grouping ---");
        System.out.println("3.1 Passing students (>=80): " + exercise.getPassingStudents(80));
        // Expected: [Alice, Carol, Eva, Grace]
        
        System.out.println("3.2 Failing students (<70): " + exercise.getFailingStudents(70));
        // Expected: [Frank]
        
        System.out.println("3.3 Grouped by performance: " + exercise.groupByPerformance());
        // Expected: {A=[Alice, Carol, Grace], B=[Eva], C=[Bob, Henry], D=[David], F=[Frank]}
        
        System.out.println("3.4 Student averages: " + exercise.getStudentAverages());
        // Expected: Map with each student's average
        
        System.out.println("3.5 Top performer: " + exercise.findTopPerformer());
        // Expected: Grace
        
        // Bonus Challenges
        System.out.println("\n--- BONUS CHALLENGES ---");
        System.out.println("Bonus 1 - Perfect scores: " + exercise.getStudentsWithPerfectScore());
        // Expected: [Carol, Grace]
        
        System.out.println("Bonus 2 - Class average: " + exercise.calculateClassAverage());
        // Expected: ~80.625
        
        System.out.println("Bonus 3 - Most consistent: " + exercise.findMostConsistentStudent());
        // Expected: Eva or Alice (low variance)
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Check your results against the expected values above!");
        System.out.println("=".repeat(60));
    }
}
