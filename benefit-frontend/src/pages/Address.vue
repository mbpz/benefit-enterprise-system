<template>
  <div class="address-page">
    <!-- 顶部导航 -->
    <van-nav-bar 
      :title="isSelectMode ? '选择收货地址' : '收货地址'" 
      left-arrow 
      @click-left="handleBack"
    />

    <!-- 地址列表 -->
    <div class="address-list">
      <van-address-list
        v-model="chosenAddressId"
        :list="addressList"
        :disabled-list="disabledList"
        disabled-text="以下地址超出配送范围"
        @add="onAdd"
        @edit="onEdit"
        @select="onSelect"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAddressList } from '@/api/address'
import { Toast } from 'vant'

const route = useRoute()
const router = useRouter()

// 状态管理
const addressList = ref([])
const disabledList = ref([])
const chosenAddressId = ref('')
const isSelectMode = ref(false)

onMounted(async () => {
  // 检查是否是选择模式（从订单页跳转）
  isSelectMode.value = !!route.query.callback
  
  // 获取地址列表
  await fetchAddressList()
})

// 获取地址列表
const fetchAddressList = async () => {
  Toast.loading({ message: '加载中...', forbidClick: true })
  try {
    const res = await getAddressList()
    addressList.value = res.data.map(addr => ({
      id: addr.id,
      name: addr.receiverName,
      tel: addr.phone,
      address: `${addr.province}${addr.city}${addr.district}${addr.detailAddress}`,
      isDefault: addr.isDefault === 1
    }))
    
    // 设置默认选中的地址
    const defaultAddr = addressList.value.find(addr => addr.isDefault)
    if (defaultAddr) {
      chosenAddressId.value = defaultAddr.id
    }
  } catch (error) {
    console.error('获取地址列表失败', error)
  } finally {
    Toast.clear()
  }
}

// 添加地址
const onAdd = () => {
  router.push('/address/edit')
}

// 编辑地址
const onEdit = (item) => {
  router.push(`/address/edit?id=${item.id}`)
}

// 选择地址（选择模式）
const onSelect = (item) => {
  if (isSelectMode.value) {
    // 将选择的地址通过路由返回给订单页
    const callback = route.query.callback
    if (callback === 'selectAddress') {
      // 存储选择的地址ID
      localStorage.setItem('selectedAddressId', item.id)
      router.push('/order')
    }
  }
}

// 返回处理
const handleBack = () => {
  if (isSelectMode.value) {
    router.push('/order')
  } else {
    router.go(-1)
  }
}
</script>

<style scoped lang="scss">
.address-page {
  padding-bottom: 50px;
}

.address-list {
  padding: 10px;
}
</style>