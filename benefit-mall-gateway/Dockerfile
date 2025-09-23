# 商城网关服务 Dockerfile

FROM openjdk:8-jre-alpine

# 设置工作目录
WORKDIR /app

# 安装必要的工具
RUN apk add --no-cache curl

# 复制jar文件
COPY target/benefit-mall-gateway-*.jar app.jar

# 暴露端口
EXPOSE 8081

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8081/mall-gateway/api/mall/health || exit 1

# 启动应用
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
