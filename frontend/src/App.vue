<template>
  <el-container>
    <el-header style="background: #409EFF; color: white; display: flex; align-items: center; justify-content: space-between;">
      <h2 style="margin: 0;">客服工单分流系统</h2>
      <el-menu mode="horizontal" background-color="#409EFF" text-color="white" :default-active="activeMenu" router>
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item index="/submit">提交工单</el-menu-item>
        <el-menu-item index="/agent">客服工作台</el-menu-item>
        <el-menu-item index="/statistics">统计报表</el-menu-item>
        <el-menu-item index="/blacklist">黑名单管理</el-menu-item>
      </el-menu>
    </el-header>
    <el-main style="padding: 20px;">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>
