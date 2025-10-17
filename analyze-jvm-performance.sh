#!/bin/bash

# JVM性能分析脚本
# 用于分析JVM性能瓶颈和优化建议

echo "=========================================="
echo "JVM性能分析报告 - $(date)"
echo "=========================================="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 获取容器列表
containers=("benefit-backend" "benefit-user-service" "benefit-product-service" "benefit-order-service" "benefit-project-service" "benefit-wechat-service" "benefit-mall-gateway")

echo ""
echo "🔍 JVM性能分析:"
echo "----------------------------------------"

for container in "${containers[@]}"; do
    if docker ps --format "{{.Names}}" | grep -q "^${container}$"; then
        echo -e "${BLUE}📊 ${container}:${NC}"
        
        # 获取JVM进程信息
        jvm_pid=$(docker exec $container ps aux | grep java | grep -v grep | awk '{print $2}' | head -1)
        
        if [ ! -z "$jvm_pid" ]; then
            echo "  PID: $jvm_pid"
            
            # 分析GC性能
            echo "  GC性能分析:"
            gc_info=$(docker exec $container jstat -gc $jvm_pid 2>/dev/null | tail -1)
            if [ ! -z "$gc_info" ]; then
                # 解析GC信息
                echo "    $gc_info"
                
                # 分析GC频率
                if docker exec $container test -f /app/logs/gc.log; then
                    gc_count=$(docker exec $container grep -c "GC" /app/logs/gc.log 2>/dev/null)
                    full_gc_count=$(docker exec $container grep -c "Full GC" /app/logs/gc.log 2>/dev/null)
                    echo "    GC次数: $gc_count (Full GC: $full_gc_count)"
                    
                    # 分析GC停顿时间
                    avg_pause=$(docker exec $container grep "GC" /app/logs/gc.log 2>/dev/null | tail -10 | awk -F' ' '{print $NF}' | sed 's/ms//' | awk '{sum+=$1; count++} END {if(count>0) print sum/count; else print 0}')
                    echo "    平均GC停顿: ${avg_pause}ms"
                fi
            fi
            
            # 分析内存使用模式
            echo "  内存使用分析:"
            mem_info=$(docker exec $container jstat -gccapacity $jvm_pid 2>/dev/null | tail -1)
            if [ ! -z "$mem_info" ]; then
                echo "    $mem_info"
            fi
            
            # 分析类加载情况
            echo "  类加载分析:"
            class_info=$(docker exec $container jstat -class $jvm_pid 2>/dev/null | tail -1)
            if [ ! -z "$class_info" ]; then
                echo "    $class_info"
            fi
            
            # 分析编译情况
            echo "  编译分析:"
            compile_info=$(docker exec $container jstat -compiler $jvm_pid 2>/dev/null | tail -1)
            if [ ! -z "$compile_info" ]; then
                echo "    $compile_info"
            fi
            
        else
            echo -e "  ${RED}❌ JVM进程未找到${NC}"
        fi
        
        echo ""
    else
        echo -e "${YELLOW}⚠️  ${container}: 容器未运行${NC}"
    fi
done

echo ""
echo "📊 性能优化建议:"
echo "----------------------------------------"

# 分析整体性能
echo "1. 内存优化建议:"
echo "   - 监控堆内存使用率，保持在70%以下"
echo "   - 调整新生代大小，减少老年代GC频率"
echo "   - 使用G1GC减少停顿时间"
echo "   - 监控元空间使用，避免频繁扩容"

echo ""
echo "2. GC优化建议:"
echo "   - 目标GC停顿时间: < 200ms"
echo "   - 监控Full GC频率，避免频繁Full GC"
echo "   - 调整G1GC参数: -XX:MaxGCPauseMillis=200"
echo "   - 启用字符串去重: -XX:+UseStringDeduplication"

echo ""
echo "3. 性能监控建议:"
echo "   - 定期分析GC日志"
echo "   - 监控JVM内存使用趋势"
echo "   - 分析应用性能瓶颈"
echo "   - 优化数据库连接池配置"

echo ""
echo "4. 容器资源优化:"
echo "   - 设置合理的内存限制"
echo "   - 监控CPU使用率"
echo "   - 优化Docker资源分配"
echo "   - 使用容器感知的JVM参数"

echo ""
echo "=========================================="
echo "JVM性能分析完成 - $(date)"
echo "=========================================="
