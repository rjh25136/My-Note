import httpClient from './httpClient';

// ✅ 接收 user_id 参数，动态拼接路径
export const getNotesByUserId = (userId) => {
  // 避免 userId 为 null/undefined：添加参数校验
  if (!userId) {
    return Promise.reject(new Error('用户ID不能为空'));
  }
  // 路径是 /notebook/user/用户ID，不是 /notebook/user/null
  return httpClient.get(`/notebook/user/${userId}`); 
};

// 创建笔记
export const createNote = async (note) => {
  const res = await httpClient.post('/notebook', note);
  return res.data;
};

// 更新笔记
export const updateNote = async (note) => {
  const res = await httpClient.put('/notebook', note);
  return res.data;
};

// 删除笔记
export const deleteNote = async (id, userId) => {
  const res = await httpClient.delete(`/notebook/${id}/${userId}`);
  return res.data;
};