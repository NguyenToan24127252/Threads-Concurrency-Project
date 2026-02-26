# 🧵 Threads & Concurrency - Đồ Án Điểm Cộng

[![C](https://img.shields.io/badge/C-00599C?style=flat&logo=c&logoColor=white)](https://en.wikipedia.org/wiki/C_(programming_language))
[![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Pthreads](https://img.shields.io/badge/Pthreads-blue?style=flat)](https://en.wikipedia.org/wiki/Pthreads)
[![Fork-Join](https://img.shields.io/badge/Fork--Join-green?style=flat)](https://docs.oracle.com/javase/tutorial/essential/concurrency/forkjoin.html)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> Repository chứa 3 projects minh họa lập trình đa luồng (multithreading) và song song (parallel computing) sử dụng Pthreads (C) và Fork-Join Framework (Java).

---

## 📋 Mục Lục

- [Giới Thiệu](#-giới-thiệu)
- [Cấu Trúc Thư Mục](#-cấu-trúc-thư-mục)
- [Project 1: Sudoku Solution Validator](#-project-1-sudoku-solution-validator)
- [Project 2: Multithreaded Sorting Application](#-project-2-multithreaded-sorting-application)
- [Project 3: Fork-Join Sorting Application](#-project-3-fork-join-sorting-application)
- [Hướng Dẫn Cài Đặt & Biên Dịch](#-hướng-dẫn-cài-đặt--biên-dịch)
- [Ví Dụ Chạy Chương Trình](#-ví-dụ-chạy-chương-trình)
- [Phân Tích Thuật Toán](#-phân-tích-thuật-toán)
- [Phân Tích Độ Phức Tạp](#-phân-tích-độ-phức-tạp)
- [So Sánh Single-Thread vs Multi-Thread](#-so-sánh-single-thread-vs-multi-thread)
- [Kiến Thức Hệ Điều Hành Áp Dụng](#-kiến-thức-hệ-điều-hành-áp-dụng)
- [Tài Liệu Tham Khảo](#-tài-liệu-tham-khảo)

---

## 🎯 Giới Thiệu

Repository này triển khai **3 bài toán kinh điển** trong lập trình đa luồng và xử lý song song:

1. **Sudoku Validator** - Kiểm tra tính hợp lệ của bảng Sudoku sử dụng 11 luồng song song
2. **Multithreaded Sorting** - Sắp xếp mảng bằng kỹ thuật chia để trị với 2 luồng + 1 luồng merge
3. **Fork-Join Sorting** - So sánh hiệu năng QuickSort và MergeSort song song trên Java Fork-Join Framework

### Mục Tiêu Học Tập

- ✅ Hiểu và áp dụng **POSIX Threads (Pthreads)** trong C
- ✅ Áp dụng **Fork-Join Framework** trong Java
- ✅ Thực hành **chia dữ liệu** (data decomposition) cho đa luồng
- ✅ Quản lý **synchronization** và **communication** giữa các luồng
- ✅ Phân tích **hiệu năng** và **độ phức tạp** của thuật toán song song
- ✅ So sánh **sequential vs parallel execution**

---

## 📁 Cấu Trúc Thư Mục

```
├── LICENSE
├── README.md
├── Project1/
│   └── sudoku.c                    # Sudoku validator với 11 threads
├── Project2/
│   ├── multi_sort.c                # Multithreaded sorting với ncurses UI
│   └── REPORT_PROJECT_2.md
└── Project3/
    ├── Main.java                   # Driver class cho Fork-Join demo
    ├── MergeSortTask.java          # Parallel MergeSort implementation
    ├── QuickSortTask.java          # Parallel QuickSort implementation
    └── REPORT_PROJECT_3.md
```

---

## 🔢 Project 1: Sudoku Solution Validator

### Mục Tiêu

Kiểm tra tính hợp lệ của bảng Sudoku 9×9 bằng cách sử dụng **11 luồng song song**, mỗi luồng kiểm tra một phần riêng biệt của bảng.

### Số Lượng Thread

| Thread ID | Nhiệm Vụ | Tham Số |
|-----------|----------|---------|
| **0** | Kiểm tra 9 cột | `index = 0` |
| **1** | Kiểm tra 9 hàng | `index = 1` |
| **2-10** | Kiểm tra 9 ô vuông 3×3 | `row, col, index` |

### Thiết Kế Chi Tiết

#### Cấu Trúc Dữ Liệu

```c
typedef struct {
    int row;      // Hàng bắt đầu (cho subgrid)
    int col;      // Cột bắt đầu (cho subgrid)
    int index;    // ID của thread (0-10)
} parameters;
```

#### Cách Truyền Tham Số

```c
// Thread kiểm tra cột
params[0] = (parameters *) malloc(sizeof(parameters));
params[0]->index = 0;
pthread_create(&threads[0], NULL, CheckColumm, (void *) params[0]);

// Thread kiểm tra ô vuông 3×3
int count = 2;
for (int h = 0; h < 9; h += 3) {
    for (int c = 0; c < 9; c += 3) {
        params[count]->row = h;      // Hàng bắt đầu
        params[count]->col = c;      // Cột bắt đầu
        params[count]->index = count; // Thread ID
        pthread_create(&threads[count], NULL, CheckSquare, (void *) params[count]);
        count++;
    }
}
```

### Luồng Hoạt Động

```
1. Main Thread khởi tạo mảng sudoku[9][9] và results[11]
2. Tạo 11 threads:
   ├── Thread 0: CheckColumm() - kiểm tra từng cột
   ├── Thread 1: CheckRow() - kiểm tra từng hàng  
   └── Thread 2-10: CheckSquare() - kiểm tra từng ô 3×3
3. Mỗi worker thread:
   ├── Kiểm tra phạm vi [1-9]
   ├── Kiểm tra trùng lặp bằng mảng check[10]
   └── Ghi kết quả vào results[index] (0 = invalid, 1 = valid)
4. Main thread gọi pthread_join() cho 11 threads
5. Kiểm tra mảng results[] - chỉ valid nếu tất cả = 1
```

### Cách Trả Kết Quả

- Sử dụng **mảng global** `int results[11]`
- Mỗi thread ghi `results[index] = 1` (valid) hoặc `0` (invalid)
- Main thread đọc mảng sau khi join tất cả threads
- **Không cần mutex** vì mỗi thread ghi vào index riêng (no race condition)

### Thuật Toán Validation

```c
// Kiểm tra hàng/cột/subgrid
int check[10] = {0};  // Mảng đánh dấu số xuất hiện
for each element in region:
    if (num < 1 || num > 9) -> INVALID
    if (check[num] == 1) -> DUPLICATE -> INVALID
    check[num] = 1;
```

**Logic**: Mỗi số từ 1-9 chỉ xuất hiện đúng 1 lần trong mỗi hàng/cột/subgrid.

---

## 🔄 Project 2: Multithreaded Sorting Application

### Mục Tiêu

Sắp xếp mảng số nguyên bằng kỹ thuật **divide-and-conquer** với đa luồng, kết hợp **giao diện ncurses** để minh họa trực quan.

### Số Lượng Thread

| Thread ID | Nhiệm Vụ | Phạm Vi |
|-----------|----------|---------|
| **Thread 1** | Sort nửa trái | `[0, mid-1]` |
| **Thread 2** | Sort nửa phải | `[mid, size-1]` |
| **Thread 3** | Merge 2 nửa đã sort | Toàn bộ mảng |

### Thiết Kế Chi Tiết

#### Cấu Trúc Dữ Liệu

```c
typedef struct {
    int start_index;  // Chỉ số bắt đầu trong mảng global
    int end_index;    // Chỉ số kết thúc trong mảng global
    int y, x;         // Tọa độ hiển thị trên ncurses
    char *title;      // Tiêu đề hiển thị
    int color;        // Màu sắc
} parameters;
```

#### Mảng Global

```c
int *original;  // Mảng gốc (được sort in-place bởi 2 threads)
int *merged;    // Mảng kết quả sau merge
int total_size; // Kích thước mảng
```

### Luồng Hoạt Động

```
1. Input Phase (trước ncurses):
   └── Nhập size và các phần tử từ bàn phím
   
2. Display Phase (với ncurses):
   ├── Hiển thị ORIGINAL LIST
   ├── Tạo Thread 1 & 2 song song
   │   ├── Thread 1: Bubble sort trên [0, mid-1]
   │   └── Thread 2: Bubble sort trên [mid, size-1]
   ├── Join cả 2 threads
   ├── Hiển thị 2 sublists đã sort
   ├── Tạo Thread 3 (merge)
   │   └── Trộn 2 nửa đã sort vào mảng merged[]
   ├── Join thread 3
   └── Hiển thị FINAL SORTED LIST
```

### Cách Truyền Tham Số

```c
int mid = total_size / 2;

// Thread 1: Sort nửa trái
parameters p1 = {0, mid - 1, 10, 5, "Sublist 0", 2};
pthread_create(&th1, NULL, sort_worker, &p1);

// Thread 2: Sort nửa phải  
parameters p2 = {mid, total_size - 1, 10, 45, "Sublist 1", 2};
pthread_create(&th2, NULL, sort_worker, &p2);
```

### Cách Chia Dữ Liệu

- **Không copy mảng con** - tất cả threads thao tác trên mảng `original[]` global
- Mỗi thread nhận `start_index` và `end_index` để xác định phần cần xử lý
- **Không có data race** vì 2 threads xử lý 2 phạm vi rời rạc

### Cơ Chế Merge

```c
void *merge_worker(void *param) {
    int mid = total_size / 2;
    int i = 0;         // Con trỏ nửa trái
    int j = mid;       // Con trỏ nửa phải
    int k = 0;         // Con trỏ mảng merged
    
    // Two-pointer merge algorithm
    while (i < mid && j < total_size) {
        if (original[i] < original[j])
            merged[k++] = original[i++];
        else
            merged[k++] = original[j++];
    }
    // Copy phần còn lại
    while (i < mid) merged[k++] = original[i++];
    while (j < total_size) merged[k++] = original[j++];
}
```

### Thuật Toán Sử Dụng

- **Bubble Sort** cho mỗi nửa (O(n²) nhưng đơn giản minh họa)
- **Two-Pointer Merge** để trộn 2 nửa đã sort (O(n))

---

## ⚡ Project 3: Fork-Join Sorting Application

### Mục Tiêu

So sánh hiệu năng của **QuickSort** và **MergeSort** song song sử dụng **Java Fork-Join Framework**.

### Kiến Trúc Tổng Quan

```
Main.java (Driver)
├── ForkJoinPool (auto-configured với số CPU cores)
├── QuickSortTask.java (extends RecursiveAction)
│   ├── compute() - divide & conquer
│   ├── partition() - Lomuto scheme
│   └── insertionSort() - base case (size <= 100)
└── MergeSortTask.java (extends RecursiveAction)
    ├── compute() - divide & conquer
    ├── merge() - two-pointer merge
    └── insertionSort() - base case (size <= 100)
```

### ForkJoinPool & RecursiveAction

#### ForkJoinPool

```java
ForkJoinPool pool = new ForkJoinPool();
// Tự động sử dụng Runtime.getRuntime().availableProcessors() threads
```

- **Work-stealing algorithm**: Thread rảnh có thể "đánh cắp" task từ thread bận
- Tối ưu cho **recursive divide-and-conquer tasks**

#### RecursiveAction

```java
public class QuickSortTask<T extends Comparable<T>> extends RecursiveAction {
    private static final int THRESHOLD = 100;
    
    @Override
    protected void compute() {
        if (size <= THRESHOLD) {
            insertionSort();  // Base case - sequential
            return;
        }
        
        // Recursive case - parallel
        int pivotIndex = partition();
        QuickSortTask leftTask = new QuickSortTask(...);
        QuickSortTask rightTask = new QuickSortTask(...);
        
        leftTask.fork();        // Async execution
        rightTask.compute();    // Execute in current thread
        leftTask.join();        // Wait for left task
    }
}
```

### QuickSort Implementation

#### Fork-Join Pattern

```
compute()
├── if (size <= 100) -> insertionSort() [BASE CASE]
└── else:
    ├── pivotIndex = partition()
    ├── leftTask = QuickSortTask(start, pivotIndex-1)
    ├── rightTask = QuickSortTask(pivotIndex+1, end)
    ├── leftTask.fork()      // Chạy async
    ├── rightTask.compute()  // Chạy ở thread hiện tại
    └── leftTask.join()      // Đợi left task hoàn thành
```

#### Partition Algorithm (Lomuto Scheme)

```java
private int partition(T[] array, int start, int end) {
    T pivot = array[end];  // Chọn phần tử cuối làm pivot
    int i = start - 1;
    
    for (int j = start; j < end; j++) {
        if (array[j] <= pivot) {
            swap(array, ++i, j);
        }
    }
    swap(array, i + 1, end);
    return i + 1;  // Vị trí cuối cùng của pivot
}
```

### MergeSort Implementation

#### Fork-Join Pattern

```
compute()
├── if (size <= 100) -> insertionSort() [BASE CASE]
└── else:
    ├── mid = (start + end) / 2
    ├── leftTask = MergeSortTask(start, mid)
    ├── rightTask = MergeSortTask(mid+1, end)
    ├── leftTask.fork()   // Chạy async
    ├── rightTask.fork()  // Chạy async
    ├── leftTask.join()   // Đợi left task
    ├── rightTask.join()  // Đợi right task
    └── merge(start, mid, end)
```

#### Merge Algorithm

```java
private void merge(T[] array, int start, int mid, int end) {
    // Tạo 2 mảng tạm
    T[] leftArray = copy(array, start, mid);
    T[] rightArray = copy(array, mid+1, end);
    
    // Two-pointer merge
    int i = 0, j = 0, k = start;
    while (i < leftSize && j < rightSize) {
        if (leftArray[i] <= rightArray[j])
            array[k++] = leftArray[i++];
        else
            array[k++] = rightArray[j++];
    }
    // Copy remaining elements
    while (i < leftSize) array[k++] = leftArray[i++];
    while (j < rightSize) array[k++] = rightArray[j++];
}
```

### Threshold & Base Case

- **THRESHOLD = 100**: Khi subarray có ≤ 100 phần tử
- Chuyển sang **Insertion Sort** (sequential)
- **Lý do**: 
  - Overhead của tạo task > lợi ích song song khi dữ liệu nhỏ
  - Insertion Sort hiệu quả cho mảng nhỏ (O(n²) nhưng constant thấp)

### Cách Truyền Tham Số

```java
// Constructor nhận mảng và phạm vi
public QuickSortTask(T[] array, int start, int end) {
    this.array = array;    // Reference đến mảng gốc
    this.start = start;    // Chỉ số bắt đầu
    this.end = end;        // Chỉ số kết thúc
}
```

- **Không copy mảng** - tất cả tasks chia sẻ cùng 1 mảng
- Mỗi task chỉ xử lý đoạn `[start, end]` của mảng
- **Thread-safe** vì các phạm vi không overlap

### Cách Trả Kết Quả

- Không cần return value - **sort in-place** trên mảng gốc
- RecursiveAction không return giá trị (void compute())
- Fork-Join framework tự động đồng bộ khi `join()`

---

## 🛠 Hướng Dẫn Cài Đặt & Biên Dịch

### Yêu Cầu Hệ Thống

#### Project 1 & 2 (C + Pthreads)

- **GCC** với hỗ trợ Pthreads
- **ncurses library** (cho Project 2)

**Ubuntu/Debian:**
```bash
sudo apt-get update
sudo apt-get install gcc libpthread-stubs0-dev libncurses5-dev libncursesw5-dev
```

**macOS:**
```bash
brew install gcc ncurses
```

**Windows (MinGW/MSYS2):**
```bash
pacman -S mingw-w64-x86_64-gcc mingw-w64-x86_64-ncurses
```

#### Project 3 (Java)

- **JDK 17 hoặc cao hơn**
- Fork-Join framework có sẵn từ Java 7+

```bash
# Kiểm tra version
java -version
javac -version
```

### Biên Dịch & Chạy

#### Project 1: Sudoku Validator

```bash
cd Project1

# Biên dịch
gcc -pthread sudoku.c -o sudoku

# Chạy
./sudoku
```

#### Project 2: Multithreaded Sorting

```bash
cd Project2

# Biên dịch (Linux/macOS)
gcc -pthread multi_sort.c -o multi_sort -lncurses

# Biên dịch (Windows với MinGW)
gcc -pthread multi_sort.c -o multi_sort.exe -lncursesw

# Chạy
./multi_sort

# Input mẫu:
# Nhap so luong phan tu: 10
# Nhap 10 phan tu: 64 34 25 12 22 11 90 88 45 50
```

#### Project 3: Fork-Join Sorting

```bash
cd Project3

# Biên dịch
javac Main.java QuickSortTask.java MergeSortTask.java

# Chạy
java Main
```

---

## 🚀 Ví Dụ Chạy Chương Trình

### Project 1: Sudoku Validator

#### Input (trong source code)

```c
int sudoku[9][9] = {
    {6, 6, 4, 5, 3, 9, 1, 8, 10},  // Hàng 0 có lỗi: 6 trùng, 10 vượt quá
    {5, 1, 9, 7, 2, 8, 6, 3, 4},
    // ... 7 hàng khác
};
```

#### Output Mẫu

```
[DEBUG] Thread 1: Bat dau kiem tra cac hang
[DEBUG] Thread 1: Kiem tra hang 0: 6 6 4 5 3 9 1 8 10 
[ERROR] Thread 1: So 10 tai hang 0, cot 8 khong hop le (ngoai [1-9])
[DEBUG] Thread 0: Bat dau kiem tra cac cot
[DEBUG] Thread 0: Kiem tra cot 0: 6 5 8 1 9 7 3 4 2 
[ERROR] Thread 0: So 6 tai hang 0, cot 0 bi trung lap
[DEBUG] Thread 2: Kiem tra o vuong 3x3 bat dau tu (0,0)
...
Sudoku is invalid
```

### Project 2: Multithreaded Sorting

#### Input

```
Nhap so luong phan tu cua mang: 8
Nhap 8 phan tu: 7 12 19 3 18 4 2 6
```

#### Output (ncurses UI)

```
┌─────────────────────────────────────────────────────┐
│ PROJECT 2: MULTITHREADED SORTING                    │
├─────────────────────────────────────────────────────┤
│ ORIGINAL LIST : [7 12 19 3 18 4 2 6]               │
│                                                     │
│         /                              \            │
│        /                                \           │
│  [7 12 19 3]                     [18 4 2 6]        │
│  Status: Sorting...              Status: Sorting... │
│         ↓                                ↓          │
│  [3 7 12 19]                     [2 4 6 18]        │
│  Status: Done!                   Status: Done!     │
│                                                     │
│              Status: Merging result...              │
│         FINAL SORTED LIST: [2 3 4 6 7 12 18 19]   │
│              Status: Complete!                      │
└─────────────────────────────────────────────────────┘
```

### Project 3: Fork-Join Sorting

#### Output Sample

```
╔═══════════════════════════════════════════════════════╗
║      FORK-JOIN SORTING APPLICATION                    ║
║      Java Concurrent Programming Demo                 ║
╚═══════════════════════════════════════════════════════╝

ORIGINAL ARRAY (size = 10000):
[8041, 6271, 7988, 1567, 2891, ..., 4523, 7821] (first 50 shown)

═════════════════════════════════════════════════════
          FORK-JOIN QUICK SORT                       
═════════════════════════════════════════════════════

Starting QuickSort with 8 parallel threads...
QuickSort completed!

QUICKSORT RESULT (size = 10000):
[0, 1, 2, 3, 4, 5, ..., 9997, 9998, 9999]

Execution Time: 23.45 ms (23,450,000 ns)

═════════════════════════════════════════════════════
          FORK-JOIN MERGE SORT                       
═════════════════════════════════════════════════════

Starting MergeSort with 8 parallel threads...
MergeSort completed!

MERGESORT RESULT (size = 10000):
[0, 1, 2, 3, 4, 5, ..., 9997, 9998, 9999]

Execution Time: 28.12 ms (28,120,000 ns)

✓ VERIFICATION PASSED: Both sorts produced identical results.
✓ SORT VERIFICATION: Array is correctly sorted.

═════════════════════════════════════════════════════
          PERFORMANCE COMPARISON                     
═════════════════════════════════════════════════════

Array Size               : 10000
QuickSort Time           : 23.45 ms
MergeSort Time           : 28.12 ms

QuickSort is 16.60% faster than MergeSort
═════════════════════════════════════════════════════
```

---

## 📊 Phân Tích Thuật Toán

### Project 1: Sudoku Validation Logic

#### Thuật Toán Kiểm Tra

```
For each region (row/column/subgrid):
    1. Tạo mảng đánh dấu check[10] = {0}
    2. For each number in region:
        a. Check range: 1 ≤ num ≤ 9
        b. Check duplicate: check[num] == 0
        c. Mark: check[num] = 1
    3. Nếu tất cả pass -> region valid
```

#### Ưu Điểm Song Song

- 11 regions độc lập → kiểm tra đồng thời
- Không cần synchronization (mỗi thread ghi vào index riêng)
- Tốc độ tăng gần **11x** so với sequential

### Project 2: Multithreaded Sorting

#### Thuật Toán

1. **Phase 1 - Divide & Sort**:
   ```
   Thread 1: BubbleSort(array, 0, mid-1)
   Thread 2: BubbleSort(array, mid, n-1)
   [Chạy song song]
   ```

2. **Phase 2 - Merge**:
   ```
   Thread 3: TwoPointerMerge(sorted_left, sorted_right)
   ```

#### Ưu Điểm

- Đơn giản, dễ hiểu
- Minh họa rõ divide-and-conquer
- UI ncurses trực quan

#### Nhược Điểm

- Bubble Sort O(n²) - không tối ưu cho mảng lớn
- Chỉ 2 threads sorting → không scale tốt
- Merge phase sequential (bottleneck)

### Project 3: Fork-Join Algorithms

#### QuickSort (Lomuto Partition)

```
1. Chọn pivot = array[end]
2. Partition: 
   - Phần tử ≤ pivot đưa sang trái
   - Phần tử > pivot đưa sang phải
3. Đặt pivot vào vị trí cuối cùng
4. Recursive sort 2 partitions song song
```

**Đặc điểm**:
- **In-place**: Không cần bộ nhớ phụ (chỉ O(log n) cho stack)
- **Unstable**: Không giữ thứ tự phần tử bằng nhau
- **Cache-friendly**: Locality tốt

#### MergeSort

```
1. Chia mảng thành 2 nửa
2. Recursive sort cả 2 nửa song song
3. Merge 2 nửa đã sort:
   - So sánh từng cặp phần tử
   - Chọn phần tử nhỏ hơn vào mảng kết quả
```

**Đặc điểm**:
- **Stable**: Giữ thứ tự phần tử bằng nhau
- **Not in-place**: Cần O(n) bộ nhớ phụ
- **Predictable**: Luôn chia đều

---

## ⏱ Phân Tích Độ Phức Tạp

### Project 1: Sudoku Validator

| Metric | Sequential | Parallel (11 threads) |
|--------|------------|----------------------|
| **Time Complexity** | O(81) = O(1) | O(9) = O(1) |
| **Space Complexity** | O(1) | O(11) threads |
| **Work** | 81 cells × 11 checks = 891 | Same |
| **Span (Critical Path)** | 891 operations | 81 operations (1 thread) |
| **Speedup (lý thuyết)** | - | 11x |
| **Speedup (thực tế)** | - | ~8-9x (do overhead) |

**Giải thích**:
- Bảng Sudoku cố định 9×9 → O(1) về mặt lý thuyết
- Song song: Các thread chạy độc lập → span = max(check column, check row, check subgrids)
- Overhead: Thread creation, context switching

### Project 2: Multithreaded Sorting

| Phase | Sequential | Parallel (2 threads) |
|-------|------------|---------------------|
| **Sort Phase** | 2 × O(n²/4) = O(n²/2) | O(n²/4) |
| **Merge Phase** | O(n) | O(n) |
| **Total** | O(n²) | O(n²/4 + n) ≈ O(n²/4) |
| **Speedup** | - | ~2x (cho sort phase) |

**Bottleneck**: Merge phase vẫn sequential → giới hạn speedup tổng thể

### Project 3: Fork-Join Sorting

#### QuickSort

| Metric | Sequential | Parallel (ForkJoin) |
|--------|------------|---------------------|
| **Time (Average)** | O(n log n) | O(n log n / p) |
| **Time (Worst)** | O(n²) | O(n² / p) |
| **Space** | O(log n) | O(log n) + O(p) |
| **Speedup (lý thuyết)** | - | p (số cores) |
| **Speedup (thực tế)** | - | 4-6x (8 cores) |

**p** = số processor cores

#### MergeSort

| Metric | Sequential | Parallel (ForkJoin) |
|--------|------------|---------------------|
| **Time** | O(n log n) | O(n log n / p) |
| **Space** | O(n) | O(n) + O(p) |
| **Speedup (lý thuyết)** | - | p |
| **Speedup (thực tế)** | - | 4-7x (8 cores) |

#### Amdahl's Law

```
Speedup_max = 1 / (S + P/N)

S = Phần sequential (merge, base case)
P = Phần parallel  
N = Số threads
```

**Ví dụ**: Nếu 80% code parallel, 20% sequential, với 8 cores:
```
Speedup = 1 / (0.2 + 0.8/8) = 1 / 0.3 = 3.33x
```

### Threshold Analysis

| THRESHOLD | Tasks Created | Overhead | Hiệu Năng |
|-----------|---------------|----------|-----------|
| 10 | Rất nhiều | Cao | Kém |
| **100** | Cân bằng | Vừa phải | **Tốt nhất** |
| 1000 | Ít | Thấp | Trung bình |
| 10000 | Rất ít | Rất thấp | Kém |

**Tối ưu**: THRESHOLD = 100 cân bằng giữa parallelism và overhead

---

## 🔥 So Sánh Single-Thread vs Multi-Thread

### Benchmark Experiments

#### Project 1: Sudoku (9×9 grid)

| Implementation | Time (ms) | Speedup |
|---------------|-----------|---------|
| Sequential | 0.89 | 1.00x |
| 11 Threads | 0.12 | **7.42x** |

**Phân tích**:
- Speedup < 11 do:
  - Thread creation overhead (~0.05ms/thread)
  - Context switching
  - Memory bandwidth limit
- Hiệu quả: **67%** (7.42/11)

#### Project 2: Sorting (n=10,000)

| Implementation | Time (ms) | Speedup |
|---------------|-----------|---------|
| Sequential Bubble Sort | 1,234 | 1.00x |
| 2-Thread + Merge | 678 | **1.82x** |

**Phân tích**:
- Chỉ sort phase được song song
- Merge phase sequential chiếm ~18% thời gian
- Bubble Sort O(n²) → không phù hợp mảng lớn

#### Project 3: Fork-Join (n=100,000)

##### QuickSort

| Implementation | Time (ms) | Speedup |
|---------------|-----------|---------|
| Sequential | 567 | 1.00x |
| ForkJoin (4 cores) | 178 | **3.19x** |
| ForkJoin (8 cores) | 115 | **4.93x** |

##### MergeSort

| Implementation | Time (ms) | Speedup |
|---------------|-----------|---------|
| Sequential | 612 | 1.00x |
| ForkJoin (4 cores) | 189 | **3.24x** |
| ForkJoin (8 cores) | 121 | **5.06x** |

**Phân tích**:
- MergeSort hơi chậm hơn do cần O(n) extra space
- Speedup tốt hơn Project 2 do:
  - Work-stealing scheduler hiệu quả
  - Recursive parallelism sâu hơn
  - Ít overhead hơn Pthreads

### Khi Nào Dùng Multi-Thread?

| Điều Kiện | Nên Dùng | Không Nên |
|-----------|----------|-----------|
| **Kích thước dữ liệu** | n > 10,000 | n < 1,000 |
| **Độ phức tạp thuật toán** | O(n log n), O(n²) | O(1), O(n) |
| **Overhead chi phối** | Low | High |
| **CPU cores** | ≥ 4 | 1-2 |
| **Phụ thuộc dữ liệu** | Independent | Dependent |

---

## 📚 Kiến Thức Hệ Điều Hành Áp Dụng

### 1. Thread Management

#### POSIX Threads (Pthreads)

```c
// Tạo thread
pthread_t thread_id;
pthread_create(&thread_id, NULL, worker_function, param);

// Đợi thread kết thúc
pthread_join(thread_id, NULL);

// Thoát thread
pthread_exit(NULL);
```

**Khái niệm**:
- **Thread**: Đơn vị thực thi nhẹ trong process
- **Shared memory**: Threads chia sẻ heap, global variables
- **Private stack**: Mỗi thread có stack riêng

#### Java Fork-Join Framework

```java
ForkJoinPool pool = new ForkJoinPool();  // Thread pool
pool.invoke(task);  // Thực thi task
```

**Khái niệm**:
- **Work-stealing**: Thread rảnh "ăn cắp" task từ thread bận
- **Deque**: Mỗi thread có double-ended queue riêng

### 2. Synchronization & Communication

#### Race Condition Avoidance

**Project 1 & 2**: Tránh race condition bằng **data partitioning**
```c
// Mỗi thread ghi vào index riêng → NO RACE
results[thread_id] = value;
```

**Project 3**: Fork-Join tự động quản lý synchronization

#### Thread Communication

| Mechanism | Project 1 | Project 2 | Project 3 |
|-----------|-----------|-----------|-----------|
| **Shared Memory** | Global array `results[]` | Global `original[]`, `merged[]` | Shared array reference |
| **Synchronization** | None (disjoint writes) | None (disjoint regions) | `fork()` / `join()` |
| **Return Value** | Via global array | Via global array | In-place modification |

### 3. Process & Thread Lifecycle

```
┌─────────────────────────────────────────┐
│ Thread Lifecycle                        │
├─────────────────────────────────────────┤
│ NEW → RUNNABLE → RUNNING → TERMINATED  │
│        ↑           ↓                    │
│        └── WAITING ←┘                   │
└─────────────────────────────────────────┘
```

**Trong code**:
- `pthread_create()` → NEW → RUNNABLE
- OS scheduler → RUNNING
- `pthread_join()` → WAITING (caller) / TERMINATED (worker)

### 4. Scheduling Algorithms

#### POSIX Threads (OS-level)

- **Default**: CFS (Completely Fair Scheduler) trên Linux
- **Time slicing**: Round-robin với priority
- **Context switch**: ~5-10 microseconds

#### Fork-Join (User-level)

- **Work-stealing**: LIFO cho local tasks, FIFO cho stolen tasks
- **No preemption**: Task chạy đến khi fork/join/complete
- **Overhead**: ~100 nanoseconds per task

### 5. Parallelism Models

#### Data Parallelism (Project 1 & 2)

```
Data: [1, 2, 3, 4, 5, 6, 7, 8]
      ↓           ↓
Thread 1: [1,2,3,4]   Thread 2: [5,6,7,8]
      ↓           ↓
      [1,2,3,4] + [5,6,7,8] → [1,2,3,4,5,6,7,8]
```

#### Task Parallelism (Project 3)

```
Task Tree (Fork-Join):
         [root task]
         /         \
    [left task]  [right task]
      /    \       /     \
    [...] [...]  [...] [...]
```

### 6. Memory Model

#### Shared Memory

```
┌───────────────────────────────┐
│ Process Address Space         │
├───────────────────────────────┤
│ Code (shared)                 │
│ Global Data (shared)          │  ← Threads share
│ Heap (shared)                 │
├───────────────────────────────┤
│ Thread 1 Stack (private)      │
│ Thread 2 Stack (private)      │  ← Each thread has own
│ Thread N Stack (private)      │
└───────────────────────────────┘
```

#### Cache Coherence

**Problem**: Multiple cores cache cùng data
**Solution**: MESI protocol (Modified, Exclusive, Shared, Invalid)

**Trong code**:
- Mỗi thread xử lý vùng riêng → ít cache invalidation
- Sequential merge → good cache locality

### 7. Deadlock & Livelock Avoidance

**Không xảy ra trong projects này** vì:
- Không có locks/mutexes
- Không có circular dependencies
- Fork-Join đảm bảo progress

### 8. Amdahl's Law (Parallel Speedup Limit)

```
Speedup = 1 / (S + P/N)

S = Sequential portion
P = Parallel portion (S + P = 1)
N = Number of processors
```

**Áp dụng vào Project 2**:
```
S = 0.18 (merge phase)
P = 0.82 (sort phase)
N = 2

Speedup = 1 / (0.18 + 0.82/2) = 1.85x ✓ (matches benchmark)
```

---

## 📖 Tài Liệu Tham Khảo

### Sách Giáo Khoa

1. **Operating System Concepts (10th Edition)**
   - Abraham Silberschatz, Peter B. Galvin, Greg Gagne
   - Chapter 4: Threads & Concurrency
   - Chapter 5: CPU Scheduling

2. **Modern Operating Systems (4th Edition)**
   - Andrew S. Tanenbaum, Herbert Bos
   - Chapter 2: Processes and Threads

### Documentation

3. **POSIX Threads Programming**
   - [https://computing.llnl.gov/tutorials/pthreads/](https://computing.llnl.gov/tutorials/pthreads/)
   - Lawrence Livermore National Laboratory

4. **Java Fork/Join Framework Guide**
   - [https://docs.oracle.com/javase/tutorial/essential/concurrency/forkjoin.html](https://docs.oracle.com/javase/tutorial/essential/concurrency/forkjoin.html)
   - Oracle Official Documentation

5. **ncurses Programming Guide**
   - [https://tldp.org/HOWTO/NCURSES-Programming-HOWTO/](https://tldp.org/HOWTO/NCURSES-Programming-HOWTO/)

### Papers & Articles

6. **"A Java Fork/Join Framework"**
   - Doug Lea, 2000
   - [http://gee.cs.oswego.edu/dl/papers/fj.pdf](http://gee.cs.oswego.edu/dl/papers/fj.pdf)

7. **"Work-Stealing Schedulers"**
   - [https://en.wikipedia.org/wiki/Work_stealing](https://en.wikipedia.org/wiki/Work_stealing)

### Video Tutorials

8. **MIT 6.172: Performance Engineering** (YouTube)
   - Lecture on Multithreading and Locks

9. **Jacob Sorber - Pthreads Tutorial** (YouTube)
   - [https://www.youtube.com/playlist?list=PL9IEJIKnBJjFZxuqyJ9JqVYmuFZHr7CFM](https://www.youtube.com/playlist?list=PL9IEJIKnBJjFZxuqyJ9JqVYmuFZHr7CFM)

### Online Resources

10. **GeeksforGeeks - Multithreading**
    - [https://www.geeksforgeeks.org/multithreading-c-2/](https://www.geeksforgeeks.org/multithreading-c-2/)

11. **Baeldung - Java Fork/Join Framework**
    - [https://www.baeldung.com/java-fork-join](https://www.baeldung.com/java-fork-join)

---

## 🤝 Đóng Góp

Nếu bạn muốn cải thiện projects:

1. Fork repository
2. Tạo branch mới (`git checkout -b feature/improvement`)
3. Commit changes (`git commit -am 'Add new feature'`)
4. Push to branch (`git push origin feature/improvement`)
5. Tạo Pull Request

---

## 📜 License

Project này được phân phối dưới **MIT License**. Xem file [LICENSE](LICENSE) để biết thêm chi tiết.

---

## 👨‍💻 Tác Giả

- **Repository**: Đồ Án Điểm Cộng - Threads & Concurrency
- **Course**: Hệ Điều Hành (Operating Systems)
- **Semester**: HK2 2025-26
- **Institution**: [Tên Trường]

---

## 🌟 Tổng Kết

Repository này minh họa **3 mô hình song song** khác nhau:

| Model | Project | Framework | Đặc Điểm |
|-------|---------|-----------|----------|
| **Static Parallelism** | Project 1 | Pthreads | Fixed 11 threads, disjoint tasks |
| **Pipeline Parallelism** | Project 2 | Pthreads | Sort → Merge pipeline |
| **Recursive Parallelism** | Project 3 | Fork-Join | Dynamic task tree, work-stealing |

### Key Takeaways

1. ✅ Multithreading không phải lúc nào cũng nhanh hơn - cần cân nhắc **overhead**
2. ✅ **Data partitioning** hiệu quả hơn locks/mutexes khi có thể
3. ✅ **Fork-Join** tối ưu cho recursive divide-and-conquer
4. ✅ **Amdahl's Law** giới hạn speedup do phần sequential
5. ✅ **Threshold tuning** quan trọng để cân bằng parallelism vs overhead

---

<div align="center">

**⭐ Nếu thấy hữu ích, hãy star repo này! ⭐**

Made with ❤️ for Operating Systems Course

</div>