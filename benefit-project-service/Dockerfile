# 项目服务 Dockerfile - 直接复制已构建的jar包
FROM openjdk:8-jre-slim

# 设置工作目录
WORKDIR /app

# 直接复制已构建的jar文件（假设jar文件已经在target目录中）
COPY target/benefit-project-service-*.jar app.jar

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 暴露端口
EXPOSE 8084

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8084/actuator/health || exit 1

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
