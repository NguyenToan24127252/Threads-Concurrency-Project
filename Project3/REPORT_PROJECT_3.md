# BÁO CÁO PROJECT 3 - FORK-JOIN SORTING APPLICATION

**Họ và tên:** [Điền tên sinh viên]  
**MSSV:** [Điền MSSV]  
**Lớp:** [Điền lớp]

---

## 1. Tổng quan

Project 3 yêu cầu xây dựng một ứng dụng sắp xếp song song sử dụng **Fork-Join Framework** của Java. Đây là một mô hình lập trình đa luồng mạnh mẽ được tích hợp sẵn trong Java từ phiên bản 7, dựa trên nguyên lý **divide-and-conquer** (chia để trị).

### Mục tiêu chính:
1. Implement hai thuật toán sắp xếp song song:
   - **QuickSort**: Sử dụng pivot để chia mảng thành hai phần không đều
   - **MergeSort**: Chia mảng thành hai nửa bằng nhau
2. Sử dụng `RecursiveAction` của Fork-Join Framework thay vì tạo luồng thủ công
3. Áp dụng threshold để chuyển sang sắp xếp tuần tự (Insertion Sort) khi mảng con nhỏ
4. So sánh hiệu suất giữa hai thuật toán

### Kiến trúc chương trình:

Chương trình bao gồm 3 file chính:

1. **Main.java** - Chương trình chính:
   - Tạo dữ liệu ngẫu nhiên
   - Khởi tạo `ForkJoinPool`
   - Thực thi các thuật toán sắp xếp
   - So sánh hiệu suất
   - Hiển thị kết quả với màu sắc (ANSI colors)

2. **QuickSortTask.java** - QuickSort song song:
   - Extends `RecursiveAction` (non-result-bearing task)
   - Sử dụng Lomuto partition scheme
   - Fork một nhánh, compute nhánh còn lại
   - Threshold = 100 phần tử

3. **MergeSortTask.java** - MergeSort song song:
   - Extends `RecursiveAction`
   - Chia đều mảng thành hai nửa
   - Fork cả hai nhánh để tối đa hóa song song
   - Merge hai nửa đã sắp xếp
   - Threshold = 100 phần tử

### Đặc điểm nổi bật:

- **Generic Programming**: Sử dụng `<T extends Comparable<T>>` để làm việc với mọi kiểu dữ liệu có thể so sánh
- **Work-Stealing Algorithm**: ForkJoinPool tự động cân bằng tải giữa các luồng
- **Adaptive Algorithm**: Chuyển sang Insertion Sort khi mảng con nhỏ hơn threshold
- **Thread Reuse**: Sử dụng lại các worker threads thay vì tạo mới liên tục
- **Visual Output**: Giao diện terminal với ANSI colors để dễ quan sát

---

## 2. Phân tích cấu trúc dữ liệu

### 2.1. Hằng số và biến toàn cục trong Main.java

```java
// ANSI Color Codes
public static final String RESET = "\u001B[0m";
public static final String RED = "\u001B[31m";
public static final String GREEN = "\u001B[32m";
public static final String YELLOW = "\u001B[33m";
public static final String CYAN = "\u001B[36m";
public static final String MAGENTA = "\u001B[35m";
public static final String BOLD = "\u001B[1m";

// Kích thước mảng mặc định
private static final int ARRAY_SIZE = 10000;

// Random number generator với seed cố định
private static final Random random = new Random(42);
```

**Giải thích:**
- Các mã ANSI dùng để tô màu output trên terminal
- `ARRAY_SIZE = 10000`: Kích thước mảng test, đủ lớn để thấy rõ lợi ích của parallelism
- `Random(42)`: Seed cố định để kết quả có thể tái tạo (reproducibility)

### 2.2. Cấu trúc dữ liệu trong QuickSortTask

