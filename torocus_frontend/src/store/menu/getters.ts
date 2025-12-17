import { GetterTree } from 'vuex';
import { IMenu, IMenuState } from '@/store/menu/types';
import { IState } from '@/store/types';

export const menuGetters: GetterTree<IMenuState, IState> = {
  // 获取第一级菜单的 key 数组
  rootMenuKeys(state): string[] {
    const arr: string[] = [];
    state.list.forEach(item => {
      if (item.key) {
        arr.push(item.key);
      }
    });
    return arr;
  },

  // 菜单列表，全部子菜单展开列表
  menus(state): IMenu[] {
    const arr: IMenu[] = [];
    state.list.forEach(item => f(item));
    return arr;

    function f(item: IMenu) {
      arr.push(item);
      if (item.children) {
        item.children.forEach(item => f(item));
      }
    }
  },

  // 获取当前选中的子菜单和其父菜单的列表
  selectedMenus(state, getter): IMenu[] {
    const arr: IMenu[] = [];
    const menus: IMenu[] = getter.menus;
    let keys = [state.selectedKey];
    const menu = menus.find(item => item.key && item.key === keys[0]);
    if (menu && menu.parentKeys) {
      keys = [...menu.parentKeys, ...keys];
    }
    keys.forEach(key => {
      const menu = menus.find(item => item.key && item.key === key);
      if (menu) {
        arr.push(menu);
      }
    });
    return arr;
  },
};
