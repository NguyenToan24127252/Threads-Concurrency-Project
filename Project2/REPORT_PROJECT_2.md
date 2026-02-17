# BÁO CÁO ĐỒ ÁN PROJECT 2
## MULTITHREADED SORTING APPLICATION

**Môn học:** Hệ Điều Hành  
**Đề tài:** Ứng dụng sắp xếp đa luồng sử dụng POSIX Threads  
**Ngày:** 18/02/2026

---

## MỤC LỤC

1. [Giới thiệu](#1-giới-thiệu)
2. [Cơ sở lý thuyết](#2-cơ-sở-lý-thuyết)
3. [Phân tích yêu cầu đề bài](#3-phân-tích-yêu-cầu-đề-bài)
4. [Thiết kế chương trình](#4-thiết-kế-chương-trình)
5. [Cài đặt chương trình](#5-cài-đặt-chương-trình)
6. [Phân tích tính đúng đắn](#6-phân-tích-tính-đúng-đắn)
7. [Kết quả chạy thử](#7-kết-quả-chạy-thử)
8. [Ưu điểm và hạn chế](#8-ưu-điểm-và-hạn-chế)
9. [Kết luận](#9-kết-luận)

---

## 1. GIỚI THIỆU

### 1.1. Mục tiêu của Project

Project 2 nhằm xây dựng một ứng dụng sắp xếp mảng số nguyên sử dụng kỹ thuật lập trình đa luồng. Chương trình chia mảng đầu vào thành hai phần bằng nhau, sử dụng hai luồng độc lập để sắp xếp song song từng phần, sau đó dùng luồng thứ ba để trộn hai danh sách con đã sắp xếp thành một danh sách hoàn chỉnh. Mục tiêu chính bao gồm:

- Hiểu và áp dụng cơ chế POSIX Threads trong ngôn ngữ C
- Thực hành kỹ thuật chia để trị trong xử lý song song
- Quản lý bộ nhớ chung giữa các luồng một cách an toàn
- Đồng bộ hóa các luồng thực thi thông qua pthread_join
- Trực quan hóa quá trình thực thi bằng thư viện ncurses

### 1.2. Ý nghĩa của lập trình đa luồng

Lập trình đa luồng là một kỹ thuật quan trọng trong hệ điều hành hiện đại, cho phép tận dụng tối đa tài nguyên phần cứng, đặc biệt là các bộ vi xử lý đa nhân. Thay vì xử lý tuần tự, đa luồng cho phép nhiều tác vụ được thực thi đồng thời, giảm thời gian xử lý tổng thể và tăng hiệu năng hệ thống. Trong bối cảnh thuật toán sắp xếp, việc chia nhỏ công việc cho các luồng độc lập giúp tăng tốc độ xử lý, đồng thời minh họa rõ nét về cơ chế đồng bộ hóa và quản lý tài nguyên chung.

---

## 2. CƠ SỞ LÝ THUYẾT

### 2.1. Khái niệm Thread

Thread (luồng) là đơn vị thực thi nhỏ nhất trong một tiến trình. Khác với tiến trình độc lập, các thread trong cùng một tiến trình chia sẻ không gian địa chỉ, bao gồm vùng nhớ heap, biến toàn cục, và các tài nguyên hệ thống. Mỗi thread có stack riêng biệt để lưu trữ biến cục bộ và ngữ cảnh thực thi. Đặc điểm này giúp thread có chi phí chuyển đổi ngữ cảnh thấp hơn so với tiến trình, đồng thời dễ dàng chia sẻ dữ liệu.

### 2.2. POSIX Threads (Pthreads)

POSIX Threads là một chuẩn API được định nghĩa trong chuẩn POSIX.1c cho lập trình đa luồng trên hệ điều hành Unix/Linux. Thư viện pthread cung cấp các hàm cơ bản:

- `pthread_create()`: Tạo một luồng mới
- `pthread_join()`: Đợi một luồng kết thúc
- `pthread_exit()`: Kết thúc luồng hiện tại
- `pthread_mutex_lock/unlock()`: Khóa/mở khóa mutex
- `pthread_cond_wait/signal()`: Biến điều kiện

Các hàm này cho phép lập trình viên kiểm soát hoàn toàn vòng đời và đồng bộ hóa của các luồng.

### 2.3. Race Condition

Race condition xảy ra khi hai hoặc nhiều luồng cùng truy cập và thay đổi dữ liệu chung mà không có cơ chế đồng bộ hóa, dẫn đến kết quả không xác định. Ví dụ, nếu hai luồng cùng tăng giá trị của một biến toàn cục, kết quả cuối cùng có thể không chính xác do thao tác đọc-sửa-ghi không được thực hiện nguyên tử.

### 2.4. Shared Memory

Trong pthread, các luồng chia sẻ toàn bộ không gian địa chỉ của tiến trình cha, bao gồm biến toàn cục, heap, và các vùng dữ liệu tĩnh. Điều này cho phép truyền thông hiệu quả giữa các luồng mà không cần cơ chế IPC phức tạp. Tuy nhiên, việc truy cập đồng thời vào vùng nhớ chung đòi hỏi phải có cơ chế đồng bộ hóa để tránh race condition.

### 2.5. Thread Synchronization

Trong project này, không cần sử dụng mutex hay semaphore vì:

1. Hai luồng sắp xếp hoạt động trên hai phần riêng biệt của mảng, không có vùng nhớ chung được ghi đồng thời
2. Luồng trộn chỉ bắt đầu sau khi hai luồng sắp xếp hoàn tất (đảm bảo bởi pthread_join)
3. Không có thao tác ghi đồng thời vào cùng một vùng nhớ

Cơ chế đồng bộ hóa ngầm định được thực hiện thông qua `pthread_join()`, đảm bảo thứ tự thực thi tuần tự giữa các giai đoạn.

### 2.6. Mô hình Fork-Join

Mô hình Fork-Join là một mẫu thiết kế phổ biến trong lập trình song song:

- **Fork**: Chia công việc lớn thành các tác vụ nhỏ, tạo các luồng con để thực thi song song
- **Join**: Đợi tất cả luồng con hoàn thành, sau đó tổng hợp kết quả

Trong project này, luồng chính (parent thread) fork ra hai luồng sắp xếp, sau đó join để đợi chúng hoàn tất trước khi fork luồng trộn.

---

## 3. PHÂN TÍCH YÊU CẦU ĐỀ BÀI

### 3.1. Chia mảng làm hai phần

Theo yêu cầu, mảng số nguyên ban đầu được chia thành hai danh sách con có kích thước bằng nhau. Với mảng có `n` phần tử:

- Danh sách con 1: từ chỉ số `0` đến `(n/2) - 1`
- Danh sách con 2: từ chỉ số `n/2` đến `n - 1`

Việc chia đều đảm bảo tải công việc phân bổ cân bằng giữa hai luồng.

### 3.2. Hai thread sắp xếp (Sorting Threads)

Hai luồng độc lập được tạo ra, mỗi luồng chịu trách nhiệm sắp xếp một nửa của mảng toàn cục. Các luồng này hoạt động song song, không can thiệp vào vùng dữ liệu của nhau. Mỗi luồng nhận tham số bao gồm:

- Chỉ số bắt đầu (start_index)
- Chỉ số kết thúc (end_index)
- Thông tin hiển thị giao diện

### 3.3. Một thread trộn (Merging Thread)

Sau khi hai luồng sắp xếp hoàn thành, một luồng thứ ba được tạo để trộn hai danh sách con đã sắp xếp thành một danh sách hoàn chỉnh. Luồng này đọc dữ liệu từ hai nửa của mảng gốc và ghi vào mảng thứ hai (mảng kết quả).

### 3.4. Sử dụng Global Array

Đề bài yêu cầu sử dụng hai mảng toàn cục:

1. **Mảng original**: Mảng ban đầu, được hai luồng sắp xếp tại chỗ (in-place)
2. **Mảng merged**: Mảng kết quả sau khi trộn

Việc dùng biến toàn cục giúp đơn giản hóa việc chia sẻ dữ liệu giữa các luồng.

### 3.5. Parent Thread chờ hoàn tất

Luồng chính (main thread) đóng vai trò điều phối:

1. Tạo hai luồng sắp xếp
2. Đợi cả hai hoàn thành (pthread_join)
3. Tạo luồng trộn
4. Đợi luồng trộn hoàn thành
5. Hiển thị kết quả cuối cùng

---

## 4. THIẾT KẾ CHƯƠNG TRÌNH

### 4.1. Sơ đồ hoạt động các thread

```
                    MAIN THREAD
                         |
                [Khởi tạo mảng]
                         |
          +--------------+--------------+
          |                             |
    THREAD 1                       THREAD 2
  [Sort Left Half]             [Sort Right Half]
   Index: 0 -> mid-1            Index: mid -> n-1
          |                             |
          +-------------+---------------+
                        |
                  [pthread_join]
                        |
                    THREAD 3
                 [Merge Worker]
              [Trộn 2 nửa đã sort]
                        |
                  [pthread_join]
                        |
                [Hiển thị kết quả]
                        |
                      [Exit]
```

### 4.2. Cấu trúc dữ liệu parameters

Để truyền nhiều tham số cho mỗi luồng, chương trình định nghĩa struct:

```c
typedef struct {
    int start_index;   // Chỉ số bắt đầu trong mảng
    int end_index;     // Chỉ số kết thúc trong mảng
    int y;             // Tọa độ y trên giao diện ncurses
    int x;             // Tọa độ x trên giao diện ncurses
    char *title;       // Tiêu đề hiển thị
    int color;         // Mã màu hiển thị
} parameters;
```

Struct này cho phép mỗi luồng biết chính xác phần nào của mảng cần xử lý, đồng thời hỗ trợ việc trực quan hóa trên giao diện.

### 4.3. Cách chia chỉ số mảng

Với mảng có `total_size` phần tử:

```c
int mid = total_size / 2;

// Thread 1: Xử lý nửa trái
parameters p1 = {0, mid - 1, 10, 5, "Sublist 0", 2};

// Thread 2: Xử lý nửa phải
parameters p2 = {mid, total_size - 1, 10, 45, "Sublist 1", 2};
```

Cách chia này đảm bảo:
- Không có phần tử nào bị bỏ sót
- Không có phần tử nào bị xử lý trùng lặp
- Hai luồng hoàn toàn độc lập

### 4.4. Thuật toán Bubble Sort

Chương trình sử dụng Bubble Sort để sắp xếp từng nửa mảng. Thuật toán hoạt động như sau:

```c
for (int i = start_index; i < end_index; i++) {
    for (int j = start_index; j < end_index - (i - start_index); j++) {
        if (original[j] > original[j+1]) {
            int temp = original[j];
            original[j] = original[j+1];
            original[j+1] = temp;
        }
    }
}
```

Bubble Sort so sánh từng cặp phần tử liền kề và hoán đổi nếu chúng không theo thứ tự. Độ phức tạp thời gian là O(n²), phù hợp cho mảng nhỏ hoặc mục đích minh họa.

### 4.5. Thuật toán Merge

Sau khi hai nửa mảng đã được sắp xếp, luồng trộn áp dụng thuật toán merge:

```c
int i = 0;           // Con trỏ nửa trái
int j = mid;         // Con trỏ nửa phải  
int k = 0;           // Con trỏ mảng kết quả

while (i < mid && j < total_size) {
    if (original[i] < original[j]) {
        merged[k++] = original[i++];
    } else {
        merged[k++] = original[j++];
    }
}
// Sao chép phần tử còn lại
while (i < mid) merged[k++] = original[i++];
while (j < total_size) merged[k++] = original[j++];
```

Thuật toán này có độ phức tạp O(n), so sánh từng phần tử của hai nửa và chọn phần tử nhỏ hơn để đưa vào mảng kết quả.

---

## 5. CÀI ĐẶT CHƯƠNG TRÌNH

### 5.1. Khởi tạo và cấp phát động

Chương trình cho phép người dùng nhập kích thước mảng tùy ý:

```c
printf("Nhap so luong phan tu cua mang: ");
scanf("%d", &total_size);

original = (int*)malloc(total_size * sizeof(int));
merged = (int*)malloc(total_size * sizeof(int));
```

Việc cấp phát động giúp chương trình linh hoạt với mọi kích thước đầu vào, đồng thời tránh lãng phí bộ nhớ.

### 5.2. Hàm pthread_create

Tạo thread sắp xếp:

```c
pthread_t th1, th2;
pthread_create(&th1, NULL, sort_worker, &p1);
pthread_create(&th2, NULL, sort_worker, &p2);
```

Tham số truyền vào:
- `&th1`: Con trỏ đến thread ID
- `NULL`: Thuộc tính mặc định
- `sort_worker`: Hàm thực thi của thread
- `&p1`: Tham số truyền vào hàm

### 5.3. Hàm pthread_join

Đồng bộ hóa các thread:

```c
pthread_join(th1, NULL);
pthread_join(th2, NULL);
```

Hàm này block luồng chính cho đến khi thread được chỉ định hoàn thành, đảm bảo thứ tự thực thi đúng.

### 5.4. Hàm sort_worker

```c
void *sort_worker(void *param) {
    parameters *p = (parameters *)param;
    
    // Hiển thị trạng thái
    mvprintw(p->y - 1, p->x, "Status: Sorting...");
    refresh();
    sleep(2);
    
    // Sắp xếp phần được gán
    for (int i = p->start_index; i < p->end_index; i++) {
        for (int j = p->start_index; j < p->end_index - (i - p->start_index); j++) {
            if (original[j] > original[j+1]) {
                int temp = original[j];
                original[j] = original[j+1];
                original[j+1] = temp;
            }
        }
    }
    
    // Hiển thị kết quả
    int n_sub = p->end_index - p->start_index + 1;
    draw_pretty_box(p->y, p->x, p->title, &original[p->start_index], n_sub, 2);
    
    pthread_exit(0);
}
```

Hàm này nhận struct parameters, thực hiện sắp xếp trên phần được chỉ định, và cập nhật giao diện.

### 5.5. Hàm merge_worker

```c
void *merge_worker(void *param) {
    mvprintw(14, 20, "Status: Merging result...");
    refresh();
    sleep(1);
    
    int mid = total_size / 2;
    int i = 0, j = mid, k = 0;
    
    while (i < mid && j < total_size) {
        if (original[i] < original[j]) {
            merged[k++] = original[i++];
        } else {
            merged[k++] = original[j++];
        }
    }
    while (i < mid) merged[k++] = original[i++];
    while (j < total_size) merged[k++] = original[j++];
    
    draw_pretty_box(16, 20, "FINAL SORTED LIST", merged, total_size, 3);
    pthread_exit(0);
}
```

### 5.6. Giao diện ncurses

Thư viện ncurses cung cấp khả năng hiển thị text mode đẹp mắt:

```c
initscr();              // Khởi tạo ncurses
start_color();          // Bật chế độ màu
init_pair(1, COLOR_CYAN, COLOR_BLACK);
curs_set(0);            // Ẩn con trỏ
noecho();               // Không hiển thị input

// Vẽ hộp
WINDOW *win = newwin(5, (n * 4) + 10, y, x);
box(win, 0, 0);
mvwprintw(win, 0, 2, " %s ", title);
wrefresh(win);

// Kết thúc
endwin();
```

---

## 6. PHÂN TÍCH TÍNH ĐÚNG ĐẮN

### 6.1. Không xảy ra Race Condition

Chương trình an toàn về mặt đồng bộ vì:

1. **Phân vùng rõ ràng**: Thread 1 chỉ ghi vào `original[0...mid-1]`, Thread 2 chỉ ghi vào `original[mid...n-1]`. Hai vùng nhớ này không giao nhau.

2. **Thứ tự thực thi**: Luồng trộn chỉ bắt đầu sau khi cả hai luồng sắp xếp hoàn tất, do đó chỉ có thao tác đọc trên mảng original, không có ghi đồng thời.

3. **Mảng riêng biệt**: Luồng trộn ghi vào mảng merged, hoàn toàn tách biệt với mảng original.

### 6.2. Thread-safe

Do không có:
- Ghi đồng thời vào cùng vùng nhớ
- Đọc/ghi đồng thời vào cùng biến
- Truy cập tài nguyên chia sẻ không được bảo vệ

Chương trình đảm bảo tính thread-safe mà không cần mutex hay semaphore.

### 6.3. Luồng thực thi

```
1. Main thread khởi tạo mảng original
2. Main thread tạo Thread 1 và Thread 2
3. Thread 1 và Thread 2 thực thi song song
4. Main thread block tại pthread_join(th1) và pthread_join(th2)
5. Sau khi cả hai thread hoàn tất, Main thread tiếp tục
6. Main thread tạo Thread 3 (merge_worker)
7. Thread 3 đọc original, ghi vào merged
8. Main thread block tại pthread_join(th3)
9. Sau khi Thread 3 hoàn tất, Main thread hiển thị kết quả
10. Main thread thu hồi bộ nhớ và kết thúc
```

---

## 7. KẾT QUẢ CHẠY THỬ

### 7.1. Mô tả giao diện ncurses

Giao diện chương trình được chia thành các vùng:

- Dòng 1: Tiêu đề project
- Dòng 3: Hộp hiển thị mảng ban đầu (màu cyan)
- Dòng 8-9: Mũi tên chỉ sự phân chia
- Dòng 10: Hai hộp hiển thị sublist đang được sắp xếp (màu vàng)
- Dòng 14: Trạng thái merging
- Dòng 16: Hộp hiển thị kết quả cuối cùng (màu xanh lá)
- Dòng 22: Thông báo nhấn Enter để thoát

### 7.2. Ví dụ Input

```
Nhap so luong phan tu cua mang: 10
Nhap 10 phan tu (cach nhau bang khoang trang): 9 3 7 1 5 8 2 6 4 0
```

### 7.3. Ví dụ Output

Giao diện hiển thị:

```
                PROJECT 2: MULTITHREADED SORTING

    ┌─ ORIGINAL LIST ──────────────────────┐
    │                                      │
    │  9 3 7 1 5 8 2 6 4 0                 │
    │                                      │
    └──────────────────────────────────────┘

                  /        \
                 /          \

    ┌─ Sublist 0 ──┐      ┌─ Sublist 1 ──┐
    │              │      │              │
    │  1 3 5 7 9   │      │  0 2 4 6 8   │
    │              │      │              │
    └──────────────┘      └──────────────┘

                Status: Merging result...

    ┌─ FINAL SORTED LIST ──────────────────┐
    │                                      │
    │  0 1 2 3 4 5 6 7 8 9                 │
    │                                      │
    └──────────────────────────────────────┘

              NHAN PHIM ENTER DE THOAT...
```

Chương trình thực thi thành công, hiển thị từng bước sắp xếp và trộn một cách trực quan.

---

## 8. ƯU ĐIỂM VÀ HẠN CHẾ

### 8.1. Ưu điểm

1. **Minh họa rõ ràng**: Sử dụng ncurses giúp người dùng theo dõi trực quan quá trình thực thi của các luồng, thấy được sự song song và đồng bộ hóa.

2. **Cấu trúc đơn giản**: Thiết kế rõ ràng với phân chia trách nhiệm rõ ràng giữa các luồng, dễ hiểu và bảo trì.

3. **An toàn bộ nhớ**: Không có race condition nhờ phân vùng rõ ràng và đồng bộ hóa bằng pthread_join.

4. **Linh hoạt**: Cho phép người dùng nhập mảng với kích thước bất kỳ nhờ cấp phát động.

5. **Đúng chuẩn POSIX**: Sử dụng pthread API chuẩn, có thể chạy trên mọi hệ thống Unix/Linux.

6. **Trực quan**: Giao diện màu sắc, hộp khung, và animation giúp dễ dàng quan sát quá trình xử lý.

### 8.2. Hạn chế

1. **Thuật toán chưa tối ưu**: Bubble Sort có độ phức tạp O(n²), không phù hợp cho mảng lớn. Có thể thay bằng Quick Sort hoặc Merge Sort để cải thiện hiệu năng.

2. **Chỉ chia 2 luồng**: Với CPU đa nhân hiện đại (8, 16 core), việc chỉ chia 2 luồng chưa tận dụng hết khả năng xử lý song song. Có thể mở rộng thành mô hình đệ quy với nhiều luồng hơn.

3. **Hiệu năng giả**: Hàm `sleep()` được thêm vào để minh họa, làm chương trình chậm hơn so với thực tế. Trong ứng dụng thực tế cần loại bỏ.

4. **Không cân bằng tải**: Nếu một nửa mảng đã gần như sắp xếp còn nửa kia hoàn toàn ngẫu nhiên, một luồng có thể hoàn thành sớm hơn rất nhiều, gây lãng phí tài nguyên.

5. **Phụ thuộc ncurses**: Chương trình chỉ chạy trên môi trường có hỗ trợ ncurses, không thể chạy trên Windows thuần túy mà không có thư viện bổ sung.

6. **Không xử lý lỗi đầy đủ**: Chương trình chưa kiểm tra đầy đủ các trường hợp lỗi từ pthread_create hoặc malloc.

---

## 9. KẾT LUẬN

Đồ án Project 2 đã thực hiện thành công việc xây dựng một ứng dụng sắp xếp đa luồng sử dụng POSIX Threads. Chương trình minh họa rõ ràng các khái niệm quan trọng trong lập trình đa luồng như:

- Tạo và quản lý thread bằng pthread API
- Chia sẻ bộ nhớ chung giữa các luồng một cách an toàn
- Đồng bộ hóa các luồng thông qua pthread_join
- Mô hình Fork-Join trong xử lý song song

Thông qua việc chia mảng thành hai phần và xử lý song song, chương trình cho thấy lợi ích của đa luồng trong việc tăng tốc độ xử lý. Giao diện ncurses giúp trực quan hóa quá trình thực thi, làm rõ thứ tự và sự phối hợp giữa các luồng.

Mặc dù còn một số hạn chế về mặt thuật toán và khả năng mở rộng, project đã đạt được mục tiêu học tập, giúp hiểu sâu về cơ chế hoạt động của thread, đồng bộ hóa, và quản lý tài nguyên chia sẻ trong hệ điều hành. Kiến thức này là nền tảng quan trọng cho việc phát triển các ứng dụng đa luồng phức tạp hơn trong tương lai.

---

## TÀI LIỆU THAM KHẢO

1. Silberschatz, A., Galvin, P. B., & Gagne, G. (2018). Operating System Concepts (10th Edition). Wiley.

2. POSIX Threads Programming. Lawrence Livermore National Laboratory. https://hpc-tutorials.llnl.gov/posix/

3. Ncurses Programming HOWTO. Linux Documentation Project.

4. Barney, B. (2020). POSIX Threads Programming. Lawrence Livermore National Laboratory Computing.

---

**HẾT**
