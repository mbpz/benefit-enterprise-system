# 管理端服务 Dockerfile - 多阶段构建
FROM maven:3.8.4-openjdk-8-slim AS builder

# 设置工作目录
WORKDIR /app

# 复制共享库
COPY benefit-shared ./benefit-shared

# 首先构建共享库
WORKDIR /app/benefit-shared
RUN mvn clean install -DskipTests

# 回到主应用目录
WORKDIR /app

# 复制当前服务的pom.xml文件
COPY benefit-backend/pom.xml .

# 下载依赖（包括刚构建的共享库）
RUN mvn dependency:go-offline -B

# 复制源代码
COPY benefit-backend/src ./src

# 构建应用
RUN mvn clean package -DskipTests

# 运行阶段
FROM openjdk:8-jre-slim

# 设置工作目录
WORKDIR /app

# 从构建阶段复制jar文件
COPY --from=builder /app/target/benefit-backend-*.jar app.jar

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 暴露端口
EXPOSE 8086

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8086/actuator/health || exit 1

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]