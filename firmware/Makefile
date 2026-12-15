SDCC = sdcc
CFLAGS = -mhc08 --model-small --code-loc 0x0860 --stack-loc 0x0460 --data-loc 0x0060
LDFLAGS = $(CFLAGS)

SRCS = main.c i2c.c sci.c adc.c timing.c commands.c chunk.c flash.c scheduler.c boot.c vectors.c

ifdef SNIFFER
CFLAGS += -DSNIFFER
SRCS += sniffer.c
endif

ifdef CONSOLE
CFLAGS += -DCONSOLE
SRCS += console.c
endif

OBJS = $(SRCS:.c=.rel)

all: firmware.ihx

firmware.ihx: $(OBJS)
	$(SDCC) $(LDFLAGS) $(OBJS) -o firmware.ihx

%.rel: %.c
	$(SDCC) $(CFLAGS) -c $<

clean:
	rm -f *.rel *.ihx *.s19 *.map *.mem *.rst *.lst *.asm *.sym *.lk

sniffer:
	$(MAKE) SNIFFER=1

console:
	$(MAKE) CONSOLE=1

.PHONY: all clean sniffer console flash-breakdown check-flash-breakdown

flash-breakdown:
	python3 ../tools/check_flash_breakdown.py

check-flash-breakdown:
	python3 ../tools/check_flash_breakdown.py --check