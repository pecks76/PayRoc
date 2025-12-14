package org.example.loadbalancer.tcp;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Pipes data from an InputStream to an OutputStream
 * Used to forward data between client and backend sockets
 * Thread needed for concurrent bidirectional data flow
 */
public class Pipe extends Thread {

    private final InputStream in;
    private final OutputStream out;

    public Pipe(InputStream in, OutputStream out) {
        this.in = in;
        this.out = out;
    }

    @Override
    public void run() {
        byte[] buffer = new byte[8192];
        int bytes;

        try {
            while ((bytes = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytes);
                out.flush();
            }
        } catch (IOException ignored) {
        } finally {
            try { in.close(); } catch (IOException ignored) {}
            try { out.close(); } catch (IOException ignored) {}
        }
    }
}
