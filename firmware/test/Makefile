CC = gcc
CFLAGS = -DTEST_BUILD -Wall -Wextra -I..

test_dividers: test_dividers.c ../i2c.c ../sci.c ../timing.c
	$(CC) $(CFLAGS) test_dividers.c ../i2c.c ../sci.c ../timing.c -o test_dividers

test_timing: test_timing.c ../sci.c ../timing.c
	$(CC) $(CFLAGS) test_timing.c ../sci.c ../timing.c -o test_timing

test_commands: test_commands.c ../commands.c ../chunk.c
	$(CC) $(CFLAGS) test_commands.c ../commands.c ../chunk.c -o test_commands

test_chunk: test_chunk.c ../chunk.c
	$(CC) $(CFLAGS) test_chunk.c ../chunk.c -o test_chunk

test_protocol_e2e: test_protocol_e2e.c ../rx.c
	$(CC) $(CFLAGS) test_protocol_e2e.c ../rx.c -o test_protocol_e2e

check_protocol_e2e:
	python3 ../../tools/check_protocol_e2e.py

check_sim_output:
	python3 ../../tools/check_sim_output.py

check_trial_cuts:
	python3 ../../tools/check_trial_cuts.py

test_sniffer: test_sniffer.c ../sniffer.c ../chunk.c
	$(CC) $(CFLAGS) test_sniffer.c ../sniffer.c ../chunk.c -o test_sniffer

test_rx: test_rx.c ../rx.c
	$(CC) $(CFLAGS) test_rx.c ../rx.c -o test_rx

test_roundtrip: test_roundtrip.c ../commands.c ../rx.c
	$(CC) $(CFLAGS) test_roundtrip.c ../commands.c ../rx.c -o test_roundtrip

test_flash_hw: test_flash_hw.c ../flash.c
	$(CC) $(CFLAGS) test_flash_hw.c ../flash.c -o test_flash_hw

test_scheduler: test_scheduler.c ../scheduler.c ../timing.c
	$(CC) $(CFLAGS) test_scheduler.c ../scheduler.c ../timing.c -o test_scheduler

test_boot: test_boot.c ../boot.c
	$(CC) $(CFLAGS) test_boot.c ../boot.c -o test_boot

test_console: test_console.c ../console.c ../flash.c ../scheduler.c ../timing.c ../chunk.c ../sci.c ../commands.c
	$(CC) $(CFLAGS) test_console.c ../console.c ../flash.c ../scheduler.c ../timing.c ../chunk.c ../sci.c ../commands.c -o test_console

test_integration: test_integration.c ../console.c ../commands.c ../rx.c ../sci.c ../flash.c ../sniffer.c
	$(CC) $(CFLAGS) test_integration.c ../console.c ../commands.c ../rx.c ../sci.c ../flash.c ../sniffer.c -o test_integration

test: test_dividers test_timing test_commands test_chunk test_sniffer test_rx test_roundtrip test_flash_hw test_scheduler test_boot test_console test_integration test_protocol_e2e check_sim_output
	./test_dividers
	./test_timing
	./test_commands
	./test_chunk
	./test_sniffer
	./test_rx
	./test_roundtrip
	./test_flash_hw
	./test_scheduler
	./test_boot
	./test_console
	./test_integration
	./test_protocol_e2e
	$(MAKE) check_protocol_e2e
	$(MAKE) check_sim_output
	cd .. && python3 test/test_flash.py

clean:
	rm -f test_dividers test_timing test_commands test_chunk test_sniffer test_rx test_roundtrip test_flash_hw test_scheduler test_boot test_console test_integration test_protocol_e2e

.PHONY: test clean