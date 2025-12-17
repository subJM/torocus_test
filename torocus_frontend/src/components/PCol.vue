<template functional>
  <ACol
    :gutter="props.gutter"
    :xs="24"
    :sm="24"
    :md="props.span > 9 ? 24 : 12"
    :lg="props.span"
    :xl="props.span"
    :xxl="props.span"
  >
    <slot />
  </ACol>
</template>

<script lang="ts">
  import { Component, Prop, Vue } from 'vue-property-decorator';
  @Component
  export default class WCol extends Vue {
    @Prop({
      type: Number,
      default: 24,
    })
    span!: number;

    @Prop({
      type: Number,
      default: 20,
    })
    gutter!: number;
  }
</script>

<style lang="less" scoped></style>
