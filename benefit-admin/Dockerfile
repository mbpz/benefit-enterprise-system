# 管理端前端 Dockerfile - 直接复制已构建的dist目录
FROM nginx:alpine

# 直接复制已构建的dist目录到Nginx默认路径
COPY dist /usr/share/nginx/html

# 复制自定义Nginx配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 暴露80端口
EXPOSE 80

# 启动Nginx
CMD ["nginx", "-g", "daemon off;"]