<template>
  <div class="products-page">
    <!-- 顶部导航 -->
    <van-nav-bar title="商品列表" left-arrow @click="$router.go(-1)">
      <template #right>
        <van-icon name="search" size="20" @click="showSearch = true" />
      </template>
    </van-nav-bar>

    <!-- 搜索框 -->
    <van-search
      v-model="keyword"
      show-action
      placeholder="搜索商品"
      v-if="showSearch"
      @search="onSearch"
      @cancel="showSearch = false"
    />

    <!-- 分类导航 -->
    <div class="category-tabs">
      <van-tabs v-model="activeCategory" @change="onCategoryChange">
        <van-tab title="全部商品" :name="0" />
        <van-tab v-for="category in categoryList" :key="category.id" :title="category.categoryName" :name="category.id" />
      </van-tabs>
    </div>

    <!-- 商品列表 - 使用 Vant List 标准分页模式 -->
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        :loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
      >
        <div class="product-list">
          <van-row>
            <van-col span="12" v-for="product in productList" :key="product.id">
              <van-card 
                class="product-card" 
                :thumb="product.imageUrl || defaultImg"
                :title="product.productName"
                :price="product.price.toFixed(2)"
                :origin-price="product.originalPrice ? product.originalPrice.toFixed(2) : undefined"
                @click="$router.push(`/product/${product.id}`)"
              >
                <!-- 自定义标签 -->
                <template #tags>
                  <van-tag v-if="product.originalPrice > product.price" type="danger" size="small">
                    优惠
                  </van-tag>
                </template>
                
                <!-- 自定义底部 -->
                <template #footer>
                  <van-button 
                    type="primary" 
                    size="small" 
                    class="add-cart-btn"
                    @click.stop="addToCart(product.id)"
                  >
                    加入购物车
                  </van-button>
                </template>
              </van-card>
            </van-col>
          </van-row>
        </div>
        
        
        <!-- 空状态 -->
        <van-empty v-if="!loading && productList.length === 0" description="暂无商品" />
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useCartStore } from '@/store/cart'
import { getProductList } from '@/api/product'
import { getCategoryList } from '@/api/category'
import { showToast } from 'vant'
import defaultImg from '@/assets/product-default.png'

const activeCategory = ref(0)
const keyword = ref('')
const showSearch = ref(false)
const productList = ref([])
const categoryList = ref([])
const loading = ref(false)
const refreshing = ref(false)
const finished = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const cartStore = useCartStore()

// 初始化标志
const isInitialized = ref(false)

onMounted(async () => {
  // 获取分类列表
  await fetchCategoryList()
  
  // 获取商品列表
  await fetchProductList()
  
  // 标记为已初始化
  isInitialized.value = true
})

// 获取分类列表
const fetchCategoryList = async () => {
  try {
    const res = await getCategoryList()
    const treeData = res.data || []
    
    // 将树形数据转换为扁平数组，只取一级分类
    const flatCategories = []
    treeData.forEach(category => {
      if (category.level === 1) {
        flatCategories.push({
          id: category.id,
          categoryName: category.categoryName
        })
      }
    })
    
    categoryList.value = flatCategories
    console.log('分类列表加载完成:', categoryList.value)
  } catch (error) {
    console.error('获取分类失败', error)
    categoryList.value = []
  }
}

// 获取商品列表 - 使用 Vant List 标准分页模式
const fetchProductList = async (isRefresh = false) => {
  if (isRefresh) {
    console.log('fetchProductList: Resetting pagination for refresh')
    pageNum.value = 1
    productList.value = []
    finished.value = false
    console.log('fetchProductList: Pagination reset complete', { 
      pageNum: pageNum.value, 
      productListLength: productList.value.length, 
      finished: finished.value 
    })
  }
  
  try {
    const requestParams = {
      categoryId: activeCategory.value === 0 ? null : activeCategory.value,
      productName: keyword.value,
      status: 1, // 只显示上架商品
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    console.log('Fetching products with params:', requestParams)
    
    const res = await getProductList(requestParams)
    
    const newProducts = res.data?.products || []
    const totalCount = res.data?.total || 0
    
    if (isRefresh) {
      productList.value = newProducts
    } else {
      productList.value = [...productList.value, ...newProducts]
    }
    
    total.value = totalCount
    
    // 判断是否已加载完所有数据
    if (newProducts.length === 0 || productList.value.length >= totalCount) {
      finished.value = true
    }
    
  } catch (error) {
    console.error('获取商品列表失败', error)
    showToast('获取商品列表失败')
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

// 分类切换
const onCategoryChange = () => {
  console.log('onCategoryChange called', { 
    isInitialized: isInitialized.value, 
    activeCategory: activeCategory.value 
  })
  // 只有在初始化完成后才响应分类切换
  if (isInitialized.value) {
    console.log('Resetting and fetching data for category:', activeCategory.value)
    resetAndFetch()
  } else {
    console.log('Not initialized yet, skipping category change')
  }
}

// 搜索商品
const onSearch = () => {
  resetAndFetch()
  showSearch.value = false
}

// 重置并获取数据
const resetAndFetch = () => {
  console.log('resetAndFetch called - resetting pagination')
  pageNum.value = 1
  productList.value = []
  finished.value = false
  console.log('Pagination reset:', { pageNum: pageNum.value, productListLength: productList.value.length, finished: finished.value })
  fetchProductList(true)
}

// 下拉刷新
const onRefresh = () => {
  refreshing.value = true
  fetchProductList(true)
}

// 上拉加载更多 - 使用 Vant List 标准模式
const onLoad = () => {
  // 如果已经完成加载，直接返回
  if (finished.value) {
    return
  }
  
  // 增加页码并获取数据
  pageNum.value++
  fetchProductList(false)
}

// 加入购物车
const addToCart = async (productId) => {
  const success = await cartStore.addCartItem(productId, 1)
  if (success) {
    showToast('已加入购物车')
  }
}
</script>

<style scoped lang="scss">
.products-page {
  padding-bottom: 50px;
}

.category-tabs {
  background: #fff;
  position: sticky;
  top: 46px;
  z-index: 10;
}

.product-list {
  padding: 10px;
  
  .product-card {
    margin: 10px;
    border-radius: 12px;
    overflow: hidden;
    
    // 自定义卡片样式
    :deep(.van-card__thumb) {
      height: 120px;
      object-fit: cover;
    }
    
    :deep(.van-card__content) {
      padding: 12px;
    }
    
    :deep(.van-card__title) {
      font-size: 14px;
      line-height: 1.4;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
      margin-bottom: 8px;
    }
    
    :deep(.van-card__price) {
      color: #f53f3f;
      font-weight: bold;
      font-size: 16px;
    }
    
    :deep(.van-card__origin-price) {
      color: #999;
      font-size: 12px;
      text-decoration: line-through;
      margin-left: 5px;
    }
    
    .add-cart-btn {
      width: 100%;
      margin-top: 8px;
    }
  }
}

/* 移除单独的loading样式，使用van-list内置样式 */
</style>