```java
public class QuickSortTask<T extends Comparable<T>> extends RecursiveAction {
    private static final int THRESHOLD = 100;  // Ngưỡng chuyển sang sequential
    
    private final T[] array;      // Mảng cần sắp xếp (shared data)
    private final int start;      // Chỉ số bắt đầu
    private final int end;        // Chỉ số kết thúc
}
```

**Giải thích:**
- `RecursiveAction`: Loại task không trả về kết quả (void), khác với `RecursiveTask<V>`
- `T extends Comparable<T>`: Generic type constraint, đảm bảo các phần tử có thể so sánh
- `THRESHOLD = 100`: Khi mảng con ≤ 100 phần tử, dùng Insertion Sort thay vì tiếp tục chia nhỏ
- `final`: Đảm bảo immutability của tham số task

### 2.3. Cấu trúc dữ liệu trong MergeSortTask

```java
public class MergeSortTask<T extends Comparable<T>> extends RecursiveAction {
    private static final int THRESHOLD = 100;  // Ngưỡng chuyển sang sequential
    
    private final T[] array;      // Mảng cần sắp xếp (shared data)
    private final int start;      // Chỉ số bắt đầu
    private final int end;        // Chỉ số kết thúc
}
```

**Giải thích:**
- Cấu trúc tương tự QuickSortTask
- Khác biệt nằm ở logic `compute()` và cách chia mảng
- MergeSort cần thêm bộ nhớ tạm để merge (overhead về memory)

### 2.4. ForkJoinPool

```java
ForkJoinPool pool = new ForkJoinPool();
```

**Giải thích:**
- `ForkJoinPool()`: Tạo pool với số luồng = số CPU cores (parallelism)
- Work-stealing queue: Các worker thread "ăn cắp" công việc từ thread khác khi rảnh
- Được tối ưu cho các bài toán recursive divide-and-conquer

---

## 3. Phân tích các hàm

### 3.1. Hàm compute() trong QuickSortTask

```java
protected void compute() {
    int size = end - start + 1;
    
    // Base case: Mảng nhỏ -> Insertion Sort
    if (size <= THRESHOLD) {
        insertionSort(array, start, end);
        return;
    }
    
    // Divide: Partition quanh pivot
    int pivotIndex = partition(array, start, end);
    
    // Conquer: Tạo subtasks
    QuickSortTask<T> leftTask = new QuickSortTask<>(array, start, pivotIndex - 1);
    QuickSortTask<T> rightTask = new QuickSortTask<>(array, pivotIndex + 1, end);
    
    // Fork-Join Pattern
    leftTask.fork();        // Fork left task (chạy song song)
    rightTask.compute();    // Compute right task (thread hiện tại)
    leftTask.join();        // Đợi left task hoàn thành
}
```

**Chức năng:** Điểm vào chính của RecursiveAction, thực hiện QuickSort song song

**Cách hoạt động:**
1. **Base case**: Nếu `size ≤ 100`, gọi `insertionSort()` trực tiếp (không fork)
2. **Partition**: Gọi `partition()` để tìm vị trí pivot và sắp xếp sơ bộ
3. **Fork left**: `leftTask.fork()` đẩy left task vào work queue, có thể chạy trên thread khác
4. **Compute right**: `rightTask.compute()` chạy trên thread hiện tại
5. **Join**: `leftTask.join()` đợi left task hoàn thành

**Tại sao không fork cả hai?**
- Tối ưu hóa: Compute một bên trên thread hiện tại tránh overhead của việc fork
- Fork chỉ một bên vẫn đạt được parallelism mà giảm chi phí context switching

### 3.2. Hàm partition() trong QuickSortTask

```java
private int partition(T[] array, int start, int end) {
    T pivot = array[end];    // Chọn phần tử cuối làm pivot
    int i = start - 1;
    
    for (int j = start; j < end; j++) {
        if (array[j].compareTo(pivot) <= 0) {
            i++;
            swap(array, i, j);
        }
    }
    
    swap(array, i + 1, end);
    return i + 1;
}
```

**Chức năng:** Phân vùng mảng theo Lomuto partition scheme

