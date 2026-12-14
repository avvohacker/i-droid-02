/* scheduler.h - Cooperative tick-driven scheduler (MC68HC908AP8)
 *
 * Fixed table of tasks. No dynamic allocation. No floating point.
 * Tick is 16-bit unsigned (wraps at 65535). All comparisons use
 * unsigned subtraction so wraparound is handled correctly.
 *
 * Overrun representation: each task has an `overrun` flag (unsigned char).
 * 0 = task met its deadline. 1 = task missed its deadline (more than one
 * full period elapsed since the last run). There is no logging system:
 * the flag is the only record. The caller polls scheduler_task_overrun().
 *
 * Timer link: the tick rate is set by the timer module. The reload value
 * for a 1 ms tick comes from timing.c: timer_modulo_for_hz().
 * See scheduler_timer_modulo() below.
 */

#ifndef SCHEDULER_H
#define SCHEDULER_H

#define SCHED_MAX_TASKS 8

typedef void (*sched_task_fn_t)(void);

typedef struct {
    unsigned short period;     /* period in ticks (1 tick = 1 ms) */
    unsigned short last_tick;  /* tick value at last run (16-bit, wrap-safe) */
    unsigned char  overrun;    /* 1 if deadline was missed */
    sched_task_fn_t fn;        /* task function pointer */
} sched_task_t;

/* Initialize the scheduler with a task table.
 * Returns 0 on success, -1 if count is 0, exceeds SCHED_MAX_TASKS,
 * or any task has period == 0. */
int scheduler_init(sched_task_t *tasks, unsigned char count);

/* Process one tick: advance counter, run due tasks. */
void scheduler_tick(void);

/* Advance the tick counter by n without running tasks.
 * Used for sleep/power management and for testing overrun detection. */
void scheduler_tick_advance(unsigned short n);

/* Poll overrun status for task at index. Returns 0 or 1.
 * Returns 0 for out-of-range index. */
unsigned char scheduler_task_overrun(unsigned char index);

/* Number of registered tasks. */
unsigned char scheduler_task_count(void);

/* Period in ticks for task at index (0 if out of range). */
unsigned short scheduler_task_period(unsigned char index);

/* Last-run tick for task at index (0 if out of range). */
unsigned short scheduler_task_last_tick(unsigned char index);

/* Timer reload value for a 1 ms tick, from timing.c.
 * bus_clock_hz: bus clock in Hz. Prescaler is 1.
 * The 1 ms tick assumes fBUS (see docs/research/firmware-status.md
 * section 4.2). */
unsigned short scheduler_timer_modulo(unsigned long bus_clock_hz);

#endif