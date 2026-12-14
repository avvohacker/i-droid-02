/* rx.h - Incremental receive state machine for i-Droid 01 chunk frames
 *
 * A real bus delivers one byte at a time, with gaps. This state machine
 * keeps the bytes received so far, waits for the rest, and only reports a
 * complete frame when the expected number of bytes has arrived.
 *
 * The first byte must be a known chunk type. If it is not, that byte is
 * dropped and the machine stays idle, so one bad byte does not poison the
 * stream. If a new known chunk type arrives while a frame is still being
 * collected (and at least two bytes are still missing), the partial frame is
 * abandoned and the new frame starts, so two frames are never glued.
 *
 * Completed frames are copied into out_frames[]/out_lens[] and counted in
 * out_count. Partial bytes that do not yet form a frame are counted in
 * leftover (and remain in buf[]/len).
 *
 * Pure logic: testable on host with TEST_BUILD. No hardware registers.
 */

#ifndef RX_H
#define RX_H

#include "chunk.h"

#define RX_MAX_FRAME  8
#define RX_MAX_FRAMES 4

typedef struct {
    unsigned char state;                      /* 0 = idle, 1 = collecting */
    unsigned char type;                       /* first byte of current frame */
    unsigned char buf[RX_MAX_FRAME];          /* bytes collected so far */
    unsigned char len;                        /* number of bytes in buf */
    unsigned char expected;                   /* total bytes needed */
    unsigned char out_frames[RX_MAX_FRAMES][RX_MAX_FRAME];
    unsigned char out_lens[RX_MAX_FRAMES];
    unsigned char out_count;                  /* frames completed this feed */
    unsigned char leftover;                   /* partial bytes not yet framed */
} rx_state_t;

/* Reset the state machine to idle. */
void rx_init(rx_state_t *rx);
void rx_reset(rx_state_t *rx);

/* Feed one byte. Returns 1 if a complete frame was produced, else 0. */
int rx_feed_byte(rx_state_t *rx, unsigned char byte);

/* Feed a buffer of bytes. Returns number of complete frames produced. */
int rx_feed(rx_state_t *rx, const unsigned char *data, unsigned char data_len);

/* Number of partial bytes still held (0 if idle). */
unsigned char rx_leftover(const rx_state_t *rx);

/* Aliases for alternate naming used by callers. */
typedef rx_state_t recv_state_t;
typedef rx_state_t receive_state_t;
typedef rx_state_t stream_state_t;
typedef rx_state_t frame_rx_state_t;
#define recv_init rx_init
#define recv_reset rx_reset
#define recv_feed_byte rx_feed_byte
#define recv_feed rx_feed
#define recv_leftover rx_leftover
#define receive_init rx_init
#define receive_reset rx_reset
#define receive_feed_byte rx_feed_byte
#define receive_feed rx_feed
#define receive_leftover rx_leftover
#define stream_init rx_init
#define stream_reset rx_reset
#define stream_feed_byte rx_feed_byte
#define stream_feed rx_feed
#define stream_leftover rx_leftover
#define frame_rx_init rx_init
#define frame_rx_reset rx_reset
#define frame_rx_feed_byte rx_feed_byte
#define frame_rx_feed rx_feed
#define frame_rx_leftover rx_leftover

#endif