<template>
  <el-card style="max-width: 800px; margin: 0 auto;">
    <template #header>
      <span>提交工单</span>
    </template>
    <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
      <el-form-item label="用户ID" prop="userId">
        <el-input v-model="form.userId" placeholder="请输入用户ID" />
      </el-form-item>
      <el-form-item label="用户名" prop="userName">
        <el-input v-model="form.userName" placeholder="请输入用户名" />
      </el-form-item>
      <el-form-item label="联系方式" prop="contact">
        <el-input v-model="form.contact" placeholder="请输入联系方式" />
      </el-form-item>
      <el-form-item label="问题类型" prop="problemType">
        <el-select v-model="form.problemType" placeholder="请选择问题类型" style="width: 100%">
          <el-option label="产品咨询" value="PRODUCT_INQUIRY"></el-option>
          <el-option label="订单问题" value="ORDER_ISSUE"></el-option>
          <el-option label="技术支持" value="TECHNICAL_SUPPORT"></el-option>
          <el-option label="账单问题" value="BILLING"></el-option>
          <el-option label="投诉建议" value="COMPLAINT"></el-option>
          <el-option label="退货退款" value="RETURN_REFUND"></el-option>
          <el-option label="其他" value="OTHER"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="紧急程度" prop="urgency">
        <el-radio-group v-model="form.urgency">
          <el-radio label="LOW">低</el-radio>
          <el-radio label="MEDIUM">中</el-radio>
          <el-radio label="HIGH">高</el-radio>
          <el-radio label="CRITICAL">紧急</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入工单标题" />
      </el-form-item>
      <el-form-item label="问题描述" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="4"
          placeholder="请详细描述您的问题"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submitForm" :loading="submitting">提交</el-button>
        <el-button @click="resetForm">重置</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const formRef = ref()
const submitting = ref(false)

const form = reactive({
  userId: '',
  userName: '',
  contact: '',
  problemType: '',
  urgency: 'MEDIUM',
  title: '',
  description: ''
})

const rules = {
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }],
  userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  contact: [{ required: true, message: '请输入联系方式', trigger: 'blur' }],
  problemType: [{ required: true, message: '请选择问题类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入工单标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入问题描述', trigger: 'blur' }]
}

const submitForm = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true
    
    const res = await axios.post('http://localhost:8006/api/tickets', form)
    
    if (res.data.status === 'REVIEWING') {
      ElMessage.warning('您在黑名单中，工单已进入人工审核队列')
    } else {
      ElMessage.success('工单提交成功，已自动分配给客服处理')
    }
    
    resetForm()
  } catch (error) {
    if (error !== false) {
      ElMessage.error('提交失败，请重试')
    }
  } finally {
    submitting.value = false
  }
}

const resetForm = () => {
  formRef.value.resetFields()
}
</script>
