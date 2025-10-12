# 商品服务 Dockerfile - 多阶段构建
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
COPY benefit-product-service/pom.xml .

# 下载依赖（包括刚构建的共享库）
RUN mvn dependency:go-offline -B

# 复制源代码
COPY benefit-product-service/src ./src

# 构建应用
RUN mvn clean package -DskipTests

# 运行阶段
FROM openjdk:8-jre-alpine

# 设置工作目录
WORKDIR /app

# 安装必要的工具
RUN apk add --no-cache curl

# 从构建阶段复制jar文件
COPY --from=builder /app/target/benefit-product-service-*.jar app.jar

# 暴露端口
EXPOSE 8082

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8082/actuator/health || exit 1

# 启动应用
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
