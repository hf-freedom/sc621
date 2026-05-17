<template>
  <div>
    <h2 style="margin-bottom: 20px;">首页概览</h2>
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card>
          <div style="text-align: center;">
            <div style="font-size: 32px; color: #1e88e5; font-weight: bold;">{{ stats.totalOrders || 0 }}</div>
            <div style="color: #666; margin-top: 8px;">总订单数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center;">
            <div style="font-size: 32px; color: #4caf50; font-weight: bold;">{{ stats.abnormalOrders || 0 }}</div>
            <div style="color: #666; margin-top: 8px;">异常订单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center;">
            <div style="font-size: 32px; color: #ff9800; font-weight: bold;">{{ stats.delayedOrders || 0 }}</div>
            <div style="color: #666; margin-top: 8px;">延误订单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center;">
            <div style="font-size: 32px; color: #f44336; font-weight: bold;">{{ (stats.abnormalRate || 0).toFixed(1) }}%</div>
            <div style="color: #666; margin-top: 8px;">异常率</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>骑手状态</span>
          </template>
          <el-table :data="riders" border>
            <el-table-column prop="name" label="骑手姓名" />
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="row.status === 'ONLINE' ? 'success' : row.status === 'BUSY' ? 'warning' : 'info'">
                  {{ row.status === 'ONLINE' ? '在线' : row.status === 'BUSY' ? '忙碌' : '离线' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="currentLoad" label="当前负载" />
            <el-table-column prop="rating" label="评分" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最新订单</span>
          </template>
          <el-table :data="recentOrders" border max-height="300">
            <el-table-column prop="id" label="订单号" width="100" />
            <el-table-column prop="merchantName" label="商家" />
            <el-table-column prop="userName" label="用户" />
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { orderApi, riderApi, statisticsApi } from '../api'

export default {
  name: 'Home',
  setup() {
    const stats = ref({})
    const riders = ref([])
    const recentOrders = ref([])

    const loadData = async () => {
      try {
        const [statsRes, ridersRes, ordersRes] = await Promise.all([
          statisticsApi.get(),
          riderApi.getAll(),
          orderApi.getAll()
        ])
        stats.value = statsRes.data.data || {}
        riders.value = ridersRes.data.data || []
        recentOrders.value = (ordersRes.data.data || []).slice(0, 5)
      } catch (error) {
        console.error('加载数据失败:', error)
      }
    }

    const getStatusType = (status) => {
      const typeMap = {
        'PENDING': 'warning',
        'ASSIGNED': 'info',
        'ACCEPTED': 'primary',
        'MERCHANT_PREPARING': 'warning',
        'MERCHANT_DELAYED': 'danger',
        'PICKED_UP': 'success',
        'DELIVERED': 'success',
        'CANCELLED': 'info',
        'EXPIRED': 'danger',
        'ABNORMAL': 'danger'
      }
      return typeMap[status] || 'info'
    }

    const getStatusText = (status) => {
      const textMap = {
        'PENDING': '待派单',
        'ASSIGNED': '已派单',
        'ACCEPTED': '已接单',
        'MERCHANT_PREPARING': '商家备餐中',
        'MERCHANT_DELAYED': '商家延误',
        'PICKED_UP': '已取餐',
        'DELIVERED': '已送达',
        'CANCELLED': '已取消',
        'EXPIRED': '已过期',
        'ABNORMAL': '异常订单'
      }
      return textMap[status] || status
    }

    onMounted(() => {
      loadData()
    })

    return {
      stats,
      riders,
      recentOrders,
      getStatusType,
      getStatusText
    }
  }
}
</script>
