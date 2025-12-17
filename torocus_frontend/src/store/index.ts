import { IState } from '@/store/types';
import { menu } from '@/store/menu/index';
import Vue from 'vue';
import Vuex, { StoreOptions } from 'vuex';

Vue.use(Vuex);

const store: StoreOptions<IState> = {
  modules: {
    menu,
  },
};
export default new Vuex.Store<IState>(store);
