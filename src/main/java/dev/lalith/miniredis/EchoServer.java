package dev.lalith.miniredis;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;


public final class EchoServer {

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 6380;

        Selector selector = Selector.open();

        ServerSocketChannel server = ServerSocketChannel.open();
        server.bind(new InetSocketAddress(port));
        server.configureBlocking(false);
        server.register(selector, SelectionKey.OP_ACCEPT);

        System.out.println("Echo server listening on port " + port);

        while (true) {
            selector.select(); // sleeps until at least one channel is ready

            Iterator<SelectionKey> it = selector.selectedKeys().iterator();
            while (it.hasNext()) {
                SelectionKey key = it.next();
                it.remove(); // the selector never clears this set for us

                try {
                    if (!key.isValid()) continue;
                    if (key.isAcceptable()) {
                        accept(server, selector);
                    } else if (key.isReadable()) {
                        read(key);
                    }
                } catch (IOException e) {
                    close(key);
                }
            }
        }
    }

    private static void accept(ServerSocketChannel server, Selector selector) throws IOException {
        SocketChannel client = server.accept();
        if (client == null) return;

        client.configureBlocking(false);
        // The ByteBuffer is attached to this connection's key, so each client has its own buffer.
        client.register(selector, SelectionKey.OP_READ, ByteBuffer.allocate(1024));
        System.out.println("Client connected: " + client.getRemoteAddress());
    }

    private static void read(SelectionKey key) throws IOException {
        SocketChannel client = (SocketChannel) key.channel();
        ByteBuffer buf = (ByteBuffer) key.attachment();

        buf.clear();
        int n = client.read(buf);
        if (n == -1) { // -1 means the client closed the connection
            close(key);
            return;
        }

        System.out.println("[" + Thread.currentThread().getName() + "] read " + n + " bytes");

        buf.flip();
        client.write(buf); // naive: may write only part of the buffer (Day 2 fixes this)
    }

    private static void close(SelectionKey key) {
        key.cancel();
        try {
            key.channel().close();
        } catch (IOException ignored) {
        }
        System.out.println("Client disconnected");
    }
}
