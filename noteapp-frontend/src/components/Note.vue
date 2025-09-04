<template>
  <el-card class="note-card" @click="handleSelect" :shadow="isSelected ? 'hover' : 'hover'">
    <!-- 删除按钮：红色细边框 + 加粗红色图标 -->
    <el-button type="text" @click.stop="handleDelete" class="delete-btn"
>
      <!-- 使用 Element Plus 图标，通过样式加粗红色 -->
      <el-icon class="delete-icon"><Delete /></el-icon>
    </el-button>
    <div class="note-title">{{ note.title }}</div>
    <div class="note-content">{{ truncateStr(note.content, 50) }}</div>
    <div class="note-actions">
      <el-button type="text" icon="el-icon-edit" @click.stop="handleEdit" size="small"></el-button>
      <el-button type="text" icon="el-icon-document" @click.stop="handleSummarize" size="small" text-color="#165DFF"></el-button>
    </div>
    <div class="note-time">{{ formatTime(note.createTime) }}</div>
  </el-card>
</template>

<script setup>
import { formatTime, truncateStr } from '../services/utils';

// 属性
const props = defineProps({
  note: { type: Object, required: true },
  isSelected: { type: Boolean, default: false }
});

// 事件
const emit = defineEmits(['select', 'edit', 'delete', 'summarize']);

const handleSelect = () => emit('select', props.note);
const handleEdit = () => emit('edit', props.note);
const handleDelete = () => emit('delete', props.note.id);
const handleSummarize = () => emit('summarize', props.note);
</script>

<style scoped>
/* 核心：极致压缩整体高度 */
.note-card { 
  margin-bottom: 8px; /* 最小卡片间距 */
  cursor: pointer; 
  transition: all 0.2s; 
  position: relative ; 
  padding: 8px 10px ; /* 极致缩小内边距 */
  min-height: auto; 
  border-radius: 6px ; /* 略小边框圆角 */
}

.note-card:hover { 
  transform: translateY(-1px); 
  box-shadow: 0 1px 4px rgba(0,0,0,0.1); /* 更淡的阴影 */
}

/* 标题：紧凑显示 */
.note-title { 
  font-size: 13px; /* 更小字体 */
  font-weight: 500; 
  margin: 0 0 3px 0 ; /* 几乎无底部间距 */
  white-space: nowrap; 
  overflow: hidden; 
  text-overflow: ellipsis; 
}

/* 内容：减少行数+压缩行高，消除底部空白 */
.note-content { 
  color: #666; 
  font-size: 12px; /* 更小字体 */
  line-height: 1.2; /* 极致压缩行高 */
  margin: 0 0 5px 0 ; /* 内容与操作区无多余间距 */
  display: -webkit-box; 
  -webkit-line-clamp: 2; /* 只显示1行（彻底减少高度） */
  -webkit-box-orient: vertical; 
  line-clamp: 2; 
  overflow: hidden; 
  padding-bottom: 0 ; /* 取消底部留白 */
}

/* 操作按钮区：紧凑排列 */
.note-actions { 
  display: flex; 
  justify-content: flex-end; 
  gap: 4px; /* 最小按钮间距 */
  margin: 0 0 2px 0 ; /* 几乎无间距 */
  height: 20px; /* 固定高度，避免拉伸 */
}

/* 时间显示：最小化 */
.note-time { 
  font-size: 10px; /* 极小字体 */
  color: #999; 
  text-align: right; 
  margin: 0 ; /* 无默认边距 */
  height: 14px; /* 固定高度 */
}

/* 删除按钮：适配紧凑布局 */
.delete-btn {
  position: absolute ;
  left: 10px ; /* 与卡片内边距对齐 */
  bottom: 8px ; /* 贴近底部 */
  padding: 2px 4px ; /* 最小内边距 */
  border: 1px solid #ff4d4f ; 
  border-radius: 2px ;
  height: 20px ; /* 固定按钮高度 */
}

.delete-icon {
  color: #ff4d4f ; 
  font-weight: bold ; 
  font-size: 12px ; /* 最小图标 */
}
</style>