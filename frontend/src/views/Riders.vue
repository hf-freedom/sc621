<template>
  <div>
    <h2 style="margin-bottom: 20px;">骑手管理</h2>
    <el-button type="primary" @click="loadRiders" style="margin-bottom: 20px;">刷新数据</el-button>
    <el-table :data="riders" border stripe>
      <el-table-column prop="id" label="骑手ID" width="100" />
      <el-table-column prop="name" label="骑手姓名" width="120" />
      <el-table-column prop="phone" label="联系电话" width="130" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ONLINE' ? 'success' : row.status === 'BUSY' ? 'warning' : 'info'">
            {{ row.status === 'ONLINE' ? '在线' : row.status === 'BUSY' ? '忙碌' : '离线' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="currentLoad" label="当前负载" width="100">
        <template #default="{ row }">
          {{ row.currentLoad }} / {{ row.maxLoad }}
        </template>
      </el-table-column>
      <el-table-column prop="rating" label="评分" width="100">
        <template #default="{ row }">
          <el-rate v-model="row.rating" disabled show-score text-color="#ff9900" />
        </template>
      </el-table-column>
      <el-table-column prop="onTimeRate" label="准时率" width="120">
        <template #default="{ row }">
          <el-progress :percentage="row.onTimeRate" :stroke-width="12" />
        </template>
      </el-table-column>
      <el-table-column prop="totalOrders" label="完成订单数" width="120" />
    </el-table>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { riderApi } from '../api'

export default {
  name: 'Riders',
  setup() {
    const riders = ref([])

    const loadRiders = async () => {
      try {
        const res = await riderApi.getAll()
        riders.value = res.data.data || []
      } catch (error) {
        ElMessage.error('加载骑手数据失败')
      }
    }

    onMounted(() => {
      loadRiders()
    })

    return {
      riders,
      loadRiders
    }
  }
}
</script>
