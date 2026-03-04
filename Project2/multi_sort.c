#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <ncurses.h>

#define ITEMS_PER_ROW 10

int *original;
int *merged;
int total_size;

typedef struct {
    int start_index; 
    int end_index;
    int y;
    int x;
    char *title;
} parameters;

void draw_pretty_box(int y, int x, char *title, int *arr, int n, int color_pair) {

    int rows = (n + ITEMS_PER_ROW - 1) / ITEMS_PER_ROW;
    int width = ITEMS_PER_ROW * 5 + 4;
    int height = rows + 4;

    WINDOW *win = newwin(height, width, y, x);
    wattron(win, COLOR_PAIR(color_pair));
    box(win, 0, 0);

    mvwprintw(win, 0, 2, " %s ", title);

    int index = 0;
    for (int r = 0; r < rows; r++) {
        wmove(win, 2 + r, 2);
        for (int c = 0; c < ITEMS_PER_ROW && index < n; c++) {
            wprintw(win, "%3d ", arr[index++]);
        }
    }

    wattroff(win, COLOR_PAIR(color_pair));
    wrefresh(win);
}

void *sort_worker(void *param) {

    parameters *p = (parameters *)param;

    mvprintw(p->y - 1, p->x, "Status: Sorting...");
    refresh();
    sleep(2);

    for (int i = p->start_index; i < p->end_index; i++) {
        for (int j = p->start_index; j < p->end_index - (i - p->start_index); j++) {
            if (original[j] > original[j+1]) {
                int temp = original[j];
                original[j] = original[j+1];
                original[j+1] = temp;
            }
        }
    }

    int n_sub = p->end_index - p->start_index + 1;
    draw_pretty_box(p->y, p->x, p->title,
                    &original[p->start_index],
                    n_sub, 2);

    mvprintw(p->y - 1, p->x, "Status: Done!     ");
    refresh();
    pthread_exit(0);
}

void *merge_worker(void *param) {

    mvprintw(18, 20, "Status: Merging result...");
    refresh();
    sleep(1);

    int mid = total_size / 2;
    int i = 0;
    int j = mid;
    int k = 0;

    while (i < mid && j < total_size) {
        if (original[i] < original[j])
            merged[k++] = original[i++];
        else
            merged[k++] = original[j++];
    }

    while (i < mid) merged[k++] = original[i++];
    while (j < total_size) merged[k++] = original[j++];

    draw_pretty_box(20, 20, "FINAL SORTED LIST", merged, total_size, 3);

    mvprintw(18, 20, "Status: Complete!        ");
    refresh();
    pthread_exit(0);
}

int main() {

    printf("Nhap so luong phan tu cua mang: ");
    scanf("%d", &total_size);

    if (total_size <= 0) {
        printf("Kich thuoc mang phai lon hon 0!\n");
        return 1;
    }

    original = malloc(total_size * sizeof(int));
    merged   = malloc(total_size * sizeof(int));

    printf("Nhap %d phan tu: ", total_size);
    for (int i = 0; i < total_size; i++)
        scanf("%d", &original[i]);

    /* ===== NCURSES ===== */
    initscr();
    start_color();
    init_pair(1, COLOR_CYAN, COLOR_BLACK);
    init_pair(2, COLOR_YELLOW, COLOR_BLACK);
    init_pair(3, COLOR_GREEN, COLOR_BLACK);
    curs_set(0);
    noecho();

    mvprintw(1, 20, "PROJECT 2: MULTITHREADED SORTING");

    draw_pretty_box(3, 20, "ORIGINAL LIST",
                    original, total_size, 1);

    int mid = total_size / 2;

    pthread_t th1, th2, th3;

    parameters p1 = {0, mid - 1, 10, 5,  "Sublist 0"};
    parameters p2 = {mid, total_size - 1, 10, 60, "Sublist 1"};

    pthread_create(&th1, NULL, sort_worker, &p1);
    pthread_create(&th2, NULL, sort_worker, &p2);

    pthread_join(th1, NULL);
    pthread_join(th2, NULL);

    pthread_create(&th3, NULL, merge_worker, NULL);
    pthread_join(th3, NULL);

    mvprintw(35, 20, "NHAN ENTER DE THOAT...");
    refresh();

    while(getch() != 10);

    endwin();

    free(original);
    free(merged);

    return 0;
}