#!/bin/bash

# 系统资源监控脚本
# 用于监控Docker容器和系统资源使用情况

echo "=========================================="
echo "系统资源监控报告 - $(date)"
echo "=========================================="

echo ""
echo "📊 系统资源使用情况:"
echo "----------------------------------------"
echo "CPU使用率:"
top -l 1 | grep "CPU usage" | head -1

echo ""
echo "内存使用情况:"
vm_stat | grep -E "(Pages free|Pages active|Pages inactive|Pages wired down)"

echo ""
echo "磁盘使用情况:"
df -h | grep -E "(Filesystem|/dev/disk)"

echo ""
echo "🐳 Docker容器状态:"
echo "----------------------------------------"
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo ""
echo "📈 Docker容器资源使用:"
echo "----------------------------------------"
docker stats --no-stream --format "table {{.Container}}\t{{.CPUPerc}}\t{{.MemUsage}}\t{{.MemPerc}}"

echo ""
echo "🔍 容器健康检查:"
echo "----------------------------------------"
for container in $(docker ps --format "{{.Names}}"); do
    health=$(docker inspect --format='{{.State.Health.Status}}' $container 2>/dev/null)
    if [ "$health" != "" ]; then
        echo "$container: $health"
    else
        echo "$container: no health check"
    fi
done

echo ""
echo "⚠️  内存警告检查:"
echo "----------------------------------------"
# 检查内存使用率
memory_usage=$(top -l 1 | grep "PhysMem" | awk '{print $2}' | sed 's/G used//')
memory_total=$(top -l 1 | grep "PhysMem" | awk '{print $4}' | sed 's/G total//')
memory_percent=$(echo "scale=2; $memory_usage * 100 / $memory_total" | bc)

if (( $(echo "$memory_percent > 85" | bc -l) )); then
    echo "🚨 警告: 内存使用率过高 ($memory_percent%)"
    echo "建议: 重启高内存使用的容器或增加系统内存"
else
    echo "✅ 内存使用率正常 ($memory_percent%)"
fi

echo ""
echo "💾 Docker磁盘使用:"
echo "----------------------------------------"
docker system df

echo ""
echo "=========================================="
echo "监控完成 - $(date)"
echo "=========================================="
