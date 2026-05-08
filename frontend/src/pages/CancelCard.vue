<template>
  <el-card>
    <template #header>
      <h3>销手机卡</h3>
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
      <el-form-item label="选择手机号" prop="phoneCardId">
        <el-select 
          v-model="form.phoneCardId" 
          placeholder="请选择要注销的手机号"
          style="width: 100%"
          no-data-text="暂无可用手机号（请确保姓名和身份证号匹配）"
        >
          <el-option
            v-for="item in filteredCardList"
            :key="item.id"
            :label="item.phoneNumber"
            :value="item.id"
          />
        </el-select>
        <div style="font-size: 12px; color: #909399; margin-top: 5px;">
          提示：请输入真实姓名以验证身份，并选择要注销的手机号
        </div>
      </el-form-item>
      <el-form-item>
        <el-button type="danger" :loading="loading" @click="handleSubmit">
          提交
        </el-button>
      </el-form-item>
    </el-form>
  </el-card>

  <el-card class="mt-20">
    <template #header>
      <h3>我的手机卡</h3>
    </template>
    <el-table :data="cardList" style="width: 100%" v-loading="listLoading">
      <el-table-column prop="id" label="手机卡ID" width="100" />
      <el-table-column prop="realName" label="姓名" />
      <el-table-column prop="idCard" label="身份证号" />
      <el-table-column prop="phoneNumber" label="手机号码" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="createTime" label="开通时间" />
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { phoneCardApi } from '../api'

const formRef = ref(null)
const loading = ref(false)
const listLoading = ref(false)
const cardList = ref([])

const form = reactive({
  phoneCardId: null,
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
  phoneCardId: [
    { required: true, message: '请选择手机号', trigger: 'change' }
  ]
}

const filteredCardList = computed(() => {
  // Return all cards if no filter input
  if (!form.realName && !form.idCard) return cardList.value
  
  return cardList.value.filter(item => {
    const nameMatch = !form.realName || (item.realName && item.realName.includes(form.realName))
    const idMatch = !form.idCard || (item.idCard && item.idCard.includes(form.idCard))
    // Filter out cancelled cards
    const statusMatch = item.status !== '已注销'
    return nameMatch && idMatch && statusMatch
  })
})

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    loading.value = true
    const res = await phoneCardApi.cancelCard(form)
    if (res.code === 200) {
      ElMessage.success('手机号已成功注销')
      form.phoneCardId = null
      fetchCards()
    } else {
      ElMessage.error(res.message || '提交失败')
    }
  } catch (error) {
     if (error?.response) {
      ElMessage.error(error.response.data?.message || '提交失败')
    }
  } finally {
    loading.value = false
  }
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
  } finally {
    listLoading.value = false
  }
}

onMounted(() => {
  fetchCards()
})
</script>

<style scoped>
.mt-20 {
  margin-top: 20px;
}
</style>
