<template>
  <div>
    <h2 style="margin-bottom: 20px;">数据统计</h2>
    <el-button type="primary" @click="loadData" style="margin-bottom: 20px;">刷新数据</el-button>
    
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center;">
            <div style="font-size: 36px; color: #1e88e5; font-weight: bold;">{{ stats.totalOrders || 0 }}</div>
            <div style="color: #666; margin-top: 8px; font-size: 14px;">总订单数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center;">
            <div style="font-size: 36px; color: #4caf50; font-weight: bold;">{{ stats.abnormalOrders || 0 }}</div>
            <div style="color: #666; margin-top: 8px; font-size: 14px;">异常订单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center;">
            <div style="font-size: 36px; color: #ff9800; font-weight: bold;">{{ stats.delayedOrders || 0 }}</div>
            <div style="color: #666; margin-top: 8px; font-size: 14px;">延误订单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center;">
            <div style="font-size: 36px; color: #f56c6c; font-weight: bold;">{{ (stats.abnormalRate || 0).toFixed(1) }}%</div>
            <div style="color: #666; margin-top: 8px; font-size: 14px;">异常率</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span style="font-weight: bold; font-size: 16px;">骑手统计</span>
              <el-tag type="success" size="small">平均准时率: {{ (stats.avgRiderOnTimeRate || 0).toFixed(1) }}%</el-tag>
            </div>
          </template>
          <el-table :data="riders" border stripe>
            <el-table-column prop="name" label="骑手姓名" width="120" />
            <el-table-column prop="onTimeRate" label="准时率" width="150">
              <template #default="{ row }">
                <el-progress :percentage="row.onTimeRate" :stroke-width="10" />
              </template>
            </el-table-column>
            <el-table-column prop="rating" label="评分" width="130">
              <template #default="{ row }">
                <el-rate v-model="row.rating" disabled show-score text-color="#ff9900" size="small" />
              </template>
            </el-table-column>
            <el-table-column prop="totalOrders" label="完成订单" width="100" align="center" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span style="font-weight: bold; font-size: 16px;">商家统计</span>
              <el-tag type="primary" size="small">平均准时率: {{ (stats.avgMerchantOnTimeRate || 0).toFixed(1) }}%</el-tag>
            </div>
          </template>
          <el-table :data="merchants" border stripe>
            <el-table-column prop="name" label="商家名称" width="180" />
            <el-table-column prop="onTimeRate" label="备餐准时率" width="150">
              <template #default="{ row }">
                <el-progress :percentage="row.onTimeRate" :stroke-width="10" />
              </template>
            </el-table-column>
            <el-table-column prop="totalOrders" label="总订单" width="100" align="center" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span style="font-weight: bold; font-size: 16px;">用户补偿统计</span>
              <el-tag type="danger" size="small">总补偿: ¥{{ totalCompensation }}</el-tag>
            </div>
          </template>
          <div style="margin-bottom: 15px;">
            <el-statistic title="补偿订单数" :value="compensations.length" style="display: inline-block; margin-right: 40px;" />
            <el-statistic title="平均补偿" :value="avgCompensation" precision="2" suffix="元" />
          </div>
          <el-table :data="compensations" border stripe max-height="250">
            <el-table-column prop="orderId" label="订单号" width="100" />
            <el-table-column prop="userName" label="用户" width="120" />
            <el-table-column prop="riderName" label="骑手" width="120" />
            <el-table-column prop="amount" label="补偿金额" width="120" align="center">
              <template #default="{ row }">
                <span style="color: #f56c6c; font-weight: bold;">¥{{ row.amount.toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" width="180" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span style="font-weight: bold; font-size: 16px;">骑手提醒统计</span>
              <el-tag type="warning" size="small">总提醒: {{ reminders.length }} 次</el-tag>
            </div>
          </template>
          <div style="margin-bottom: 15px;">
            <el-statistic title="配送超时提醒" :value="deliveryDelayReminders" style="display: inline-block; margin-right: 40px;" />
            <el-statistic title="未读提醒" :value="unreadReminders" />
          </div>
          <el-table :data="reminders" border stripe max-height="250">
            <el-table-column prop="orderId" label="订单号" width="100" />
            <el-table-column prop="riderName" label="骑手" width="120" />
            <el-table-column prop="type" label="类型" width="120">
              <template #default="{ row }">
                <el-tag type="warning" size="small">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="content" label="提醒内容" min-width="150" show-overflow-tooltip />
            <el-table-column prop="createTime" label="时间" width="180" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { riderApi, merchantApi, statisticsApi } from '../api'

export default {
  name: 'Statistics',
  setup() {
    const stats = ref({})
    const riders = ref([])
    const merchants = ref([])
    const compensations = ref([])
    const reminders = ref([])

    const totalCompensation = computed(() => {
      return compensations.value.reduce((sum, item) => sum + item.amount, 0).toFixed(2)
    })

    const avgCompensation = computed(() => {
      if (compensations.value.length === 0) return 0
      return (compensations.value.reduce((sum, item) => sum + item.amount, 0) / compensations.value.length).toFixed(2)
    })

    const deliveryDelayReminders = computed(() => {
      return reminders.value.filter(r => r.type === '配送超时').length
    })

    const unreadReminders = computed(() => {
      return reminders.value.filter(r => !r.read).length
    })

    const loadData = async () => {
      try {
        const [statsRes, ridersRes, merchantsRes, compRes, remRes] = await Promise.all([
          statisticsApi.get(),
          riderApi.getAll(),
          merchantApi.getAll(),
          axios.get('http://localhost:8002/api/orders/compensations'),
          axios.get('http://localhost:8002/api/orders/reminders')
        ])
        stats.value = statsRes.data.data || {}
        riders.value = ridersRes.data.data || []
        merchants.value = merchantsRes.data.data || []
        compensations.value = compRes.data.data || []
        reminders.value = remRes.data.data || []
      } catch (error) {
        ElMessage.error('加载统计数据失败')
      }
    }

    onMounted(() => {
      loadData()
    })

    return {
      stats,
      riders,
      merchants,
      compensations,
      reminders,
      totalCompensation,
      avgCompensation,
      deliveryDelayReminders,
      unreadReminders,
      loadData
    }
  }
}
</script>
