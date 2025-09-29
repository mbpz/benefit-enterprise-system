<template>
  <div class="project-list-container">
    <el-card>
      <div class="card-header">
        <el-row :gutter="24">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="项目名称" prop="name">
              <el-input v-model="searchForm.name" placeholder="请输入项目名称" clearable />
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
                <el-option label="全部" value="" />
                <el-option label="未上线" value="0" />
                <el-option label="已上线" value="1" />
                <el-option label="已结束" value="2" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="fetchProjects">查询</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-row>
        <el-divider />
        <el-row :gutter="20">
          <el-col :span="8" class="text-right">
            <el-button type="primary" icon="el-icon-plus" @click="$router.push('/projects/add')">
              新增项目
            </el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 项目表格 -->
      <el-table 
        v-loading="loading" 
        :data="projectList" 
        border 
        stripe 
        style="width: 100%"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="projectName" label="项目名称" min-width="180" />
        <el-table-column label="时间范围" min-width="220">
          <template #default="scope">
            {{ formatDate(scope.row.startTime) }} ~ {{ formatDate(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag 
              :type="scope.row.status === 1 ? 'success' : scope.row.status === 0 ? 'warning' : 'info'"
            >
              {{ scope.row.status === 1 ? '已上线' : scope.row.status === 0 ? '未上线' : '已结束' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="participantCount" label="参与人数" width="100" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button 
              type="text" 
              icon="el-icon-edit" 
              @click="$router.push(`/projects/edit/${scope.row.id}`)"
              v-if="scope.row.status !== 1"
            >
              编辑
            </el-button>
            <el-button 
              type="text" 
              icon="el-icon-user" 
              @click="$router.push(`/projects/participants/${scope.row.id}`)"
            >
              参与员工
            </el-button>
            <el-button 
              type="text" 
              :type="scope.row.status === 1 ? 'danger' : 'success'"
              @click="toggleStatus(scope.row)"
            >
              <template v-if="scope.row.status === 1">
                <el-icon class="el-icon-switch-button-off" /> 下线
              </template>
              <template v-else-if="scope.row.status === 0">
                <el-icon class="el-icon-switch-button-on" /> 上线
              </template>
              <template v-else>
                <el-icon class="el-icon-switch-button-on" /> 重新上线
              </template>
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProjectList, updateProjectStatus } from '@/api/project'

// 搜索表单
const searchForm = reactive({
  name: '',
  status: ''
})

// 分页配置
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 项目列表数据
const projectList = ref([])
const loading = ref(false)

// 获取项目列表
const fetchProjects = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.currentPage,
      size: pagination.pageSize,
      projectName: searchForm.name,
      status: searchForm.status
    }
    const res = await getProjectList(params)
    projectList.value = res.data.projects
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('获取项目列表失败：' + error.message)
  } finally {
    loading.value = false
  }
}

// 切换项目状态（上线/下线）
const toggleStatus = async (project) => {
  const newStatus = project.status === 1 ? 0 : 1
  const actionText = newStatus === 1 ? '上线' : '下线'
  
  try {
    await updateProjectStatus(project.id, newStatus)
    project.status = newStatus
    ElMessage.success(`${actionText}成功！`)
  } catch (error) {
    ElMessage.error(`${actionText}失败：` + error.message)  
  }
}

// 重置搜索表单
const resetForm = () => {
  searchForm.name = ''
  searchForm.status = ''
  pagination.currentPage = 1
  fetchProjects()
}

// 分页事件处理
const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchProjects()
}

const handleCurrentChange = (page) => {
  pagination.currentPage = page
  fetchProjects()
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 页面加载时获取数据
onMounted(() => {
  fetchProjects()
})
</script>

<style scoped lang="scss">
.project-list-container {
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
</style>