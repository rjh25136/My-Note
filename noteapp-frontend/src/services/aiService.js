import httpClient from './httpClient';

// 总结笔记
export const summarizeNote = async (content) => {
    try{
      const res = await httpClient.post('/chat/summarize', { content });
      console.log('aiService：总结请求成功，返回：', res); // 增加日志
      return res;
    }catch (error) {
     console.error('aiService：总结请求失败，错误：', error); // 强制输出
     throw error; // 必须抛出错误，否则前端try/catch无法捕获
    }
};
// 智能问答
export const askQuestion = async (params) => {
  try{
    const res = await httpClient.post('/chat/ask', params);
  // ✅ 关键：打印完整响应（包括 status、headers、data 等）
    console.log('接口返回的完整响应对象：', res); 
    // 打印响应中的 data 字段（后端返回的业务数据）
    console.log('接口返回的 response.data：', res.data); 
    return res;
  }catch (error) {
   console.error('aiService：问答请求失败，错误：', error); // 强制输出
   throw error; // 必须抛出错误，否则前端try/catch无法捕获
  }
}