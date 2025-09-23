<template>
  <div class="order-page">
    <!-- 顶部导航 -->
    <van-nav-bar title="订单确认" left-arrow @click-left="$router.go(-1)" />

    <!-- 收货地址 -->
    <div class="address-section" @click="selectAddress">
      <van-cell-group>
        <van-cell 
          icon="location" 
          :title="address ? address.name : '请选择收货地址'" 
          :value="address ? address.tel : ''" 
          is-link 
        />
        <van-cell 
          v-if="address" 
          :title="`收货人：${address.name} ${address.tel}`" 
          :value="fullAddress"
          class="address-detail"
        />
      </van-cell-group>
    </div>

    <!-- 商品列表 -->
    <div class="goods-section">
      <van-cell-group title="商品列表">
        <div class="goods-list">
          <van-card 
            v-for="item in selectedItems" 
            :key="item.product.id"
            class="goods-item"
          >
            <div class="goods-info">
              <img :src="item.product.imageUrl || defaultImg" alt="商品图片" class="goods-img" />
              <div class="goods-desc">
                <h3 class="goods-name">{{ item.product.productName }}</h3>
                <p class="goods-price">¥{{ item.product.price.toFixed(2) }}</p>
              </div>
              <div class="goods-quantity">
                <span>x{{ item.quantity }}</span>
              </div>
            </div>
          </van-card>
        </div>
      </van-cell-group>
    </div>

    <!-- 订单备注 -->
    <div class="remark-section">
      <van-field
        v-model="remark"
        rows="1"
        autosize
        label="备注"
        type="textarea"
        placeholder="请输入订单备注"
        maxlength="50"
        show-word-limit
      />
    </div>

    <!-- 金额信息 -->
    <div class="amount-section">
      <van-cell-group>
        <van-cell 
          title="商品总价" 
          :value="`¥${totalPrice.toFixed(2)}`" 
        />
        <van-cell 
          title="订单总价" 
          :value="`¥${totalPrice.toFixed(2)}`" 
          class="total-amount"
        />
      </van-cell-group>
    </div>

    <!-- 底部结算栏 -->
    <van-submit-bar
      :price="totalPrice * 100"
      button-text="提交订单"
      @submit="onSubmit"
      :loading="isSubmitting"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useCartStore } from '@/store/cart'
import { useUserStore } from '@/store/user'
import { getDefaultAddress } from '@/api/address'
import { createOrder } from '@/api/order'
import { showToast, Dialog, Toast } from 'vant'
import { initWechatConfig, wechatPay } from '@/utils/wechat'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

// 状态管理
const address = ref(null)
const remark = ref('')
const isSubmitting = ref(false)
const selectedItems = ref([])
const defaultImg = '/src/assets/product-default.png'

onMounted(async () => {
  // 1. 获取默认地址
  await fetchDefaultAddress()
  
  // 2. 获取选中的商品（从路由参数）
  const ids = route.query.ids?.split(',') || []
  if (ids.length === 0) {
    showToast('未选择商品')
    router.push('/cart')
    return
  }
  
  // 3. 从购物车中筛选选中的商品
  const cartItems = await cartStore.fetchCartList()
  selectedItems.value = cartItems.filter(item => 
    ids.includes(item.product.id.toString())
  )
})

// 获取默认地址
const fetchDefaultAddress = async () => {
  try {
    const res = await getDefaultAddress()
    address.value = res.data
  } catch (error) {
    console.error('获取默认地址失败', error)
    // 不强制要求，用户可以在订单页选择地址
  }
}

// 计算总价
const totalPrice = computed(() => {
  return selectedItems.value.reduce(
    (sum, item) => sum + item.product.price * item.quantity, 
    0
  )
})

// 完整地址
const fullAddress = computed(() => {
  if (!address.value) return ''
  return `${address.value.province}${address.value.city}${address.value.district}${address.value.detailAddress}`
})

// 选择地址
const selectAddress = () => {
  // 跳转到地址选择页，并设置回调
  router.push({
    path: '/address',
    query: { from: 'order' }
  })
}

// 提交订单
const onSubmit = async () => {
  // 1. 验证地址
  if (!address.value) {
    Dialog.alert({
      message: '请先选择收货地址',
      confirmText: '去选择'
    }).then(() => {
      selectAddress()
    })
    return
  }
  
  // 2. 确认提交
  Dialog.confirm({
    title: '确认提交',
    message: `共${selectedItems.value.length}件商品，合计¥${totalPrice.value.toFixed(2)}`,
    confirmText: '确认支付',
    cancelText: '取消'
  }).then(async () => {
    try {
      isSubmitting.value = true
      Toast.loading({ message: '提交中...', forbidClick: true })
      
      // 3. 创建订单
      const orderData = {
        projectId: localStorage.getItem('currentProjectId'),
        items: selectedItems.value.map(item => ({
          productId: item.product.id,
          quantity: item.quantity
        })),
        address: address.value,
        phone: userStore.userInfo.phone,
        remark: remark.value
      }
      
      const res = await createOrder(orderData)
      const orderNo = res.data.orderNo
      
      // 4. 调用微信支付
      await handleWechatPay(orderNo, totalPrice.value)
      
      // 5. 支付成功，跳转到订单详情
      Toast.clear()
      showToast('支付成功')
      router.push(`/order/detail?orderNo=${orderNo}`)
      
    } catch (error) {
      console.error('创建订单失败', error)
      Toast.clear()
      showToast(error.message || '提交订单失败，请重试')
    } finally {
      isSubmitting.value = false
    }
  })
}

// 处理微信支付
const handleWechatPay = async (orderNo, amount) => {
  try {
    // 1. 初始化微信配置
    await initWechatConfig()
    
    // 2. 获取支付参数
    const res = await getPayParams({
      orderNo,
      amount
    })
    
    // 3. 调用微信支付
    const payResult = await wechatPay(res.data)
    
    // 4. 支付结果处理（实际支付结果以异步通知为准）
    if (payResult.errMsg === 'chooseWXPay:ok') {
      return true
    } else {
      throw new Error('支付失败，请重试')
    }
  } catch (error) {
    console.error('微信支付失败', error)
    throw error
  }
}

</script>

<style scoped lang="scss">
/* 样式保持不变 */
.order-page {
  padding-bottom: 50px;
}

.address-section {
  margin: 10px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
}

.goods-section {
  margin: 10px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  
  .goods-list {
    padding: 10px;
  }
  
  .goods-item {
    margin-bottom: 10px;
    .goods-info {
      display: flex;
      padding: 10px;
      
      .goods-img {
        width: 80px;
        height: 80px;
        border-radius: 8px;
        margin-right: 10px;
      }
      
      .goods-desc {
        flex: 1;
        .goods-name {
          font-size: 14px;
          margin-bottom: 5px;
        }
        .goods-price {
          color: #f53f3f;
        }
      }
      
      .goods-quantity {
        display: flex;
        align-items: flex-end;
        color: #666;
      }
    }
  }
}

.remark-section {
  margin: 10px;
  background: #fff;
  border-radius: 12px;
  padding: 10px;
}

.amount-section {
  margin: 10px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  
  .total-amount {
    .van-cell__value {
      color: #f53f3f;
      font-weight: bold;
    }
  }
}
</style>