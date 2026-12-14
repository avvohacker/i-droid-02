/* chunk.c - Chunk encoder/decoder
 *
 * Layout from docs/research/bluetooth-chunks.md, quoting
 * bluetooth-protocol.html (protocol ZIP).
 */

#ifndef TEST_BUILD
#include <mc68hc908apxx.h>
#endif
#include "chunk.h"

/* Check if a chunk type is defined by the source. */
static unsigned char type_known(unsigned char t) {
    switch (t) {
        case CHUNK_PING:
        case CHUNK_PONG:
        case CHUNK_SETUP:
        case CHUNK_DISCONNECT:
        case CHUNK_VIDEO_CONFIG:
        case CHUNK_VIDEO_START:
        case CHUNK_VIDEO_STOP:
        case CHUNK_VIDEO_BLOCK:
        case CHUNK_INTERNAL_WRITE3:
        case CHUNK_INTERNAL_WRITE2:
        case CHUNK_INTERNAL_WRITE1:
        case CHUNK_INTERNAL_WRITE_ERR:
        case CHUNK_INTERNAL_WRITE_OK:
        case CHUNK_INTERNAL_READ3:
        case CHUNK_INTERNAL_READ2:
        case CHUNK_INTERNAL_READ1:
        case CHUNK_INTERNAL_READ_ERR:
        case CHUNK_INTERNAL_DATA1:
        case CHUNK_INTERNAL_DATA2:
        case CHUNK_INTERNAL_DATA3:
        case CHUNK_BUS_TRANSFER:
        case CHUNK_BUS_RESULT:
        case CHUNK_BUS_PAUSE:
        case CHUNK_FILE_OPEN:
        case CHUNK_FILE_RESULT:
        case CHUNK_FILE_WRITE:
        case CHUNK_FILE_READ:
        case CHUNK_FILE_DATA:
        case CHUNK_DIR_NEXT:
        case CHUNK_DIR_ENTRY:
            return 1;
        default:
            return 0;
    }
}

/* Returns the minimum frame length for a chunk type. */
static unsigned char min_len(unsigned char t) {
    switch (t) {
        case CHUNK_INTERNAL_WRITE3:
            return 5;
        case CHUNK_INTERNAL_WRITE2:
            return 4;
        case CHUNK_INTERNAL_WRITE1:
        case CHUNK_INTERNAL_DATA2:
            return 3;
        case CHUNK_INTERNAL_READ3:
        case CHUNK_INTERNAL_READ2:
        case CHUNK_INTERNAL_READ1:
        case CHUNK_INTERNAL_DATA1:
        case CHUNK_BUS_PAUSE:
        case CHUNK_FILE_READ:
        case CHUNK_DIR_NEXT:
            return 2;
        case CHUNK_VIDEO_START:
            return 3;
        default:
            return 1;
    }
}

/* Returns 1 if the type uses internal address/register/value fields. */
static unsigned char is_internal(unsigned char t) {
    switch (t) {
        case CHUNK_INTERNAL_WRITE3:
        case CHUNK_INTERNAL_WRITE2:
        case CHUNK_INTERNAL_WRITE1:
        case CHUNK_INTERNAL_READ3:
        case CHUNK_INTERNAL_READ2:
        case CHUNK_INTERNAL_READ1:
            return 1;
        default:
            return 0;
    }
}

/* --- Human-readable formatting --- */

static const char *chunk_error_name(int rc) {
    switch (rc) {
        case CHUNK_TOO_SHORT:    return "frame too short";
        case CHUNK_UNKNOWN_TYPE:  return "unknown chunk type";
        case CHUNK_BAD_ADDR:     return "internal address out of range";
        case CHUNK_BAD_REG:      return "register index out of range";
        default:                 return "malformed";
    }
}

