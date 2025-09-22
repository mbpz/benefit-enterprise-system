<template>
  <div class="project-form-container">
    <el-card>
      <div class="card-header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item><a href="#/projects/list">福利项目管理</a></el-breadcrumb-item>
          <el-breadcrumb-item>{{ isEdit ? '编辑项目' : '新增项目' }}</el-breadcrumb-item>
        </el-breadcrumb>
        <el-divider />
      </div>

      <el-form 
        ref="projectFormRef" 
        :model="projectForm" 
        :rules="formRules" 
        label-width="120px"
        class="project-form"
      >
        <el-card shadow="never" class="form-card">
          <div slot="header" class="card-title">
            <el-icon class="el-icon-document" /> 项目基本信息
          </div>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="项目名称" prop="projectName">
                <el-input 
                  v-model="projectForm.projectName" 
                  placeholder="请输入项目名称" 
                  maxlength="50" 
                  show-word-limit
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="项目编码" prop="projectCode" v-if="isEdit">
                <el-input v-model="projectForm.projectCode" disabled />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="开始时间" prop="startTime">
                <el-date-picker
                  v-model="projectForm.startTime"
                  type="datetime"
                  placeholder="选择开始时间"
                  :disabled-date="disabledPastDate"
                  value-format="YYYY-MM-DD HH:mm:ss"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="结束时间" prop="endTime">
                <el-date-picker
                  v-model="projectForm.endTime"
                  type="datetime"
                  placeholder="选择结束时间"
                  :disabled-date="disabledDate"
                  :default-time="defaultEndTime"
                  value-format="YYYY-MM-DD HH:mm:ss"
                />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="项目描述" prop="description">
                <el-input
                  v-model="projectForm.description"
                  type="textarea"
                  placeholder="请输入项目描述信息"
                  rows="4"
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>
            </el-col>
          </el-row>
        </el-card>

        <el-card shadow="never" class="form-card mt-20">
          <div slot="header" class="card-title">
            <el-icon class="el-icon-sitemap" /> 项目商品分类配置
          </div>
          <el-alert 
            title="提示" 
            type="info" 
            :closable="false" 
            class="mb-10"
          >
            选择该项目包含的商品分类，末级分类可关联具体商品
          </el-alert>
          
          <el-tree
            ref="categoryTreeRef"
            :data="categoryTree"
            show-checkbox
            node-key="id"
            :props="treeProps"
            :default-checked-keys="checkedCategoryIds"
            @check="handleCategoryCheck"
            class="category-tree"
          />
        </el-card>

        <div class="form-actions">
          <el-button @click="$router.go(-1)">取消</el-button>
          <el-button type="primary" @click="submitForm">保存项目</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getCategoryTree, 
  getProjectDetail, 
  createProject, 
  updateProject 
} from '@/api/project'

// 路由和导航
const route = useRoute()
const router = useRouter()
const isEdit = ref(!!route.params.id)

// 表单引用和数据
const projectFormRef = ref(null)
const projectForm = reactive({
  id: '',
  projectName: '',
  projectCode: '',
  startTime: '',
  endTime: '',
  description: '',
  categoryIds: [] // 选中的分类ID
})

// 表单验证规则
const formRules = reactive({
  projectName: [
    { required: true, message: '请输入项目名称', trigger: 'blur' },
    { min: 2, max: 50, message: '项目名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ]
})

// 分类树形数据
const categoryTree = ref([])
const treeProps = {
  label: 'categoryName',
  children: 'children',
  disabled: 'disabled'
}
const checkedCategoryIds = ref([])

// 获取分类树形结构
const fetchCategoryTree = async () => {
  try {
    const res = await getCategoryTree()
    categoryTree.value = res.data
  } catch (error) {
    ElMessage.error('获取分类数据失败：' + error.message)
  }
}

// 获取项目详情（编辑模式）
const fetchProjectDetail = async () => {
  try {
    const res = await getProjectDetail(route.params.id)
    const project = res.data
    projectForm.id = project.id
    projectForm.projectName = project.projectName
    projectForm.projectCode = project.projectCode
    projectForm.startTime = project.startTime
    projectForm.endTime = project.endTime
    projectForm.description = project.description
    
    // 设置已选中的分类
    if (project.categoryIds && project.categoryIds.length) {
      checkedCategoryIds.value = project.categoryIds
      projectForm.categoryIds = [...project.categoryIds]
    }
  } catch (error) {
    ElMessage.error('获取项目详情失败：' + error.message)
    router.push('/projects/list')
  }
}

// 提交表单
const submitForm = async () => {
  if (!projectFormRef.value) return
  
  // 表单验证
  await projectFormRef.value.validate()
  
  // 准备提交数据
  const submitData = {
    projectName: projectForm.projectName,
    startTime: projectForm.startTime,
    endTime: projectForm.endTime,
    description: projectForm.description,
    categoryIds: projectForm.categoryIds
  }
  
  try {
    if (isEdit.value) {
      submitData.id = projectForm.id
      await updateProject(submitData)
      ElMessage.success('项目更新成功！')
    } else {
      await createProject(submitData)
      ElMessage.success('项目创建成功！')
    }
    router.push('/projects/list')
  } catch (error) {
    ElMessage.error('保存失败：' + (error.message || '操作失败'))
  }
}

// 处理分类选择
const handleCategoryCheck = (checkedNodes) => {
  // 提取所有选中的分类ID（只包含末级分类）
  const getCheckedIds = (nodes) => {
    let ids = []
    nodes.forEach(node => {
      if (node.checked && !node.children) {
        ids.push(node.id)
      }
      if (node.children && node.children.length) {
        ids = [...ids, ...getCheckedIds(node.children)]
      }
    })
    return ids
  }
  
  projectForm.categoryIds = getCheckedIds(checkedNodes)
}

// 日期禁用规则
const disabledPastDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7 // 禁止选择昨天及之前的日期
}

const disabledDate = (time) => {
  if (!projectForm.startTime) {
    return time.getTime() < Date.now() - 8.64e7
  }
  return time.getTime() < new Date(projectForm.startTime).getTime()
}

// 默认结束时间（23:59:59）
const defaultEndTime = ref('23:59:59')

// 页面加载时初始化
onMounted(async () => {
  await fetchCategoryTree()
  if (isEdit.value) {
    await fetchProjectDetail()
  } else {
    // 默认开始时间为今天
    const now = new Date()
    projectForm.startTime = new Date(now.setHours(9, 0, 0, 0)).toISOString().slice(0, 16)
    // 默认结束时间为7天后
    const endDate = new Date(now.setDate(now.getDate() + 7))
    projectForm.endTime = endDate.toISOString().slice(0, 16)
  }
})
</script>

<style scoped lang="scss">
.project-form-container {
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

.category-tree {
  max-height: 400px;
  overflow-y: auto;
  border: 1px solid #e5e7eb;
  border-radius: 4px;
  padding: 10px;
}
</style>