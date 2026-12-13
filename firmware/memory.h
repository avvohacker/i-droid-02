/* memory.h - Memory map for MC68HC908AP8
 *
 * MC68HC908AP Family Data Sheet, Rev. 3:
 *   Flash: 8192 bytes at $0860-$285F (datasheet p. 19, 29).
 *   RAM:   1024 bytes at $0060-$045F (datasheet p. 19, 29).
 *   Vectors: $FFD0-$FFFF (datasheet p. 29, 30, 42).
 *   Reset vector: $FFFE-$FFFF (datasheet p. 29, 30, 42).
 */

#ifndef MEMORY_H
#define MEMORY_H

#define FLASH_START  0x0860
#define FLASH_END    0x285F
#define FLASH_SIZE   0x2000   /* 8192 bytes */

#define RAM_START    0x0060
#define RAM_END      0x045F
#define RAM_SIZE     0x0400   /* 1024 bytes */

#define VECTORS_START 0xFFD0
#define VECTORS_END   0xFFFF

#define RESET_VECTOR  0xFFFE

#endif