int chunk_decode_format(const unsigned char *buf, unsigned char buf_len,
                       char *out, unsigned char out_size) {
    unsigned char ct = 0, addr = 0, reg = 0, val = 0;
    int rc;
    int pos = 0;
    unsigned char i;

    if (out == 0 || out_size == 0) return 0;

    rc = chunk_decode(buf, buf_len, &ct, &addr, &reg, &val);

    if (rc == CHUNK_OK) {
        const char *prefix;
        char tmp[4];
        int n;
        /* type= */
        prefix = "type=";
        while (*prefix && pos < (int)out_size - 1) out[pos++] = *prefix++;
        n = ct;
        tmp[0] = (char)('0' + (n / 100) % 10);
        tmp[1] = (char)('0' + (n / 10) % 10);
        tmp[2] = (char)('0' + n % 10);
        tmp[3] = '\0';
        i = 0;
        if (tmp[0] == '0' && tmp[1] != '\0') i = 1;
        if (i < 2 && tmp[i] == '0' && tmp[i+1] != '\0') i = 2;
        while (i < 3 && pos < (int)out_size - 1) out[pos++] = tmp[i++];

        /* addr= */
        prefix = " addr=";
        while (*prefix && pos < (int)out_size - 1) out[pos++] = *prefix++;
        n = addr;
        tmp[0] = (char)('0' + (n / 100) % 10);
        tmp[1] = (char)('0' + (n / 10) % 10);
        tmp[2] = (char)('0' + n % 10);
        i = 0;
        if (tmp[0] == '0' && tmp[1] != '\0') i = 1;
        if (i < 2 && tmp[i] == '0' && tmp[i+1] != '\0') i = 2;
        while (i < 3 && pos < (int)out_size - 1) out[pos++] = tmp[i++];

        /* reg= */
        prefix = " reg=";
        while (*prefix && pos < (int)out_size - 1) out[pos++] = *prefix++;
        n = reg;
        tmp[0] = (char)('0' + (n / 100) % 10);
        tmp[1] = (char)('0' + (n / 10) % 10);
        tmp[2] = (char)('0' + n % 10);
        i = 0;
        if (tmp[0] == '0' && tmp[1] != '\0') i = 1;
        if (i < 2 && tmp[i] == '0' && tmp[i+1] != '\0') i = 2;
        while (i < 3 && pos < (int)out_size - 1) out[pos++] = tmp[i++];

        /* value= */
        prefix = " value=";
        while (*prefix && pos < (int)out_size - 1) out[pos++] = *prefix++;
        n = val;
        tmp[0] = (char)('0' + (n / 100) % 10);
        tmp[1] = (char)('0' + (n / 10) % 10);
        tmp[2] = (char)('0' + n % 10);
        i = 0;
        if (tmp[0] == '0' && tmp[1] != '\0') i = 1;
        if (i < 2 && tmp[i] == '0' && tmp[i+1] != '\0') i = 2;
        while (i < 3 && pos < (int)out_size - 1) out[pos++] = tmp[i++];
    } else {
        const char *prefix = "malformed: ";
        const char *reason = chunk_error_name(rc);
        while (*prefix && pos < (int)out_size - 1) out[pos++] = *prefix++;
        while (*reason && pos < (int)out_size - 1) out[pos++] = *reason++;
    }

    /* Append raw bytes. */
    {
        const char *raw_prefix = " raw=";
        while (*raw_prefix && pos < (int)out_size - 1) out[pos++] = *raw_prefix++;
        for (i = 0; i < buf_len && pos < (int)out_size - 4; i++) {
            unsigned char b = buf[i];
            unsigned char hi = (b >> 4) & 0x0F;
            unsigned char lo = b & 0x0F;
            out[pos++] = (char)(hi < 10 ? '0' + hi : 'A' + hi - 10);
            out[pos++] = (char)(lo < 10 ? '0' + lo : 'A' + lo - 10);
            if (i < buf_len - 1) out[pos++] = ' ';
        }
    }

    out[pos] = '\0';
    return pos;
}

unsigned char chunk_type_count(void) {
    return 30;
}

