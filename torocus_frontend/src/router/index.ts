import { RawLocation, Route } from 'vue-router/types/router';
import Vue from 'vue';
import VueRouter from 'vue-router';

Vue.use(VueRouter);

/**
 * 无需登录即可访问的页面，需添加
 * meta：{ noAuth: true }
 */
export const Routers = [
  {
    path: '/',
    redirect: '/login',
  },
  {
    path: '/login',
    name: 'login',
    meta: { noAuth: true, title: '登录' },
    component: () => import('@/views/Login.vue'),
  },
  {
    path: '/forgotpassword',
    name: 'forgotpassword',
    meta: { noAuth: true, title: '忘记密码' },
    component: () => import('@/views/ForgotPassword.vue'),
  },
  {
    path: '/403',
    name: '403',
    meta: { noAuth: true, title: '403' },
    component: () => import('@/views/Exception403.vue'),
  },
  {
    path: '/404',
    name: '404',
    meta: { noAuth: true, title: '404' },
    component: () => import('@/views/Exception404.vue'),
  },
  {
    path: '/500',
    name: '500',
    meta: { noAuth: true, title: '500' },
    component: () => import('@/views/Exception500.vue'),
  },
  {
    path: '/',
    component: () => import('@/components/TLayout.vue'),
    children: [
      {
        path: '/home',
        name: 'home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页' },
      },
      {
        path: '/admin',
        name: 'admin',
        component: () => import('@/views/admin/admin.vue'),
        meta: { title: '管理员管理' },
      },
      {
        path: '/agency',
        name: 'agency',
        component: () => import('@/views/agency/Agency.vue'),
        meta: { title: '代理管理' },
      },
      {
        path: '/agencyReview',
        name: 'agencyReview',
        component: () => import('@/views/agency/AgentReview.vue'),
        meta: { title: '代理审核' },
      },
      {
        path: '/agencyUser',
        name: 'agencyUser',
        component: () => import('@/views/agency/User.vue'),
        meta: { title: '代理用户管理' },
      },
      {
        path: '/rebateLog',
        name: 'rebateLog',
        component: () => import('@/views/agency/RebateLog.vue'),
        meta: { title: '游戏流水管理' },
      },
      {
        path: '/userGameList',
        name: 'UserGameList',
        component: () => import('@/views/user/UserGameList.vue'),
        meta: { title: '对战管理' },
      },
      {
        path: '/userLogs',
        name: 'UserLogs',
        component: () => import('@/views/user/UserLogs.vue'),
        meta: { title: '会员登录记录' },
      },
      {
        path: '/redPackets',
        name: 'RedPackets',
        component: () => import('@/views/user/RedPackets.vue'),
        meta: { title: '个人红包流水' },
      },
      {
        path: '/transactionRecords',
        name: 'TransactionRecords',
        component: () => import('@/views/user/TransactionRecords.vue'),
        meta: { title: '交易记录' },
      },
      {
        path: '/advertList',
        name: 'AdvertList',
        component: () => import('@/views/adverts/AdvertList.vue'),
        meta: { title: '广告设置' },
      },
      {
        path: '/adverts/:id',
        props: true,
        name: 'advertInfo',
        component: () => import('@/views/adverts/AdvertInfo.vue'),
        meta: { title: '广告详情' },
      },
      {
        path: '/userList',
        name: 'UserList',
        component: () => import('@/views/user/UserList.vue'),
        meta: { title: '用户管理' },
      },
      {
        path: '/notice',
        name: 'notice',
        component: () => import('@/views/notice/notice.vue'),
        meta: { title: '公告管理' },
      },
      {
        path: '/zchzLogs',
        name: 'zchzLogs',
        component: () => import('@/views/zchzLogs/List.vue'),
        meta: { title: '资产划转记录' },
      },
      {
        path: '/mentionAudit',
        name: 'MentionAudit',
        component: () => import('@/views/mentionAudit/MentionAudit.vue'),
        meta: { title: '提币审核' },
      },
      {
        path: '/rebate/withdrawal-config',
        name: 'WithdrawalRebateConfig',
        component: () => import('@/views/rebate/WithdrawalRebateConfig.vue'),
        meta: { title: '出금 수수료 리베이트 설정' },
      },
      {
        path: '/chat/moderation',
        name: 'ChatModeration',
        component: () => import('@/views/chat/ChatModeration.vue'),
        meta: { title: 'chatModeration.menu' },
      },
    ],
  },
];

const router = new VueRouter({
  routes: Routers,
});

// const role: string = "admin";

router.beforeEach(
  (
    to: Route,
    from: Route,
    next: (to?: RawLocation | false | ((vm: Vue) => any) | void) => void
  ) => {
    // document.title = `${to.meta.title} | torocus`;
    // if (to.meta.permission && role != "admin") {
    //   next("/404");
    // } else next();
    const isLogin = window.localStorage.getItem('sessionId');
    if (to.matched.length !== 0) {
      if (!isLogin && !to.meta.noAuth && to.name !== 'login') {
        // 未登录，并且需要登录才能访问的页面，跳转至登录页。
        next({ name: 'login' });
      } else {
        next();
      }
    } else {
      // 路由不存在，跳转至404页面。
      next({ name: '404' });
    }
  }
);

export default router;
