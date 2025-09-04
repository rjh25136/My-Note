<template>
  <div class="home-container">
    <!-- 顶部导航 -->
    <header class="header">
      <h1>My Note</h1>
      <!-- ✅ 渲染用户名：直接绑定响应式变量 username -->
      <div class="user-info">
        <span class="username-text">{{ username }}</span> <!-- 显示用户名 -->
        <el-button type="text" @click="handleLogout">退出登录</el-button>
      </div>
    </header>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 左侧笔记列表 -->
      <div class="note-list">
        <el-button type="primary" @click="handleCreateNote" class="add-btn" icon="el-icon-plus">新建笔记</el-button>
        
        <Note 
          v-for="note in notes" 
          :key="note.id"
          :note="note"
          :is-selected="currentNote?.id === note.id"
          @select="handleSelectNote"
          @delete="handleDeleteNote"
        />
          <!--@summarize="handleSummarizeNote"-->
        <el-empty v-if="notes.length === 0" description="暂无笔记，点击新建开始记录"></el-empty>
      </div>

      <!-- 右侧笔记详情 -->
      <div class="note-detail">
        <el-card v-if="currentNote" class="detail-card">
          <!-- 标题 -->
          <el-input
            v-model="currentNote.title"
            placeholder="请输入笔记标题"
            class="title-input"
            :maxlength="100"
            show-word-limit
          ></el-input>
          
          <!-- 内容 -->
          <el-input
            v-model="currentNote.content"
            type="textarea"
            placeholder="请输入笔记内容"
            :rows="20"
            class="content-input"
            :maxlength="2000"
            show-word-limit
          ></el-input>
          
          <!-- 保存按钮 -->
          <div class="detail-actions">
            <el-button type="primary" @click="handleSaveNote" icon="el-icon-check" style="display: inline-flex; align-items: center; justify-content: center; gap: 6px;">保存笔记</el-button>
          </div>

          <!-- AI功能区 -->
          <div class="ai-section">
            <el-divider content-position="left">AI功能</el-divider>
            <el-button type="success" @click="handleSummarizeNote" icon="el-icon-document" class="ai-btn" style="display: inline-flex; align-items: center; justify-content: center; gap: 6px;">总结笔记</el-button>
            
            <!-- 问答区域 -->
            <div class="qa-section">
              <el-input
                v-model="question"
                placeholder="基于当前笔记提问..."
                class="question-input"
                @keyup.enter="handleAskAI"
              ></el-input>
              <el-button type="info" @click="handleAskAI" icon="el-icon-search" style="display: inline-flex; align-items: center; justify-content: center; gap: 6px;">提问</el-button>
            </div>

            <!-- 总结结果 -->
            <AINoteSummary :summary="summary" />
            
            <!-- 问答结果 -->
            <div v-if="answer" class="qa-result">
              <div class="result-header">AI回答</div>
              <div class="result-content">{{ answer }}</div>
            </div>
          </div>
        </el-card>

        <el-empty v-else description="这里空空如也哦~"></el-empty>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox, ElEmpty, ElDivider } from 'element-plus';
import { getNotesByUserId, createNote, updateNote, deleteNote } from '../services/noteService';
import { summarizeNote, askQuestion } from '../services/aiService';
import { logout } from '../services/authService';
import Note from '../components/Note.vue';
import AINoteSummary from '../components/AINoteSummary.vue';
import { formatTime } from '../services/utils';

const router = useRouter();
//const userId = ref(localStorage.getItem('userId'));
//const username = ref(localStorage.getItem('username'));
const notes = ref([]);
const currentNote = ref(null);
const question = ref('');
const summary = ref('');
const answer = ref('');
console.log('初始化的 summary 变量：', summary); // 应输出 { value: "" }
console.log('初始化的 summary.value：', summary.value); // 应输出 ""

// 页面加载时查询笔记
onMounted(() => {
  getUserInfo(); // 先获取用户名
  loadNotes();
});

// ✅ 1. 声明响应式变量：存储当前登录用户的用户名（默认“未知用户”）
const username = ref('未知用户');

