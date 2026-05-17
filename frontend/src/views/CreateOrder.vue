<template>
  <div>
    <h2 style="margin-bottom: 20px;">创建订单</h2>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <el-form :model="orderForm" label-width="100px">
            <el-form-item label="用户姓名">
              <el-input v-model="orderForm.userName" placeholder="请输入用户姓名" />
            </el-form-item>
            <el-form-item label="选择商家">
              <el-select v-model="orderForm.merchantId" placeholder="请选择商家" style="width: 100%;">
                <el-option
                  v-for="merchant in merchants"
                  :key="merchant.id"
                  :label="merchant.name"
                  :value="merchant.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="用户位置">
              <el-row :gutter="10">
                <el-col :span="12">
                  <el-input v-model.number="orderForm.userLocation.latitude" placeholder="纬度" />
                </el-col>
                <el-col :span="12">
                  <el-input v-model.number="orderForm.userLocation.longitude" placeholder="经度" />
                </el-col>
              </el-row>
              <el-button type="text" @click="generateRandomLocation">随机生成位置</el-button>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitOrder" :loading="submitting">提交订单</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card v-if="createdOrder">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>订单创建成功 - 订单号: {{ createdOrder.id }}</span>
              <el-tag type="success">派单中</el-tag>
            </div>
          </template>
          <div style="margin-bottom: 15px;">
            <p><strong>用户：</strong>{{ createdOrder.userName }}</p>
            <p><strong>商家：</strong>{{ createdOrder.merchantName }}</p>
            <p><strong>距离：</strong>{{ createdOrder.distance ? createdOrder.distance.toFixed(2) }} km</p>
          </div>
          <h4 style="margin-bottom: 10px;">派单优先级（综合距离、负载、评分计算）</h4>
          <el-table :data="priorities" border size="small">
            <el-table-column type="index" label="排名" width="60" align="center" />
            <el-table-column prop="rider.name" label="骑手姓名" width="120" />
            <el-table-column prop="distance" label="距离(km)" width="100" align="center">
              <template #default="{ row }">{{ row.distance.toFixed(2) }}</template>
            </el-table-column>
            <el-table-column prop="rider.currentLoad" label="当前负载" width="100" align="center">
              <template #default="{ row }">{{ row.rider.currentLoad }}/{{ row.rider.maxLoad }}</template>
            </el-table-column>
            <el-table-column prop="rider.rating" label="评分" width="100" align="center">
              <template #default="{ row }">
                <el-rate v-model="row.rider.rating" disabled show-score text-color="#ff9900" size="small" />
              </template>
            </el-table-column>
            <el-table-column prop="score" label="综合得分" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="row.score >= 8 ? 'success' : row.score >= 5 ? 'warning' : 'danger'" size="small">
                  {{ row.score.toFixed(2) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <p style="margin-top: 10px; color: #666; font-size: 12px;">
            <strong>说明：</strong>系统将自动派单给综合得分最高的骑手。得分计算公式：距离×40% + 负载×30% + 评分×15% + 准时率×15%
          </p>
        </el-card>
        <el-card v-else>
          <el-empty description="提交订单后将显示派单优先级" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { orderApi, merchantApi } from '../api'

export default {
  name: 'CreateOrder',
  setup() {
    const merchants = ref([])
    const submitting = ref(false)
    const createdOrder = ref(null)
    const priorities = ref([])

    const orderForm = reactive({
      userId: 'user_' + Math.random().toString(36).substr(2, 9),
      userName: '',
      merchantId: '',
      userLocation: {
        latitude: 39.9042,
        longitude: 116.4074
      }
    })

    const loadMerchants = async () => {
      try {
        const res = await merchantApi.getAll()
        merchants.value = res.data.data || []
      } catch (error) {
        ElMessage.error('加载商家列表失败')
      }
    }

    const generateRandomLocation = () => {
      orderForm.userLocation.latitude = 39.9 + (Math.random() - 0.5) * 0.1
      orderForm.userLocation.longitude = 116.4 + (Math.random() - 0.5) * 0.1
    }

    const submitOrder = async () => {
      if (!orderForm.userName) {
        ElMessage.warning('请输入用户姓名')
        return
      }
      if (!orderForm.merchantId) {
        ElMessage.warning('请选择商家')
        return
      }

      submitting.value = true
      try {
        const res = await orderApi.create(orderForm)
        if (res.data.success) {
          ElMessage.success('订单创建成功')
          createdOrder.value = res.data.data
          priorities.value = res.data.priorities || []
        } else {
          ElMessage.error(res.data.message || '订单创建失败')
        }
      } catch (error) {
        ElMessage.error('订单创建失败')
      } finally {
        submitting.value = false
      }
    }

    const resetForm = () => {
      orderForm.userName = ''
      orderForm.merchantId = ''
      orderForm.userId = 'user_' + Math.random().toString(36).substr(2, 9)
      createdOrder.value = null
      priorities.value = []
    }

    onMounted(() => {
      loadMerchants()
    })

    return {
      merchants,
      orderForm,
      submitting,
      createdOrder,
      priorities,
      generateRandomLocation,
      submitOrder,
      resetForm
    }
  }
}
</script>
