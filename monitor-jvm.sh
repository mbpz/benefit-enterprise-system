#!/bin/bash

# JVM监控脚本
# 用于监控各个微服务的JVM内存使用情况和GC性能

echo "=========================================="
echo "JVM监控报告 - $(date)"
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
echo "🔍 JVM内存使用情况:"
echo "----------------------------------------"

for container in "${containers[@]}"; do
    if docker ps --format "{{.Names}}" | grep -q "^${container}$"; then
        echo -e "${BLUE}📊 ${container}:${NC}"
        
        # 获取JVM进程信息
        jvm_pid=$(docker exec $container ps aux | grep java | grep -v grep | awk '{print $2}' | head -1)
        
        if [ ! -z "$jvm_pid" ]; then
            # 获取JVM内存使用情况
            echo "  PID: $jvm_pid"
            
            # 获取堆内存使用情况
            heap_info=$(docker exec $container jstat -gc $jvm_pid 2>/dev/null | tail -1)
            if [ ! -z "$heap_info" ]; then
                echo "  堆内存使用: $heap_info"
            fi
            
            # 获取JVM参数
            jvm_args=$(docker exec $container ps aux | grep java | grep -v grep | awk '{for(i=11;i<=NF;i++) printf "%s ", $i; print ""}')
            echo "  JVM参数: ${jvm_args:0:100}..."
            
            # 检查GC日志
            if docker exec $container test -f /app/logs/gc.log; then
                echo "  GC日志: 存在"
                # 获取最近的GC信息
                recent_gc=$(docker exec $container tail -5 /app/logs/gc.log 2>/dev/null | grep -E "(GC|Full GC)" | tail -1)
                if [ ! -z "$recent_gc" ]; then
                    echo "  最近GC: $recent_gc"
                fi
            else
                echo "  GC日志: 不存在"
            fi
            
            # 获取容器内存使用
            container_mem=$(docker stats --no-stream --format "{{.MemUsage}}" $container 2>/dev/null)
            echo "  容器内存: $container_mem"
            
        else
            echo -e "  ${RED}❌ JVM进程未找到${NC}"
        fi
        
        echo ""
    else
        echo -e "${YELLOW}⚠️  ${container}: 容器未运行${NC}"
    fi
done

echo ""
echo "📈 系统内存使用情况:"
echo "----------------------------------------"
echo "总内存:"
free -h 2>/dev/null || vm_stat | grep -E "(Pages free|Pages active|Pages inactive|Pages wired down)"

echo ""
echo "Docker容器内存使用:"
docker stats --no-stream --format "table {{.Container}}\t{{.CPUPerc}}\t{{.MemUsage}}\t{{.MemPerc}}" | grep benefit

echo ""
echo "🔧 JVM优化建议:"
echo "----------------------------------------"

# 检查内存使用率
total_memory=$(docker stats --no-stream --format "{{.MemPerc}}" $(docker ps --format "{{.Names}}" | grep benefit) | sed 's/%//' | awk '{sum+=$1} END {print sum}')
if (( $(echo "$total_memory > 80" | bc -l) )); then
    echo -e "${RED}🚨 警告: 总内存使用率过高 (${total_memory}%)${NC}"
    echo "建议:"
    echo "  1. 减少JVM堆内存大小"
    echo "  2. 优化垃圾收集器参数"
    echo "  3. 检查内存泄漏"
    echo "  4. 考虑增加系统内存"
else
    echo -e "${GREEN}✅ 内存使用率正常 (${total_memory}%)${NC}"
fi

echo ""
echo "💡 性能优化提示:"
echo "----------------------------------------"
echo "1. 监控GC频率和停顿时间"
echo "2. 调整新生代和老年代比例"
echo "3. 使用G1GC减少停顿时间"
echo "4. 定期分析GC日志"
echo "5. 监控元空间使用情况"

echo ""
echo "=========================================="
echo "JVM监控完成 - $(date)"
echo "=========================================="
