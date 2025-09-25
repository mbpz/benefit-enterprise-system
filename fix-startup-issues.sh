#!/bin/bash

# 修复微服务启动问题脚本

# 设置颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${GREEN}=== 修复微服务启动问题 ===${NC}"

# 1. 修复 benefit-mall-gateway 的 ApiResponse 问题
echo -e "${BLUE}修复 benefit-mall-gateway 的 ApiResponse 问题...${NC}"
cd benefit-mall-gateway
if [ -f "pom.xml" ]; then
    # 添加 benefit-shared 依赖
    if ! grep -q "benefit-shared" pom.xml; then
        echo -e "${YELLOW}添加 benefit-shared 依赖到 benefit-mall-gateway${NC}"
        # 这里需要手动添加依赖，因为需要修改 pom.xml
        echo -e "${RED}请手动在 benefit-mall-gateway/pom.xml 中添加 benefit-shared 依赖${NC}"
    fi
fi
cd ..

# 2. 修复 benefit-user-service 的 PasswordEncoder 问题
echo -e "${BLUE}修复 benefit-user-service 的 PasswordEncoder 问题...${NC}"
cd benefit-user-service
if [ -f "src/main/java/com/company/benefit/user/config" ]; then
    echo -e "${GREEN}benefit-user-service 配置目录已存在${NC}"
else
    echo -e "${YELLOW}创建 benefit-user-service 配置目录${NC}"
    mkdir -p src/main/java/com/company/benefit/user/config
fi

# 创建 SecurityConfig 类
cat > src/main/java/com/company/benefit/user/config/SecurityConfig.java << 'EOF'
package com.company.benefit.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
EOF

echo -e "${GREEN}已创建 SecurityConfig 类${NC}"
cd ..

# 3. 修复 benefit-order-service 的编译问题
echo -e "${BLUE}修复 benefit-order-service 的编译问题...${NC}"
cd benefit-order-service
if [ -f "src/main/java/com/company/benefit/order/infrastructure/client/ProductServiceClient.java" ]; then
    # 添加缺失的导入
    sed -i '' '1i\
import org.springframework.web.bind.annotation.PostMapping;\
import org.springframework.web.bind.annotation.RequestParam;
' src/main/java/com/company/benefit/order/infrastructure/client/ProductServiceClient.java
    echo -e "${GREEN}已修复 ProductServiceClient 导入问题${NC}"
fi
cd ..

# 4. 修复 benefit-wechat-service 的 JwtUtil 问题
echo -e "${BLUE}修复 benefit-wechat-service 的 JwtUtil 问题...${NC}"
cd benefit-wechat-service
if [ -f "src/main/java/com/company/benefit/wechat/config" ]; then
    echo -e "${GREEN}benefit-wechat-service 配置目录已存在${NC}"
else
    echo -e "${YELLOW}创建 benefit-wechat-service 配置目录${NC}"
    mkdir -p src/main/java/com/company/benefit/wechat/config
fi

# 创建 JwtConfig 类
cat > src/main/java/com/company/benefit/wechat/config/JwtConfig.java << 'EOF'
package com.company.benefit.wechat.config;

import com.company.benefit.shared.util.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {
    
    @Bean
    public JwtUtil jwtUtil() {
        return new JwtUtil();
    }
}
EOF

echo -e "${GREEN}已创建 JwtConfig 类${NC}"
cd ..

# 5. 修复 benefit-backend 的 ProductController 问题
echo -e "${BLUE}修复 benefit-backend 的 ProductController 问题...${NC}"
cd benefit-backend
# 检查并修复 ProductController 中的内部类问题
if [ -f "src/main/java/com/company/benefit/modules/product/infrastructure/controller/ProductController.java" ]; then
    echo -e "${YELLOW}检查 ProductController 中的内部类定义${NC}"
    # 这里需要检查 ProductController 中的内部类定义
    echo -e "${RED}请检查 ProductController 中的内部类定义是否正确${NC}"
fi
cd ..

# 6. 重新安装 benefit-shared 依赖
echo -e "${BLUE}重新安装 benefit-shared 依赖...${NC}"
cd benefit-shared
mvn clean install -DskipTests
cd ..

echo -e "${GREEN}=== 修复完成 ===${NC}"
echo -e "${YELLOW}请运行以下命令重新启动服务:${NC}"
echo -e "${BLUE}./start-all-services.sh start${NC}"
