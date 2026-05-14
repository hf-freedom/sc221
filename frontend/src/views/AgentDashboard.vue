<template>
  <div>
    <el-card style="margin-bottom: 20px;">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>客服工作台</span>
          <div style="display: flex; gap: 10px; align-items: center;">
            <el-button size="small" @click="loadData" :loading="loading">
              <el-icon><Refresh /></el-icon> 刷新
            </el-button>
            <el-select v-model="currentAgentId" placeholder="选择当前客服" style="width: 280px;" @change="loadTickets">
              <el-option
                v-for="agent in agents"
                :key="agent.id"
                :value="agent.id"
              >
                <div style="display: flex; justify-content: space-between; align-items: center; width: 250px;">
                  <span>{{ agent.name }}</span>
                  <span style="color: #909399; font-size: 12px;">{{ getGroupName(agent.group) }}</span>
                  <el-tag :type="agent.currentWorkload > 5 ? 'danger' : agent.currentWorkload > 2 ? 'warning' : 'success'" size="small">
                    {{ agent.currentWorkload }} 单
                  </el-tag>
                </div>
              </el-option>
            </el-select>
          </div>
        </div>
      </template>

      <el-alert
        title="智能分配说明"
        type="info"
        :closable="false"
        style="margin-bottom: 20px;"
      >
        <template #default>
          系统根据客服当前工作量自动分配工单，优先分配给同组内工作量最少的在线客服。
        </template>
      </el-alert>

      <el-row :gutter="20" style="margin-bottom: 20px;">
        <el-col :span="8">
          <el-statistic title="当前待处理" :value="pendingTickets.length">
            <template #suffix> 单</template>
          </el-statistic>
        </el-col>
        <el-col :span="8">
          <el-statistic title="处理中" :value="processingTickets.length">
            <template #suffix> 单</template>
          </el-statistic>
        </el-col>
        <el-col :span="8">
          <el-statistic title="当前工作量" :value="currentAgentWorkload" :value-style="{ color: currentAgentWorkload > 5 ? '#f56c6c' : '#67c23a' }">
            <template #suffix> 单</template>
          </el-statistic>
        </el-col>
      </el-row>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="待处理工单" name="pending">
          <el-table :data="pendingTickets" stripe>
            <el-table-column prop="title" label="标题" width="180"></el-table-column>
            <el-table-column prop="userName" label="用户" width="100"></el-table-column>
            <el-table-column prop="problemTypeName" label="问题类型" width="120"></el-table-column>
            <el-table-column prop="urgencyName" label="紧急程度" width="100">
              <template #default="scope">
                <el-tag :type="getUrgencyType(scope.row.urgency)">{{ scope.row.urgencyName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="assignedGroupName" label="分配组" width="100">
              <template #default="scope">
                <el-tag size="small">{{ scope.row.assignedGroupName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" width="180"></el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="scope">
                <el-button size="small" type="primary" @click="acceptTicket(scope.row.id)">接单</el-button>
                <el-button size="small" @click="viewTicket(scope.row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="处理中工单" name="processing">
          <el-table :data="processingTickets" stripe>
            <el-table-column prop="title" label="标题" width="180"></el-table-column>
            <el-table-column prop="userName" label="用户" width="100"></el-table-column>
            <el-table-column prop="problemTypeName" label="问题类型" width="120"></el-table-column>
            <el-table-column prop="urgencyName" label="紧急程度" width="100">
              <template #default="scope">
                <el-tag :type="getUrgencyType(scope.row.urgency)">{{ scope.row.urgencyName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" width="180"></el-table-column>
            <el-table-column label="操作" width="300" fixed="right">
              <template #default="scope">
                <el-button size="small" type="success" @click="completeTicket(scope.row.id)">完成</el-button>
                <el-button size="small" type="warning" @click="showTransferDialog(scope.row)">转派</el-button>
                <el-button size="small" @click="viewTicket(scope.row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="已完成工单" name="completed">
          <el-table :data="completedTickets" stripe>
            <el-table-column prop="title" label="标题" width="180"></el-table-column>
            <el-table-column prop="userName" label="用户" width="100"></el-table-column>
            <el-table-column prop="problemTypeName" label="问题类型" width="120"></el-table-column>
            <el-table-column prop="completedAt" label="完成时间" width="180"></el-table-column>
            <el-table-column prop="satisfactionRating" label="满意度" width="120">
              <template #default="scope">
                <el-rate v-model="scope.row.satisfactionRating" disabled show-score text-color="#ff9900" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="scope">
                <el-button size="small" @click="viewTicket(scope.row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-card>
      <template #header>
        <span>同组客服工作量对比</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6" v-for="agent in sameGroupAgents" :key="agent.id">
          <el-card shadow="hover" :body-style="{ padding: '15px' }">
            <div style="text-align: center;">
              <el-avatar :size="50" style="background-color: #409EFF;">
                {{ agent.name.charAt(0) }}
              </el-avatar>
              <div style="margin-top: 10px; font-weight: bold;">{{ agent.name }}</div>
              <div style="color: #909399; font-size: 12px; margin-bottom: 10px;">{{ getGroupName(agent.group) }}</div>
              <el-progress
                :percentage="agent.currentWorkload * 10"
                :color="agent.currentWorkload > 5 ? '#f56c6c' : agent.currentWorkload > 2 ? '#e6a23c' : '#67c23a'"
                :stroke-width="10"
              ></el-progress>
              <div style="margin-top: 10px;">
                <el-tag :type="agent.currentWorkload > 5 ? 'danger' : agent.currentWorkload > 2 ? 'warning' : 'success'" size="small">
                  当前: {{ agent.currentWorkload }} 单
                </el-tag>
              </div>
              <div style="margin-top: 8px; font-size: 12px; color: #909399;">
                已处理: {{ agent.totalProcessed }} 单
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-dialog v-model="detailDialogVisible" title="工单详情" width="600px">
      <el-descriptions v-if="currentTicket" :column="1" border>
        <el-descriptions-item label="工单ID">{{ currentTicket.id }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ currentTicket.title }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ currentTicket.userName }}</el-descriptions-item>
        <el-descriptions-item label="联系方式">{{ currentTicket.contact }}</el-descriptions-item>
        <el-descriptions-item label="问题类型">{{ getProblemTypeName(currentTicket.problemType) }}</el-descriptions-item>
        <el-descriptions-item label="紧急程度">{{ getUrgencyName(currentTicket.urgency) }}</el-descriptions-item>
        <el-descriptions-item label="问题描述">{{ currentTicket.description }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentTicket.status)">{{ getStatusName(currentTicket.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="分配组别">
          <el-tag type="info">{{ getGroupName(currentTicket.assignedGroup) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="处理人">
          <span style="color: #409EFF; font-weight: bold;">{{ currentTicket.assignedAgentName }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="分配说明">
          <el-tag type="success">智能分配：同组内工作量最少</el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="transferDialogVisible" title="转派工单" width="600px">
      <el-alert
        title="转派建议"
        type="warning"
        :closable="false"
        style="margin-bottom: 20px;"
      >
        <template #default>
          建议转派给工作量最少的同组客服：
          <el-tag v-if="leastBusyAgent" type="success" style="margin-left: 10px;">
            {{ leastBusyAgent.name }} (当前 {{ leastBusyAgent.currentWorkload }} 单)
          </el-tag>
        </template>
      </el-alert>
      <el-form :model="transferForm" label-width="100px">
        <el-form-item label="转派给">
          <el-select v-model="transferForm.toAgentId" placeholder="选择客服" style="width: 100%">
            <el-option
              v-for="agent in transferableAgents"
              :key="agent.id"
              :value="agent.id"
            >
              <div style="display: flex; justify-content: space-between; align-items: center; width: 450px;">
                <span style="font-weight: bold;">{{ agent.name }}</span>
                <span style="color: #909399; font-size: 12px;">{{ getGroupName(agent.group) }}</span>
                <span>
                  <el-tag :type="agent.id === leastBusyAgent?.id ? 'success' : 'info'" size="small">
                    {{ agent.currentWorkload }} 单
                  </el-tag>
                </span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="转派原因（可选）">
          <el-input v-model="transferForm.reason" type="textarea" :rows="3" placeholder="请输入转派原因（选填）"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="transferDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmTransfer" :loading="transferring">确认转派</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import axios from 'axios'

const currentAgentId = ref('agent1')
const agents = ref([])
const tickets = ref([])
const activeTab = ref('pending')
const detailDialogVisible = ref(false)
const transferDialogVisible = ref(false)
const currentTicket = ref(null)
const transferring = ref(false)
const loading = ref(false)

const transferForm = ref({
  ticketId: '',
  fromAgentId: '',
  toAgentId: '',
  reason: ''
})

const currentAgent = computed(() => {
  return agents.value.find(a => a.id === currentAgentId.value)
})

const currentAgentWorkload = computed(() => {
  return currentAgent.value?.currentWorkload || 0
})

const sameGroupAgents = computed(() => {
  if (!currentAgent.value) return []
  return agents.value.filter(a => a.group === currentAgent.value.group)
})

const leastBusyAgent = computed(() => {
  if (sameGroupAgents.value.length === 0) return null
  return [...sameGroupAgents.value].sort((a, b) => a.currentWorkload - b.currentWorkload)[0]
})

const transferableAgents = computed(() => {
  return agents.value.filter(a => a.id !== currentAgentId.value && a.group)
})

const pendingTickets = computed(() => {
  return tickets.value.filter(t => t.status === 'PENDING' || t.status === 'TRANSFERRED').map(formatTicket)
})

const processingTickets = computed(() => {
  return tickets.value.filter(t => t.status === 'PROCESSING').map(formatTicket)
})

const completedTickets = computed(() => {
  return tickets.value.filter(t => t.status === 'COMPLETED').map(formatTicket)
})

const formatTicket = (ticket) => ({
  ...ticket,
  problemTypeName: getProblemTypeName(ticket.problemType),
  urgencyName: getUrgencyName(ticket.urgency),
  assignedGroupName: getGroupName(ticket.assignedGroup),
  satisfactionRating: ticket.satisfaction ? ticket.satisfaction.rating : 0
})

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

const getProblemTypeName = (type) => {
  const map = {
    'PRODUCT_INQUIRY': '产品咨询',
    'ORDER_ISSUE': '订单问题',
    'TECHNICAL_SUPPORT': '技术支持',
    'BILLING': '账单问题',
    'COMPLAINT': '投诉建议',
    'RETURN_REFUND': '退货退款',
    'OTHER': '其他'
  }
  return map[type] || type
}

const getUrgencyName = (urgency) => {
  const map = {
    'LOW': '低',
    'MEDIUM': '中',
    'HIGH': '高',
    'CRITICAL': '紧急'
  }
  return map[urgency] || urgency
}

const getUrgencyType = (urgency) => {
  const map = {
    'LOW': '',
    'MEDIUM': 'warning',
    'HIGH': 'danger',
    'CRITICAL': 'danger'
  }
  return map[urgency] || ''
}

const getGroupName = (group) => {
  const map = {
    'PRE_SALES': '售前组',
    'AFTER_SALES': '售后组',
    'TECHNICAL': '技术组',
    'COMPLAINT': '投诉组'
  }
  return map[group] || '主管'
}

const loadAgents = async () => {
  try {
    const res = await axios.get('http://localhost:8006/api/agents')
    agents.value = res.data
  } catch (error) {
    console.error('加载客服列表失败', error)
  }
}

const loadTickets = async () => {
  try {
    const res = await axios.get(`http://localhost:8006/api/tickets/agent/${currentAgentId.value}`)
    tickets.value = res.data
  } catch (error) {
    console.error('加载工单列表失败', error)
  }
}

const loadData = async () => {
  loading.value = true
  await Promise.all([loadAgents(), loadTickets()])
  loading.value = false
}

const acceptTicket = async (ticketId) => {
  try {
    await axios.post(`http://localhost:8006/api/tickets/${ticketId}/accept?agentId=${currentAgentId.value}`)
    ElMessage.success('接单成功')
    loadData()
  } catch (error) {
    ElMessage.error('接单失败')
  }
}

const completeTicket = async (ticketId) => {
  try {
    await axios.post(`http://localhost:8006/api/tickets/${ticketId}/complete`)
    ElMessage.success('工单已完成')
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const viewTicket = (ticket) => {
  currentTicket.value = ticket
  detailDialogVisible.value = true
}

const showTransferDialog = (ticket) => {
  transferForm.value = {
    ticketId: ticket.id,
    fromAgentId: currentAgentId.value,
    toAgentId: leastBusyAgent.value?.id || '',
    reason: ''
  }
  transferDialogVisible.value = true
}

const confirmTransfer = async () => {
  if (!transferForm.value.toAgentId) {
    ElMessage.warning('请选择转派对象')
    return
  }

  try {
    transferring.value = true
    await axios.post('http://localhost:8006/api/tickets/transfer', transferForm.value)
    ElMessage.success('转派成功')
    transferDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('转派失败')
  } finally {
    transferring.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>
