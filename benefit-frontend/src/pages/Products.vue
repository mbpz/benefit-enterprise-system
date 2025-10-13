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

    <!-- 商品列表 - 添加下拉刷新和上拉加载 -->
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
              <van-card class="product-card" @click="$router.push(`/product/${product.id}`)">
                <div class="product-img">
                  <img :src="product.imageUrl || defaultImg" alt="商品图片" />
                  <van-tag v-if="product.originalPrice > product.price" type="danger" class="discount-tag">
                    优惠
                  </van-tag>
                </div>
                <div class="product-info">
                  <h3 class="product-name">{{ product.productName }}</h3>
                  <div class="price">
                    <span class="current-price">¥{{ product.price.toFixed(2) }}</span>
                    <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice.toFixed(2) }}</span>
                  </div>
                  <van-button 
                    type="primary" 
                    size="small" 
                    class="add-cart-btn"
                    @click.stop="addToCart(product.id)"
                  >
                    加入购物车
                  </van-button>
                </div>
              </van-card>
            </van-col>
          </van-row>
          
          <!-- 空状态 -->
          <van-empty description="暂无商品" v-if="productList.length === 0 && !loading" />
        </div>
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

onMounted(async () => {
  // 获取分类列表
  await fetchCategoryList()
  
  // 获取商品列表
  await fetchProductList()
})

// 获取分类列表
const fetchCategoryList = async () => {
  try {
    const res = await getCategoryList()
    categoryList.value = res.data || []
  } catch (error) {
    console.error('获取分类失败', error)
    categoryList.value = []
  }
}

// 获取商品列表
const fetchProductList = async (isRefresh = false) => {
  if (isRefresh) {
    pageNum.value = 1
    productList.value = []
    finished.value = false
  }
  
  loading.value = true
  try {
    const res = await getProductList({
      categoryId: activeCategory.value === 0 ? null : activeCategory.value,
      productName: keyword.value,
      status: 1, // 只显示上架商品
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    
    const newProducts = res.data?.products || []
    const totalCount = res.data?.total || 0
    
    if (isRefresh) {
      productList.value = newProducts
    } else {
      productList.value = [...productList.value, ...newProducts]
    }
    
    total.value = totalCount
    
    // 判断是否已加载完所有数据
    if (productList.value.length >= totalCount) {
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
  resetAndFetch()
}

// 搜索商品
const onSearch = () => {
  resetAndFetch()
  showSearch.value = false
}

// 重置并获取数据
const resetAndFetch = () => {
  pageNum.value = 1
  productList.value = []
  finished.value = false
  fetchProductList(true)
}

// 下拉刷新
const onRefresh = () => {
  refreshing.value = true
  fetchProductList(true)
}

// 上拉加载更多
const onLoad = () => {
  if (!finished.value) {
    pageNum.value++
    fetchProductList(false)
  }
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
    overflow: hidden;
    border-radius: 12px;
    
    .product-img {
      position: relative;
      height: 120px;
      overflow: hidden;
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
      
      .discount-tag {
        position: absolute;
        top: 5px;
        left: 5px;
      }
    }
    
    .product-info {
      padding: 10px;
      
      .product-name {
        font-size: 14px;
        margin-bottom: 5px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
      
      .price {
        display: flex;
        align-items: center;
        margin-bottom: 8px;
        
        .current-price {
          color: #f53f3f;
          font-weight: bold;
          font-size: 16px;
        }
        
        .original-price {
          color: #999;
          font-size: 12px;
          text-decoration: line-through;
          margin-left: 5px;
        }
      }
      
      .add-cart-btn {
        width: 100%;
      }
    }
  }
}

/* 移除单独的loading样式，使用van-list内置样式 */
</style>