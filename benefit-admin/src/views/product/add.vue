<template>
  <div class="product-form-container">
    <el-card>
      <div class="card-header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item><a href="#/products/list">商品管理</a></el-breadcrumb-item>
          <el-breadcrumb-item>{{ isEdit ? '编辑商品' : '新增商品' }}</el-breadcrumb-item>
        </el-breadcrumb>
        <el-divider />
      </div>

      <el-form 
        ref="productFormRef" 
        :model="productForm" 
        :rules="formRules" 
        label-width="120px"
        class="product-form"
      >
        <el-card shadow="never" class="form-card">
          <div slot="header" class="card-title">
            <el-icon class="el-icon-goods" /> 商品基本信息
          </div>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="商品编码" prop="productCode">
                <el-input 
                  v-model="productForm.productCode" 
                  placeholder="请输入商品编码" 
                  :disabled="isEdit"
                  maxlength="50"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="商品名称" prop="productName">
                <el-input 
                  v-model="productForm.productName" 
                  placeholder="请输入商品名称" 
                  maxlength="100" 
                  show-word-limit
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="所属分类" prop="categoryId">
                <el-cascader
                  v-model="productForm.categoryId"
                  :options="categoryOptions"
                  placeholder="选择末级分类"
                  :props="cascaderProps"
                  @change="handleCategoryChange"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="商品状态" prop="status">
                <el-radio-group v-model="productForm.status">
                  <el-radio label="1">上架</el-radio>
                  <el-radio label="0">下架</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="销售单价(元)" prop="price">
                <el-input 
                  v-model="productForm.price" 
                  placeholder="请输入销售单价" 
                  type="number"
                  step="0.01"
                  min="0"
                  precision="2"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="计量单位" prop="unit">
                <el-input 
                  v-model="productForm.unit" 
                  placeholder="请输入计量单位(个/件/套)" 
                  maxlength="20"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="库存数量" prop="stock">
                <el-input 
                  v-model="productForm.stock" 
                  placeholder="请输入库存数量" 
                  type="number"
                  min="0"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="原价(元)" prop="originalPrice">
                <el-input 
                  v-model="productForm.originalPrice" 
                  placeholder="请输入原价(选填)" 
                  type="number"
                  step="0.01"
                  min="0"
                  precision="2"
                />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="商品图片" prop="imageUrl">
                <el-upload
                  class="avatar-uploader"
                  action="/api/upload/image"
                  :show-file-list="true"
                  :on-success="handleImageUploadSuccess"
                  :before-upload="beforeImageUpload"
                  :limit="1"
                >
                  <img v-if="productForm.imageUrl" :src="productForm.imageUrl" class="avatar">
                  <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
                </el-upload>
                <div class="el-upload__tip">支持JPG/PNG格式，建议尺寸800x800px</div>
              </el-form-item>
            </el-col>
          </el-row>
        </el-card>

        <el-card shadow="never" class="form-card mt-20">
          <div slot="header" class="card-title">
            <el-icon class="el-icon-notebook-2" /> 商品详情
          </div>
          <el-form-item label="商品描述" prop="description">
            <el-input
              v-model="productForm.description"
              type="textarea"
              placeholder="请输入商品详细描述"
              :rows="6"
              maxlength="2000"
              show-word-limit
            />
          </el-form-item>
          <el-form-item label="规格参数" prop="specification">
            <el-input
              v-model="productForm.specification"
              type="textarea"
              placeholder="请输入规格参数(选填)"
              :rows="4"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>
        </el-card>

        <div class="form-actions">
          <el-button @click="$router.go(-1)">取消</el-button>
          <el-button type="primary" @click="submitForm">保存商品</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { 
  getCategoryTree, 
  getProductDetail, 
  createProduct, 
  updateProduct 
} from '@/api/product'

// 路由和导航
const route = useRoute()
const router = useRouter()
const isEdit = ref(!!route.params.id)
const productFormRef = ref(null)

// 商品表单数据
const productForm = reactive({
  id: '',
  productCode: '',
  productName: '',
  categoryId: [], // 级联选择的分类ID
  categoryName: '',
  price: '',
  originalPrice: '',
  stock: '',
  unit: '',
  status: 1, // 默认上架
  imageUrl: '',
  description: '',
  specification: ''
})