int chunk_encode(unsigned char chunk_type,
                 unsigned char internal_addr,
                 unsigned char register_index,
                 unsigned char value,
                 unsigned char *buf,
                 unsigned char buf_size,
                 unsigned char *out_len) {
    unsigned char needed;

    if (buf == 0 || out_len == 0) {
        return CHUNK_BUF_SMALL;
    }

    if (!type_known(chunk_type)) {
        return CHUNK_UNKNOWN_TYPE;
    }

    /* Validate internal address and register for internal types. */
    if (is_internal(chunk_type)) {
        if (internal_addr > CHUNK_ADDR_MAX) {
            return CHUNK_BAD_ADDR;
        }
        if (register_index > CHUNK_REG_MAX) {
            return CHUNK_BAD_REG;
        }
    }

    needed = min_len(chunk_type);
    if (buf_size < needed) {
        return CHUNK_BUF_SMALL;
    }

    /* Encode based on type. */
    switch (chunk_type) {
        case CHUNK_INTERNAL_WRITE3:
            buf[0] = chunk_type;
            buf[1] = (internal_addr << 5) | register_index;
            buf[2] = value;
            buf[3] = 0;  /* second value, default 0 */
            buf[4] = 0;  /* third value, default 0 */
            *out_len = 5;
            break;
        case CHUNK_INTERNAL_WRITE2:
            buf[0] = chunk_type;
            buf[1] = (internal_addr << 5) | register_index;
            buf[2] = value;
            buf[3] = 0;  /* second value, default 0 */
            *out_len = 4;
            break;
        case CHUNK_INTERNAL_WRITE1:
            buf[0] = chunk_type;
            buf[1] = (internal_addr << 5) | register_index;
            buf[2] = value;
            *out_len = 3;
            break;
        case CHUNK_INTERNAL_READ3:
        case CHUNK_INTERNAL_READ2:
        case CHUNK_INTERNAL_READ1:
            buf[0] = chunk_type;
            buf[1] = (internal_addr << 5) | register_index;
            *out_len = 2;
            break;
        default:
            buf[0] = chunk_type;
            *out_len = 1;
            break;
    }

    return CHUNK_OK;
}

int chunk_decode(const unsigned char *buf,
                 unsigned char buf_len,
                 unsigned char *chunk_type,
                 unsigned char *internal_addr,
                 unsigned char *register_index,
                 unsigned char *value) {
    unsigned char t;
    unsigned char needed;
    unsigned char byte1;

    if (buf == 0 || chunk_type == 0 || internal_addr == 0 ||
        register_index == 0 || value == 0) {
        return CHUNK_TOO_SHORT;
    }

    if (buf_len < 1) {
        return CHUNK_TOO_SHORT;
    }

    t = buf[0];
    if (!type_known(t)) {
        return CHUNK_UNKNOWN_TYPE;
    }

    /* For internal types, check minimum length. For all others,
     * a single byte (the type) is sufficient. */
    if (is_internal(t)) {
        needed = min_len(t);
        if (buf_len < needed) {
            return CHUNK_TOO_SHORT;
        }
    } else {
        if (buf_len < 1) {
            return CHUNK_TOO_SHORT;
        }
    }

    *chunk_type = t;

    if (is_internal(t)) {
        byte1 = buf[1];
        *internal_addr = (byte1 >> 5) & 0x07;
        *register_index = byte1 & 0x1F;

        if (*internal_addr > CHUNK_ADDR_MAX) {
            return CHUNK_BAD_ADDR;
        }
        if (*register_index > CHUNK_REG_MAX) {
            return CHUNK_BAD_REG;
        }

        if (t == CHUNK_INTERNAL_WRITE1 || t == CHUNK_INTERNAL_WRITE2 ||
            t == CHUNK_INTERNAL_WRITE3) {
            *value = buf[2];
        } else {
            *value = 0;
        }
    } else {
        *internal_addr = 0;
        *register_index = 0;
        *value = 0;
    }

    return CHUNK_OK;
}