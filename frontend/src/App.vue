<template>
  <div id="app">
    <el-container>
      <el-header class="app-header">
        <h1>富丽宫表白墙</h1>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
</script>

<style>
* {
  box-sizing: border-box;
}

body {
  margin: 0;
  padding: 0;
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 50%, #90caf9 100%);
  min-height: 100vh;
}

#app {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  min-height: 100vh;
}

.el-header {
  background: linear-gradient(135deg, #2196f3 0%, #1976d2 50%, #1565c0 100%);
  color: white;
  line-height: 70px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 40px;
  box-shadow: 0 4px 20px rgba(33, 150, 243, 0.3);
  position: sticky;
  top: 0;
  z-index: 1000;
  backdrop-filter: blur(10px);
}

.el-header h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 600;
  letter-spacing: 1px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.el-main {
  padding: 30px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

@media (max-width: 768px) {
  .el-header {
    padding: 0 15px;
    line-height: 60px;
  }
  
  .el-header h1 {
    font-size: 20px;
  }
  
  .el-main {
    padding: 15px;
  }
}
</style>


