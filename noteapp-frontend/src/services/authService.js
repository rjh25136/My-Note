import httpClient from './httpClient';

// 登录
export const login = async (params) => {
  const res = await httpClient.post('/user/login', params);
  if (res.success) {
    const { id, username, token } = res.data;
    localStorage.setItem('userId', id);
    localStorage.setItem('username', username);
    localStorage.setItem('token', token);
  }
  return res;
};

// 注册
export const register = async (params) => {
  return await httpClient.post('/user/register', params);
};

// 退出登录
export const logout = () => {
  localStorage.removeItem('userId');
  localStorage.removeItem('username');
  localStorage.removeItem('token');
};