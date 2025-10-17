# 项目服务 Dockerfile - 直接复制已构建的jar包
FROM openjdk:8-jre-slim

# 设置工作目录
WORKDIR /app

# 安装常用的运维工具
RUN apt-get update && apt-get install -y \
    curl \
    wget \
    net-tools \
    iputils-ping \
    telnet \
    tcpdump \
    lsof \
    procps \
    htop \
    vim \
    nano \
    less \
    jq \
    && rm -rf /var/lib/apt/lists/*

# 直接复制已构建的jar文件（假设jar文件已经在target目录中）
COPY target/benefit-project-service-*.jar app.jar

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 创建日志目录
RUN mkdir -p /app/logs

# 暴露端口
EXPOSE 8084

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8084/actuator/health || exit 1

# 复制JVM优化配置
COPY jvm-optimization.conf /app/jvm-optimization.conf

# 设置JVM环境变量
ENV PROJECT_XMS=192m
ENV PROJECT_XMX=384m
ENV PROJECT_XMN=96m
ENV JVM_METASPACE=128m
ENV JVM_MAX_METASPACE=256m

# 启动命令 - 使用优化的JVM参数
ENTRYPOINT ["sh", "-c", "java -Xms${PROJECT_XMS} -Xmx${PROJECT_XMX} -Xmn${PROJECT_XMN} -XX:MetaspaceSize=${JVM_METASPACE} -XX:MaxMetaspaceSize=${JVM_MAX_METASPACE} -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:G1HeapRegionSize=16m -XX:+UseStringDeduplication -XX:+UseCompressedOops -XX:+UseCompressedClassPointers -XX:+TieredCompilation -XX:TieredStopAtLevel=1 -XX:+UseLargePages -XX:+AggressiveOpts -XX:+UseFastAccessorMethods -XX:+PrintGCDetails -XX:+PrintGCTimeStamps -XX:+PrintGCApplicationStoppedTime -Xloggc:/app/logs/gc.log -XX:+UnlockExperimentalVMOptions -XX:+UseCGroupMemoryLimitForHeap -XX:MaxRAMFraction=2 -jar app.jar"]
