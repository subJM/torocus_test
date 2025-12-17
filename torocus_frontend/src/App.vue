<!--
 * @Author: pengjie
 * @Date: 2020-08-26 15:10:19
 * @LastEditors: pengjie
 * @LastEditTime: 2020-09-11 10:29:41
 * @Description: 
 -->
<template>
  <div id="app">
    <AConfigProvider :locale="zh_CN">
      <RouterView />
    </AConfigProvider>
  </div>
</template>

<script>
  import 'moment/locale/ko';
  import 'moment/locale/zh-cn';
  import ko_KR from 'ant-design-vue/lib/locale-provider/ko_KR';
  import moment from 'moment';
  import zh_CN from 'ant-design-vue/lib/locale-provider/zh_CN';

  moment.locale('zh-cn');
  moment.locale('ko');
  export default {
    data() {
      return {
        zh_CN,
      };
    },
  };
</script>

<style lang="less"></style>
