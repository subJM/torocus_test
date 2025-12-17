<!--主面板布局-->
<template>
  <AConfigProvider :locale="value === 1 ? zh_CN : value === 2 ? ko_KR : en_US">
    <ALayout class="w-layout">
      <!-- collapsedWidth="0" -->
      <!-- 左边部分 -->
      <ALayoutSider
        v-model="menuCollapsed"
        class="w-layout__sidebar"
        :trigger="null"
        breakpoint="lg"
        collapsible
      >
        <div class="w-layout__logo">
          torocus
        </div>
        <!-- 首页左侧菜单 -->
        <TMenu></TMenu>
      </ALayoutSider>

      <ALayout class="w-layout__container">
        <!-- 上面顶部部分 -->
        <ALayoutHeader class="w-layout__header">
          <AIcon
            class="w-layout__trigger"
            :type="menuCollapsed ? 'menu-unfold' : 'menu-fold'"
            @click="() => (menuCollapsed = !menuCollapsed)"
          />
          <template v-if="type == 1">
            <span
              class="w-layout__showdata">
              >
              {{ $t("home.time") }}：{{ new Date() | dateFilter }}
            </span
            </span>
            <span
              class="w-layout__showdata">
              >
              {{ $t("home.total_rate") }}：{{
                showData['rebateRate'] ? `${showData['rebateRate']}%` : '-'
              }}
            </span
            </span>
            <span
              class="w-layout__showdata">
              >
              {{ $t("home.total") }}：{{
                showData['all'] ? showData['all'] : '-'
              }}
            </span
            </span>
            <span
              class="w-layout__showdata">
              >
              {{ $t("home.company") }}：{{
                showData['admin'] ? showData['admin'] : '-'
              }}
            </span
            </span>
            <span
              class="w-layout__showdata">
              >
              {{ $t("home.level_1") }}：{{
                showData['one'] ? showData['one'] : '-'
              }}
            </span
            </span>
            <span
              class="w-layout__showdata">
              >
              {{ $t("home.level_2") }}：{{
                showData['two'] ? showData['two'] : '-'
              }}
            </span
            </span>
            <span
              class="w-layout__showdata">
              >
              {{ $t("home.user") }}：{{
                showData['userNum'] ? showData['userNum'] : '-'
              }}
            </span
            </span>
            <!-- <span>
              总公司百分比设置：10% 全部：200 总公司：2 一级承办商：5
              二级承办商：10 用户：83
            </span> -->
          </template>
          <ADropdown class="w-layout__dropdown">
            <a class="ant-dropdown-link" @click="(e) => e.preventDefault()">
              {{ userName }}
              <AIcon type="down" />
            </a>
            <AMenu slot="overlay" @click="handleMenuClick">
              <AMenuItem key="0">
                {{ $t("layout.btn_modifyloginPwd") }}
              </AMenuItem>
              <!-- <a-menu-item key="2">
                切换语言(언어 켬/끔)
              </a-menu-item> -->
              <AMenuItem key="1">
                {{ $t("layout.btn_loginout") }}
              </AMenuItem>
            </AMenu>
          </ADropdown>
          <div class="clear"/>
        </ALayoutHeader>

        <!-- 中间内容部分 -->
        <ALayoutContent ref="layoutContent" class="w-layout__content">
          <RouterView
            v-if="isRouterAlive"
            :key="$route.fullPath"
            class="w-layout__view"
          />
        </ALayoutContent>
      </ALayout>
      <!-- 修改密码 -->
      <AModal
        :title="$t('layout.btn_modifyloginPwd')"
        :visible="visible"
        :confirm-loading="loading"
        :mask-closable="false"
        @ok="handleSave"
        @cancel="handleCancel"
      >
        <AForm
          :form="uPwdform"
          :label-col="{ span: 6 }"
          :wrapper-col="{ span: 18 }"
        >
          <AFormItem label required>
            <AInput
              v-decorator="[
                'oldPwd',
                {
                  rules: [{ required: true, message: $t('layout.oldPwd') }],
                },
              ]"
              type="password"
              :placeholder="$t('layout.oldPwd')"
            />
          </AFormItem>
          <AFormItem label required>
            <AInput
              v-decorator="[
                'newPwd',
                {
                  rules: [
                    { required: true, message: $t('layout.newPwd') },
                    {
                      pattern: /^[a-zA-Z0-9]{6,8}$/,
                      message: $t('layout.newPwdMsg'),
                    },
                  ],
                },
              ]"
              type="password"
              :placeholder="$t('layout.newPwd')"
            />
          </AFormItem>
          <AFormItem label required>
            <AInput
              v-decorator="[
                'repwd',
                {
                  rules: [
                    { required: true, message: $t('layout.repwd') },
                    { validator: compareToFirstPassword },
                  ],
                },
              ]"
              type="password"
              :placeholder="$t('layout.repwd')"
            />
          </AFormItem>
        </AForm>
      </AModal>
    </ALayout>
  </AConfigProvider>
