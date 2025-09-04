<template>
  <el-card class="ai-summary-card">
    <div class="card-header">
      <el-icon class="header-icon"><Document /></el-icon>
      <span class="header-title">笔记总结</span>
    </div>
    <div class="summary-content">{{ summary || " " }}</div>
  </el-card>
</template>

<script setup>
import { Document } from '@element-plus/icons-vue';

const props = defineProps({
  summary: { type: String, default: '' }
});
</script>

<style scoped>
.ai-summary-card { margin-top: 15px; }
.card-header { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.header-icon { color: #165DFF; }
.header-title { font-size: 16px; font-weight: 500; }
.summary-content { color: #666; line-height: 1.6; font-size: 14px; }
</style>