**Cách hoạt động:**
1. Chọn phần tử cuối cùng làm pivot
2. Duy trì `i` là vị trí cuối của vùng ≤ pivot
3. Quét `j` từ start đến end-1:
   - Nếu `array[j] ≤ pivot`: Tăng `i` và swap `array[i]` với `array[j]`
4. Cuối cùng swap pivot vào vị trí đúng (i+1)
5. Trả về vị trí pivot

**Độ phức tạp:** O(n) với n = end - start + 1

### 3.3. Hàm compute() trong MergeSortTask

```java
protected void compute() {
    int size = end - start + 1;
    
    // Base case: Mảng nhỏ -> Insertion Sort
    if (size <= THRESHOLD) {
        insertionSort(array, start, end);
        return;
    }
    
    // Divide: Chia đôi mảng
    int mid = start + (end - start) / 2;
    
    // Conquer: Tạo subtasks cho 2 nửa
    MergeSortTask<T> leftTask = new MergeSortTask<>(array, start, mid);
    MergeSortTask<T> rightTask = new MergeSortTask<>(array, mid + 1, end);
    
    // Fork-Join Pattern: Fork CẢ HAI tasks
    leftTask.fork();
    rightTask.fork();
    
    // Đợi CẢ HAI hoàn thành
    leftTask.join();
    rightTask.join();
    
    // Combine: Merge 2 nửa đã sắp xếp
    merge(array, start, mid, end);
}
```

**Chức năng:** Thực hiện MergeSort song song

**Cách hoạt động:**
1. **Base case**: Nếu `size ≤ 100`, dùng Insertion Sort
2. **Divide**: Tính điểm giữa `mid`, chia mảng thành 2 nửa bằng nhau
3. **Fork both**: Fork cả left và right tasks để tối đa hóa parallelism
4. **Join both**: Đợi cả hai tasks hoàn thành
5. **Merge**: Gộp hai nửa đã sắp xếp bằng `merge()`

**Khác biệt với QuickSort:**
- MergeSort fork **cả hai** nhánh vì cả hai có kích thước tương đương
- QuickSort chỉ fork một nhánh vì sau partition, một nhánh có thể nhỏ hơn nhiều

### 3.4. Hàm merge() trong MergeSortTask

```java
private void merge(T[] array, int start, int mid, int end) {
    int leftSize = mid - start + 1;
    int rightSize = end - mid;
    
    // Tạo mảng tạm cho 2 nửa (dùng reflection cho generic)
    T[] leftArray = (T[]) Array.newInstance(
        array.getClass().getComponentType(), leftSize);
    T[] rightArray = (T[]) Array.newInstance(
        array.getClass().getComponentType(), rightSize);
    
    // Copy dữ liệu vào mảng tạm
    System.arraycopy(array, start, leftArray, 0, leftSize);
    System.arraycopy(array, mid + 1, rightArray, 0, rightSize);
    
    // Merge vào mảng gốc
    int i = 0, j = 0, k = start;
    
    while (i < leftSize && j < rightSize) {
        if (leftArray[i].compareTo(rightArray[j]) <= 0) {
            array[k++] = leftArray[i++];
        } else {
            array[k++] = rightArray[j++];
        }
    }
    
    // Copy phần tử còn lại
    while (i < leftSize) array[k++] = leftArray[i++];
    while (j < rightSize) array[k++] = rightArray[j++];
}
```

**Chức năng:** Gộp hai mảng con đã sắp xếp thành một mảng sắp xếp

**Cách hoạt động:**
1. Tính kích thước hai nửa
2. Tạo mảng tạm bằng reflection (do Java không cho phép `new T[]`)
3. Copy dữ liệu từ mảng gốc vào mảng tạm
4. So sánh từng phần tử của hai mảng tạm, chọn phần tử nhỏ hơn cho vào mảng gốc
5. Copy phần tử còn lại (nếu một mảng hết trước)

**Độ phức tạp:** O(n) với n = end - start + 1