// 表单验证规则
const formRules = reactive({
  productCode: [
    { required: true, message: '请输入商品编码', trigger: 'blur' }
  ],
  productName: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { min: 2, max: 100, message: '商品名称长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择末级分类', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入销售单价', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        const num = parseFloat(value)
        if (isNaN(num) || num <= 0) {
          callback(new Error('单价必须大于0'))
        } else {
          callback()
        }
      }, 
      trigger: 'blur' 
    }
  ],
  unit: [
    { required: true, message: '请输入计量单位', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存数量', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        const num = parseInt(value)
        if (isNaN(num) || num < 0) {
          callback(new Error('库存不能小于0'))
        } else {
          callback()
        }
      }, 
      trigger: 'blur' 
    }
  ]
})

// 分类级联配置
const categoryOptions = ref([])
const cascaderProps = {
  label: 'categoryName',
  value: 'id',
  checkStrictly: false,
  emitPath: true,
  leaf: (node) => node.level === 2 // 只允许选择末级分类（二级分类）
}

// 获取分类树形数据
const fetchCategoryTree = async () => {
  try {
    const res = await getCategoryTree()
    categoryOptions.value = res.data
  } catch (error) {
    ElMessage.error('获取分类数据失败：' + error.message)
  }
}

// 获取商品详情（编辑模式）
const fetchProductDetail = async () => {
  try {
    const res = await getProductDetail(route.params.id)
    const product = res.data
    productForm.id = product.id
    productForm.productCode = product.productCode
    productForm.productName = product.productName
    productForm.price = product.price ? product.price.toString() : ''
    productForm.originalPrice = product.originalPrice ? product.originalPrice.toString() : ''
    productForm.stock = product.stock ? product.stock.toString() : ''
    productForm.unit = product.unit
    productForm.status = product.status
    productForm.imageUrl = product.imageUrl
    productForm.description = product.description
    productForm.specification = product.specification
    
    // 设置分类（转换为级联格式）
    if (product.categoryId) {
      // 查询分类层级关系（实际项目中应后端提供完整路径）
      productForm.categoryId = [product.categoryId] // 简化处理，实际应包含父分类ID
    }
  } catch (error) {
    ElMessage.error('获取商品详情失败：' + error.message)
    router.push('/products/list')
  }
}

// 处理分类选择
const handleCategoryChange = (value) => {
  if (value && value.length) {
    // 获取选中节点的名称
    const findNodeName = (nodes, id) => {
      for (const node of nodes) {
        if (node.id === id) return node.categoryName
        if (node.children && node.children.length) {
          const name = findNodeName(node.children, id)
          if (name) return name
        }
      }
      return ''
    }
    
    const leafId = value[value.length - 1]
    productForm.categoryName = findNodeName(categoryOptions.value, leafId)
  }
}

// 图片上传处理
const handleImageUploadSuccess = (response) => {
  if (response.code === 200) {
    productForm.imageUrl = response.data.url
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error('图片上传失败：' + response.message)
  }
}

const beforeImageUpload = (file) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('上传图片只能是 JPG/PNG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('上传图片大小不能超过 2MB!')
  }
  return isJPG && isLt2M
}

// 提交表单
const submitForm = async () => {
  if (!productFormRef.value) return
  
  // 表单验证
  await productFormRef.value.validate()
  
  // 准备提交数据
  const submitData = {
    productName: productForm.productName,
    productCode: productForm.productCode,
    categoryId: productForm.categoryId[productForm.categoryId.length - 1], // 取末级分类ID
    price: parseFloat(productForm.price) || 0,
    originalPrice: parseFloat(productForm.originalPrice) || 0,
    stock: parseInt(productForm.stock) || 0,
    unit: productForm.unit,
    status: productForm.status,
    imageUrl: productForm.imageUrl,
    description: productForm.description,
    specification: productForm.specification
  }
  
  try {
    if (isEdit.value) {
      submitData.id = productForm.id
      await updateProduct(submitData)
      ElMessage.success('商品更新成功！')
    } else {
      await createProduct(submitData)
      ElMessage.success('商品创建成功！')
    }
    router.push('/products/list')
  } catch (error) {
    ElMessage.error('保存失败：' + (error.message || '操作失败'))
  }
}

// 初始化
onMounted(async () => {
  await fetchCategoryTree()
  if (isEdit.value) {
    await fetchProductDetail()
  }
})
</script>

<style scoped lang="scss">
.product-form-container {
  padding: 20px;
}

.form-card {
  margin-bottom: 20px;
  .card-title {
    font-size: 16px;
    font-weight: 500;
    color: #1f2937;
  }
}

.form-actions {
  margin-top: 30px;
  text-align: right;
}

.avatar-uploader .avatar {
  width: 120px;
  height: 120px;
  display: block;
  border-radius: 4px;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  line-height: 120px;
  text-align: center;
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  transition: border-color 0.3s;
}

.avatar-uploader-icon:hover {
  border-color: #409eff;
}
</style>