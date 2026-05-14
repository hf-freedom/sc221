<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>总工单数</span>
            </div>
          </template>
          <div style="font-size: 32px; text-align: center; color: #409EFF;">{{ totalTickets }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>处理中</span>
            </div>
          </template>
          <div style="font-size: 32px; text-align: center; color: #E6A23C;">{{ processingTickets }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>已完成</span>
            </div>
          </template>
          <div style="font-size: 32px; text-align: center; color: #67C23A;">{{ completedTickets }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>在线客服</span>
            </div>
          </template>
          <div style="font-size: 32px; text-align: center; color: #909399;">{{ onlineAgents }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px;">
      <template #header>
        <span>最近工单</span>
      </template>
      <el-table :data="recentTickets" stripe>
        <el-table-column prop="title" label="标题" width="200"></el-table-column>
        <el-table-column prop="userName" label="用户" width="120"></el-table-column>
        <el-table-column prop="assignedGroupName" label="分组" width="120"></el-table-column>
        <el-table-column prop="assignedAgentName" label="处理人" width="120"></el-table-column>
        <el-table-column prop="statusName" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180"></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const totalTickets = ref(0)
const processingTickets = ref(0)
const completedTickets = ref(0)
const onlineAgents = ref(0)
const recentTickets = ref([])

const getStatusName = (status) => {
  const map = {
    'PENDING': '待处理',
    'PROCESSING': '处理中',
    'TRANSFERRED': '已转派',
    'ESCALATED': '已升级',
    'COMPLETED': '已完成',
    'REVIEWING': '审核中'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'PROCESSING': 'primary',
    'TRANSFERRED': 'info',
    'ESCALATED': 'danger',
    'COMPLETED': 'success',
    'REVIEWING': ''
  }
  return map[status] || ''
}

const getGroupName = (group) => {
  const map = {
    'PRE_SALES': '售前组',
    'AFTER_SALES': '售后组',
    'TECHNICAL': '技术组',
    'COMPLAINT': '投诉组'
  }
  return map[group] || group
}

const loadData = async () => {
  try {
    const [ticketsRes, agentsRes] = await Promise.all([
      axios.get('http://localhost:8006/api/tickets'),
      axios.get('http://localhost:8006/api/agents')
    ])

    const tickets = ticketsRes.data
    totalTickets.value = tickets.length
    processingTickets.value = tickets.filter(t => t.status === 'PROCESSING' || t.status === 'PENDING').length
    completedTickets.value = tickets.filter(t => t.status === 'COMPLETED').length
    onlineAgents.value = agentsRes.data.filter(a => a.online).length

    recentTickets.value = tickets.slice(0, 10).map(t => ({
      ...t,
      statusName: getStatusName(t.status),
      assignedGroupName: getGroupName(t.assignedGroup)
    }))
  } catch (error) {
    console.error('加载数据失败', error)
  }
}

onMounted(() => {
  loadData()
})
</script>
