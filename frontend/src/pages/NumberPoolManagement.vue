<template>
  <el-card>
    <template #header>
      <div class="header">
        <h3>号池管理</h3>
        <el-button type="primary" @click="handleAdd">新增号码</el-button>
      </div>
    </template>
    
    <div class="filter-container">
       <el-select v-model="filterStatus" placeholder="筛选状态" clearable @change="fetchList">
          <el-option label="可用" value="available" />
          <el-option label="已使用" value="used" />
       </el-select>
    </div>

    <el-table :data="tableData" v-loading="loading">
      <el-table-column prop="phoneNumber" label="手机号码" />
      <el-table-column prop="status" label="状态">
         <template #default="scope">
            <el-tag :type="scope.row.status === 'available' ? 'success' : 'info'">
               {{ scope.row.status === 'available' ? '可用' : '已使用' }}
            </el-tag>
         </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" />
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="新增号码">
      <el-form :model="form" label-width="80px">
        <el-form-item label="手机号码">
          <el-input v-model="form.phoneNumber" placeholder="请输入11位手机号码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { poolApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const filterStatus = ref('')

const form = reactive({
  phoneNumber: ''
})

const fetchList = async () => {
  loading.value = true
  try {
    const res = await poolApi.getList(filterStatus.value)
    if (res.code === 200) {
      tableData.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取列表失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  form.phoneNumber = ''
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该号码吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await poolApi.delete(row.id)
      ElMessage.success('删除成功')
      fetchList()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const submitForm = async () => {
  const phoneReg = /^1[3-9]\d{9}$/
  if (!phoneReg.test(form.phoneNumber)) {
    ElMessage.error('请输入正确的11位手机号码')
    return
  }
  
  try {
    await poolApi.add(form)
    ElMessage.success('添加成功')
    dialogVisible.value = false
    fetchList()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '添加失败')
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.filter-container {
    margin-bottom: 20px;
}
</style>