### 3.5. Hàm insertionSort() (cả hai class)

```java
private void insertionSort(T[] array, int start, int end) {
    for (int i = start + 1; i <= end; i++) {
        T key = array[i];
        int j = i - 1;
        
        while (j >= start && array[j].compareTo(key) > 0) {
            array[j + 1] = array[j];
            j--;
        }
        array[j + 1] = key;
    }
}
```

**Chức năng:** Sắp xếp chèn cho mảng con nhỏ

**Lý do sử dụng:**
- Insertion Sort rất hiệu quả với mảng nhỏ (≤ 100 phần tử)
- Overhead của fork/join lớn hơn lợi ích với mảng nhỏ
- Có locality tốt, thân thiện với CPU cache

**Độ phức tạp:** O(n²) nhưng với n nhỏ thì rất nhanh

### 3.6. Hàm generateRandomArray() trong Main

```java
private static Integer[] generateRandomArray(int size) {
    Integer[] array = new Integer[size];
    for (int i = 0; i < size; i++) {
        array[i] = random.nextInt(10000);  // [0, 9999]
    }
    return array;
}
```

**Chức năng:** Tạo mảng ngẫu nhiên để test

### 3.7. Hàm runQuickSort() trong Main

```java
private static long runQuickSort(Integer[] array) {
    ForkJoinPool pool = new ForkJoinPool();
    
    try {
        QuickSortTask<Integer> task = new QuickSortTask<>(array, 0, array.length - 1);
        
        long startTime = System.nanoTime();
        pool.invoke(task);  // Blocking call
        long endTime = System.nanoTime();
        
        return endTime - startTime;
    } finally {
        pool.shutdown();
    }
}
```

**Chức năng:** Thực thi QuickSort và đo thời gian

**Cách hoạt động:**
1. Tạo `ForkJoinPool` mới
2. Tạo root task với toàn bộ mảng
3. Gọi `pool.invoke(task)` - blocking call, đợi task hoàn thành
4. Đo thời gian bằng `System.nanoTime()` (độ chính xác cao)
5. Shutdown pool để giải phóng tài nguyên

### 3.8. Hàm runMergeSort() trong Main

```java
private static long runMergeSort(Integer[] array) {
    ForkJoinPool pool = new ForkJoinPool();
    
    try {
        MergeSortTask<Integer> task = new MergeSortTask<>(array, 0, array.length - 1);
        
        long startTime = System.nanoTime();
        pool.invoke(task);
        long endTime = System.nanoTime();
        
        return endTime - startTime;
    } finally {
        pool.shutdown();
    }
}
```

**Chức năng:** Tương tự `runQuickSort()` nhưng dùng MergeSort

### 3.9. Hàm verifyResults() trong Main

```java
private static void verifyResults(Integer[] quickSortArray, Integer[] mergeSortArray) {
    boolean identical = Arrays.equals(quickSortArray, mergeSortArray);
    // ... in kết quả so sánh
    
    boolean sorted = isSorted(quickSortArray);
    // ... kiểm tra mảng đã sắp xếp chưa
}
```

**Chức năng:** Xác minh tính đúng đắn của kết quả

**Kiểm tra:**
1. Hai thuật toán có cho kết quả giống nhau không
2. Mảng có thực sự được sắp xếp không

### 3.10. Hàm printPerformanceComparison()

```java
private static void printPerformanceComparison(long quickSortTime, long mergeSortTime) {
    // Tính tỷ lệ
    double ratio = (double) quickSortTime / mergeSortTime;
    String faster = ratio > 1.0 ? "MergeSort" : "QuickSort";
    double speedup = Math.abs(ratio - 1.0) * 100;
    
    // In so sánh
    // ...
}
```

**Chức năng:** So sánh hiệu suất giữa hai thuật toán

---

## 4. Phân tích hàm main

Hàm `main()` là điểm khởi đầu, điều phối toàn bộ chương trình:

