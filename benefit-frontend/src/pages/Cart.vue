<template>
  <div class="cart-page">
    <!-- 顶部导航 -->
    <van-nav-bar title="购物车" />

    <!-- 购物车列表 -->
    <div class="cart-list" v-if="cartList.length > 0">
      <van-checkbox-group v-model="checkedItems">
        <van-swipe-cell v-for="item in cartList" :key="item.product.id">
          <van-cell>
            <template #default>
              <div class="cart-item">
                <van-checkbox :name="item.product.id" />
                <div class="item-content">
                  <div class="item-img">
                    <img :src="item.product.imageUrl || defaultImg" alt="商品图片" />
                  </div>
                  <div class="item-info">
                    <h3 class="item-name">{{ item.product.productName }}</h3>
                    <p class="item-price">¥{{ item.product.price.toFixed(2) }}</p>
                    <van-stepper 
                      v-model="item.quantity" 
                      min="1" 
                      max="99"
                      @change="updateQuantity(item)"
                    />
                  </div>
                </div>
              </div>
            </template>
            <template #right>
              <van-button 
                square 
                type="danger" 
                text="删除" 
                @click="removeItem(item.product.id)"
              />
            </template>
          </van-cell>
        </van-swipe-cell>
      </van-checkbox-group>
    </div>

    <!-- 空购物车 -->
    <van-empty description="购物车为空" v-else />

    <!-- 底部结算栏 -->
    <van-submit-bar
      v-if="cartList.length > 0"
      :price="totalPrice"
      :disabled="checkedItems.length === 0"
      button-text="去结算"
      @submit="onSubmit"
    >
      <van-checkbox v-model="allChecked" @click="toggleAll">全选</van-checkbox>
    </van-submit-bar>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { useCartStore } from '@/store/cart'
import { Dialog } from 'vant'

// 默认图片
const defaultImg = '/src/assets/product-default.png'

const userStore = useUserStore()
const cartStore = useCartStore()

const checkedItems = ref([])
const allChecked = ref(false)

// 获取购物车列表
onMounted(async () => {
  await cartStore.fetchCartList()
})

// 购物车数据
const cartList = computed(() => cartStore.cartList)

// 计算总价
const totalPrice = computed(() => {
  return cartList.value
    .filter(item => checkedItems.value.includes(item.product.id))
    .reduce((sum, item) => sum + item.product.price * item.quantity * 100, 0)
})

// 全选/反选
const toggleAll = () => {
  if (allChecked.value) {
    checkedItems.value = cartList.value.map(item => item.product.id)
  } else {
    checkedItems.value = []
  }
}

// 更新商品数量
const updateQuantity = async (item) => {
  await cartStore.updateCartItem(item.product.id, item.quantity)
}

// 删除商品
const removeItem = async (productId) => {
  await cartStore.removeCartItem(productId)
  // 移除选中状态
  checkedItems.value = checkedItems.value.filter(id => id !== productId)
}

// 提交订单
const onSubmit = () => {
  if (!userStore.token) {
    Dialog.alert({
      message: '请先登录'
    }).then(() => {
      $router.push('/auth')
    })
    return
  }
  
  if (checkedItems.value.length === 0) {
    Dialog.alert({
      message: '请至少选择一个商品'
    })
    return
  }
  
  // 跳转到订单确认页
  $router.push({
    path: '/order',
    query: { ids: checkedItems.value.join(',') }
  })
}

// 监听购物车变化
watch(() => cartStore.cartList, () => {
  // 自动同步全选状态
  const allIds = cartList.value.map(item => item.product.id)
  allChecked.value = allIds.length > 0 && allIds.every(id => checkedItems.value.includes(id))
}, { deep: true })
</script>

<style scoped lang="scss">
.cart-page {
  padding-bottom: 50px;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 10px;
  
  .van-checkbox {
    margin-right: 10px;
  }
  
  .item-content {
    display: flex;
    flex: 1;
  }
  
  .item-img {
    width: 80px;
    height: 80px;
    margin-right: 10px;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      border-radius: 8px;
    }
  }
  
  .item-info {
    flex: 1;
    
    .item-name {
      font-size: 14px;
      margin-bottom: 5px;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }
    
    .item-price {
      color: #f53f3f;
      font-weight: bold;
      margin-bottom: 10px;
    }
  }
}

.van-submit-bar {
  bottom: 50px;
}
</style>