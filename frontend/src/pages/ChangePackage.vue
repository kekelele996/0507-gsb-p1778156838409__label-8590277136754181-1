<template>
  <el-card>
    <template #header>
      <h3>套餐变更</h3>
    </template>
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      style="max-width: 600px"
    >
      <el-form-item label="选择手机号" prop="phoneCardId">
        <el-select 
          v-model="form.phoneCardId" 
          placeholder="请选择要变更套餐的手机号"
          style="width: 100%"
          no-data-text="暂无可用手机号"
        >
          <el-option
            v-for="item in cardList"
            :key="item.id"
            :label="item.phoneNumber"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="选择新套餐" prop="packageId">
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
      <h3>我的手机卡</h3>
    </template>
    <el-table :data="cardList" style="width: 100%">
      <el-table-column prop="realName" label="姓名" />
      <el-table-column prop="idCard" label="身份证号" />
      <el-table-column prop="phoneNumber" label="手机号码" />
      <el-table-column prop="packageName" label="当前套餐" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="createTime" label="开通时间" />
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { phoneCardApi } from '../api'
import PackageSelector from '../components/PackageSelector.vue'

const formRef = ref(null)
const loading = ref(false)
const cardList = ref([])

const form = reactive({
  phoneCardId: null,
  packageId: null
})

const rules = {
  phoneCardId: [
    { required: true, message: '请选择手机号', trigger: 'change' }
  ],
  packageId: [
    { required: true, message: '请选择新套餐', trigger: 'change' }
  ]
}

const fetchCards = async () => {
  try {
    const res = await phoneCardApi.getList()
    if (res.code === 200) {
      // Filter out cancelled cards
      cardList.value = res.data.filter(card => card.status !== '已注销')
    }
  } catch (error) {
    console.error('获取手机卡列表失败', error)
  }
}

const handleSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await phoneCardApi.changePackage(form)
        if (res.code === 200) {
          ElMessage.success('套餐已成功变更')
          form.phoneCardId = null
          form.packageId = null
          fetchCards()
        } else {
          ElMessage.error(res.message || '提交失败')
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '提交失败')
      } finally {
        loading.value = false
      }
    }
  })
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
