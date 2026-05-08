<template>
  <el-card>
    <template #header>
      <h3>宽带办理</h3>
    </template>
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      style="max-width: 600px"
    >
      <el-form-item label="真实姓名" prop="realName">
        <el-input v-model="form.realName" placeholder="请输入真实姓名" />
      </el-form-item>
      <el-form-item label="身份证号" prop="idCard">
        <el-input v-model.trim="form.idCard" placeholder="请输入身份证号" />
      </el-form-item>
      <el-form-item label="安装地址" prop="address">
        <el-input
          v-model="form.address"
          type="textarea"
          :rows="3"
          placeholder="请输入详细的安装地址"
        />
      </el-form-item>
      <el-form-item label="选择套餐" prop="packageId">
        <PackageSelector v-model="form.packageId" type="宽带套餐" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="loading" @click="handleSubmit">
          提交
        </el-button>
      </el-form-item>
    </el-form>
  </el-card>

  <el-card class="mt-20">
    <template #header>
      <h3>我的宽带</h3>
    </template>
    <el-table :data="broadbandList" style="width: 100%" v-loading="listLoading">
      <el-table-column prop="id" label="宽带ID" width="100" />
      <el-table-column prop="realName" label="姓名" />
      <el-table-column prop="idCard" label="身份证号" />
      <el-table-column prop="address" label="安装地址" />
      <el-table-column prop="packageName" label="套餐" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="createTime" label="申请时间" />
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { broadbandApi } from '../api'
import PackageSelector from '../components/PackageSelector.vue'

const formRef = ref(null)
const loading = ref(false)
const listLoading = ref(false)
const broadbandList = ref([])

const form = reactive({
  address: '',
  packageId: null,
  realName: '',
  idCard: ''
})

const validateIdCard = (rule, value, callback) => {
  if (!value) {
    return callback(new Error('请输入身份证号'))
  }
  if (value.length !== 15 && value.length !== 18) {
    return callback(new Error('身份证号长度必须为15或18位'))
  }
  callback()
}

const rules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  idCard: [
    { required: true, validator: validateIdCard, trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入安装地址', trigger: 'blur' },
    { min: 10, message: '地址长度不能少于10个字符', trigger: 'blur' }
  ],
  packageId: [
    { required: true, message: '请选择套餐', trigger: 'change' }
  ]
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    loading.value = true
    const res = await broadbandApi.apply(form)
    if (res.code === 200) {
      ElMessage.success('宽带已成功开通')
      form.address = ''
      form.packageId = null
      form.realName = ''
      form.idCard = ''
      fetchBroadbands()
    } else {
      ElMessage.error(res.message || '提交失败')
    }
  } catch (error) {
    if (error?.response) {
      ElMessage.error(error.response.data?.message || '提交失败')
    } else if (error !== false) { // validate throws false on failure in some versions, or simple error
       // console.error(error) 
    }
  } finally {
    loading.value = false
  }
}

const fetchBroadbands = async () => {
  listLoading.value = true
  try {
    const res = await broadbandApi.getList()
    if (res.code === 200) {
      broadbandList.value = res.data
    }
  } catch (error) {
    console.error('获取列表失败', error)
  } finally {
    listLoading.value = false
  }
}

onMounted(() => {
  fetchBroadbands()
})
</script>

<style scoped>
.mt-20 {
  margin-top: 20px;
}
</style>
