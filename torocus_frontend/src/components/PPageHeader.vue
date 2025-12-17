<template>
  <APageHeader :title="title" :sub-title="subTitle" @back="handleBack" />
</template>

<script lang="ts">
  import { Component, Prop, Vue } from 'vue-property-decorator';

  @Component({
    components: {},
  })
  export default class PPageHeader extends Vue {
    @Prop({
      type: String,
      default: '返回上页',
    })
    title!: string;
    @Prop({
      type: String,
      default: '',
    })
    subTitle!: string;

    @Prop({
      type: String,
      default: null,
    })
    path!: string; //跳转路由地址

    handleBack() {
      if (this.path) {
        this.$router.push({
          name: this.path,
        });
      } else {
        this.$router.go(-1);
      }
    }
  }
</script>
<style lang="less" scoped>
  /deep/ .ant-page-header-back {
    font-size: 14px;
  }
  /deep/ .ant-page-header-heading-title {
    font-size: 14px;
    color: #202c63;
  }
</style>
