<template>
  <el-select
    v-model="selectedPackageId"
    placeholder="请选择套餐"
    style="width: 100%"
    @change="handleChange"
  >
    <el-option
      v-for="pkg in packages"
      :key="pkg.id"
      :label="`${pkg.name} - ¥${pkg.price}/月`"
      :value="pkg.id"
    >
      <div>
        <div>{{ pkg.name }} - ¥{{ pkg.price }}/月</div>
        <div style="font-size: 12px; color: #909399;">{{ pkg.description }}</div>
      </div>
    </el-option>
  </el-select>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { packageApi } from '../api'

const props = defineProps({
  modelValue: {
    type: Number,
    default: null
  },
  type: {
    type: String,
    default: '手机套餐'
  }
})

const emit = defineEmits(['update:modelValue'])

const packages = ref([])
const selectedPackageId = ref(props.modelValue)

watch(() => props.modelValue, (val) => {
  selectedPackageId.value = val
})

watch(selectedPackageId, (val) => {
  emit('update:modelValue', val)
})

const handleChange = (value) => {
  emit('update:modelValue', value)
}

onMounted(async () => {
  try {
    const res = await packageApi.getList(props.type)
    if (res.code === 200) {
      packages.value = res.data
    }
  } catch (error) {
    console.error('获取套餐列表失败', error)
  }
})
</script>