// ✅ 2. 核心函数：从 localStorage 读取 userInfo，提取用户名
const getUserInfo = () => {
  try {
    const userInfoStr = localStorage.getItem('userInfo');
    if (!userInfoStr) {
      // 没有用户信息 → 用户名保持默认，后续路由守卫会跳登录页
      return;
    }
    const userInfo = JSON.parse(userInfoStr);
    // 提取 username（如果存在，更新响应式变量；否则保持默认）
    if (userInfo.username) {
      username.value = userInfo.username; // 响应式更新，模板自动刷新
    }
  } catch (error) {
    console.error('读取用户信息失败：', error);
    username.value = '未知用户'; // 异常时显示默认值
  }
};

// ✅ 3. 组件挂载时，立即读取用户名（页面加载就显示）
onMounted(() => {
  getUserInfo(); // 先获取用户名
  loadNotes();   // 再加载笔记（顺序不影响，可调整）
});


// 加载用户笔记
// Home.vue 中的加载笔记函数
const loadNotes = async () => {
  try {
    // ✅ 步骤1：从 localStorage 读取 userInfo 并解析（必须 JSON.parse）
    const userInfoStr = localStorage.getItem('userInfo');
    if (!userInfoStr) { 
      // 没有用户信息 → 跳回登录页
      ElMessage.error('请先登录');
      router.push('/');
      return;
    }
    const userInfo = JSON.parse(userInfoStr); // 解析为对象

    // ✅ 步骤2：校验 userInfo 中是否有 id
    if (!userInfo.id) {
      ElMessage.error('用户信息无效');
      localStorage.removeItem('userInfo'); // 清除无效信息
      router.push('/');
      return;
    }

    // 1. 拿到完整响应对象（含 code、data）
    const response = await getNotesByUserId(userInfo.id); 
    console.log('完整响应：', response); // 打印确认结构，会看到 code 和 data
    
    // 2. 提取 data 字段（真正的笔记数组），赋值给 notes
    if (response.code === 200) { // 先确认接口成功
      notes.value = response.data; // 现在 notes 存的是 [{id:1,...}, {id:2,...}]
      console.log('笔记数组：', notes.value); // 打印会看到笔记对象列表
    } else {
      notes.value = []; // 失败时设为空数组，避免报错
    }
  } catch (error) {
    notes.value = [];
    ElMessage.error('加载失败');
  }
};

// 选择笔记
const handleSelectNote = (note) => {
  currentNote.value = { ...note };
  summary.value = '';
  answer.value = '';
};


// 新建笔记（改用 userInfo.id，避免用无效的 userId.value）
const handleCreateNote = () => {
  // 读取完整 userInfo
  const userInfoStr = localStorage.getItem('userInfo');
  const userInfo = userInfoStr ? JSON.parse(userInfoStr) : null;
  
  // 用 userInfo.id 确保有效
  currentNote.value = { 
    title: '', 
    content: '', 
    userId: userInfo?.id || 0 // 优先用 userInfo.id，避免 null
  };
  summary.value = '';
  answer.value = '';
};

// 保存笔记
const handleSaveNote = async () => {
  if (!currentNote.value.title.trim()) {
    ElMessage.warning('标题不能为空');
    return;
  }
  try {
    if (currentNote.value.id) {
      // 更新笔记
      await updateNote(currentNote.value);
      ElMessage.success('更新成功');
    } else {
      // 创建笔记
      const newNote = await createNote(currentNote.value);
      notes.value.push(newNote);
      currentNote.value.id = newNote.id;
      currentNote.value.createTime = newNote.createTime;
      ElMessage.success('创建成功');
    }
    loadNotes();
  } catch (e) {}
};

