package com.company.benefit.shared;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.net.URLConnection;

/**
 * 网络连接测试
 */
public class NetworkTest {
    
    public static void main(String[] args) {
        System.out.println("🔍 开始网络连接测试...");
        System.out.println("=====================================");
        
        String host = "192.168.3.181";
        int port = 9000;
        
        // 测试1: Socket 连接
        testSocketConnection(host, port);
        
        // 测试2: URL 连接
        testUrlConnection(host, port);
        
        // 测试3: HTTP 连接
        testHttpConnection(host, port);
        
        System.out.println("=====================================");
        System.out.println("✅ 网络测试完成！");
    }
    
    /**
     * 测试 Socket 连接
     */
    private static void testSocketConnection(String host, int port) {
        System.out.println("🔌 测试1: Socket 连接");
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 5000);
            System.out.println("   ✅ Socket 连接成功");
        } catch (IOException e) {
            System.out.println("   ❌ Socket 连接失败: " + e.getMessage());
        }
        System.out.println();
    }
    
    /**
     * 测试 URL 连接
     */
    private static void testUrlConnection(String host, int port) {
        System.out.println("🌐 测试2: URL 连接");
        try {
            URL url = new URL("http://" + host + ":" + port);
            URLConnection connection = url.openConnection();
            connection.setConnectTimeout(5000);
            connection.connect();
            System.out.println("   ✅ URL 连接成功");
        } catch (IOException e) {
            System.out.println("   ❌ URL 连接失败: " + e.getMessage());
        }
        System.out.println();
    }
    
    /**
     * 测试 HTTP 连接
     */
    private static void testHttpConnection(String host, int port) {
        System.out.println("📡 测试3: HTTP 连接");
        try {
            URL url = new URL("http://" + host + ":" + port + "/minio/health/live");
            URLConnection connection = url.openConnection();
            connection.setConnectTimeout(5000);
            connection.connect();
            System.out.println("   ✅ HTTP 连接成功");
            System.out.println("   📊 响应码: " + ((java.net.HttpURLConnection) connection).getResponseCode());
        } catch (IOException e) {
            System.out.println("   ❌ HTTP 连接失败: " + e.getMessage());
        }
        System.out.println();
    }
}
