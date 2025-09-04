// 正确的 vue.config.js 完整代码（无语法错误）
const { defineConfig } = require('@vue/cli-service');

module.exports = defineConfig({
  transpileDependencies: true, // 必须保留，处理ES6转译
  devServer: {
   
    port: 8081, // 可选：指定前端端口（避免和后端8080冲突）
    proxy: {
      '/api': { // 匹配所有以 /api 开头的请求
        target: 'http://localhost:8080', // 后端地址（正确）
        changeOrigin: true, // 跨域必需（正确）
        
        pathRewrite: { // 核心：删除 /api 前缀
          '^/api': '' 
        }
      }
    }
  }
});