<template>
  <div>
    <el-card style="margin-bottom: 20px;">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>黑名单管理</span>
          <el-button type="primary" @click="showAddDialog = true">添加黑名单</el-button>
        </div>
      </template>
      <el-table :data="blacklist" stripe>
        <el-table-column prop="userId" label="用户ID" width="150"></el-table-column>
        <el-table-column prop="userName" label="用户名" width="150"></el-table-column>
        <el-table-column prop="reason" label="拉黑原因"></el-table-column>
        <el-table-column prop="addedAt" label="添加时间" width="180"></el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="scope">
            <el-button size="small" type="danger" @click="removeBlacklist(scope.row.userId)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <div style="display: flex; align-items: center; gap: 10px;">
            <span>人工审核队列</span>
            <el-badge :value="reviewQueue.length" type="danger" class="item">
              <el-button size="small" @click="loadReviewQueue">刷新</el-button>
            </el-badge>
          </div>
        </div>
      </template>

      <el-alert
        v-if="reviewQueue.length > 0"
        title="注意"
        type="warning"
        :closable="false"
        style="margin-bottom: 20px;"
      >
        <template #default>
          当前有 {{ reviewQueue.length }} 个黑名单用户的工单等待人工审核，批准后将自动分配给对应组别的客服。
        </template>
      </el-alert>

      <el-empty v-if="reviewQueue.length === 0" description="暂无待审核工单"></el-empty>

      <el-table v-if="reviewQueue.length > 0" :data="reviewQueue" stripe>
        <el-table-column prop="id" label="工单ID" width="250" show-overflow-tooltip></el-table-column>
        <el-table-column prop="userId" label="用户ID" width="120"></el-table-column>
        <el-table-column prop="userName" label="用户" width="120">
          <template #default="scope">
            <el-tag type="danger" size="small">{{ scope.row.userName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" width="200"></el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip></el-table-column>
        <el-table-column prop="urgency" label="紧急程度" width="100">
          <template #default="scope">
            <el-tag :type="getUrgencyType(scope.row.urgency)" size="small">{{ getUrgencyName(scope.row.urgency) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" type="success" @click="approveTicket(scope.row.id)">批准分配</el-button>
            <el-button size="small" @click="viewTicket(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showAddDialog" title="添加黑名单" width="500px">
      <el-form :model="blacklistForm" label-width="100px">
        <el-form-item label="用户ID">
          <el-input v-model="blacklistForm.userId" placeholder="请输入用户ID"></el-input>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="blacklistForm.userName" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="拉黑原因">
          <el-input v-model="blacklistForm.reason" type="textarea" :rows="3" placeholder="请输入拉黑原因"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="addBlacklist" :loading="adding">确认添加</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDetailDialog" title="工单详情" width="600px">
      <el-descriptions v-if="currentTicket" :column="1" border>
        <el-descriptions-item label="工单ID">{{ currentTicket.id }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ currentTicket.userId }}</el-descriptions-item>
        <el-descriptions-item label="用户名">
          <el-tag type="danger">{{ currentTicket.userName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="联系方式">{{ currentTicket.contact }}</el-descriptions-item>
        <el-descriptions-item label="问题类型">{{ getProblemTypeName(currentTicket.problemType) }}</el-descriptions-item>
        <el-descriptions-item label="紧急程度">
          <el-tag :type="getUrgencyType(currentTicket.urgency)">{{ getUrgencyName(currentTicket.urgency) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="标题">{{ currentTicket.title }}</el-descriptions-item>
        <el-descriptions-item label="问题描述">{{ currentTicket.description }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag type="warning">审核中</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentTicket.createdAt }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="approveTicket(currentTicket.id)">批准分配</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const blacklist = ref([])
const reviewQueue = ref([])
const showAddDialog = ref(false)
const showDetailDialog = ref(false)
const adding = ref(false)
const currentTicket = ref(null)

const blacklistForm = reactive({
  userId: '',
  userName: '',
  reason: ''
})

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

const loadBlacklist = async () => {
  try {
    const res = await axios.get('http://localhost:8006/api/blacklist')
    blacklist.value = res.data
  } catch (error) {
    console.error('加载黑名单失败', error)
  }
}

const loadReviewQueue = async () => {
  try {
    const res = await axios.get('http://localhost:8006/api/blacklist/review-queue')
    reviewQueue.value = res.data
  } catch (error) {
    console.error('加载审核队列失败', error)
  }
}

const addBlacklist = async () => {
  if (!blacklistForm.userId || !blacklistForm.reason) {
    ElMessage.warning('请填写完整信息')
    return
  }

  try {
    adding.value = true
    await axios.post('http://localhost:8006/api/blacklist', blacklistForm)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    blacklistForm.userId = ''
    blacklistForm.userName = ''
    blacklistForm.reason = ''
    loadBlacklist()
  } catch (error) {
    ElMessage.error('添加失败')
  } finally {
    adding.value = false
  }
}

const removeBlacklist = async (userId) => {
  try {
    await ElMessageBox.confirm('确定要移除该用户的黑名单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.delete(`http://localhost:8006/api/blacklist/${userId}`)
    ElMessage.success('移除成功')
    loadBlacklist()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('移除失败')
    }
  }
}

const approveTicket = async (ticketId) => {
  try {
    await ElMessageBox.confirm('确定批准该工单吗？批准后将自动分配给对应组别的客服。', '审核工单', {
      confirmButtonText: '批准',
      cancelButtonText: '取消',
      type: 'success'
    })
    await axios.post(`http://localhost:8006/api/blacklist/review-queue/${ticketId}/approve`)
    ElMessage.success('审核通过，工单已分配')
    showDetailDialog.value = false
    loadReviewQueue()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('审核失败')
    }
  }
}

const viewTicket = (ticket) => {
  currentTicket.value = ticket
  showDetailDialog.value = true
}

onMounted(() => {
  loadBlacklist()
  loadReviewQueue()
})
</script>
