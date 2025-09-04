import axios from 'axios';
import { ElMessage } from 'element-plus';
import router from '../router';

// 创建Axios实例
const httpClient = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' }
});

// 请求拦截：添加Token
httpClient.interceptors.request.use(config => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = token;
  }
  return config;
});

// 响应拦截器：处理后端返回的响应结果，统一处理成功/失败逻辑
httpClient.interceptors.response.use(
  // 第一部分：处理服务器正常返回响应的情况（HTTP状态码2xx）
  (res) => {
    // 后端返回的数据通常包含code（状态码）、message（提示信息）、data（业务数据）
    // 这里假设后端约定：code=200表示业务处理成功，其他code表示业务失败
    if (res.data.code !== 200) {
      // 业务失败时，显示后端返回的错误信息（如"用户名已存在"）
      ElMessage.error(res.data.message);
      
      // 特殊处理：code=403表示权限不足（如token过期或无效）
      if (res.data.code === 403) {
        // 清除本地存储的token（因为已经无效）
        localStorage.removeItem('token');
        // 跳转到登录页（或首页）要求重新登录
        router.push('/');
      }
      
      // 将错误信息抛给调用方（如登录/注册组件），让它们可以进一步处理
      return Promise.reject(res.data);
    }
    
    // 业务成功时，只返回data部分（简化前端调用时的取值逻辑）
    return res.data;
  },
  // 第二部分：处理网络错误或服务器无响应的情况（如HTTP状态码4xx/5xx）
  (error) => {
    // 这种情况通常是网络中断、服务器未启动、接口地址错误等
    ElMessage.error('网络异常，请检查网络连接或后端服务是否运行');
    
    // 将错误抛给调用方，方便调试或额外处理
    return Promise.reject(error);
  }
);

export default httpClient;