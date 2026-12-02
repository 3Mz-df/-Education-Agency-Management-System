import type { RouteMeta } from 'vue-router';
import type { RouteKey } from '@elegant-router/types';
import ElegantVueRouter from '@elegant-router/vue/vite';

export function setupElegantRouter() {
  return ElegantVueRouter({
    layouts: {
      base: 'src/layouts/base-layout/index.vue',
      blank: 'src/layouts/blank-layout/index.vue'
    },
    routePathTransformer(routeName, routePath) {
      const key = routeName as RouteKey;

      if (key === 'login') {
        const modules: UnionKey.LoginModule[] = ['pwd-login', 'code-login', 'register', 'reset-pwd', 'bind-wechat'];

        const moduleReg = modules.join('|');

        return `/login/:module(${moduleReg})?`;
      }

      // 避免开发服务器将/package解析成项目根目录的package.json。
      if (key === 'package') return '/packages';

      return routePath;
    },
    onRouteMetaGen(routeName) {
      const key = routeName as RouteKey;

      const constantRoutes: RouteKey[] = ['login', '403', '404', '500'];

      const meta: Partial<RouteMeta> = {
        title: key,
        i18nKey: `route.${key}` as App.I18n.I18nKey
      };

      if (constantRoutes.includes(key)) {
        meta.constant = true;
      }

      // 业务菜单的顺序和图标在生成路由时统一设置。
      const businessMeta: Record<string, Partial<RouteMeta>> = {
        home: { icon: 'mdi:monitor-dashboard', order: 1 },
        user: { icon: 'mdi:account-group-outline', order: 2 },
        course: { icon: 'mdi:book-open-page-variant-outline', order: 3 },
        package: { icon: 'mdi:package-variant-closed', order: 4 }
      };
      Object.assign(meta, businessMeta[key]);

      return meta;
    }
  });
}
