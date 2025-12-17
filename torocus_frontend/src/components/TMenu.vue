<!--首页左侧菜单-->
<template>
  <AMenu
    mode="inline"
    theme="dark"
    :default-selected-keys="[defaultSelectedKey]"
    :default-open-keys="defaultOpenKeys"
    :open-keys="openKeys"
    :selected-keys="[selectedKey]"
    @openChange="onOpenChange"
    @select="onSelect"
  >
    <template v-for="(item, index) in menuList">
      <template v-if="!item.hide">
        <!--  && (role ==='admin' || !item.permission)  -->
        <AMenuItem
          v-if="!item.children || item.hideChildren"
          :key="item.key ? item.key : index + ''"
        >
          <AIcon v-if="item.iconType" :type="item.iconType" />
          <span>{{ $t(item.title) }}</span>
          <!-- {{ $t("menu.ordermg") }} -->
        </AMenuItem>
        <!-- <w-sub-menu
          v-else
          :key="item.key ? item.key : index + ''"
          :menu-key="item.key ? item.key : index + ''"
          :menu-info="item"
          :role="role"
        /> -->
        <ASubMenu
          v-else
          :key="item.key ? item.key : index + ''"
          class="m-menu-sub"
        >
          <template slot="title">
            <AIcon v-if="item.iconType" :type="item.iconType" />
            <span>{{ $t(item.title) }}</span>
          </template>
          <template v-for="(i, index1) in item.children">
            <template v-if="!i.hide">
              <AMenuItem
                v-if="!i.children || i.hideChildren"
                :key="i.key ? i.key : index + '-' + index1"
              >
                <AIcon v-if="i.iconType" :type="i.iconType" />
                {{ $t(i.title) }}
              </AMenuItem>
              <!-- <w-sub-menu
                v-else
                :key="item.key ? item.key : index + '-' + index1"
                :menu-key="item.key ? item.key : props.menuKey + '-' + index"
                :menu-info="item"
              /> -->
            </template>
          </template>
        </ASubMenu>
      </template>
    </template>
  </AMenu>
</template>

<script lang="ts">
  import { Component, Vue, Watch } from 'vue-property-decorator';
  import { IMenu } from '@/store/menu/types';
  import { namespace } from 'vuex-class';
  import WSubMenu from '@/components/WSubMenu.vue';

  const menuModule = namespace('menu');

  @Component({
    components: { WSubMenu },
  })
  export default class TMenu extends Vue {
    @menuModule.State('list') menuList1!: IMenu[];
    @menuModule.State('agentList') menuList2!: IMenu[];
    @menuModule.State('secAgentList') menuList3!: IMenu[];
    @menuModule.State('openKeys') openKeys!: string[];
    @menuModule.State('selectedKey') selectedKey!: string;
    @menuModule.State('defaultOpenKeys') defaultOpenKeys!: string[];
    @menuModule.State('defaultSelectedKey') defaultSelectedKey!: string;

    @menuModule.Getter('menus') menus!: IMenu[];
    @menuModule.Getter('rootMenuKeys') rootMenuKeys!: string[];

    @menuModule.Mutation('setOpenKeys') setOpenKeys!: Function;
    @menuModule.Mutation('setSelectedKey') setSelectedKey!: Function;

    role: string | number = ''; //角色  1 管理员 2 一级代理 3 二级代理
    menuList: IMenu[] | null = null;

    @Watch('$route', {
      immediate: true,
    })
    onRouteChange() {
      const name = this.$route.name;
      const menu: IMenu | undefined = this.menus.find(
        item => item.name && item.name === name
      );
      if (menu) {
        this.setSelectedKey(menu.key);
        this.setOpenKeys(menu.parentKeys);
      }
    }

    // 菜单展开事件
    onOpenChange(openKeys: string[]) {
      const latestOpenKey: string | undefined = openKeys.find(
        key => !this.openKeys.includes(key)
      );
      let data: string[] = [];
      if (latestOpenKey) {
        if (!this.rootMenuKeys.includes(latestOpenKey)) {
          data = openKeys;
        } else {
          data = [latestOpenKey];
        }
      }
      this.setOpenKeys(data);
    }

    // 菜单选中事件
    onSelect({ key = '' } = {}) {
      const menu: IMenu | undefined = this.menus.find(
        item => item.key && item.key === key
      );
      if (menu && menu.name && this.$route.name !== menu.name) {
        this.$router.push({ name: menu.name });
      }
    }

    created() {
      this.role = Number(window.localStorage.getItem('torocusType'));
      this.menuList =
        this.role == 1
          ? this.menuList1
          : this.role == 2
          ? this.menuList2
          : this.menuList3;
    }
  }
</script>

<style lang="less" scoped>
  .ant-menu-dark,
  .ant-menu-dark .ant-menu-sub {
    // background: #38426e;
  }
</style>
