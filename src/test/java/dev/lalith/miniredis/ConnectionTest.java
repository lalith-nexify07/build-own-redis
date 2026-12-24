package dev.lalith.miniredis;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class ConnectionTest {

    @Test
    void echoMovesAllBytesFromInputToOutput() {
        Connection c = new Connection(null); // echo logic doesn't touch the socket
        c.in.put("hello".getBytes(StandardCharsets.US_ASCII));

        c.echoInputToOutput();

        assertEquals(0, c.in.position());
        assertEquals(5, c.out.position());
    }

    @Test
    void bytesThatDoNotFitStayInInput() {
        Connection c = new Connection(null);
        c.out.put(new byte[1000]); // only 24 bytes of space left in out
        c.in.put(new byte[100]);

        c.echoInputToOutput();

        assertEquals(1024, c.out.position()); // out is now full
        assertEquals(76, c.in.position());    // 100 - 24 bytes were kept, not lost
    }
}