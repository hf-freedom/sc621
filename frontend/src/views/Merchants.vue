<template>
  <div>
    <h2 style="margin-bottom: 20px;">商家管理</h2>
    <el-button type="primary" @click="loadMerchants" style="margin-bottom: 20px;">刷新数据</el-button>
    <el-table :data="merchants" border stripe>
      <el-table-column prop="id" label="商家ID" width="100" />
      <el-table-column prop="name" label="商家名称" min-width="200" />
      <el-table-column prop="avgPrepareTime" label="平均备餐时间(分钟)" width="150" />
      <el-table-column prop="totalOrders" label="总订单数" width="120" />
      <el-table-column prop="onTimePrepared" label="准时备餐数" width="130" />
      <el-table-column prop="onTimeRate" label="准时率" width="150">
        <template #default="{ row }">
          <el-progress :percentage="row.onTimeRate" :stroke-width="12" />
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { merchantApi } from '../api'

export default {
  name: 'Merchants',
  setup() {
    const merchants = ref([])

    const loadMerchants = async () => {
      try {
        const res = await merchantApi.getAll()
        merchants.value = res.data.data || []
      } catch (error) {
        ElMessage.error('加载商家数据失败')
      }
    }

    onMounted(() => {
      loadMerchants()
    })

    return {
      merchants,
      loadMerchants
    }
  }
}
</script>
