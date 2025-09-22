<template>
  <div class="project-participants">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>参与员工管理</span>
          <el-button type="primary" @click="showAddDialog = true">添加员工</el-button>
        </div>
      </template>
      
      <el-table :data="participants" style="width: 100%">
        <el-table-column prop="employeeId" label="员工ID" />
        <el-table-column prop="employeeName" label="员工姓名" />
        <el-table-column prop="department" label="部门" />
        <el-table-column prop="phone" label="电话" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '已参与' : '未参与' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="scope">
            <el-button
              size="small"
              type="danger"
              @click="removeParticipant(scope.row)"
            >
              移除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加员工对话框 -->
    <el-dialog v-model="showAddDialog" title="添加参与员工" width="500px">
      <el-form :model="addForm" label-width="100px">
        <el-form-item label="员工ID">
          <el-input v-model="addForm.employeeId" placeholder="请输入员工ID" />
        </el-form-item>
        <el-form-item label="员工姓名">
          <el-input v-model="addForm.employeeName" placeholder="请输入员工姓名" />
        </el-form-item>
        <el-form-item label="部门">
          <el-input v-model="addForm.department" placeholder="请输入部门" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="addForm.phone" placeholder="请输入电话" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="addParticipant">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const projectId = route.params.projectId

const participants = ref([])
const showAddDialog = ref(false)

const addForm = reactive({
  employeeId: '',
  employeeName: '',
  department: '',
  phone: ''
})

onMounted(() => {
  loadParticipants()
})

const loadParticipants = () => {
  // 模拟数据
  participants.value = [
    {
      id: 1,
      employeeId: 'EMP001',
      employeeName: '张三',
      department: '技术部',
      phone: '13800138001',
      status: 1
    },
    {
      id: 2,
      employeeId: 'EMP002',
      employeeName: '李四',
      department: '产品部',
      phone: '13800138002',
      status: 1
    }
  ]
}

const addParticipant = () => {
  if (!addForm.employeeId || !addForm.employeeName) {
    ElMessage.warning('请填写必要信息')
    return
  }
  
  // 这里应该调用API添加员工
  participants.value.push({
    id: Date.now(),
    ...addForm,
    status: 1
  })
  
  ElMessage.success('添加成功')
  showAddDialog.value = false
  
  // 重置表单
  Object.keys(addForm).forEach(key => {
    addForm[key] = ''
  })
}

const removeParticipant = (participant) => {
  ElMessageBox.confirm('确定要移除该员工吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 这里应该调用API移除员工
    const index = participants.value.findIndex(p => p.id === participant.id)
    if (index > -1) {
      participants.value.splice(index, 1)
      ElMessage.success('移除成功')
    }
  })
}
</script>

<style scoped>
.project-participants {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
