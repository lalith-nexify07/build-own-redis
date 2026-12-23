package dev.lalith.miniredis;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

/**
 * State for one connected client: its socket plus its own input and output buffers.
 * Both buffers are kept in "write mode" between calls (position = number of bytes held).
 */
final class Connection {

    final SocketChannel channel;
    final ByteBuffer in = ByteBuffer.allocate(1024);   // bytes received, not yet processed
    final ByteBuffer out = ByteBuffer.allocate(1024);  // bytes waiting to be sent

    Connection(SocketChannel channel) {
        this.channel = channel;
    }

    /** Reads from the socket into 'in'. Returns -1 if the client closed the connection. */
    int readFromSocket() throws IOException {
        return channel.read(in);
    }

    /** Echo logic: moves as many bytes as fit from 'in' to 'out'. Unmoved bytes stay in 'in'. */
    void echoInputToOutput() {
        in.flip();                                       // write mode -> read mode
        int n = Math.min(in.remaining(), out.remaining());
        int oldLimit = in.limit();
        in.limit(in.position() + n);                     // only expose the n bytes that fit
        out.put(in);
        in.limit(oldLimit);
        in.compact();                                    // keep unread bytes, back to write mode
    }

    /** Tries to send 'out' to the socket. Whatever the OS doesn't accept stays in 'out'. */
    void flush() throws IOException {
        out.flip();                                      // write mode -> read mode
        channel.write(out);
        out.compact();                                   // keep unsent bytes, back to write mode
    }
}