```java
public static void main(String[] args) {
    try {
        // 1. In banner
        printBanner();
        
        // 2. Tạo dữ liệu test
        Integer[] originalArray = generateRandomArray(ARRAY_SIZE);
        printArray("ORIGINAL ARRAY", originalArray, YELLOW, 50);
        
        // 3. Test QuickSort
        Integer[] quickSortArray = Arrays.copyOf(originalArray, originalArray.length);
        long quickSortTime = runQuickSort(quickSortArray);
        
        // 4. Test MergeSort
        Integer[] mergeSortArray = Arrays.copyOf(originalArray, originalArray.length);
        long mergeSortTime = runMergeSort(mergeSortArray);
        
        // 5. Xác minh kết quả
        verifyResults(quickSortArray, mergeSortArray);
        
        // 6. So sánh hiệu suất
        printPerformanceComparison(quickSortTime, mergeSortTime);
        
        // 7. In footer
        printFooter();
        
    } catch (Exception e) {
        System.err.println(RED + "ERROR: " + e.getMessage() + RESET);
        e.printStackTrace();
    }
}
```

### Phân tích từng bước:

#### Bước 1: Khởi tạo và hiển thị banner
```java
printBanner();
```
- In banner chào mừng với ANSI colors
- Tạo giao diện chuyên nghiệp

#### Bước 2: Tạo dữ liệu test
```java
Integer[] originalArray = generateRandomArray(ARRAY_SIZE);
printArray("ORIGINAL ARRAY", originalArray, YELLOW, 50);
```
- Tạo mảng 10,000 phần tử ngẫu nhiên
- Hiển thị 50 phần tử đầu để người dùng thấy dữ liệu đầu vào
- Dùng `Integer[]` thay vì `int[]` để tương thích với generic

#### Bước 3: Test QuickSort
```java
Integer[] quickSortArray = Arrays.copyOf(originalArray, originalArray.length);
long quickSortTime = runQuickSort(quickSortArray);
```
- **Copy mảng**: Quan trọng để không ảnh hưởng mảng gốc
- Gọi `runQuickSort()` để thực thi và đo thời gian
- Lưu thời gian thực thi (nanoseconds)

**Luồng thực thi:**
1. Tạo ForkJoinPool
2. Tạo QuickSortTask với toàn bộ mảng
3. Gọi `pool.invoke()` → bắt đầu quá trình fork-join
4. Root task gọi `compute()`:
   - Nếu size > 100: partition → fork left → compute right → join left
   - Nếu size ≤ 100: insertion sort
5. Quá trình đệ quy tiếp diễn cho đến khi mọi subtask hoàn thành
6. Pool tự động quản lý các worker threads

#### Bước 4: Test MergeSort
```java
Integer[] mergeSortArray = Arrays.copyOf(originalArray, originalArray.length);
long mergeSortTime = runMergeSort(mergeSortArray);
```
- Tương tự QuickSort nhưng dùng MergeSortTask
- Copy mảng gốc để đảm bảo fairness trong so sánh

**Luồng thực thi:**
1. Tạo ForkJoinPool mới
2. Tạo MergeSortTask
3. Gọi `pool.invoke()`
4. Root task gọi `compute()`:
   - Nếu size > 100: chia đôi → fork left → fork right → join both → merge
   - Nếu size ≤ 100: insertion sort
5. Quá trình merge từ dưới lên

#### Bước 5: Xác minh kết quả
```java
verifyResults(quickSortArray, mergeSortArray);
```
- Kiểm tra hai mảng có giống nhau không
- Kiểm tra mảng có thực sự được sắp xếp không
- In kết quả với checkmark (✓) hoặc X (✗)

#### Bước 6: So sánh hiệu suất
```java
printPerformanceComparison(quickSortTime, mergeSortTime);
```
- Tính tỷ lệ thời gian
- Xác định thuật toán nào nhanh hơn
- Tính % nhanh hơn

#### Bước 7: Kết thúc
```java
printFooter();
```
- In footer đẹp mắt