</template>

<script lang="ts">
  import 'moment/locale/en-gb';
  import 'moment/locale/ko';
  import 'moment/locale/zh-cn';
  import en_US from 'ant-design-vue/es/locale-provider/en_US';
  import ko_KR from 'ant-design-vue/es/locale-provider/ko_KR';
  import moment from 'moment';
  import zh_CN from 'ant-design-vue/es/locale-provider/zh_CN';
  moment.locale('zh-cn');
  moment.locale('ko');
  moment.locale('en-gb');
  import { adminUpdatePwd, getData, logout } from '@/api/Account';
  import { Component, Provide, Ref, Vue } from 'vue-property-decorator';
  import { IMenu } from '@/store/menu/types';
  import { namespace } from 'vuex-class';
  import ConstantField from '@/utils/ConstantFiled';
  import TMenu from '@/components/TMenu.vue'; //首页左侧菜单

  const menuModule = namespace('menu');
  enum TMenuItem {
    modifyloginPwd = '0',
    logout = '1',
  }
  @Component({
    components: { TMenu },
    filters: {
      dateFilter(value: Date) {
        if (value) {
          return moment(Number(value)).format('YYYY.MM.DD');
        }
        return '-';
      },
    },
  })
  export default class TLayout extends Vue {
    @menuModule.Getter('selectedMenus') selectedMenus!: IMenu[];
    @menuModule.Mutation('setSelectedKey') setSelectedKey!: Function;
    @Ref() readonly layoutContent!: any;
    zh_CN: any = zh_CN; //require("ant-design-vue/lib/locale-provider/zh_CN")
    ko_KR: any = ko_KR; //require("ant-design-vue/lib/locale-provider/ko_KR")
    en_US: any = en_US;
    KO: string = 'ko';
    ZH: string = 'zh-cn';
    EN: string = 'en_US';
    isK: boolean = false;
    value: number = 1;
    type: number | string = '';
    showData: any = {};

    userName: string | null = '';
    isRouterAlive: boolean = true;

    uPwdform: any = null; // form 表单
    loading: boolean = false; // 是否显示确认按钮 loading
    visible: boolean = false;
    compareToFirstPassword(rule: any, value: string, callback: any) {
      const form = this.uPwdform;
      if (value && value !== form.getFieldValue('newPwd')) {
        callback(`${this.$t('layout.checkPwd')}`);
      } else {
        callback();
      }
    }

    menuCollapsed: boolean = false; // 菜单折叠
    backTopTarget: any = () => window; // 返回顶部按钮的 target

    async getData() {
      const res = await getData();
      if (res.code != 200) {
        return this.$message.error(res.msg);
      }
      this.showData = res.data;
    }

    async handleMenuClick(e: any) {
      // console.log(e);
      const that = this;
      switch (e.key) {
        case TMenuItem.logout:
          const res = await logout();
          if (res.code !== ConstantField.RQ_SUCCESS) {
            //TODO
            return this.$message.error(res.msg);
          }
          window.localStorage.clear();
          this.$message.success(res.msg);
          window.setTimeout(function() {
            that.$router.push('/login');
          }, 500);

          break;

        case TMenuItem.modifyloginPwd:
          that.visible = true;
          break;
        case '2':
          that.isK = !that.isK;
          that.$i18n.locale = that.isK ? that.KO : that.ZH;
          window.localStorage.setItem('isK', that.isK ? 'true' : '');
          that.$message.success('切换成功！');
          // that.reload();
          // document.execCommand("Refresh");
          window.location.reload();
          break;
      }
    }

    async handleSave() {
      const that = this;
      this.uPwdform.validateFields(async (errors: Error[], value: any) => {
        if (!errors) {
          this.loading = true;
          const params: any = {
            oldPwd: value.oldPwd,
            newPwd: value.newPwd,
          };
          const res = await adminUpdatePwd(params);
          if (!res || res.code !== ConstantField.RQ_SUCCESS) {
            that.loading = false;
            return that.$message.error(res.msg);
          }
          that.$message.success(res.msg);
          this.handleCancel();
        }
      });
    }

    handleCancel() {
      this.uPwdform.resetFields();
      this.visible = false;
    }

    /**
     * 刷新子路由当前页面
     * 用法：
     * @Inject('reload') readonly reload!: Function; // 需要刷新的页面中注入reload方法
     * this.reload(); // 调用reload方法，刷新页面
     */
    @Provide('reload')
    reload() {
      this.isRouterAlive = false;
      this.$nextTick(function() {
        this.isRouterAlive = true;
      });
    }

    created() {
      this.getData();
      this.uPwdform = this.$form.createForm(this, {});
      this.isK = window.localStorage.getItem('isK') ? true : false;
      this.value =
        window.localStorage.getItem('t_language') == 'en_US'
          ? 3
          : window.localStorage.getItem('t_language') == 'ko'
          ? 2
          : 1;
      this.$i18n.locale =
        this.value === 1 ? this.ZH : this.value === 2 ? this.KO : this.EN;
      this.type = Number(window.localStorage.getItem('torocusType'));
    }
    async mounted() {
      const layoutContent: any = this.$refs.layoutContent;
      // this.backTopTarget = () => layoutContent.$el;
      this.userName = localStorage.getItem('userName');
    }
  }
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style lang="less" scoped>
  .w-layout {
    display: flex;
    flex: auto;
    flex-direction: row;
    height: calc(100vh - 1px);

    &__sidebar {
      height: 100vh;
      overflow: auto;
      box-shadow: 2px 0 6px rgba(0, 21, 41, 0.35);
      // background: #38426e;
    }

    &__my {
      color: #fff;
      font-size: 14px;
      display: flex;
      align-items: center;
      justify-content: space-around;
      padding: @padding-md 0;
      &box {
        cursor: pointer;
        // border: 1px solid @white;
        &-icon {
          display: block;
          font-size: 27px;
          margin-left: 50%;
          margin-bottom: 5px;
          transform: translateX(-50%);
        }
        div {
          text-align: center;
        }
      }
    }

    &__logo {
      height: 32px + @padding-md;
      line-height: 32px + @padding-md;
      // text-align: center;
      padding-left: 2 * @padding-md;
      border-right: 1px dotted @white;
      font-weight: bold;
      background: #202c63; //rgba(@white, 0.2)
      color: #fff;
      font-size: 20px;
      // padding: @padding-md;
    }

    &__container {
      /*display: block; // 顶部不固定*/
    }

    &__header {
      background: @white;
      // background: #202c63;
      min-height: 32px + @padding-md;
      height: auto;
      line-height: 32px + @padding-md;
      padding: 0;
      box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
      z-index: 21;
    }
    &__showdata {
      font-size: 15px;
      padding-right: 15px;
    }

    &__trigger {
      padding: @padding-md;
      font-size: 20px;
      // color: @white;
      &:hover {
        color: @primary-color;
      }
    }

    &__breadcrumb {
      margin: @padding-md 0 0;
      display: inline-block;
    }

    &__content {
      margin: 0;
      padding: 0 @padding-md;
      background: transparent;
      overflow: auto;
      background-color: #dcdce3;
    }

    &__view {
      &.ant-card,
      /deep/ .ant-card {
        border: none;
        margin-bottom: @padding-md;
      }
    }

    &__back {
      box-shadow: @box-shadow;
      border-radius: 50%;
      z-index: 30;
    }

    &__dropdown {
      float: right;
      height: 100%;
      margin-right: 20px;
      // color: @white;

      /deep/ .ant-badge-multiple-words {
        padding: 0 3px;
      }

      /deep/ .ant-badge-count {
        height: 15px;
        line-height: 15px;
        font-weight: 400;
        font-size: 10px;
      }
      /deep/ .ant-badge-count,
      .ant-badge-dot,
      .ant-badge .ant-scroll-number-custom-component {
        top: 5px;
      }
    }
  }
</style>
