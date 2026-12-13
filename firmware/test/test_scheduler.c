/* test_scheduler.c - Host-side tests for scheduler */

#include <stdio.h>
#include <stdlib.h>
#include "../scheduler.h"

static int failures = 0;
static int task_a_runs = 0;
static int task_b_runs = 0;

static void task_a(void) { task_a_runs++; }
static void task_b(void) { task_b_runs++; }

#define CHECK(name, got, expected) do { \
    if ((got) != (expected)) { \
        printf("FAIL: %s: got %d, expected %d\n", (name), (got), (expected)); \
        failures++; \
    } else { \
        printf("PASS: %s = %d\n", (name), (got)); \
    } \
} while(0)

int main(void) {
    sched_task_t tasks[2];
    int i;

    /* Test 1: task runs exactly once per period */
    task_a_runs = 0;
    tasks[0].period = 5;
    tasks[0].fn = task_a;
    tasks[1].period = 0; /* placeholder, will init with 1 task */
    tasks[1].fn = task_b;
    /* Use only 1 task */
    CHECK("init ok", scheduler_init(tasks, 1), 0);
    for (i = 0; i < 5; i++) scheduler_tick();
    CHECK("runs once after 5 ticks", task_a_runs, 1);
    for (i = 0; i < 5; i++) scheduler_tick();
    CHECK("runs twice after 10 ticks", task_a_runs, 2);

    /* Test 2: long period (50000) does not lose ticks with 16-bit counter */
    task_a_runs = 0;
    tasks[0].period = 50000;
    tasks[0].fn = task_a;
    CHECK("init long period", scheduler_init(tasks, 1), 0);
    /* Run 49999 ticks: should not have run yet */
    scheduler_tick_advance(49999);
    CHECK("not yet at 49999", task_a_runs, 0);
    scheduler_tick();
    CHECK("runs at 50000", task_a_runs, 1);

    /* Test 3: 16-bit wraparound with max period */
    task_a_runs = 0;
    tasks[0].period = 65535;
    tasks[0].fn = task_a;
    CHECK("init wrap", scheduler_init(tasks, 1), 0);
    /* Advance to 65534: not yet due (65534 < 65535) */
    scheduler_tick_advance(65534);
    CHECK("not yet at 65534", task_a_runs, 0);
    /* One more tick triggers the task */
    scheduler_tick();
    CHECK("runs at 65535", task_a_runs, 1);
    /* Wrap around: advance 1 tick, tick becomes 0, no false trigger */
    scheduler_tick();
    CHECK("no false trigger after wrap", task_a_runs, 1);
    /* Advance 65534 more: triggers again */
    scheduler_tick_advance(65534);
    CHECK("runs after full wrap cycle", task_a_runs, 2);

    /* Test 4: overrun detection */
    task_a_runs = 0;
    tasks[0].period = 5;
    tasks[0].fn = task_a;
    CHECK("init overrun", scheduler_init(tasks, 1), 0);
    /* Run 5 ticks: task runs once */
    scheduler_tick_advance(5);
    CHECK("ran once", task_a_runs, 1);
    CHECK("no overrun yet", scheduler_task_overrun(0), 0);
    /* Simulate missed ticks: advance 12 (more than 2*5=10) */
    scheduler_tick_advance(12);
    CHECK("overrun detected", scheduler_task_overrun(0), 1);
    /* Task should still run */
    CHECK("task ran despite overrun", task_a_runs, 2);

    /* Test 5: zero period refused */
    tasks[0].period = 0;
    tasks[0].fn = task_a;
    CHECK("zero period refused", scheduler_init(tasks, 1), -1);

    /* Test 6: timer modulo link to timing.c */
    CHECK("timer modulo 1ms", scheduler_timer_modulo(8000000UL), 8000);

    /* Test 7: multiple tasks */
    task_a_runs = 0;
    task_b_runs = 0;
    tasks[0].period = 3;
    tasks[0].fn = task_a;
    tasks[1].period = 5;
    tasks[1].fn = task_b;
    CHECK("init multi", scheduler_init(tasks, 2), 0);
    for (i = 0; i < 15; i++) scheduler_tick();
    CHECK("task A ran 5 times", task_a_runs, 5);
    CHECK("task B ran 3 times", task_b_runs, 3);

    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}