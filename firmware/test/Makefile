CC = gcc
CFLAGS = -DTEST_BUILD -Wall -Wextra -I..

test_dividers: test_dividers.c ../i2c.c ../sci.c ../timing.c
	$(CC) $(CFLAGS) test_dividers.c ../i2c.c ../sci.c ../timing.c -o test_dividers

test: test_dividers
	./test_dividers

clean:
	rm -f test_dividers

.PHONY: test clean