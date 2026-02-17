#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <ncurses.h>

int original[] = {7, 12, 19, 3, 18, 4, 2, 6, 15, 8};
int sub1[5], sub2[5], merged[10];

typedef struct {
    int *data;
    int n;
    int y;
    int x;
    char *title;
    int color;
} parameters;

// Hàm vẽ hộp chuyên nghiệp hơn
void draw_pretty_box(int y, int x, char *title, int *arr, int n, int color_pair) {
    attron(COLOR_PAIR(color_pair));
    WINDOW *win = newwin(5, 30, y, x);
    box(win, 0, 0);
    mvwprintw(win, 0, 2, " %s ", title);
    
    wmove(win, 2, 2);
    for(int i = 0; i < n; i++) {
        wprintw(win, "%d ", arr[i]);
    }
    wrefresh(win);
    delwin(win);
    attroff(COLOR_PAIR(color_pair));
}

void *sort_worker(void *param) {
    parameters *p = (parameters *)param;
    
    mvprintw(p->y - 1, p->x, "Status: Sorting...");
    refresh();
    sleep(2); 

    for (int i = 0; i < p->n - 1; i++) {
        for (int j = 0; j < p->n - i - 1; j++) {
            if (p->data[j] > p->data[j+1]) {
                int temp = p->data[j];
                p->data[j] = p->data[j+1];
                p->data[j+1] = temp;
            }
        }
    }
    
    draw_pretty_box(p->y, p->x, p->title, p->data, p->n, 2);
    mvprintw(p->y - 1, p->x, "Status: Done!     ");
    refresh();
    pthread_exit(0);
}

void *merge_worker(void *param) {
    mvprintw(14, 20, "Status: Merging result...");
    refresh();
    sleep(1);
    
    int i = 0, j = 0, k = 0;
    while (i < 5 && j < 5) {
        if (sub1[i] < sub2[j]) merged[k++] = sub1[i++];
        else merged[k++] = sub2[j++];
    }
    while (i < 5) merged[k++] = sub1[i++];
    while (j < 5) merged[k++] = sub2[j++];

    draw_pretty_box(16, 20, "FINAL SORTED LIST", merged, 10, 3);
    mvprintw(14, 20, "Status: Complete!       ");
    refresh();
    pthread_exit(0);
}

int main() {
    initscr();
    start_color();
    init_pair(1, COLOR_CYAN, COLOR_BLACK);
    init_pair(2, COLOR_YELLOW, COLOR_BLACK);
    init_pair(3, COLOR_GREEN, COLOR_BLACK);
    curs_set(0);
    noecho(); 

    mvprintw(1, 20, "PROJECT 2: MULTITHREADED SORTING");
    draw_pretty_box(3, 20, "ORIGINAL LIST", original, 10, 1);

    // Vẽ mũi tên chỉ luồng
    mvprintw(8, 25, "/"); mvprintw(9, 23, "/");
    mvprintw(8, 45, "\\"); mvprintw(9, 47, "\\");

    // Chia mảng
    for(int i=0; i<5; i++) { 
        sub1[i] = original[i]; 
        sub2[i] = original[i+5]; 
    }

    pthread_t th1, th2, th3;
    parameters p1 = {sub1, 5, 10, 5, "Sublist 0", 2};
    parameters p2 = {sub2, 5, 10, 45, "Sublist 1", 2};

    pthread_create(&th1, NULL, sort_worker, &p1);
    pthread_create(&th2, NULL, sort_worker, &p2);

    pthread_join(th1, NULL);
    pthread_join(th2, NULL);

    pthread_create(&th3, NULL, merge_worker, NULL);
    pthread_join(th3, NULL);

    mvprintw(22, 20, "NHAN PHIM ENTER DE THOAT...");
    refresh();

    int ch;
    while((ch = getch()) != 10); 

    endwin();
    return 0;
}