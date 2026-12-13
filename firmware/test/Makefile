CC = gcc
CFLAGS = -DTEST_BUILD -Wall -Wextra -I..

test_dividers: test_dividers.c ../i2c.c ../sci.c ../timing.c
	$(CC) $(CFLAGS) test_dividers.c ../i2c.c ../sci.c ../timing.c -o test_dividers

test_commands: test_commands.c ../commands.c
	$(CC) $(CFLAGS) test_commands.c ../commands.c -o test_commands

test: test_dividers test_commands
	./test_dividers
	./test_commands

clean:
	rm -f test_dividers test_commands

.PHONY: test clean