// 删除笔记
// Home.vue 中的 handleDeleteNote 函数（修正 userId 来源）
const handleDeleteNote = async (noteId) => {
  // 1. 先获取当前用户 ID（从 userInfo 中读取，避免依赖注释的 userId 变量）
  const userInfoStr = localStorage.getItem('userInfo');
  const userInfo = userInfoStr ? JSON.parse(userInfoStr) : null;
  const userId = userInfo?.id;
  if (!userId) {
    ElMessage.error('用户信息无效，无法删除');
    return;
  }

  // 2. 确认删除对话框
  try {
    await ElMessageBox.confirm(
      '删除后不可恢复，是否继续？',
      '确认删除',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );

    // 3. 调用删除接口（传递正确的 noteId 和 userId）
    await deleteNote(noteId, userId);
    ElMessage.success('删除成功');
    
    // 4. 清空当前选中的笔记（如果删除的是当前笔记）
    if (currentNote.value?.id === noteId) {
      currentNote.value = null;
    }
    
    // 5. 重新加载笔记列表
    loadNotes();
  } catch (error) {
    // 点击取消时，error 会进入这里，无需处理（避免错误提示）
    if (error !== 'cancel') {
      ElMessage.error('删除失败，请重试');
    }
  }
};

const handleSummarizeNote = async () => {
  if (!currentNote.value?.content) {
    ElMessage.warning('请输入笔记内容');
    return;
  }

  // 1. 直接使用包含换行的原始内容（不做删除处理）
  const content = currentNote.value.content; 
  // 例如 content 是 "第一行\n第二行"（包含换行符）

  try {
    // 2. axios 会自动调用 JSON.stringify，将换行符转为 \n
    const res = await summarizeNote(content);
    summary.value = res.data;
  } catch (error) {
    // 解析后端返回的错误信息
    const errorMsg = error.response?.data?.message || '总结失败，请重试';
    // 针对 402 相关错误，显示更友好的提示
    if (errorMsg.includes('402 Payment Required')) {
      ElMessage.error('AI 服务额度不足，请联系管理员充值后再试');
    } else {
      ElMessage.error(errorMsg);
    }
    console.error('总结失败：', error.response?.data);
  }
};
/*
// 总结指定笔记
const handleSummarizeNote = async (note) => {
  handleSelectNote(note);
  summary.value = await summarizeNote(note.content);
  answer.value = '';
};
*/
// AI问答
const handleAskAI = async () => {
  if (!question.value.trim()) {
    ElMessage.warning('请输入问题');
    return;
  }
  if (!currentNote.value?.content.trim()) {
    ElMessage.warning('笔记内容不能为空');
    return;
  }

  try {
    // 调用接口并获取结果
    const res = await askQuestion({
      question: question.value,
      context: currentNote.value.content
    });
    
    // 假设接口返回结构是 {code:200, data: "回答内容"}，需提取 data 字段
    answer.value = res.data; 
    // 如果接口直接返回回答内容（如 res 就是 "回答内容"），则直接赋值：
    // answer.value = res;
  } catch (error) {
    // 错误提示
    ElMessage.error('问答失败，请重试');
    console.error('AI问答错误：', error);
  }
};

// 退出登录
const handleLogout = () => {
  logout();
  router.push('/');
  ElMessage.success('已退出');
};
</script>

