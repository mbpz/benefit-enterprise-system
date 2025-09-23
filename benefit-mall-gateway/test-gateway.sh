#!/bin/bash

# 商城网关服务测试脚本

echo "=== 商城网关服务测试 ==="

GATEWAY_URL="http://localhost:8081"
BACKEND_URL="http://localhost:8080"

# 检查网关服务是否启动
echo "1. 检查网关服务健康状态..."
curl -s "$GATEWAY_URL/mall-gateway/api/mall/health" | jq '.' || echo "网关服务未启动或响应异常"

echo -e "\n2. 检查后端服务连接..."
curl -s "$GATEWAY_URL/mall-gateway/api/mall/health/backend" | jq '.' || echo "后端服务连接检查失败"

echo -e "\n3. 测试商品列表接口..."
curl -s -X POST "$GATEWAY_URL/mall-gateway/api/mall/products/list" \
  -H "Content-Type: application/json" \
  -d '{"keyword":"","categoryId":null,"status":1,"pageNum":1,"pageSize":10}' | jq '.' || echo "商品列表接口测试失败"

echo -e "\n4. 测试商品详情接口..."
curl -s -X POST "$GATEWAY_URL/mall-gateway/api/mall/products/detail" \
  -H "Content-Type: application/json" \
  -d '1' | jq '.' || echo "商品详情接口测试失败"

echo -e "\n5. 测试分类列表接口..."
curl -s -X POST "$GATEWAY_URL/mall-gateway/api/mall/categories/list" \
  -H "Content-Type: application/json" \
  -d '{}' | jq '.' || echo "分类列表接口测试失败"

echo -e "\n6. 测试分类树接口..."
curl -s -X POST "$GATEWAY_URL/mall-gateway/api/mall/categories/tree" \
  -H "Content-Type: application/json" \
  -d '{}' | jq '.' || echo "分类树接口测试失败"

echo -e "\n7. 测试商品搜索接口..."
curl -s -X POST "$GATEWAY_URL/mall-gateway/api/mall/products/search" \
  -H "Content-Type: application/json" \
  -d '{"keyword":"手机","pageSize":5}' | jq '.' || echo "商品搜索接口测试失败"

echo -e "\n8. 测试推荐商品接口..."
curl -s -X POST "$GATEWAY_URL/mall-gateway/api/mall/products/recommend" \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"limit":5}' | jq '.' || echo "推荐商品接口测试失败"

echo -e "\n9. 测试热门商品接口..."
curl -s -X POST "$GATEWAY_URL/mall-gateway/api/mall/products/hot" \
  -H "Content-Type: application/json" \
  -d '{"limit":5}' | jq '.' || echo "热门商品接口测试失败"

echo -e "\n10. 测试购物车接口..."
curl -s -X POST "$GATEWAY_URL/mall-gateway/api/mall/cart/info" \
  -H "Content-Type: application/json" \
  -d '{"userId":1}' | jq '.' || echo "购物车接口测试失败"

echo -e "\n11. 测试用户地址接口..."
curl -s -X POST "$GATEWAY_URL/mall-gateway/api/mall/user/addresses" \
  -H "Content-Type: application/json" \
  -d '{"userId":1}' | jq '.' || echo "用户地址接口测试失败"

echo -e "\n12. 测试用户订单接口..."
curl -s -X POST "$GATEWAY_URL/mall-gateway/api/mall/orders/list" \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"pageNum":1,"pageSize":10}' | jq '.' || echo "用户订单接口测试失败"

echo -e "\n=== 测试完成 ==="
