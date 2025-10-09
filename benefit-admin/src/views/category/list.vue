<template>
  <div class="category-list-container">
    <el-card>
      <div class="card-header">
        <el-alert 
          title="分类规则" 
          type="info" 
          :closable="false" 
          class="mb-20"
        >
          <p>1. 支持二级分类结构，一级分类下可创建二级分类</p>
          <p>2. 只有二级分类可关联商品，一级分类不可直接关联商品</p>
          <p>3. 已有子分类或关联商品的分类不可删除</p>
          <p>4. 排序序号越小越靠前</p>
        </el-alert>
        <el-divider />
        <el-row :gutter="24">
          <el-col :span="24" class="text-right">
            <el-button type="primary" icon="el-icon-plus" @click="showAddDialog">
              新增分类
            </el-button>
            <el-button type="warning" icon="el-icon-refresh" @click="fetchCategoryTree">
              刷新
            </el-button>
            <el-button type="danger" icon="el-icon-delete" @click="handleBatchDelete" :disabled="!multipleSelection.length">
              批量删除
            </el-button>
          </el-col>
        </el-row>
      </div>

      <div class="category-content">
        <div class="category-tree">
          <el-tree
            ref="categoryTreeRef"
            :data="categoryTree"
            :props="treeProps"
            node-key="id"
            default-expand-all
            @node-click="handleNodeClick"
            class="custom-tree"
          >
            <template #default="{ node, data }">
              <div class="tree-node">
                <span>
                  <el-tag size="small" :type="node.level === 1 ? 'primary' : 'success'">
                    {{ node.level === 1 ? '一级' : '二级' }}
                  </el-tag>
                  {{ node.label }}
                </span>
                <span class="node-actions">
                  <el-button 
                    type="text" 
                    size="small" 
                    icon="el-icon-plus" 
                    @click.stop="showAddDialog(data.id)"
                    v-if="node.level < 2"
                  >
                    添加子分类
                  </el-button>
                  <el-button 
                    type="text" 
                    size="small" 
                    icon="el-icon-edit" 
                    @click.stop="showEditDialog(data)"
                  >
                    编辑
                  </el-button>
                  <el-button 
                    type="danger" 
                    size="small" 
                    icon="el-icon-delete" 
                    @click.stop="handleDelete(data)"
                    :disabled="isDeletable(data)"
                  >
                    删除
                  </el-button>
                </span>
              </div>
            </template>
          </el-tree>
        </div>

        <div class="category-products" v-if="currentCategory.id">
          <el-card shadow="never" class="products-card">
            <div slot="header" class="card-title">
              <el-icon class="el-icon-goods" /> 
              {{ currentCategory.categoryName }} - 关联商品
              <el-button 
                type="primary" 
                size="small" 
                icon="el-icon-link" 
                @click="showLinkProductsDialog"
                v-if="currentCategory.level === 2"
              >
                关联商品
              </el-button>
            </div>
            
            <el-table 
              v-loading="productsLoading" 
              :data="categoryProducts" 
              border 
              stripe 
              style="width: 100%"
            >
              <el-table-column prop="productCode" label="商品编码" width="120" />
              <el-table-column prop="productName" label="商品名称" min-width="180" />
              <el-table-column prop="price" label="单价(元)" width="100">
                <template #default="scope">
                  ¥{{ scope.row.price.toFixed(2) }}
                </template>
              </el-table-column>
              <el-table-column prop="stock" label="库存" width="80" />
              <el-table-column prop="status" label="状态" width="80">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
                    {{ scope.row.status === 1 ? '上架' : '下架' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80">
                <template #default="scope">
                  <el-button 
                    type="danger" 
                    size="small" 
                    icon="el-icon-unlink" 
                    @click="unlinkProduct(scope.row)"
                  >
                    解除关联
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            
            <div v-if="currentCategory.level === 1" class="level1-tip">
              <el-empty description="一级分类不可直接关联商品，请先创建二级分类" />
            </div>
            
            <div v-if="currentCategory.level === 2 && categoryProducts.length === 0 && !productsLoading" class="no-products">
              <el-empty description="暂无关联商品，点击'关联商品'添加" />
            </div>
          </el-card>
        </div>
      </div>
    </el-card>

    <!-- 添加/编辑分类对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="isEditDialog ? '编辑分类' : '新增分类'"
      :width="400"
    >
      <el-form 
        ref="categoryFormRef" 
        :model="categoryForm" 
        :rules="formRules" 
        label-width="100px"
      >
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="categoryForm.categoryName" placeholder="请输入分类名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="父分类" prop="parentId" v-if="!isEditDialog">
          <el-select 
            v-model="categoryForm.parentId" 
            placeholder="选择父分类"
            clearable
          >
            <el-option label="一级分类" value="0" />
            <el-option 
              v-for="category in topCategories" 
              :key="category.id" 
              :label="category.categoryName" 
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序序号" prop="sortOrder">
          <el-input-number 
            v-model.number="categoryForm.sortOrder" 
            :min="0" 
            :max="999" 
            controls-position="right"
            placeholder="数字越小越靠前"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCategoryForm">保存</el-button>
      </template>
    </el-dialog>

    <!-- 关联商品对话框 -->
    <el-dialog 
      v-model="linkProductsVisible" 
      :title="`关联商品 - ${currentCategory.categoryName || '未选择分类'}`"
      :width="700"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-input 
            v-model="productSearchText" 
            placeholder="搜索商品编码" 
            prefix-icon="el-icon-search"
            class="mb-20"
            @input="searchProductsByCode"
            clearable
          />
          <el-table 
            v-loading="linkLoading" 
            :data="availableProducts" 
            border 
            stripe 
            style="width: 100%"
            @selection-change="handleProductSelection"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column prop="productCode" label="商品编码" width="120" />
            <el-table-column prop="productName" label="商品名称" min-width="180" />
            <el-table-column prop="price" label="单价" width="100">
              <template #default="scope">
                ¥{{ scope.row.price.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
                  {{ scope.row.status === 1 ? '上架' : '下架' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="mt-10">
            <el-pagination
              :current-page="linkPagination.currentPage"
              :page-size="linkPagination.pageSize"
              :total="linkPagination.total"
              small
              background
              layout="prev, pager, next"
              @current-change="fetchAvailableProducts"
            />
          </div>
        </el-col>
        <el-col :span="12">
          <div class="selected-list">
            <h4>已选商品 ({{ selectedProducts.length }})</h4>
            <div v-if="selectedProducts.length === 0" class="empty-selected">
              <el-empty description="暂无已选商品" />
            </div>
            <div v-else>
              <div 
                v-for="item in selectedProducts" 
                :key="item.id" 
                class="selected-item"
              >
                <span>{{ item.productName }}</span>
                <el-button 
                  type="text" 
                  size="small" 
                  icon="el-icon-close" 
                  @click="removeSelected(item)"
                  style="color: #f53f3f;"
                />
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
      <template #footer>
        <el-button @click="linkProductsVisible = false">取消</el-button>
        <el-button type="primary" @click="submitLinkProducts">保存关联</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getCategoryTree, 
  createCategory, 
  updateCategory, 
  deleteCategory,
  getAvailableProducts,
  searchProducts,
  linkProductsToCategory
} from '@/api/category'

// 分类树形数据
const categoryTree = ref([])
const currentCategory = ref({})
const productsLoading = ref(false)
const categoryProducts = ref([])

// 对话框控制
const dialogVisible = ref(false)
const isEditDialog = ref(false)
const linkProductsVisible = ref(false)

// 分类表单
const categoryForm = reactive({
  id: '',
  categoryName: '',
  parentId: '0',
  sortOrder: 0
})

// 关联商品
const availableProducts = ref([])
const selectedProducts = ref([])
const productSearchText = ref('')
const linkLoading = ref(false)
const linkPagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 树形组件属性
const treeProps = {
  label: 'categoryName',
  children: 'children',
  disabled: 'disabled'
}

// 表单验证规则
const formRules = {
  categoryName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 2, max: 50, message: '分类名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  parentId: [
    { required: true, message: '请选择父分类', trigger: 'change' }
  ],
  sortOrder: [
    { required: true, message: '请输入排序序号', trigger: 'blur' },
    { type: 'number', min: 0, max: 999, message: '排序序号必须在 0 到 999 之间', trigger: 'blur' }
  ]
}

// 一级分类列表
const topCategories = ref([])

// 获取分类树
const fetchCategoryTree = async () => {
  try {
    const res = await getCategoryTree()
    categoryTree.value = res.data || []
    // 更新一级分类列表
    topCategories.value = categoryTree.value.filter(category => category.parentId === 0)
  } catch (error) {
    ElMessage.error('获取分类树失败：' + error.message)
  }
}

// 节点点击
const handleNodeClick = (data) => {
  currentCategory.value = data
  fetchCategoryProducts()
}

// 获取可用商品
const fetchAvailableProducts = async () => {
  try {
    const res = await getAvailableProducts({ categoryId: currentCategory.value.id })
    availableProducts.value = res.data || []
  } catch (error) {
    ElMessage.error('获取可用商品失败：' + error.message)
  }
}

// 搜索商品
const searchProductsByCode = async () => {
  if (!productSearchText.value.trim()) {
    // 如果搜索框为空，显示该分类下的所有商品
    fetchAvailableProducts()
    return
  }
  
  try {
    linkLoading.value = true
    const res = await searchProducts({ productCode: productSearchText.value.trim() })
    availableProducts.value = res.data || []
  } catch (error) {
    ElMessage.error('搜索商品失败：' + error.message)
  } finally {
    linkLoading.value = false
  }
}

// 获取分类商品
const fetchCategoryProducts = async () => {
  if (!currentCategory.value.id) return
  
  productsLoading.value = true
  try {
    const res = await getAvailableProducts({ categoryId: currentCategory.value.id })
    categoryProducts.value = res.data || []
  } catch (error) {
    ElMessage.error('获取分类商品失败：' + error.message)
  } finally {
    productsLoading.value = false
  }
}

// 显示添加对话框
const showAddDialog = () => {
  isEditDialog.value = false
  categoryForm.id = ''
  categoryForm.categoryName = ''
  categoryForm.parentId = currentCategory.value.id || '0'
  categoryForm.sortOrder = 0
  dialogVisible.value = true
}

// 显示编辑对话框
const showEditDialog = (category) => {
  isEditDialog.value = true
  categoryForm.id = category.id
  categoryForm.categoryName = category.categoryName
  categoryForm.parentId = category.parentId
  categoryForm.sortOrder = category.sortOrder
  dialogVisible.value = true
}

// 保存分类
const saveCategory = async () => {
  try {
    if (isEditDialog.value) {
      await updateCategory(categoryForm)
      ElMessage.success('分类更新成功！')
    } else {
      await createCategory(categoryForm)
      ElMessage.success('分类创建成功！')
    }
    dialogVisible.value = false
    fetchCategoryTree()
  } catch (error) {
    ElMessage.error('保存失败：' + error.message)
  }
}

// 提交分类表单
const submitCategoryForm = async () => {
  // 表单验证
  if (!categoryForm.categoryName.trim()) {
    ElMessage.error('请输入分类名称')
    return
  }
  
  if (!categoryForm.parentId) {
    ElMessage.error('请选择父分类')
    return
  }
  
  if (categoryForm.sortOrder < 0 || categoryForm.sortOrder > 999) {
    ElMessage.error('排序序号必须在 0 到 999 之间')
    return
  }
  
  await saveCategory()
}

// 判断分类是否可删除
const isDeletable = (category) => {
  // 有子分类的分类不可删除
  if (category.children && category.children.length > 0) {
    return true
  }
  // 有关联商品的分类不可删除
  if (category.productCount && category.productCount > 0) {
    return true
  }
  return false
}

// 删除分类
const handleDelete = async (category) => {
  try {
    await ElMessageBox.confirm('确定要删除这个分类吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteCategory(category.id)
    ElMessage.success('删除成功！')
    fetchCategoryTree()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败：' + error.message)
    }
  }
}

// 批量删除
const multipleSelection = ref([])
const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${multipleSelection.value.length} 个分类吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    for (const category of multipleSelection.value) {
      await deleteCategory(category.id)
    }
    
    ElMessage.success('批量删除成功！')
    fetchCategoryTree()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败：' + error.message)
    }
  }
}

// 关联商品
const showLinkProductsDialog = () => {
  if (!currentCategory.value.id) {
    ElMessage.warning('请先选择一个分类')
    return
  }
  linkProductsVisible.value = true
  fetchAvailableProducts()
}

// 选择商品
const handleProductSelection = (val) => {
  selectedProducts.value = val
}

// 移除已选
const removeSelected = (item) => {
  selectedProducts.value = selectedProducts.value.filter(p => p.id !== item.id)
}

// 保存关联
const submitLinkProducts = async () => {
  try {
    await linkProductsToCategory(currentCategory.value.id, selectedProducts.value.map(p => p.id))
    ElMessage.success('商品关联成功！')
    linkProductsVisible.value = false
    fetchCategoryProducts()
  } catch (error) {
    ElMessage.error('关联失败：' + error.message)
  }
}

// 初始化
onMounted(() => {
  fetchCategoryTree()
})
</script>

<style scoped lang="scss">
.category-list-container {
  padding: 20px;
  .card-header {
    display: flex;
    flex-direction: column;
  }
}

.category-content {
  display: flex;
  flex: 1;
  .category-tree {
    width: 100%;
    border-right: 1px solid #ebeef5;
    padding-right: 20px;
  }
  .category-products {
    flex: 1;
    padding-left: 20px;
  }
}

.custom-tree {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  overflow: auto;
  max-height: 600px;
}

.tree-node {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding-right: 8px;
}

.node-actions {
  button {
    margin-left: 10px;
  }
}

.selected-list {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 10px;
  height: 400px;
  overflow-y: auto;
  
  h4 {
    margin: 0 0 10px 0;
    color: #606266;
  }
  
  .selected-item {
    display: flex;
    justify-content: space-between;
    padding: 8px 0;
    border-bottom: 1px dashed #ebeef5;
    
    &:last-child {
      border-bottom: none;
    }
  }
}

.mt-10 {
  margin-top: 10px;
}

.mb-20 {
  margin-bottom: 20px;
}
</style>