<style scoped>
.home-container { height: 100vh; display: flex; flex-direction: column; overflow: hidden; }
.header { display: flex; justify-content: space-between; align-items: center; padding: 0 20px; height: 60px; background: #165DFF; color: white; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }
.user-info { display: flex; align-items: center; gap: 15px; /* 用户名和退出按钮之间的间距 */}
.username-text { font-size: 14px; font-weight: 500; color: #FF6B35; padding: 0 2px; }
.main-content { display: flex; flex: 1; overflow: hidden; }
.note-list { width: 40%; padding: 20px; overflow-y: auto; border-right: 1px solid #e5e7eb; }
.add-btn { margin-bottom: 20px; width: 100%; }
.note-detail { width: 60%; padding: 20px; overflow-y: auto; display: flex; justify-content: center; align-items: flex-start; }
.detail-card { width: 100%; max-width: 800px; padding: 20px; }
.title-input { font-size: 18px; margin-bottom: 20px; padding: 10px 0; border-bottom: 1px solid #e5e7eb; }
.content-input { resize: none; }
.detail-actions { margin: 10px 0 10px 0; text-align: right; }
.ai-section { margin-top: 10px; padding-top: 10px; border-top: 1px solid #e5e7eb; }
.ai-btn { margin-bottom: 15px; }
.qa-section { display: flex; gap: 10px; margin-bottom: 15px; }
.question-input { flex: 1; }
.qa-result { margin-top: 15px; padding: 12px; border-left: 3px solid #1890ff; background: #f5f7fa; }
.result-header { font-size: 16px; font-weight: 500; margin-bottom: 8px; color: #333; }
.result-content { color: #666; line-height: 1.6; }
/* 新增：新建笔记按钮样式（与其他按钮保持一致） */
::v-deep .note-list .add-btn {
  padding: 8px 20px ;
  position: relative ;
  text-align: center ;
  width: 100% ; /* 保持全宽特性 */
  height: 36px ;
  margin-bottom: 20px ;
}
::v-deep .note-list .add-btn .el-icon {
  position: absolute ;
  left: 30px ; /* 全宽按钮，图标左距离稍大 */
  top: 50% ;
  transform: translateY(-50%) ;
  width: 16px ;
}
::v-deep .note-list .add-btn .el-button__text {
  display: inline-block ;
  padding-left: 20px ;
  width: 100% ; /* 文字容器占满按钮宽度 */
}
/* 1. 保存笔记按钮（提升选择器特异性） */
.detail-actions > .el-button {
  padding: 8px 20px;
  position: relative;
  text-align: center;
  min-width: 120px;
  height: 36px;
}
.detail-actions > .el-button .el-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  width: 16px;
}
.detail-actions > .el-button .el-button__text {
  display: inline-block;
  padding-left: 20px;
}

/* 2. 总结笔记按钮 */
.ai-section > .ai-btn {
  padding: 8px 20px;
  position: relative;
  text-align: center;
  min-width: 120px;
  height: 36px;
  margin-bottom: 15px;
}
.ai-section > .ai-btn .el-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  width: 16px;
}
.ai-section > .ai-btn .el-button__text {
  display: inline-block;
  padding-left: 20px;
}

/* 3. 提问按钮 */
.qa-section > .el-button {
  padding: 8px 20px;
  position: relative;
  text-align: center;
  min-width: 80px;
  height: 36px;
}
.qa-section > .el-button .el-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  width: 16px;
}
.qa-section > .el-button .el-button__text {
  display: inline-block;
  padding-left: 18px;
}
/* 1. 保存笔记按钮 */
::v-deep .detail-actions .el-button {
  padding: 8px 20px ;
  position: relative ;
  text-align: center ;
  min-width: 120px ;
  height: 36px ;
}
::v-deep .detail-actions .el-button .el-icon {
  position: absolute ;
  left: 16px ;
  top: 50% ;
  transform: translateY(-50%) ;
  width: 16px ;
}
::v-deep .detail-actions .el-button .el-button__text {
  display: inline-block ;
  padding-left: 20px ;
}

/* 2. 总结笔记按钮 */
::v-deep .ai-btn {
  padding: 8px 20px ;
  position: relative ;
  text-align: center ;
  min-width: 120px ;
  height: 36px ;
  margin-bottom: 15px ;
}
::v-deep .ai-btn .el-icon {
  position: absolute ;
  left: 16px ;
  top: 50% ;
  transform: translateY(-50%) ;
  width: 16px ;
}
::v-deep .ai-btn .el-button__text {
  display: inline-block ;
  padding-left: 20px ;
}

/* 3. 提问按钮 */
::v-deep .qa-section .el-button {
  padding: 8px 20px ;
  position: relative ;
  text-align: center ;
  min-width: 80px ;
  height: 36px ;
}
::v-deep .qa-section .el-button .el-icon {
  position: absolute ;
  left: 12px ;
  top: 50% ;
  transform: translateY(-50%) ;
  width: 16px ;
}
::v-deep .qa-section .el-button .el-button__text {
  display: inline-block ;
  padding-left: 18px ;
}
</style>