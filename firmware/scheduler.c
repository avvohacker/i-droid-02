/* scheduler.c - Cooperative tick-driven scheduler (MC68HC908AP8) */

#include "scheduler.h"
#include "timing.h"

static sched_task_t *tasks = 0;
static unsigned char task_count = 0;
static unsigned short tick = 0;

int scheduler_init(sched_task_t *t, unsigned char count) {
    if (count == 0 || count > SCHED_MAX_TASKS) return -1;
    if (!t) return -1;
    for (unsigned char i = 0; i < count; i++) {
        if (t[i].period == 0) return -1;
        t[i].last_tick = 0;
        t[i].overrun = 0;
    }
    tasks = t;
    task_count = count;
    tick = 0;
    return 0;
}

void scheduler_tick(void) {
    scheduler_tick_advance(1);
}

void scheduler_tick_advance(unsigned short n) {
    tick += n;  /* unsigned wraparound at 65535 */
    if (!tasks) return;
    for (unsigned char i = 0; i < task_count; i++) {
        unsigned short elapsed = (unsigned short)(tick - tasks[i].last_tick);
        if (elapsed >= tasks[i].period) {
            /* Overrun: more than one full period elapsed since last run */
            if (elapsed / tasks[i].period >= 2) {
                tasks[i].overrun = 1;
            }
            tasks[i].fn();
            tasks[i].last_tick += tasks[i].period;
        }
    }
}

unsigned char scheduler_task_overrun(unsigned char index) {
    if (index >= task_count || !tasks) return 0;
    return tasks[index].overrun;
}

unsigned char scheduler_task_count(void) {
    return task_count;
}

unsigned short scheduler_task_period(unsigned char index) {
    if (index >= task_count || !tasks) return 0;
    return tasks[index].period;
}

unsigned short scheduler_task_last_tick(unsigned char index) {
    if (index >= task_count || !tasks) return 0;
    return tasks[index].last_tick;
}

unsigned short scheduler_timer_modulo(unsigned long bus_clock_hz) {
    /* 1 ms tick = 1000 Hz. Reload value from timing.c.
     * Assumes fBUS (see docs/research/firmware-status.md section 4.2). */
    return timer_modulo_for_hz(bus_clock_hz, 1, 1000);
}