<template>
  <el-card>
    <template #header>
      <h3>开手机卡</h3>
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
      <el-form-item label="手机号码" prop="phoneNumber">
        <el-select 
          v-model="form.phoneNumber" 
          placeholder="请选择手机号码" 
          filterable
          style="width: 100%"
        >
          <el-option
            v-for="item in numberList"
            :key="item.id"
            :label="item.phoneNumber"
            :value="item.phoneNumber"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="选择套餐" prop="packageId">
        <PackageSelector v-model="form.packageId" type="手机套餐" />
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
      <h3>已开通号码</h3>
    </template>
    <el-table :data="cardList" style="width: 100%" v-loading="listLoading">
      <el-table-column prop="realName" label="姓名" />
      <el-table-column prop="idCard" label="身份证号" />
      <el-table-column prop="phoneNumber" label="手机号码" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="createTime" label="开通时间" />
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { phoneCardApi, poolApi } from '../api'
import PackageSelector from '../components/PackageSelector.vue'

const formRef = ref(null)
const loading = ref(false)
const listLoading = ref(false)
const cardList = ref([])
const numberList = ref([])

const form = reactive({
  phoneNumber: '',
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

const validatePhone = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请选择手机号码'))
  } else {
    callback()
  }
}

const rules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  idCard: [
    { required: true, validator: validateIdCard, trigger: 'blur' }
  ],
  phoneNumber: [
    { validator: validatePhone, trigger: 'blur' }
  ],
  packageId: [
    { required: true, message: '请选择套餐', trigger: 'change' }
  ]
}

const fetchCards = async () => {
  listLoading.value = true
  try {
    const res = await phoneCardApi.getList()
    if (res.code === 200) {
      cardList.value = res.data
    }
  } catch (error) {
    console.error('获取列表失败', error)
    ElMessage.error('获取列表失败')
  } finally {
    listLoading.value = false
  }
}

const fetchNumbers = async () => {
  try {
    const res = await poolApi.getAvailable()
    if (res.code === 200) {
      numberList.value = res.data
    }
  } catch (error) {
    console.error('获取号码池失败', error)
  }
}

const handleSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        console.log('Submitting form:', form)
        const res = await phoneCardApi.openCard(form)
        console.log('Response:', res)
        if (res.code === 200) {
          ElMessage.success('手机号已成功开通')
          form.phoneNumber = ''
          form.packageId = null
          form.realName = ''
          form.idCard = ''
          fetchCards()
          fetchNumbers()
        } else {
          ElMessage.error(res.message || res.msg || '提交失败')
        }
      } catch (error) {
        console.error('Submit error:', error)
        if (!error.isHandled) {
          const errorMsg = error.response?.data?.message || error.message || '提交失败'
          ElMessage.error(errorMsg)
        }
      } finally {
        loading.value = false
      }
    }
  })
}

onMounted(() => {
  fetchCards()
  fetchNumbers()
})
</script>

<style scoped>
.mt-20 {
  margin-top: 20px;
}
</style>
