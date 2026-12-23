# Materials Manager 前端模块说明

包含 `MaterialsManager.vue` 页面以及 `src/api/materials.ts` 接口封装，放置位置：

- 页面：src/views/materials/MaterialsManager.vue
- 接口：src/api/materials.ts

依赖与约定

- 使用 Vue3 + TypeScript + Element Plus
- 使用项目内 `@/utils/request` 作为 HTTP 客户端（Axios 封装）
- 当前登录用户 ID 请从全局 Store 或 `localStorage.userId` 获取（示例中做了兼容处理）

运行与集成

1. 将文件复制到 `plus-ui-5.X` 项目对应路径下。
2. 在路由注册中添加页面路由，例如：

```ts
{
  path: '/materials',
  name: 'MaterialsManager',
  component: () => import('@/views/materials/MaterialsManager.vue'),
}
```

3. 启动前端项目：

```bash
npm install
npm run dev
```

注意事项

- 接口严格按后端约定：`/materials`（GET/POST/PUT/DELETE），`/materials/upload`（POST multipart/form-data）。
- 所有请求会携带 `userId`，切勿在前端写死测试账号。
- 打开本地路径功能尝试使用 `file://` 协议，浏览器可能会阻止某些调用，生产环境建议提供后端直链或通过服务端返回可访问 URL。
