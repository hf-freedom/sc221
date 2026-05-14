<template>
  <el-card>
    <template #header>
      <span>客服工作量统计</span>
    </template>
    <el-table :data="agentStats" stripe>
      <el-table-column prop="name" label="客服姓名" width="120"></el-table-column>
      <el-table-column prop="groupName" label="分组" width="120"></el-table-column>
      <el-table-column prop="currentWorkload" label="当前工作量" width="120" sortable>
        <template #default="scope">
          <el-tag :type="scope.row.currentWorkload > 5 ? 'danger' : 'primary'">{{ scope.row.currentWorkload }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="totalProcessed" label="总处理数" width="120" sortable></el-table-column>
      <el-table-column prop="avgResponseTime" label="平均响应时间(分钟)" width="150" sortable>
        <template #default="scope">
          {{ scope.row.avgResponseTime.toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column prop="resolutionRate" label="解决率" width="120" sortable>
        <template #default="scope">
          {{ scope.row.resolutionRate.toFixed(1) }}%
        </template>
      </el-table-column>
      <el-table-column prop="satisfactionScore" label="满意度评分" width="120" sortable>
        <template #default="scope">
          <el-rate v-model="scope.row.satisfactionScore" disabled show-score text-color="#ff9900" />
        </template>
      </el-table-column>
      <el-table-column prop="onlineStatus" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.online ? 'success' : 'info'">{{ scope.row.online ? '在线' : '离线' }}</el-tag>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const agentStats = ref([])

const getGroupName = (group) => {
  const map = {
    'PRE_SALES': '售前组',
    'AFTER_SALES': '售后组',
    'TECHNICAL': '技术组',
    'COMPLAINT': '投诉组'
  }
  return map[group] || '主管'
}

const loadData = async () => {
  try {
    const res = await axios.get('http://localhost:8006/api/agents')
    agentStats.value = res.data.map(agent => ({
      ...agent,
      groupName: getGroupName(agent.group),
      onlineStatus: agent.online ? '在线' : '离线'
    }))
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

onMounted(() => {
  loadData()
})
</script>
