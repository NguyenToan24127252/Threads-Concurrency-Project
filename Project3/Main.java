import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.ForkJoinPool;

/**
 * Main driver class for Fork-Join Sorting Application.
 * 
 * Demonstrates parallel sorting using Fork-Join framework with
 * QuickSort and MergeSort implementations.
 * 
 * Features:
 * - Parallel QuickSort using ForkJoinPool
 * - Parallel MergeSort using ForkJoinPool
 * - Performance comparison
 * - ANSI colored terminal output
 * 
 * @author Senior Java Concurrency Engineer
 * @version 1.0
 * @since Java 17
 */
public class Main {
    
    // ANSI Color Codes for terminal output
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String CYAN = "\u001B[36m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String BOLD = "\u001B[1m";
    
    // Array size for demonstration
    private static final int ARRAY_SIZE = 10000;
    
    // Random number generator for test data
    private static final Random random = new Random(42); // Fixed seed for reproducibility
    
    public static void main(String[] args) {
        try {
            printBanner();
            
            // Generate random test data
            Integer[] originalArray = generateRandomArray(ARRAY_SIZE);
            
            // Print original array (first 50 elements for readability)
            printArray("ORIGINAL ARRAY", originalArray, YELLOW, 50);
            
            System.out.println();
            
            // Test QuickSort
            Integer[] quickSortArray = Arrays.copyOf(originalArray, originalArray.length);
            long quickSortTime = runQuickSort(quickSortArray);
            
            System.out.println();
            
            // Test MergeSort
            Integer[] mergeSortArray = Arrays.copyOf(originalArray, originalArray.length);
            long mergeSortTime = runMergeSort(mergeSortArray);
            
            System.out.println();
            
            // Verify both sorts produced correct results
            verifyResults(quickSortArray, mergeSortArray);
            
            // Print performance comparison
            printPerformanceComparison(quickSortTime, mergeSortTime);
            
            System.out.println();
            printFooter();
            
        } catch (Exception e) {
            System.err.println(RED + "ERROR: " + e.getMessage() + RESET);
            e.printStackTrace();
        }
    }
    
    /**
     * Generates a random array of Integer values.
     * 
     * @param size The size of the array
     * @return Array of random integers
     */
    private static Integer[] generateRandomArray(int size) {
        Integer[] array = new Integer[size];
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(10000); // Random values between 0 and 9999
        }
        return array;
    }
    
    /**
     * Runs QuickSort using ForkJoinPool.
     * 
     * @param array The array to sort
     * @return Execution time in nanoseconds
     */
    private static long runQuickSort(Integer[] array) {
        System.out.println(BOLD + GREEN + "═════════════════════════════════════════════════════" + RESET);
        System.out.println(BOLD + GREEN + "          FORK-JOIN QUICK SORT                       " + RESET);
        System.out.println(BOLD + GREEN + "═════════════════════════════════════════════════════" + RESET);
        System.out.println();
        
        // Create ForkJoinPool (uses available processors by default)
        ForkJoinPool pool = new ForkJoinPool();
        
        try {
            System.out.println("Starting QuickSort with " + pool.getParallelism() + " parallel threads...");
            
            // Create the root task
            QuickSortTask<Integer> task = new QuickSortTask<>(array, 0, array.length - 1);
            
            // Measure execution time
            long startTime = System.nanoTime();
            
            // Execute the task
            pool.invoke(task);
            
            long endTime = System.nanoTime();
            long duration = endTime - startTime;
            
            System.out.println("QuickSort completed!");
            
            // Print sorted array (first 50 elements)
            printArray("QUICKSORT RESULT", array, GREEN, 50);
            
            // Print execution time
            System.out.println(MAGENTA + "Execution Time: " + formatTime(duration) + RESET);
            
            return duration;
            
        } finally {
            // Properly shutdown the pool
            pool.shutdown();
        }
    }
    
    /**
     * Runs MergeSort using ForkJoinPool.
     * 
     * @param array The array to sort
     * @return Execution time in nanoseconds
     */
    private static long runMergeSort(Integer[] array) {
        System.out.println(BOLD + CYAN + "═════════════════════════════════════════════════════" + RESET);
        System.out.println(BOLD + CYAN + "          FORK-JOIN MERGE SORT                       " + RESET);
        System.out.println(BOLD + CYAN + "═════════════════════════════════════════════════════" + RESET);
        System.out.println();
        
        // Create ForkJoinPool (uses available processors by default)
        ForkJoinPool pool = new ForkJoinPool();
        
        try {
            System.out.println("Starting MergeSort with " + pool.getParallelism() + " parallel threads...");
            
            // Create the root task
            MergeSortTask<Integer> task = new MergeSortTask<>(array, 0, array.length - 1);
            
            // Measure execution time
            long startTime = System.nanoTime();
            
            // Execute the task
            pool.invoke(task);
            
            long endTime = System.nanoTime();
            long duration = endTime - startTime;
            
            System.out.println("MergeSort completed!");
            
            // Print sorted array (first 50 elements)
            printArray("MERGESORT RESULT", array, CYAN, 50);
            
            // Print execution time
            System.out.println(MAGENTA + "Execution Time: " + formatTime(duration) + RESET);
            
            return duration;
            
        } finally {
            // Properly shutdown the pool
            pool.shutdown();
        }
    }
    
