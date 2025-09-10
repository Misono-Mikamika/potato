package exam_system.src.java.bigwork.network;
// 作者：何开卉
// 负责：网络通信模块

import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.Date;

public class NetworkManager {
    private ServerSocket serverSocket;
    private Socket socket;
    private ObjectOutputStream outputStream;
    private ObjectInputStream inputStream;
    private ExecutorService executorService;

    public boolean startServer(int port) {
        try {
            serverSocket = new ServerSocket(port);
            executorService = Executors.newFixedThreadPool(10);
            return true;
        } catch (IOException e) {
            System.err.println("启动服务器失败: " + e.getMessage());
            return false;
        }
    }

    // 添加方法：接受客户端连接并初始化流
    public boolean acceptClient() {
        try {
            socket = serverSocket.accept();
            outputStream = new ObjectOutputStream(socket.getOutputStream());
            inputStream = new ObjectInputStream(socket.getInputStream());
            return true;
        } catch (IOException e) {
            System.err.println("接受客户端连接失败: " + e.getMessage());
            return false;
        }
    }

    public boolean connect(String host, int port) {
        try {
            socket = new Socket(host, port);
            outputStream = new ObjectOutputStream(socket.getOutputStream());
            inputStream = new ObjectInputStream(socket.getInputStream());
            return true;
        } catch (IOException e) {
            System.err.println("连接服务器失败: " + e.getMessage());
            return false;
        }
    }

    public ServerSocket getServerSocket() {
        return serverSocket;
    }

    public boolean send(Object obj) {
        try {
            outputStream.writeObject(obj);
            outputStream.flush();
            return true;
        } catch (IOException e) {
            System.err.println("发送对象失败: " + e.getMessage());
            return false;
        }
    }

    public Object receive() {
        try {
            return inputStream.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("接收对象失败: " + e.getMessage());
            return null;
        }
    }

    public Object receiveWithTimeout(int timeoutMillis) {
        try {
            if (socket != null) {
                socket.setSoTimeout(timeoutMillis);
            }
            Object obj = inputStream.readObject();
            if (socket != null) {
                socket.setSoTimeout(0);
            }
            return obj;
        } catch (SocketTimeoutException e) {
            return null;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("接收对象失败: " + e.getMessage());
            return null;
        }
    }

    public void close() {
        try {
            if (inputStream != null) inputStream.close();
            if (outputStream != null) outputStream.close();
            if (socket != null) socket.close();
            if (serverSocket != null) serverSocket.close();
            if (executorService != null) executorService.shutdown();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }
}