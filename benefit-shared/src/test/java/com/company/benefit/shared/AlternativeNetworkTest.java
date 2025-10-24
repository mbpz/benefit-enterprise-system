package com.company.benefit.shared;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;

/**
 * 替代网络连接测试
 */
public class AlternativeNetworkTest {
    
    public static void main(String[] args) {
        System.out.println("🔍 开始替代网络连接测试...");
        System.out.println("=====================================");
        
        String host = "192.168.3.181";
        int port = 9000;
        
        // 测试不同的连接方式
        testDirectSocket(host, port);
        testSocketWithTimeout(host, port);
        testSocketWithLocalAddress(host, port);
        
        System.out.println("=====================================");
        System.out.println("✅ 替代网络测试完成！");
    }
    
    /**
     * 测试直接 Socket 连接
     */
    private static void testDirectSocket(String host, int port) {
        System.out.println("🔌 测试1: 直接 Socket 连接");
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 10000);
            System.out.println("   ✅ 直接 Socket 连接成功");
        } catch (IOException e) {
            System.out.println("   ❌ 直接 Socket 连接失败: " + e.getMessage());
        }
        System.out.println();
    }
    
    /**
     * 测试带超时的 Socket 连接
     */
    private static void testSocketWithTimeout(String host, int port) {
        System.out.println("⏱️  测试2: 带超时的 Socket 连接");
        try (Socket socket = new Socket()) {
            socket.setSoTimeout(10000);
            socket.connect(new InetSocketAddress(host, port), 10000);
            System.out.println("   ✅ 带超时的 Socket 连接成功");
        } catch (IOException e) {
            System.out.println("   ❌ 带超时的 Socket 连接失败: " + e.getMessage());
        }
        System.out.println();
    }
    
    /**
     * 测试绑定本地地址的 Socket 连接
     */
    private static void testSocketWithLocalAddress(String host, int port) {
        System.out.println("🏠 测试3: 绑定本地地址的 Socket 连接");
        try (Socket socket = new Socket()) {
            // 尝试绑定到本地网络接口
            socket.bind(new InetSocketAddress("192.168.3.55", 0));
            socket.connect(new InetSocketAddress(host, port), 10000);
            System.out.println("   ✅ 绑定本地地址的 Socket 连接成功");
        } catch (IOException e) {
            System.out.println("   ❌ 绑定本地地址的 Socket 连接失败: " + e.getMessage());
        }
        System.out.println();
    }
}
