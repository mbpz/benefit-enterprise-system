<template>
  <div class="product-edit">
    <el-card>
      <template #header>
        <span>编辑商品</span>
      </template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入商品描述"
          />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number
            v-model="form.price"
            :min="0"
            :precision="2"
            placeholder="请输入价格"
          />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number
            v-model="form.stock"
            :min="0"
            placeholder="请输入库存"
          />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类">
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm">保存</el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const formRef = ref()

const form = reactive({
  name: '',
  description: '',
  price: 0,
  stock: 0,
  categoryId: '',
  status: 1
})

const categories = ref([
  { id: 1, name: '电子产品' },
  { id: 2, name: '生活用品' },
  { id: 3, name: '办公用品' }
])

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入商品描述', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

onMounted(() => {
  // 模拟加载商品数据
  const productId = route.params.id
  if (productId) {
    // 这里应该调用API获取商品详情
    form.name = '示例商品'
    form.description = '这是一个示例商品'
    form.price = 99.99
    form.stock = 100
    form.categoryId = 1
    form.status = 1
  }
})

const submitForm = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      // 这里应该调用API保存商品
      ElMessage.success('保存成功')
      goBack()
    }
  })
}

const goBack = () => {
  router.push('/products/list')
}
</script>

<style scoped>
.product-edit {
  padding: 20px;
}
</style>
