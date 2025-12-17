/*
 * @Author: pengjie
 * @Date: 2020-08-18 11:15:08
 * @LastEditors: pengjie
 * @LastEditTime: 2020-09-02 16:55:08
 * @Description:
 */
import './assets/less/ant-theme.less';
import './assets/less/global.less';
import './plugins/ant-design';
import 'ant-design-vue/dist/antd.css';
import 'babel-polyfill';
import App from './App.vue';
import Es6Promise from 'es6-promise';
Es6Promise.polyfill();
// @ts-ignore
import PCol from '@/components/PCol.vue';
import router from './router';
import store from './store/index';
import Vue from 'vue';
import WTable from '@/components/WTable.vue';

Vue.config.productionTip = false;
Vue.config.devtools = process.env.NODE_ENV === 'development';

// 语言配置
import VueI18n from 'vue-i18n';

Vue.use(VueI18n);

const i18n = new VueI18n({
  locale: 'zh-cn',
  messages: {
    'ko': require('./common/lang/ko'),
    'zh-cn': require('./common/lang/zh-cn'),
    'en_US': require('./common/lang/en'),
  },
});

Vue.component('WTable', WTable); //全局注册基础表格组件
Vue.component('PCol', PCol);
new Vue({
  router,
  store,
  i18n,
  render: h => h(App),
}).$mount('#app');
