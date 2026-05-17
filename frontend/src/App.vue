<template>
  <el-container style="height: 100vh">
    <el-header style="background: #1e88e5; color: white; display: flex; align-items: center; padding: 0 20px;">
      <h1 style="margin: 0; font-size: 24px;">外卖骑手派单系统</h1>
    </el-header>
    <el-container>
      <el-aside width="200px" style="background: #f5f5f5; padding-top: 10px;">
        <el-menu :default-active="activeMenu" router>
          <el-menu-item index="/">首页概览</el-menu-item>
          <el-menu-item index="/orders">订单管理</el-menu-item>
          <el-menu-item index="/create-order">创建订单</el-menu-item>
          <el-menu-item index="/riders">骑手管理</el-menu-item>
          <el-menu-item index="/merchants">商家管理</el-menu-item>
          <el-menu-item index="/statistics">数据统计</el-menu-item>
        </el-menu>
      </el-aside>
      <el-main style="background: #fff; padding: 20px;">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'

export default {
  name: 'App',
  setup() {
    const route = useRoute()
    const activeMenu = ref('/')

    watch(() => route.path, (newPath) => {
      activeMenu.value = newPath
    }, { immediate: true })

    return { activeMenu }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
}
</style>
