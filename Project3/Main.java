import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.ForkJoinPool;


public class Main {
    
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String CYAN = "\u001B[36m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String BOLD = "\u001B[1m";
    
    private static final int ARRAY_SIZE = 10000;
    private static final Random random = new Random(42);
    
    public static void main(String[] args) {
        try {
            printBanner();
            
            // Test case 1: Mảng ngẫu nhiên (default)
            System.out.println(BOLD + YELLOW + "═══════════════════════════════════════════════════════" + RESET);
            System.out.println(BOLD + YELLOW + "       TEST CASE 1: RANDOM ARRAY                       " + RESET);
            System.out.println(BOLD + YELLOW + "═══════════════════════════════════════════════════════" + RESET);
            System.out.println();
            
            Integer[] originalArray = generateRandomArray(ARRAY_SIZE);
            printArray("ORIGINAL ARRAY", originalArray, YELLOW, 50);
            
            System.out.println();
            
            Integer[] quickSortArray = Arrays.copyOf(originalArray, originalArray.length);
            long quickSortTime = runQuickSort(quickSortArray);
            
            System.out.println();
            
            Integer[] mergeSortArray = Arrays.copyOf(originalArray, originalArray.length);
            long mergeSortTime = runMergeSort(mergeSortArray);
            
            System.out.println();
            
            verifyResults(quickSortArray, mergeSortArray);
            printPerformanceComparison("Random Array", quickSortTime, mergeSortTime);
            
            // Chỉ chạy các test case còn lại nếu ARRAY_SIZE < 10000
            if (ARRAY_SIZE <= 10000) {
                // Test case 2: Mảng đảo ngược (reverse order)
                System.out.println();
                System.out.println(BOLD + YELLOW + "═══════════════════════════════════════════════════════" + RESET);
                System.out.println(BOLD + YELLOW + "       TEST CASE 2: REVERSE SORTED ARRAY               " + RESET);
                System.out.println(BOLD + YELLOW + "═══════════════════════════════════════════════════════" + RESET);
                System.out.println();
                
                Integer[] reverseArray = generateReverseArray(ARRAY_SIZE);
                printArray("REVERSE ARRAY", reverseArray, YELLOW, 50);
                System.out.println();
                
                Integer[] quickSortArray2 = Arrays.copyOf(reverseArray, reverseArray.length);
                long quickSortTime2 = runQuickSort(quickSortArray2);
                
                System.out.println();
                
                Integer[] mergeSortArray2 = Arrays.copyOf(reverseArray, reverseArray.length);
                long mergeSortTime2 = runMergeSort(mergeSortArray2);
                
                System.out.println();
                
                verifyResults(quickSortArray2, mergeSortArray2);
                printPerformanceComparison("Reverse Sorted Array", quickSortTime2, mergeSortTime2);
                
                // Test case 3: Mảng đã sắp xếp
                System.out.println();
                System.out.println(BOLD + YELLOW + "═══════════════════════════════════════════════════════" + RESET);
                System.out.println(BOLD + YELLOW + "       TEST CASE 3: ALREADY SORTED ARRAY               " + RESET);
                System.out.println(BOLD + YELLOW + "═══════════════════════════════════════════════════════" + RESET);
                System.out.println();
                
                Integer[] sortedArray = generateSortedArray(ARRAY_SIZE);
                printArray("SORTED ARRAY", sortedArray, YELLOW, 50);
                System.out.println();
                
                Integer[] quickSortArray3 = Arrays.copyOf(sortedArray, sortedArray.length);
                long quickSortTime3 = runQuickSort(quickSortArray3);
                
                System.out.println();
                
                Integer[] mergeSortArray3 = Arrays.copyOf(sortedArray, sortedArray.length);
                long mergeSortTime3 = runMergeSort(mergeSortArray3);
                
                System.out.println();
                
                verifyResults(quickSortArray3, mergeSortArray3);
                printPerformanceComparison("Already Sorted Array", quickSortTime3, mergeSortTime3);
                
                // Test case 4: Mảng có nhiều phần tử trùng lặp
                System.out.println();
                System.out.println(BOLD + YELLOW + "═══════════════════════════════════════════════════════" + RESET);
                System.out.println(BOLD + YELLOW + "       TEST CASE 4: ARRAY WITH MANY DUPLICATES         " + RESET);
                System.out.println(BOLD + YELLOW + "═══════════════════════════════════════════════════════" + RESET);
                System.out.println();
                
                Integer[] duplicateArray = generateArrayWithDuplicates(ARRAY_SIZE);
                printArray("DUPLICATE ARRAY", duplicateArray, YELLOW, 50);
                System.out.println();
                
                Integer[] quickSortArray4 = Arrays.copyOf(duplicateArray, duplicateArray.length);
                long quickSortTime4 = runQuickSort(quickSortArray4);
                
                System.out.println();
                
                Integer[] mergeSortArray4 = Arrays.copyOf(duplicateArray, duplicateArray.length);
                long mergeSortTime4 = runMergeSort(mergeSortArray4);
                
                System.out.println();
                
                verifyResults(quickSortArray4, mergeSortArray4);
                printPerformanceComparison("Array with Duplicates", quickSortTime4, mergeSortTime4);
                
                // Test case 5: Mảng có phần tử âm và dương
                System.out.println();
                System.out.println(BOLD + YELLOW + "═══════════════════════════════════════════════════════" + RESET);
                System.out.println(BOLD + YELLOW + "       TEST CASE 5: ARRAY WITH NEGATIVE & POSITIVE     " + RESET);
                System.out.println(BOLD + YELLOW + "═══════════════════════════════════════════════════════" + RESET);
                System.out.println();
                
                Integer[] mixedArray = generateMixedArray(ARRAY_SIZE);
                printArray("MIXED ARRAY", mixedArray, YELLOW, 50);
                System.out.println();
                
                Integer[] quickSortArray5 = Arrays.copyOf(mixedArray, mixedArray.length);
                long quickSortTime5 = runQuickSort(quickSortArray5);
                
                System.out.println();
                
                Integer[] mergeSortArray5 = Arrays.copyOf(mixedArray, mixedArray.length);
                long mergeSortTime5 = runMergeSort(mergeSortArray5);
                
                System.out.println();
                
                verifyResults(quickSortArray5, mergeSortArray5);
                printPerformanceComparison("Mixed Array", quickSortTime5, mergeSortTime5);
            } else {
                System.out.println();
                System.out.println(BOLD + YELLOW + "═══════════════════════════════════════════════════════" + RESET);
                System.out.println(BOLD + YELLOW + "  Array size > 10000: Only running first test case    " + RESET);
                System.out.println(BOLD + YELLOW + "═══════════════════════════════════════════════════════" + RESET);
            }
            
            System.out.println();
            printFooter();
            
        } catch (Exception e) {
            System.err.println(RED + "ERROR: " + e.getMessage() + RESET);
            e.printStackTrace();
        }
    }
    
    private static Integer[] generateRandomArray(int size) {
        Integer[] array = new Integer[size];
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(10000);
        }
        return array;
    }
    