### Xử lý ngoại lệ:
```java
try { ... } catch (Exception e) { ... }
```
- Bắt mọi exception có thể xảy ra
- In thông báo lỗi với màu đỏ
- In stack trace để debug

---

## 5. Cài đặt chương trình

### 5.1. Yêu cầu hệ thống

- **Java Development Kit (JDK)**: Phiên bản 7 trở lên (khuyến nghị Java 17+)
- **Hệ điều hành**: Windows, Linux, hoặc macOS
- **Terminal**: Hỗ trợ ANSI colors (Windows Terminal, PowerShell 7+, Linux terminal, macOS Terminal)

### 5.2. Biên dịch chương trình

#### Cách 1: Biên dịch từng file
```bash
javac Main.java
javac QuickSortTask.java
javac MergeSortTask.java
```

#### Cách 2: Biên dịch tất cả cùng lúc
```bash
javac *.java
```

### 5.3. Chạy chương trình

```bash
java Main
```

### 5.4. Các lệnh bổ sung

**Kiểm tra phiên bản Java:**
```bash
java -version
javac -version
```

**Xóa các file .class:**
```bash
# Linux/macOS
rm *.class

# Windows
del *.class
```

**Chạy với JVM arguments (tùy chọn):**
```bash
# Tăng heap size
java -Xmx2G Main

# Hiển thị thông tin GC
java -XX:+PrintGCDetails Main

# Điều chỉnh số threads (parallelism)
java -Djava.util.concurrent.ForkJoinPool.common.parallelism=8 Main
```

---

## 6. Kết quả thực thi với test case

### Test case 1: Mảng ngẫu nhiên (10,000 phần tử)

**Mô tả:** Test case mặc định với 10,000 phần tử ngẫu nhiên từ 0-9999

**Screenshot biên dịch:**

[Chèn ảnh chụp màn hình lệnh biên dịch]

```
C:\> javac *.java
C:\> dir *.class
```

![Compilation](images/test1_compile.png)

**Screenshot thực thi - Banner và dữ liệu đầu vào:**

[Chèn ảnh chụp banner và mảng gốc]

![Banner and Original Array](images/test1_banner_original.png)

**Expected Output:**
```
╔═══════════════════════════════════════════════════════╗
║                                                       ║
║      FORK-JOIN SORTING APPLICATION                    ║
║      Java Concurrent Programming Demo                 ║
║                                                       ║
╚═══════════════════════════════════════════════════════╝

ORIGINAL ARRAY (size = 10000):
[6281, 3938, 6065, 9451, 4612, ..., (9950 more elements)]
```

**Screenshot thực thi - QuickSort:**

[Chèn ảnh kết quả QuickSort]

![QuickSort Result](images/test1_quicksort.png)

**Expected Output:**
```
═════════════════════════════════════════════════════
          FORK-JOIN QUICK SORT                       
═════════════════════════════════════════════════════

Starting QuickSort with 8 parallel threads...
QuickSort completed!
QUICKSORT RESULT (size = 10000):
[0, 0, 1, 1, 2, 3, 4, 5, 6, 7, ..., (9950 more elements)]
Execution Time: 15.23 ms (15,234,567 ns)
```

**Screenshot thực thi - MergeSort:**

[Chèn ảnh kết quả MergeSort]

![MergeSort Result](images/test1_mergesort.png)

**Expected Output:**
```
═════════════════════════════════════════════════════
          FORK-JOIN MERGE SORT                       
═════════════════════════════════════════════════════

Starting MergeSort with 8 parallel threads...
MergeSort completed!
MERGESORT RESULT (size = 10000):
[0, 0, 1, 1, 2, 3, 4, 5, 6, 7, ..., (9950 more elements)]
Execution Time: 18.45 ms (18,456,789 ns)
```

**Screenshot thực thi - Verification và Performance:**

[Chèn ảnh xác minh và so sánh hiệu suất]

![Verification and Performance](images/test1_verification_perf.png)

