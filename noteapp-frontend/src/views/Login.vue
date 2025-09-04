<template>
  <div class="login-container">
    <el-card class="login-card">
      <div class="login-header">
        <h2>My Note</h2>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" class="login-form" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" prefix-icon="el-icon-user" clearable></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" prefix-icon="el-icon-lock" clearable></el-input>
        </el-form-item>
        <el-form-item class="btn-group">
          <el-button type="primary" @click="handleLogin" :loading="loading">登录</el-button>
          <el-button type="default" @click="handleRegister">注册</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { login, register } from '../services/authService';

const router = useRouter();
const formRef = ref(null);
const loading = ref(false);
const form = reactive({ username: '', password: '' });
const rules = reactive({
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
});

const handleLogin = async () => {
  try {
    // 1. 表单验证（注意：validate()返回的是Promise，失败会直接抛错进入catch）
    // 原代码用“const valid = await formRef.value.validate(); if (!valid) return;”不严谨
    // 因为validate()失败时会直接抛出异常，不会执行到if判断
    await formRef.value.validate();

    // 2. 开始登录（显示加载状态）
    loading.value = true;

    // 3. 调用登录接口
    const res = await login(form); 
    console.log('登录接口返回的 data：', res.data);
    // 注意：后端成功响应结构是 {code: 200, message: "success", data: {...}}
    // 原代码判断“res.success”是错误的（后端没返回success字段）

    // 4. 验证接口响应是否成功（根据后端实际返回的code判断）
    if (res.code === 200) { 
      // 5. 登录成功：存储token（假设token在res.data中）
      localStorage.setItem('token', res.data.token);
      localStorage.setItem('userInfo', JSON.stringify(res.data));
      console.log('存储完成：', {
        token: localStorage.getItem('token'),
        userInfo: localStorage.getItem('userInfo')
      }); // 打印确认存储成功

      // 6. 显示成功提示并跳转首页
      ElMessage.success('登录成功');
      // 确保路由跳转正确执行（等待跳转完成）
      await router.push('/home'); 
      // 若跳转后仍停留在登录页，检查路由配置是否正确（/home是否存在）
    } else {
      // 后端返回业务错误（如code=400，密码错误）
      ElMessage.error(res.message || '登录失败');
    }

  } catch (error) {
    // 错误处理：包含表单验证失败和接口调用失败
    console.error('登录过程出错：', error); // 打印错误详情，方便排查
    
    // 表单验证失败时，Element Plus会自动提示，无需重复
    // 接口调用失败（如网络错误、后端500），显示具体错误
    if (error.message) {
      ElMessage.error(error.message);
    } else {
      ElMessage.error('登录失败，请重试');
    }
  } finally {
    // 无论成功失败，都关闭加载状态
    loading.value = false;
  }
};

// 注册
const handleRegister = async () => {
  const valid = await formRef.value.validate();
  if (!valid) return;
  try {
    await register(form);
    ElMessage.success('注册成功，请登录');
  } catch (e) {}
};
</script>

<style scoped>
.login-container { height: 100vh; display: flex; justify-content: center; align-items: center; background-color: #f5f7fa; }
.login-card { width: 420px; padding: 30px; box-shadow: 0 4px 20px rgba(0,0,0,0.1); }
.login-header { text-align: center; margin-bottom: 20px; }
.login-header h2 { color: #165DFF; font-size: 30px; }
.login-form { margin-top: 20px; }
.btn-group { display: flex; gap: 10px; }
.btn-group button { flex: 1; }
</style>