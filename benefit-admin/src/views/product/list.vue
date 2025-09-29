<template>
  <div class="product-list-container">
    <el-card>
      <!-- 搜索区域（新增项目筛选） -->
      <div class="card-header">
        <el-row :gutter="24">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="searchForm.name" placeholder="请输入商品名称" clearable />
            </el-form-item>
            <el-form-item label="商品编码" prop="code">
              <el-input v-model="searchForm.code" placeholder="请输入商品编码" clearable />
            </el-form-item>
            <el-form-item label="分类" prop="categoryId">
              <el-cascader
                v-model="searchForm.categoryId"
                :options="categoryOptions"
                placeholder="选择分类"
                :props="{ checkStrictly: true, label: 'categoryName', value: 'id' }"
                clearable
              />
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
                <el-option label="全部" value="" />
                <el-option label="上架" value="1" />
                <el-option label="下架" value="0" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="fetchProducts">查询</el-button>
              <el-button @click="resetSearch">重置</el-button>
            </el-form-item>
          </el-form>
        </el-row>
        <el-divider />
        <el-row :gutter="24">
          <el-col :span="24" class="text-right">
            <el-button type="primary" icon="el-icon-plus" @click="$router.push('/products/add')">
              新增商品
            </el-button>
            <el-button type="success" icon="el-icon-upload2" @click="handleImport">
              批量导入
            </el-button>
            <el-button type="warning" icon="el-icon-download" @click="handleExport">
              导出数据
            </el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 商品表格（新增关联项目列） -->
      <el-table 
        v-loading="loading" 
        :data="productList" 
        border 
        stripe 
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="productCode" label="商品编码" width="120" />
        <el-table-column label="商品图片" width="100">
          <template #default="scope">
            <el-image 
              :src="scope.row.imageUrl || 'https://via.placeholder.com/80x80'" 
              :preview-src-list="[scope.row.imageUrl]"
              :preview-teleported="true"
              fit="cover"
              style="width: 60px; height: 60px; border-radius: 4px"
            />
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="商品名称" min-width="180">
          <template #default="scope">
            <div class="product-name">
              <span>{{ scope.row.productName }}</span>
              <el-tag v-if="scope.row.categoryName" size="small" class="ml-2">
                {{ scope.row.categoryName }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="单价(元)" width="100">
          <template #default="scope">
            ¥{{ scope.row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag 
              :type="scope.row.status === 1 ? 'success' : 'info'"
              @click="toggleStatus(scope.row)"
              style="cursor: pointer"
            >
              {{ scope.row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="关联项目" width="150">
          <template #default="scope">
            <el-popover trigger="hover" placement="top">
              <template #reference>
                <el-link type="primary" v-if="scope.row.projectCount > 0" :underline="false">
                  已关联({{ scope.row.projectCount }})
                </el-link>
                <el-link type="info" v-else :underline="false">
                  未关联
                </el-link>
              </template>
              <div v-for="project in scope.row.relatedProjects" :key="project.id" class="project-item">
                <el-tag size="mini">{{ project.projectName }}</el-tag>
                <el-tag size="mini" type="success" v-if="project.status === 1">进行中</el-tag>
                <el-tag size="mini" type="danger" v-else-if="project.status === 0">未上线</el-tag>
                <el-tag size="mini" type="info" v-else>已结束</el-tag>
              </div>
            </el-popover>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="scope">
            <el-button 
              type="text" 
              icon="el-icon-edit" 
              @click="$router.push(`/products/edit/${scope.row.id}`)"
            >
              编辑
            </el-button>
            <el-button 
              type="text" 
              icon="el-icon-link" 
              @click="showLinkProjectsDialog(scope.row)"
            >
              关联项目
            </el-button>
            <el-button 
              type="text" 
              icon="el-icon-delete" 
              @click="handleDelete(scope.row)"
              status="danger"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          :current-page="pagination.currentPage"
          :page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 关联项目对话框 -->
    <el-dialog 
      v-model="linkProjectsVisible" 
      title="关联福利项目"
      :width="600"
    >
      <el-form :model="linkForm" label-width="120px">
        <el-form-item label="商品信息">
          <p><strong>{{ currentProduct.productName }}</strong></p>
          <p>单价：<span style="color: #f53f3f;">¥{{ currentProduct.price.toFixed(2) }}</span></p>
        </el-form-item>
        <el-form-item label="关联项目">
          <el-transfer
            v-model="linkForm.selectedProjectIds"
            :data="allProjects"
            :titles="['可选项目', '已关联项目']"
            filterable
            filter-placeholder="搜索项目..."
            :filter-method="filterProjects"
          />
        </el-form-item>
        <el-form-item label="限购数量">
          <el-input-number 
            v-model="linkForm.quotaPerUser" 
            :min="1" 
            :max="999" 
            controls-position="right"
            placeholder="每个用户限购数量"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="linkProjectsVisible = false">取消</el-button>
        <el-button type="primary" @click="submitLinkProjects">保存关联</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import { 
  getProductList, 
  updateProductStatus, 
  deleteProduct, 
  batchUpdateProductStatus,
  getProjectsForProduct,
  linkProductToProjects
} from '@/api/product'

// 表格数据
const productList = ref([])
const loading = ref(false)
const multipleSelection = ref([])

// 搜索表单
const searchForm = reactive({
  name: '',
  code: '',
  categoryId: [],
  status: ''
})

// 分页配置
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 分类选项（用于搜索）
const categoryOptions = ref([])

// 关联项目对话框
const linkProjectsVisible = ref(false)
const currentProduct = ref({})
const linkForm = reactive({
  selectedProjectIds: [],
  quotaPerUser: 1
})
const allProjects = ref([])

// 获取商品列表
const fetchProducts = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.currentPage,
      size: pagination.pageSize,
      productName: searchForm.name,
      productCode: searchForm.code,
      categoryId: searchForm.categoryId.length ? searchForm.categoryId[1] || searchForm.categoryId[0] : '',
      status: searchForm.status
    }
    const res = await getProductList(params)
    productList.value = res.data.products
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('获取商品列表失败：' + (error.message || '网络错误'))
  } finally {
    loading.value = false
  }
}

// 获取分类树形数据
const fetchCategoryTree = async () => {
  // 实际实现...
}

// 切换商品状态
const toggleStatus = async (product) => {
  const newStatus = product.status === 1 ? 0 : 1
  try {
    await updateProductStatus(product.id, newStatus)
    product.status = newStatus
    ElMessage.success(`${newStatus === 1 ? '上架' : '下架'}成功！`)
  } catch (error) {
    ElMessage.error(`${newStatus === 1 ? '上架' : '下架'}失败：` + error.message)
  }
}

// 显示关联项目对话框
const showLinkProjectsDialog = async (product) => {
  currentProduct.value = product
  linkForm.quotaPerUser = 1
  
  // 获取所有项目
  try {
    const res = await getProjectsForProduct(product.id)
    allProjects.value = res.data.allProjects
    linkForm.selectedProjectIds = res.data.currentLinked.map(p => p.id)
    linkProjectsVisible.value = true
  } catch (error) {
    ElMessage.error('加载项目列表失败：' + error.message)
  }
}

// 过滤项目
const filterProjects = (query, item) => {
  return item.label.toLowerCase().includes(query.toLowerCase())
}

// 提交关联
const submitLinkProjects = async () => {
  try {
    await linkProductToProjects(currentProduct.value.id, {
      projectIds: linkForm.selectedProjectIds,
      quotaPerUser: linkForm.quotaPerUser
    })
    ElMessage.success('商品关联项目成功！')
    linkProjectsVisible.value = false
    fetchProducts() // 刷新列表
  } catch (error) {
    ElMessage.error('关联失败：' + error.message)
  }
}

// 处理表格选择变化
const handleSelectionChange = (selection) => {
  multipleSelection.value = selection
}

// 处理分页大小变化
const handleSizeChange = (val) => {
  pagination.pageSize = val
  pagination.currentPage = 1
  fetchProducts()
}

// 处理当前页变化
const handleCurrentChange = (val) => {
  pagination.currentPage = val
  fetchProducts()
}

// 重置搜索
const resetSearch = () => {
  searchForm.name = ''
  searchForm.code = ''
  searchForm.categoryId = []
  searchForm.status = ''
  pagination.currentPage = 1
  fetchProducts()
}

// 批量导入
const handleImport = () => {
  ElMessage.info('批量导入功能开发中...')
}

// 导出数据
const handleExport = () => {
  ElMessage.info('导出数据功能开发中...')
}

// 删除商品
const handleDelete = async (product) => {
  try {
    await ElMessageBox.confirm('确定要删除这个商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteProduct(product.id)
    ElMessage.success('删除成功！')
    fetchProducts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败：' + error.message)
    }
  }
}

onMounted(async () => {
  await fetchCategoryTree()
  await fetchProducts()
})
</script>

<style scoped lang="scss">
.product-list-container {
  padding: 20px;
  .card-header {
    display: flex;
    flex-direction: column;
  }
}

.search-form {
  margin-bottom: 15px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.product-name {
  display: flex;
  align-items: center;
}

.project-item {
  margin-bottom: 5px;
}
</style>