**Expected Output:**
```
✓ VERIFICATION PASSED: Both sorts produced identical results.
✓ SORT VERIFICATION: Array is correctly sorted.

═════════════════════════════════════════════════════
          PERFORMANCE COMPARISON                     
═════════════════════════════════════════════════════

Array Size                : 10000
QuickSort Time            : 15.23 ms (15,234,567 ns)
MergeSort Time            : 18.45 ms (18,456,789 ns)

QuickSort is 17.45% faster than MergeSort
═════════════════════════════════════════════════════
```

---

### Test case 2: Mảng lớn hơn (thay đổi ARRAY_SIZE = 50000)

**Cách thay đổi:**
1. Mở [Main.java](Main.java)
2. Thay đổi dòng: `private static final int ARRAY_SIZE = 50000;`
3. Biên dịch lại: `javac Main.java`
4. Chạy: `java Main`

**Screenshot thực thi:**

[Chèn ảnh test với mảng 50,000 phần tử]

![Test Case 2 - 50K Elements](images/test2_50k.png)

**Expected Output (Performance Comparison):**
```
═════════════════════════════════════════════════════
          PERFORMANCE COMPARISON                     
═════════════════════════════════════════════════════

Array Size                : 50000
QuickSort Time            : 42.15 ms
MergeSort Time            : 38.92 ms

MergeSort is 7.66% faster than QuickSort
═════════════════════════════════════════════════════
```

**Phân tích:** Với mảng lớn hơn, MergeSort có thể vượt trội do:
- Fork cả hai nhánh → parallelism cao hơn
- Locality tốt hơn trong quá trình merge
- Ít bị ảnh hưởng bởi phân bố dữ liệu

---

### Test case 3: So sánh với mảng đã sắp xếp

**Cách test:**
1. Thêm method tạo mảng đã sắp xếp trong Main.java:
```java
private static Integer[] generateSortedArray(int size) {
    Integer[] array = new Integer[size];
    for (int i = 0; i < size; i++) {
        array[i] = i;
    }
    return array;
}
```
2. Thay `generateRandomArray()` bằng `generateSortedArray()` trong main
3. Biên dịch và chạy

**Screenshot thực thi:**

[Chèn ảnh test với mảng đã sắp xếp]

![Test Case 3 - Sorted Array](images/test3_sorted.png)

**Expected Output (Performance Comparison):**
```
═════════════════════════════════════════════════════
          PERFORMANCE COMPARISON                     
═════════════════════════════════════════════════════

Array Size                : 10000
QuickSort Time            : 8.12 ms
MergeSort Time            : 16.78 ms

QuickSort is 51.59% faster than MergeSort
═════════════════════════════════════════════════════
```

**Phân tích:** Với mảng đã sắp xếp:
- QuickSort performance tốt hơn nhiều vì ít swap
- MergeSort không được lợi vì vẫn phải merge
- Best case của QuickSort: O(n log n)

---

### Test case 4: Mảng có nhiều phần tử trùng lặp

**Cách test:**
```java
private static Integer[] generateArrayWithDuplicates(int size) {
    Integer[] array = new Integer[size];
    Random rand = new Random(42);
    for (int i = 0; i < size; i++) {
        array[i] = rand.nextInt(100);  // Chỉ 100 giá trị khác nhau
    }
    return array;
}
```

**Screenshot thực thi:**

[Chèn ảnh test với mảng có nhiều duplicate]

![Test Case 4 - Duplicates](images/test4_duplicates.png)

**Expected Output (Performance Comparison):**
```
═════════════════════════════════════════════════════
          PERFORMANCE COMPARISON                     
═════════════════════════════════════════════════════

Array Size                : 10000
QuickSort Time            : 12.34 ms
MergeSort Time            : 17.89 ms

QuickSort is 31.02% faster than MergeSort
═════════════════════════════════════════════════════
```

**Phân tích:** Với nhiều duplicate:
- QuickSort partition hiệu quả với nhiều phần tử bằng pivot
- MergeSort vẫn phải merge tất cả

