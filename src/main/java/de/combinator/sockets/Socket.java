package de.combinator.sockets;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.SocketException;

public class Socket {
    private java.net.Socket mSocket;
    private String hostIP;
    private int port;
    private BufferedReader in;
    private PrintWriter out;

    public Socket(String hostIP, int port) throws IOException {
        this.hostIP = hostIP;
        this.port = port;

        try {
            mSocket = new java.net.Socket(hostIP, port);
            initializeStreams();
        } catch (IOException e) {
            throw e;
        }
    }

    public Socket(java.net.Socket jSocket) throws IOException {
        mSocket = jSocket;
        try {
            initializeStreams();
        } catch (IOException e) {
            throw e;
        }
    }

    private void initializeStreams() throws IOException {
        in = new BufferedReader(new InputStreamReader(mSocket.getInputStream()));
        out = new PrintWriter(mSocket.getOutputStream(), true);
    }

    public boolean connect() {
        try {
            mSocket = new java.net.Socket(hostIP, port);
            initializeStreams();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public int dataAvailable() throws IOException {
        return mSocket.getInputStream().available();
    }

    @Deprecated
    public int read() throws IOException {
        return in.read();
    }

    public int read(byte[] b, int len) throws IOException {
        if (len > b.length) {
            throw new IllegalArgumentException("len (" + len + ") must not exceed b.length (" + b.length + ")");
        }
        char[] cbuf = new char[b.length];

        int anzahl = in.read(cbuf, 0, len);
        for (int i = 0; i < anzahl; i++) {
            b[i] = (byte) cbuf[i];
        }
        return anzahl;
    }

    public String readLine(int max) throws IOException {
        int currentPos = 0;
        char[] data = new char[max];
        int currentChar = in.read();

        if (currentChar == -1) {
            return null;
        }

        while (true) {
            if (currentChar == 10) {
                break;
            }
            if (currentChar == 13) {
                in.read();
                break;
            }
            if (currentChar == -1) {
                break;
            }

            if (currentPos >= max) {
                throw new IOException("Line too long " + currentPos);
            }
            data[currentPos] = (char) currentChar;

            currentChar = in.read();
            currentPos++;
        }
        return new String(data, 0, currentPos);
    }

    public String readLine() throws IOException {
        return in.readLine();
    }

    public void write(int b) {
        out.print((char) b);
        out.flush();
    }

    public void write(byte[] b, int len) {
        if (len > b.length) {
            throw new IllegalArgumentException("len (" + len + ") must not exceed b.length (" + b.length + ")");
        }
        char[] mChar = new char[len];
        for (int i = 0; i < len; i++) {
            mChar[i] = (char) b[i];
        }
        out.print(mChar);
        out.flush();
    }

    public void writeln(String s) {
        out.print(s + (char) 0x0D + (char) 0x0A);
        out.flush();
    }

    public void close() throws Exception {
        Exception firstError = null;
        try {
            in.close();
        } catch (Exception e) {
            firstError = e;
        }
        out.close();
        try {
            mSocket.close();
        } catch (Exception e) {
            if (firstError == null) {
                firstError = e;
            }
        }
        if (firstError != null) {
            throw firstError;
        }
    }

    public boolean isConnected() {
        return !mSocket.isClosed();
    }

    public void setTimeout(int milliSeconds) throws SocketException {
        mSocket.setSoTimeout(milliSeconds);
    }

    public int getPort() {
        if (mSocket != null) {
            return mSocket.getPort();
        }
        return -1;
    }

    public String getIP() {
        if (mSocket != null) {
            return mSocket.getInetAddress().getHostAddress();
        }
        return hostIP;
    }

    @Override
    public String toString() {
        if (mSocket != null) {
            return "Socket[" + mSocket.getRemoteSocketAddress() + "]";
        }
        return "Socket[not connected]";
    }

}