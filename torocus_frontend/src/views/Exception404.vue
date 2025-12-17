<template>
  <div class="exception">
    <h1>
      <AIcon type="warning" />
      404
    </h1>
    <h2>抱歉，你访问的页面不存在</h2>
    <AButton type="primary" @click="$router.push({ name: 'home' })">
      返回首页
    </AButton>
  </div>
</template>

<script lang="ts">
  import { Component, Vue } from 'vue-property-decorator';

  @Component
  export default class Exception404 extends Vue {}
</script>

<style lang="less" scoped></style>