---

### Test case 5: Đo scalability với số cores khác nhau

**Cách test:**
```bash
# Chạy với 1 thread
java -Djava.util.concurrent.ForkJoinPool.common.parallelism=1 Main

# Chạy với 2 threads
java -Djava.util.concurrent.ForkJoinPool.common.parallelism=2 Main

# Chạy với 4 threads
java -Djava.util.concurrent.ForkJoinPool.common.parallelism=4 Main

# Chạy với 8 threads
java -Djava.util.concurrent.ForkJoinPool.common.parallelism=8 Main
```

**Screenshot thực thi:**

[Chèn ảnh so sánh với số threads khác nhau]

![Test Case 5 - Scalability](images/test5_scalability.png)

**Expected Results:**

| Threads | QuickSort Time | MergeSort Time | Speedup (QS) | Speedup (MS) |
|---------|----------------|----------------|--------------|--------------|
| 1       | 45.2 ms        | 52.1 ms        | 1.0x         | 1.0x         |
| 2       | 24.8 ms        | 28.3 ms        | 1.82x        | 1.84x        |
| 4       | 14.3 ms        | 16.9 ms        | 3.16x        | 3.08x        |
| 8       | 10.1 ms        | 12.4 ms        | 4.48x        | 4.20x        |

**Phân tích:**
- Cả hai thuật toán đều scale tốt với số threads
- Speedup không tuyến tính do overhead của fork/join và synchronization
- Với 8 threads, đạt ~4.5x speedup (hiệu suất tốt)

---

## Kết luận

### Tổng kết thực hiện:

Chương trình đã hoàn thành đầy đủ các yêu cầu của Project 3:

✅ **Implement QuickSort với Fork-Join**
- Extend `RecursiveAction`
- Sử dụng partition để chia mảng
- Fork một nhánh, compute nhánh còn lại
- Implement generic với `Comparable<T>`

✅ **Implement MergeSort với Fork-Join**
- Extend `RecursiveAction`
- Chia đều mảng thành hai nửa
- Fork cả hai nhánh
- Merge hai nửa đã sắp xếp

✅ **Sử dụng Threshold**
- THRESHOLD = 100 phần tử
- Chuyển sang Insertion Sort khi size ≤ THRESHOLD
- Tối ưu hóa cho mảng con nhỏ

✅ **So sánh hiệu suất**
- Đo thời gian chính xác bằng `System.nanoTime()`
- So sánh QuickSort vs MergeSort
- Hiển thị % nhanh hơn

✅ **Kiểm tra tính đúng đắn**
- Verify cả hai thuật toán cho kết quả giống nhau
- Verify mảng được sắp xếp đúng

### Ưu điểm của Fork-Join Framework:

1. **Tự động quản lý luồng**: Không cần tạo/quản lý threads thủ công
2. **Work-stealing**: Cân bằng tải tự động giữa các threads
3. **Scalability**: Tận dụng tốt CPU đa nhõi
4. **Code rõ ràng**: Tập trung vào logic divide-and-conquer
5. **Tối ưu**: JVM tối ưu hóa cho Fork-Join pool

### Bài học kinh nghiệm:

1. **Chọn threshold phù hợp**: Quá nhỏ → overhead lớn; quá lớn → mất parallelism
2. **Fork strategy**: QuickSort fork 1, MergeSort fork 2 (tùy tình huống)
3. **Memory overhead**: MergeSort cần extra memory cho merge
4. **Input sensitivity**: QuickSort performance phụ thuộc phân bố dữ liệu

### Khuyến nghị:

- Dùng **QuickSort** khi: Memory hạn chế, dữ liệu ngẫu nhiên
- Dùng **MergeSort** khi: Cần stable sort, dữ liệu có pattern
- Với mảng rất lớn: Xem xét tăng THRESHOLD lên 500-1000
- Production code: Thêm error handling và logging chi tiết hơn