    // Tạo mảng đã sắp xếp tăng dần
    private static Integer[] generateSortedArray(int size) {
        Integer[] array = new Integer[size];
        for (int i = 0; i < size; i++) {
            array[i] = i;
        }
        return array;
    }
    
    // Tạo mảng đã sắp xếp giảm dần (reverse)
    private static Integer[] generateReverseArray(int size) {
        Integer[] array = new Integer[size];
        for (int i = 0; i < size; i++) {
            array[i] = size - i;
        }
        return array;
    }
    
    // Tạo mảng có nhiều phần tử trùng lặp (chỉ có 10 giá trị khác nhau)
    private static Integer[] generateArrayWithDuplicates(int size) {
        Integer[] array = new Integer[size];
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(10); // Chỉ có giá trị từ 0-9
        }
        return array;
    }
    
    // Tạo mảng có cả số âm và dương
    private static Integer[] generateMixedArray(int size) {
        Integer[] array = new Integer[size];
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(20000) - 10000; // Giá trị từ -10000 đến 9999
        }
        return array;
    }
    
    // Chạy QuickSort với ForkJoinPool
    private static long runQuickSort(Integer[] array) {
        System.out.println(BOLD + GREEN + "═════════════════════════════════════════════════════" + RESET);
        System.out.println(BOLD + GREEN + "          FORK-JOIN QUICK SORT                       " + RESET);
        System.out.println(BOLD + GREEN + "═════════════════════════════════════════════════════" + RESET);
        System.out.println();
        
        ForkJoinPool pool = new ForkJoinPool();
        
        try {
            System.out.println("Starting QuickSort with " + pool.getParallelism() + " parallel threads...");
            
            QuickSortTask<Integer> task = new QuickSortTask<>(array, 0, array.length - 1);
            long startTime = System.nanoTime();
            pool.invoke(task);
            long endTime = System.nanoTime();
            long duration = endTime - startTime;
            
            System.out.println("QuickSort completed!");
            printArray("QUICKSORT RESULT", array, GREEN, 50);
            System.out.println(MAGENTA + "Execution Time: " + formatTime(duration) + RESET);
            
            return duration;
            
        } finally {
            // Properly shutdown the pool
            pool.shutdown();
        }
    }
    
    // Chạy MergeSort với ForkJoinPool
    private static long runMergeSort(Integer[] array) {
        System.out.println(BOLD + CYAN + "═════════════════════════════════════════════════════" + RESET);
        System.out.println(BOLD + CYAN + "          FORK-JOIN MERGE SORT                       " + RESET);
        System.out.println(BOLD + CYAN + "═════════════════════════════════════════════════════" + RESET);
        System.out.println();
        
        ForkJoinPool pool = new ForkJoinPool();
        
        try {
            System.out.println("Starting MergeSort with " + pool.getParallelism() + " parallel threads...");
            
            MergeSortTask<Integer> task = new MergeSortTask<>(array, 0, array.length - 1);
            long startTime = System.nanoTime();
            pool.invoke(task);
            long endTime = System.nanoTime();
            long duration = endTime - startTime;
            
            System.out.println("MergeSort completed!");
            printArray("MERGESORT RESULT", array, CYAN, 50);
            System.out.println(MAGENTA + "Execution Time: " + formatTime(duration) + RESET);
            
            return duration;
            
        } finally {
            pool.shutdown();
        }
    }
    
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
    
    private static String formatTime(long nanos) {
        double millis = nanos / 1_000_000.0;
        double seconds = nanos / 1_000_000_000.0;
        
        if (seconds >= 1.0) {
            return String.format("%.3f seconds (%.2f ms)", seconds, millis);
        } else {
            return String.format("%.2f ms (%,d ns)", millis, nanos);
        }
    }
    
    private static void verifyResults(Integer[] quickSortArray, Integer[] mergeSortArray) {
        boolean identical = Arrays.equals(quickSortArray, mergeSortArray);
        
        if (identical) {
            System.out.println(GREEN + "✓ VERIFICATION PASSED: Both sorts produced identical results." + RESET);
        } else {
            System.out.println(RED + "✗ VERIFICATION FAILED: Results differ!" + RESET);
        }
        
        boolean sorted = isSorted(quickSortArray);
        if (sorted) {
            System.out.println(GREEN + "✓ SORT VERIFICATION: Array is correctly sorted." + RESET);
        } else {
            System.out.println(RED + "✗ SORT VERIFICATION: Array is NOT sorted correctly!" + RESET);
        }
    }
    
    private static boolean isSorted(Integer[] array) {
        for (int i = 0; i < array.length - 1; i++) {
            if (array[i] > array[i + 1]) {
                return false;
            }
        }
        return true;
    }
    
    private static void printPerformanceComparison(String testCaseName, long quickSortTime, long mergeSortTime) {
        System.out.println();
        System.out.println(BOLD + MAGENTA + "═════════════════════════════════════════════════════" + RESET);
        System.out.println(BOLD + MAGENTA + "          PERFORMANCE COMPARISON                     " + RESET);
        System.out.println(BOLD + MAGENTA + "═════════════════════════════════════════════════════" + RESET);
        System.out.println();
        
        System.out.printf(MAGENTA + "%-25s : %s%n", "Test Case", RESET + testCaseName);
        System.out.printf(MAGENTA + "%-25s : %s%n", "Array Size", RESET + ARRAY_SIZE);
        System.out.printf(MAGENTA + "%-25s : %s%n", "QuickSort Time", RESET + formatTime(quickSortTime));
        System.out.printf(MAGENTA + "%-25s : %s%n", "MergeSort Time", RESET + formatTime(mergeSortTime));
        System.out.println();
        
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
    
    private static void printFooter() {
        System.out.println(BOLD + CYAN + "╔═══════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BOLD + CYAN + "║                                                       ║" + RESET);
        System.out.println(BOLD + CYAN + "║      FORK-JOIN SORTING DEMONSTRATION COMPLETE         ║" + RESET);
        System.out.println(BOLD + CYAN + "║      Thank you for using this application!            ║" + RESET);
        System.out.println(BOLD + CYAN + "║                                                       ║" + RESET);
        System.out.println(BOLD + CYAN + "╚═══════════════════════════════════════════════════════╝" + RESET);
    }
}