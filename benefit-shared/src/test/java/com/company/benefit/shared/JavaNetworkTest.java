package com.company.benefit.shared;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

/**
 * Java 网络配置测试
 */
public class JavaNetworkTest {
    
    public static void main(String[] args) {
        System.out.println("🔍 开始 Java 网络配置测试...");
        System.out.println("=====================================");
        
        // 显示 Java 网络属性
        displayNetworkProperties();
        
        // 显示网络接口
        displayNetworkInterfaces();
        
        // 测试 DNS 解析
        testDnsResolution();
        
        System.out.println("=====================================");
        System.out.println("✅ Java 网络测试完成！");
    }
    
    /**
     * 显示网络属性
     */
    private static void displayNetworkProperties() {
        System.out.println("📋 Java 网络属性:");
        System.out.println("   java.net.preferIPv4Stack: " + System.getProperty("java.net.preferIPv4Stack"));
        System.out.println("   java.net.preferIPv6Addresses: " + System.getProperty("java.net.preferIPv6Addresses"));
        System.out.println("   java.net.useSystemProxies: " + System.getProperty("java.net.useSystemProxies"));
        System.out.println("   java.net.preferIPv4Stack: " + System.getProperty("java.net.preferIPv4Stack"));
        System.out.println();
    }
    
    /**
     * 显示网络接口
     */
    private static void displayNetworkInterfaces() {
        System.out.println("🌐 网络接口信息:");
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (ni.isUp() && !ni.isLoopback()) {
                    System.out.println("   接口: " + ni.getName() + " (" + ni.getDisplayName() + ")");
                    Enumeration<InetAddress> addresses = ni.getInetAddresses();
                    while (addresses.hasMoreElements()) {
                        InetAddress addr = addresses.nextElement();
                        if (addr.getHostAddress().contains("192.168.3")) {
                            System.out.println("     IP: " + addr.getHostAddress());
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("   ❌ 获取网络接口失败: " + e.getMessage());
        }
        System.out.println();
    }
    
    /**
     * 测试 DNS 解析
     */
    private static void testDnsResolution() {
        System.out.println("🔍 DNS 解析测试:");
        try {
            InetAddress addr = InetAddress.getByName("192.168.3.181");
            System.out.println("   ✅ 192.168.3.181 解析成功");
            System.out.println("   📍 主机名: " + addr.getHostName());
            System.out.println("   📍 IP 地址: " + addr.getHostAddress());
            System.out.println("   📍 是否可达: " + addr.isReachable(5000));
        } catch (Exception e) {
            System.out.println("   ❌ DNS 解析失败: " + e.getMessage());
        }
        System.out.println();
    }
}
