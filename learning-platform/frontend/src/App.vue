<template>
  <router-view />
  <SmartAssistant />
</template>

<script setup>
// App.vue 是根组件，通过router-view渲染当前路由对应的组件
import SmartAssistant from './components/SmartAssistant.vue'
</script>

<style lang="scss">
html, body {
  margin: 0;
  padding: 0;
  height: 100%;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

#app {
  height: 100%;
}
</style> 