    /**
     * Prints an array with specified color and limit.
     * 
     * @param label The label for the array
     * @param array The array to print
     * @param color The ANSI color code
     * @param maxElements Maximum number of elements to display
     */
    private static void printArray(String label, Integer[] array, String color, int maxElements) {
        System.out.println(color + label + " (size = " + array.length + "):" + RESET);
        System.out.print(color + "[");
        
        int limit = Math.min(array.length, maxElements);
        for (int i = 0; i < limit; i++) {
            System.out.print(array[i]);
            if (i < limit - 1) {
                System.out.print(", ");
            }
        }
        
        if (array.length > maxElements) {
            System.out.print(", ... (" + (array.length - maxElements) + " more elements)");
        }
        
        System.out.println("]" + RESET);
    }
    
    /**
     * Formats time duration in a human-readable format.
     * 
     * @param nanos Time in nanoseconds
     * @return Formatted time string
     */
    private static String formatTime(long nanos) {
        double millis = nanos / 1_000_000.0;
        double seconds = nanos / 1_000_000_000.0;
        
        if (seconds >= 1.0) {
            return String.format("%.3f seconds (%.2f ms)", seconds, millis);
        } else {
            return String.format("%.2f ms (%,d ns)", millis, nanos);
        }
    }
    
    /**
     * Verifies that both sorting algorithms produced identical results.
     * 
     * @param quickSortArray Array sorted by QuickSort
     * @param mergeSortArray Array sorted by MergeSort
     */
    private static void verifyResults(Integer[] quickSortArray, Integer[] mergeSortArray) {
        boolean identical = Arrays.equals(quickSortArray, mergeSortArray);
        
        if (identical) {
            System.out.println(GREEN + "✓ VERIFICATION PASSED: Both sorts produced identical results." + RESET);
        } else {
            System.out.println(RED + "✗ VERIFICATION FAILED: Results differ!" + RESET);
        }
        
        // Verify array is actually sorted
        boolean sorted = isSorted(quickSortArray);
        if (sorted) {
            System.out.println(GREEN + "✓ SORT VERIFICATION: Array is correctly sorted." + RESET);
        } else {
            System.out.println(RED + "✗ SORT VERIFICATION: Array is NOT sorted correctly!" + RESET);
        }
    }
    
    /**
     * Checks if an array is sorted in ascending order.
     * 
     * @param array The array to check
     * @return true if sorted, false otherwise
     */
    private static boolean isSorted(Integer[] array) {
        for (int i = 0; i < array.length - 1; i++) {
            if (array[i] > array[i + 1]) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Prints a side-by-side performance comparison.
     * 
     * @param quickSortTime QuickSort execution time in nanoseconds
     * @param mergeSortTime MergeSort execution time in nanoseconds
     */
    private static void printPerformanceComparison(long quickSortTime, long mergeSortTime) {
        System.out.println();
        System.out.println(BOLD + MAGENTA + "═════════════════════════════════════════════════════" + RESET);
        System.out.println(BOLD + MAGENTA + "          PERFORMANCE COMPARISON                     " + RESET);
        System.out.println(BOLD + MAGENTA + "═════════════════════════════════════════════════════" + RESET);
        System.out.println();
        
        System.out.printf(MAGENTA + "%-25s : %s%n", "Array Size", RESET + ARRAY_SIZE);
        System.out.printf(MAGENTA + "%-25s : %s%n", "QuickSort Time", RESET + formatTime(quickSortTime));
        System.out.printf(MAGENTA + "%-25s : %s%n", "MergeSort Time", RESET + formatTime(mergeSortTime));
        System.out.println();
        
        // Calculate speedup
        double ratio = (double) quickSortTime / mergeSortTime;
        String faster = ratio > 1.0 ? "MergeSort" : "QuickSort";
        double speedup = Math.abs(ratio - 1.0) * 100;
        
        if (ratio > 1.0) {
            System.out.printf(GREEN + "MergeSort is %.2f%% faster than QuickSort%n" + RESET, speedup);
        } else if (ratio < 1.0) {
            System.out.printf(GREEN + "QuickSort is %.2f%% faster than MergeSort%n" + RESET, speedup);
        } else {
            System.out.println(GREEN + "Both algorithms performed equally!" + RESET);
        }
        
        System.out.println(MAGENTA + "═════════════════════════════════════════════════════" + RESET);
    }
    
    /**
     * Prints the application banner.
     */
    private static void printBanner() {
        System.out.println();
        System.out.println(BOLD + CYAN + "╔═══════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BOLD + CYAN + "║                                                       ║" + RESET);
        System.out.println(BOLD + CYAN + "║      FORK-JOIN SORTING APPLICATION                    ║" + RESET);
        System.out.println(BOLD + CYAN + "║      Java Concurrent Programming Demo                 ║" + RESET);
        System.out.println(BOLD + CYAN + "║                                                       ║" + RESET);
        System.out.println(BOLD + CYAN + "╚═══════════════════════════════════════════════════════╝" + RESET);
        System.out.println();
    }
    
    /**
     * Prints the application footer.
     */
    private static void printFooter() {
        System.out.println(BOLD + CYAN + "╔═══════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BOLD + CYAN + "║                                                       ║" + RESET);
        System.out.println(BOLD + CYAN + "║      FORK-JOIN SORTING DEMONSTRATION COMPLETE         ║" + RESET);
        System.out.println(BOLD + CYAN + "║      Thank you for using this application!            ║" + RESET);
        System.out.println(BOLD + CYAN + "║                                                       ║" + RESET);
        System.out.println(BOLD + CYAN + "╚═══════════════════════════════════════════════════════╝" + RESET);
    }
}