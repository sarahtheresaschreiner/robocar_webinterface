package de.combinator.sockets;
import java.io.IOException;

public class ServerSocket {
    private java.net.ServerSocket mServerSocket;

    public ServerSocket(int port) throws IOException {
        try {
            mServerSocket = new java.net.ServerSocket(port);
        } catch (IOException e) {
            throw e;
        }
    }

    public Socket accept() throws IOException {
        try {
            Socket mSocket = new Socket(mServerSocket.accept());
            return mSocket;
        } catch (IOException e) {
            throw e;
        }
    }

    public void close() {
        try {
            mServerSocket.close();
        } catch (IOException e) {
        }
    }

}
