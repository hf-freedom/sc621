<template>
  <div>
    <h2 style="margin-bottom: 20px;">订单管理</h2>
    <el-tabs v-model="activeTab" style="margin-bottom: 20px;">
      <el-tab-pane label="订单列表" name="orders">
        <el-button type="primary" @click="loadOrders" style="margin-bottom: 20px;">刷新数据</el-button>
        <el-table :data="orders" border stripe>
          <el-table-column prop="id" label="订单号" width="100" />
          <el-table-column prop="merchantName" label="商家" width="150" />
          <el-table-column prop="userName" label="用户" width="120" />
          <el-table-column prop="riderName" label="骑手" width="120" />
          <el-table-column prop="distance" label="距离(km)" width="100">
            <template #default="{ row }">
              {{ row.distance ? row.distance.toFixed(2) : '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="延误标记" width="120">
            <template #default="{ row }">
              <el-tag v-if="row.merchantDelayed" type="danger" size="small">商家延误</el-tag>
              <el-tag v-if="row.deliveryDelayed" type="warning" size="small">配送延误</el-tag>
              <span v-if="!row.merchantDelayed && !row.deliveryDelayed">正常</span>
            </template>
          </el-table-column>
          <el-table-column label="责任方" width="120">
            <template #default="{ row }">
              <el-tag v-if="row.responsibleParty" type="danger" size="small">{{ row.responsibleParty }}</el-tag>
              <span v-else style="color: #999;">-</span>
            </template>
          </el-table-column>
          <el-table-column label="异常原因" min-width="150" show-overflow-tooltip>
            <template #default="{ row }">
              <span v-if="row.abnormalReason" style="color: #f56c6c;">{{ row.abnormalReason }}</span>
              <span v-else style="color: #999;">-</span>
            </template>
          </el-table-column>
          <el-table-column label="锁定状态" width="150">
            <template #default="{ row }">
              <el-tag v-if="row.locked" type="warning" size="small">
                已锁定 ({{ getRiderName(row.lockedBy) }})
              </el-tag>
              <span v-else style="color: #67c23a;">未锁定</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="550">
            <template #default="{ row }">
              <el-select 
                v-if="!row.locked && (row.status === 'PENDING' || row.status === 'ASSIGNED')"
                v-model="selectedRiderId[row.id]" 
                placeholder="选择骑手" 
                size="small" 
                style="width: 100px; margin-right: 5px;"
              >
                <el-option 
                  v-for="rider in availableRiders" 
                  :key="rider.id" 
                  :label="rider.name" 
                  :value="rider.id" 
                />
              </el-select>
              <el-button 
                v-if="!row.locked && (row.status === 'PENDING' || row.status === 'ASSIGNED')" 
                type="primary" 
                size="small" 
                @click="lockOrder(row)"
                :disabled="!selectedRiderId[row.id]"
              >
                锁定订单
              </el-button>
              <el-button 
                v-if="row.locked && selectedRiderId[row.id] === row.lockedBy" 
                type="success" 
                size="small" 
                @click="confirmAcceptOrder(row)"
              >
                确认接单
              </el-button>
              <el-button 
                v-if="row.locked && selectedRiderId[row.id] === row.lockedBy" 
                type="info" 
                size="small" 
                @click="unlockOrder(row)"
              >
                取消锁定
              </el-button>
              <el-button v-if="row.status === 'ACCEPTED'" type="success" size="small" @click="pickupOrder(row)">取餐</el-button>
              <el-button v-if="row.status === 'PICKED_UP'" type="success" size="small" @click="deliverOrder(row)">送达</el-button>
              <el-button v-if="['ASSIGNED', 'ACCEPTED'].includes(row.status)" type="warning" size="small" @click="cancelOrder(row)">取消</el-button>
              <el-button 
                type="danger" 
                size="small" 
                @click="handleAbnormal(row)"
              >
                <template v-if="row.status === 'ABNORMAL'">查看异常</template>
                <template v-else>异常处理</template>
              </el-button>
              <el-button type="info" size="small" @click="viewPriority(row)">派单优先级</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      
      <el-tab-pane label="用户补偿记录" name="compensations">
        <el-button type="primary" @click="loadCompensations" style="margin-bottom: 20px;">刷新数据</el-button>
        <el-table :data="compensations" border stripe>
          <el-table-column prop="id" label="记录ID" width="100" />
          <el-table-column prop="orderId" label="订单号" width="100" />
          <el-table-column prop="userName" label="用户" width="120" />
          <el-table-column prop="riderName" label="骑手" width="120" />
          <el-table-column prop="amount" label="补偿金额(元)" width="130" align="center">
            <template #default="{ row }">
              <span style="color: #f56c6c; font-weight: bold;">¥{{ row.amount.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="reason" label="补偿原因" min-width="200" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag type="success" size="small">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="发放时间" width="180" />
        </el-table>
      </el-tab-pane>
      
      <el-tab-pane label="骑手提醒记录" name="reminders">
        <el-button type="primary" @click="loadReminders" style="margin-bottom: 20px;">刷新数据</el-button>
        <el-table :data="reminders" border stripe>
          <el-table-column prop="id" label="记录ID" width="100" />
          <el-table-column prop="orderId" label="订单号" width="100" />
          <el-table-column prop="riderName" label="骑手" width="120" />
          <el-table-column prop="type" label="类型" width="120">
            <template #default="{ row }">
              <el-tag type="warning" size="small">{{ row.type }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="content" label="提醒内容" min-width="300" />
          <el-table-column label="已读" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.read ? 'success' : 'danger'" size="small">
                {{ row.read ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="提醒时间" width="180" />
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="cancelDialogVisible" title="取消订单" width="400">
      <el-form label-width="80px">
        <el-form-item label="取消原因">
          <el-input v-model="cancelReason" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cancelDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmCancel">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="abnormalDialogVisible" :title="abnormalMode === 'view' ? '查看异常详情' : '异常处理'" width="500">
      <el-descriptions :column="1" border v-if="abnormalMode === 'view'" style="margin-bottom: 20px;">
        <el-descriptions-item label="订单号">{{ currentOrder?.id }}</el-descriptions-item>
        <el-descriptions-item label="异常原因">{{ currentOrder?.abnormalReason }}</el-descriptions-item>
        <el-descriptions-item label="责任方">
          <el-tag type="danger">{{ currentOrder?.responsibleParty }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <el-form label-width="80px" v-if="abnormalMode !== 'view'">
        <el-form-item label="订单信息">
          <el-tag type="info" size="large">订单号: {{ currentOrder?.id }}</el-tag>
        </el-form-item>
        <el-form-item label="当前状态">
          <el-tag :type="getStatusType(currentOrder?.status)" size="large">{{ getStatusText(currentOrder?.status) }}</el-tag>
        </el-form-item>
        <el-form-item label="异常原因" required>
          <el-input v-model="abnormalReason" type="textarea" :rows="3" placeholder="请详细描述异常情况" />
        </el-form-item>
        <el-form-item label="责任方" required>
          <el-select v-model="responsibleParty" style="width: 100%;" placeholder="请选择责任方">
            <el-option label="商家责任" value="商家" />
            <el-option label="骑手责任" value="骑手" />
            <el-option label="用户责任" value="用户" />
            <el-option label="系统责任" value="系统" />
            <el-option label="不可抗力" value="不可抗力" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理说明">
          <el-alert
            title="管理员介入处理说明"
            type="warning"
            :closable="false"
            description="异常订单将被标记，系统将记录责任方并更新相关统计。骑手将收到提醒，同时订单将从派单池中移除。"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="abnormalDialogVisible = false">关闭</el-button>
        <el-button v-if="abnormalMode !== 'view'" type="primary" @click="confirmAbnormal" :disabled="!abnormalReason || !responsibleParty">
          确认处理
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="priorityDialogVisible" title="派单优先级详情" width="700">
      <div v-if="priorityOrder">
        <el-descriptions :column="2" border size="small" style="margin-bottom: 15px;">
          <el-descriptions-item label="订单号">{{ priorityOrder.id }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusType(priorityOrder.status)">{{ getStatusText(priorityOrder.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="商家">{{ priorityOrder.merchantName }}</el-descriptions-item>
          <el-descriptions-item label="用户">{{ priorityOrder.userName }}</el-descriptions-item>
        </el-descriptions>
        <h4 style="margin-bottom: 10px;">骑手派单优先级（综合距离、负载、评分、准时率计算）</h4>
        <el-table :data="orderPriorities" border size="small" v-loading="priorityLoading">
          <el-table-column type="index" label="排名" width="60" align="center" />
          <el-table-column prop="rider.name" label="骑手姓名" width="120" />
          <el-table-column prop="distance" label="距离(km)" width="100" align="center">
            <template #default="{ row }">{{ row.distance.toFixed(2) }}</template>
          </el-table-column>
          <el-table-column prop="rider.currentLoad" label="当前负载" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.rider.currentLoad >= row.rider.maxLoad ? 'danger' : row.rider.currentLoad > row.rider.maxLoad/2 ? 'warning' : 'success'" size="small">
                {{ row.rider.currentLoad }}/{{ row.rider.maxLoad }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="rider.rating" label="评分" width="120" align="center">
            <template #default="{ row }">
              <el-rate v-model="row.rider.rating" disabled show-score text-color="#ff9900" size="small" />
            </template>
          </el-table-column>
          <el-table-column prop="rider.onTimeRate" label="准时率" width="100" align="center">
            <template #default="{ row }">{{ row.rider.onTimeRate }}%</template>
          </el-table-column>
          <el-table-column prop="score" label="综合得分" width="110" align="center">
            <template #default="{ row }">
              <el-tag :type="row.score >= 8 ? 'success' : row.score >= 5 ? 'warning' : 'danger'" size="small">
                {{ row.score.toFixed(2) }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        <p style="margin-top: 10px; color: #666; font-size: 12px;">
          <strong>计算公式：</strong>距离得分×40% + 负载得分×30% + 评分得分×15% + 准时率得分×15%
        </p>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { orderApi, riderApi } from '../api'

export default {
  name: 'Orders',
  setup() {
    const activeTab = ref('orders')
    const orders = ref([])
    const riders = ref([])
    const compensations = ref([])
    const reminders = ref([])
    const cancelDialogVisible = ref(false)
    const abnormalDialogVisible = ref(false)
    const abnormalMode = ref('edit')
    const priorityDialogVisible = ref(false)
    const priorityLoading = ref(false)
    const cancelReason = ref('')
    const abnormalReason = ref('')
    const responsibleParty = ref('')
    const currentOrder = ref(null)
    const priorityOrder = ref(null)
    const orderPriorities = ref([])
    const selectedRiderId = ref({})

    const loadOrders = async () => {
      try {
        const res = await orderApi.getAll()
        orders.value = res.data.data || []
      } catch (error) {
        ElMessage.error('加载订单失败')
      }
    }

    const loadRiders = async () => {
      try {
        const res = await riderApi.getAll()
        riders.value = res.data.data || []
      } catch (error) {
        console.error('加载骑手失败:', error)
      }
    }

    const loadCompensations = async () => {
      try {
        const res = await axios.get('http://localhost:8002/api/orders/compensations')
        compensations.value = res.data.data || []
      } catch (error) {
        ElMessage.error('加载补偿记录失败')
      }
    }

    const loadReminders = async () => {
      try {
        const res = await axios.get('http://localhost:8002/api/orders/reminders')
        reminders.value = res.data.data || []
      } catch (error) {
        ElMessage.error('加载提醒记录失败')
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

    const getRiderName = (riderId) => {
      if (!riderId) return ''
      const rider = riders.value.find(r => r.id === riderId)
      return rider ? rider.name : riderId
    }

    const availableRiders = computed(() => {
      return riders.value.filter(r => r.status === 'ONLINE' && r.currentLoad < r.maxLoad)
    })

    const lockOrder = async (row) => {
      const riderId = selectedRiderId.value[row.id]
      if (!riderId) {
        ElMessage.warning('请先选择骑手')
        return
      }
      try {
        const res = await axios.post(`http://localhost:8002/api/orders/${row.id}/lock`, { riderId })
        if (res.data.success) {
          ElMessage.success(res.data.message)
          loadOrders()
        } else {
          ElMessage.error(res.data.message || '锁定失败')
        }
      } catch (error) {
        ElMessage.error('锁定失败')
      }
    }

    const unlockOrder = async (row) => {
      const riderId = selectedRiderId.value[row.id]
      try {
        const res = await axios.post(`http://localhost:8002/api/orders/${row.id}/unlock`, { riderId })
        if (res.data.success) {
          ElMessage.success(res.data.message)
          loadOrders()
        } else {
          ElMessage.error(res.data.message || '解锁失败')
        }
      } catch (error) {
        ElMessage.error('解锁失败')
      }
    }

    const confirmAcceptOrder = async (row) => {
      const riderId = selectedRiderId.value[row.id]
      try {
        const res = await orderApi.accept(row.id, riderId)
        if (res.data.success) {
          ElMessage.success('接单成功')
          loadOrders()
        } else {
          ElMessage.error(res.data.message || '接单失败')
        }
      } catch (error) {
        ElMessage.error('接单失败')
      }
    }

    const acceptOrder = async (row) => {
      if (!row.riderId) {
        ElMessage.warning('该订单尚未派送给骑手')
        return
      }
      try {
        const res = await orderApi.accept(row.id, row.riderId)
        if (res.data.success) {
          ElMessage.success('接单成功')
          loadOrders()
        } else {
          ElMessage.error(res.data.message || '接单失败')
        }
      } catch (error) {
        ElMessage.error('接单失败')
      }
    }

    const pickupOrder = async (row) => {
      try {
        const res = await orderApi.pickup(row.id)
        if (res.data.success) {
          ElMessage.success('取餐成功')
          loadOrders()
        } else {
          ElMessage.error(res.data.message || '取餐失败')
        }
      } catch (error) {
        ElMessage.error('取餐失败')
      }
    }

    const deliverOrder = async (row) => {
      try {
        const res = await orderApi.deliver(row.id)
        if (res.data.success) {
          ElMessage.success('送达成功')
          loadOrders()
          loadCompensations()
          loadReminders()
        } else {
          ElMessage.error(res.data.message || '送达失败')
        }
      } catch (error) {
        ElMessage.error('送达失败')
      }
    }

    const cancelOrder = (row) => {
      currentOrder.value = row
      cancelReason.value = ''
      cancelDialogVisible.value = true
    }

    const confirmCancel = async () => {
      if (!cancelReason.value) {
        ElMessage.warning('请输入取消原因')
        return
      }
      try {
        const res = await orderApi.cancel(currentOrder.value.id, cancelReason.value)
        if (res.data.success) {
          ElMessage.success('取消成功')
          cancelDialogVisible.value = false
          loadOrders()
        } else {
          ElMessage.error(res.data.message || '取消失败')
        }
      } catch (error) {
        ElMessage.error('取消失败')
      }
    }

    const handleAbnormal = (row) => {
      currentOrder.value = row
      if (row.status === 'ABNORMAL') {
        abnormalMode.value = 'view'
      } else {
        abnormalMode.value = 'edit'
        abnormalReason.value = ''
        responsibleParty.value = ''
      }
      abnormalDialogVisible.value = true
    }

    const confirmAbnormal = async () => {
      if (!abnormalReason.value) {
        ElMessage.warning('请输入异常原因')
        return
      }
      if (!responsibleParty.value) {
        ElMessage.warning('请选择责任方')
        return
      }
      try {
        const res = await orderApi.handleAbnormal(currentOrder.value.id, abnormalReason.value, responsibleParty.value)
        if (res.data.success) {
          ElMessage.success('异常处理成功')
          abnormalDialogVisible.value = false
          loadOrders()
        } else {
          ElMessage.error(res.data.message || '异常处理失败')
        }
      } catch (error) {
        ElMessage.error('异常处理失败')
      }
    }

    const viewPriority = async (row) => {
      priorityOrder.value = row
      orderPriorities.value = []
      priorityDialogVisible.value = true
      priorityLoading.value = true
      try {
        const res = await axios.get(`http://localhost:8002/api/orders/${row.id}/dispatch-priority`)
        if (res.data.success) {
          orderPriorities.value = res.data.data || []
        } else {
          ElMessage.error(res.data.message || '获取派单优先级失败')
        }
      } catch (error) {
        ElMessage.error('获取派单优先级失败')
      } finally {
        priorityLoading.value = false
      }
    }

    onMounted(() => {
      loadOrders()
      loadRiders()
      loadCompensations()
      loadReminders()
    })

    return {
      activeTab,
      orders,
      riders,
      compensations,
      reminders,
      cancelDialogVisible,
      abnormalDialogVisible,
      priorityDialogVisible,
      priorityLoading,
      abnormalMode,
      cancelReason,
      abnormalReason,
      responsibleParty,
      priorityOrder,
      orderPriorities,
      selectedRiderId,
      getStatusType,
      getStatusText,
      getRiderName,
      availableRiders,
      loadOrders,
      loadCompensations,
      loadReminders,
      lockOrder,
      unlockOrder,
      confirmAcceptOrder,
      acceptOrder,
      pickupOrder,
      deliverOrder,
      cancelOrder,
      confirmCancel,
      handleAbnormal,
      confirmAbnormal,
      viewPriority
    }
  }
}
</script>
