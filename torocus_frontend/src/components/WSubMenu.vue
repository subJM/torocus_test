<!--
  type menu: {
    title: string, 菜单显示的名字
    iconType: string, 菜单显示的 ant-design 图标类型
    children: [ menu ]
  }
-->

<template functional>
  <ASubMenu
    :key="props.menuInfo.key ? props.menuInfo.key : props.menuKey"
    class="m-menu-sub"
  >
    <template slot="title">
      <AIcon v-if="props.menuInfo.iconType" :type="props.menuInfo.iconType" />
      <!-- <span v-text="$t('menu.ordermg')"></span> -->
      <span>{{ props.menuInfo.title }}</span>
      <!-- {{ $t("menu.ordermg") }} -->
    </template>
    <template v-for="(item, index) in props.menuInfo.children">
      <template v-if="!item.hide">
        <!--  && (props.role =='admin' || !item.permission) -->
        <AMenuItem
          v-if="!item.children || item.hideChildren"
          :key="item.key ? item.key : props.menuKey + '-' + index"
        >
          <AIcon v-if="item.iconType" :type="item.iconType" />
          {{ item.title }}
        </AMenuItem>
        <WSubMenu
          v-else
          :key="item.key ? item.key : props.menuKey + '-' + index"
          :menu-key="item.key ? item.key : props.menuKey + '-' + index"
          :menu-info="item"
        />
      </template>
    </template>
  </ASubMenu>
</template>

<script lang="ts">
  import { Component, Prop, Vue } from 'vue-property-decorator';

  @Component
  export default class WSubMenu extends Vue {
    @Prop({
      type: String,
      required: true,
    })
    role!: string;

    @Prop({
      type: Object,
      required: true,
    })
    menuInfo!: object;

    @Prop({
      type: [String, Number],
      required: false,
    })
    menuKey?: string | number;
  }
</script>
<style lang="less" scoped>
  .m-menu-sub {
    /deep/.ant-menu-sub {
      // background: #202c63 !important;
    }
  }
</style>
