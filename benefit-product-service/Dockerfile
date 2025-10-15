# 商品服务 Dockerfile - 直接复制已构建的jar包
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
COPY target/benefit-product-service-*.jar app.jar

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 创建日志目录
RUN mkdir -p /app/logs

# 暴露端口
EXPOSE 8082

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8082/actuator/health || exit 1

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
