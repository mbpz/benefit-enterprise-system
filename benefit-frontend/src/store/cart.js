import { defineStore } from 'pinia'
import { getCartList, addToCart, updateCart, removeFromCart } from '@/api/cart'
import { showToast } from 'vant'

export const useCartStore = defineStore('cart', {
  state: () => ({
    cartList: [],
    totalPrice: 0,
    totalCount: 0,
    isLoading: false,
    updateTimer: null
  }),
  
  getters: {
    calculateCart() {
      this.totalPrice = this.cartList.reduce(
        (sum, item) => sum + item.product.price * item.quantity, 
        0
      )
      this.totalCount = this.cartList.reduce(
        (sum, item) => sum + item.quantity, 
        0
      )
      return { totalPrice: this.totalPrice, totalCount: this.totalCount }
    }
  },
  
  actions: {
    async fetchCartList() {
      this.isLoading = true
      try {
        const res = await getCartList()
        this.cartList = res.data
        this.calculateCart()
        return res.data
      } catch (error) {
        console.error('获取购物车失败', error)
        showToast('获取购物车失败，请重试')
        return []
      } finally {
        this.isLoading = false
      }
    },
    
    async addCartItem(productId, quantity) {
      this.isLoading = true
      try {
        const existingItemIndex = this.cartList.findIndex(
          item => item.product.id === productId
        )
        
        const productItem = this.cartList[existingItemIndex]
        if (productItem && productItem.product.stock < (productItem.quantity + quantity)) {
          showToast('商品库存不足')
          return false
        }
        
        await addToCart(productId, quantity)
        await this.fetchCartList()
        showToast('添加成功')
        return true
      } catch (error) {
        console.error('添加购物车失败', error)
        showToast('添加失败，请重试')
        return false
      } finally {
        this.isLoading = false
      }
    },
    
    async updateCartItem(productId, quantity) {
      if (this.updateTimer) clearTimeout(this.updateTimer)
      
      this.updateTimer = setTimeout(async () => {
        this.isLoading = true
        try {
          const item = this.cartList.find(i => i.product.id === productId)
          if (item && item.product.stock < quantity) {
            showToast('商品库存不足')
            return
          }
          
          await updateCart(productId, quantity)
          const index = this.cartList.findIndex(i => i.product.id === productId)
          if (index !== -1) {
            this.cartList[index].quantity = quantity
            this.calculateCart()
          }
          showToast('更新成功')
        } catch (error) {
          console.error('更新购物车失败', error)
          showToast('更新失败，请重试')
        } finally {
          this.isLoading = false
        }
      }, 500)
    },
    
    async removeCartItem(productId) {
      try {
        await removeFromCart(productId)
        this.cartList = this.cartList.filter(
          item => item.product.id !== productId
        )
        this.calculateCart()
        showToast('删除成功')
      } catch (error) {
        console.error('删除购物车失败', error)
        showToast('删除失败，请重试')
      }
    },
    
    clearCart() {
      this.cartList = []
      this.totalPrice = 0
      this.totalCount = 0
    }
  }
})