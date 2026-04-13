# Copilot 使用说明（项目特定）

目的：帮助 AI 编码代理快速进入此 monorepo 并执行常见开发任务（运行、构建、路由/视图约定、代码组织、常见坑）。

- **项目类型**：pnpm + TurboRepo 的 mono-repo，前端基于 Vite + Vue 3（TypeScript）。主要应用在 `apps/web-antd`。
- **快速环境要求**：Node >= 20.12.0、pnpm >= 10.14.0（参见根目录 [package.json](package.json) 的 `engines`）。

快速命令
- 安装依赖：`pnpm install`
- 本地开发（整体 monorepo）：`pnpm run dev`（由 `turbo-run dev` 驱动）
- 仅启动 web-antd：`pnpm run dev:antd` 或 `pnpm -F @vben/web-antd run dev`
- 生产构建（整体）：`pnpm run build`
- 单独构建 web-antd：`pnpm run build:antd`
- 单元测试：`pnpm run test:unit`（执行 `vitest run --dom`）

架构要点（对 AI 有用的高频信息）
- 单体仓库结构：
  - 应用：`apps/web-antd`（UI 应用）
  - 复用包：`packages/@vben/*`（UI 组件、hooks、stores、utils 等）
  - 内部工具：`internal/*`、`scripts/*`（lint、构建脚本、部署脚本）
- 包依赖使用 workspace 协议（例如 `@vben/*: workspace:*`），更改 package 源码后需要重新安装/重建以在应用中生效。

路由与视图约定（示例）
- 路由模块化：路由由 [apps/web-antd/src/router/routes/index.ts](apps/web-antd/src/router/routes/index.ts#L1-L40) 汇总，模块位于 [apps/web-antd/src/router/routes/modules](apps/web-antd/src/router/routes/modules)。新增页面时：
  1. 在 `routes/modules` 新建模块文件，默认导出 `RouteRecordRaw[]`。
  2. 组件按惯例放在 `src/views/...`，路由中用懒加载写法：`component: () => import('#/views/xxx.vue')`。
- 路由 meta 常用字段：`icon`, `title`（使用 `$t('...')` 国际化）, `order`, `affixTab`, `hideInMenu`。示例见 [dashboard 模块](apps/web-antd/src/router/routes/modules/dashboard.ts#L1-L40)。
- 动态收集：使用 `import.meta.glob` 进行模块化加载（注意 `eager` 选项），AI 在生成新路由模块时应遵循该模式。

路径别名与国际化
- `#/*` 映射到 `apps/web-antd/src/*`（参见 [apps/web-antd/tsconfig.json](apps/web-antd/tsconfig.json#L1-L20)）。在代码生成时使用 `#/views/...`、`#/locales` 等别名。
- 国际化函数 `$t` 常被用于路由 title、页面文字（示例见路由模块）。

开发/构建注意事项（常见坑）
- 代理后端：开发服务器在 [apps/web-antd/vite.config.mts](apps/web-antd/vite.config.mts#L1-L40) 配置了 `/admin-api` 代理到 `http://localhost:48080/admin-api`，调试接口时注意代理目标。
- 自定义工具：仓库使用内部 CLI `vsh` 与 `turbo-run`，许多脚本通过这些工具封装（见根目录 `package.json` 的 scripts）。不要直接假设标准脚本存在。
- Node / PNPM 版本：请确保使用符合 `package.json` engines 的版本，CI/本地环境不一致会导致安装或构建失败。
- 组件/包改动：修改 `packages/@vben/*` 下的代码后，可能需要运行 `pnpm -w build` 或重装以在应用中生效。

测试与 E2E
- 单元：`pnpm run test:unit`（基于 `vitest`，dom 环境）
- E2E：仓库集成 Playwright/其他 E2E，通过 `turbo run test:e2e` 调用（请查看根目录脚本以获取 CI 配置）。

集成依赖与第三方库（快速参考）
- 大量使用：`ant-design-vue`, `pinia`, `vue-router`, `bpmn-js`, `tinymce` 等；这些库会在各自页面或功能模块中出现，生成替换/新增时注意对应组件/样式引入。

修改/贡献指南（给 AI 的具体建议）
- 生成文件时使用项目别名和路径约定（`#/views/..`、`#/locales`）。
- 新增路由：放到 `apps/web-antd/src/router/routes/modules` 并使用 `export default routes`。
- 若修改公共包（`packages/*`），在提交前运行根目录的 `pnpm run build` 或相关 `turbo` 任务并保证类型检查通过（`pnpm run check:type`）。

检查点（AI 每次变更前应验证）
- `pnpm install` 成功且无安装错误。
- `pnpm -F @vben/web-antd run dev` 能本地启动页面。
- `pnpm run test:unit`（关键更改触发）或 `pnpm run check:type` 通过。

如果需要我可以将这份说明合并入现有 `.github/copilot-instructions.md`（若已有），或按你的指示把它提交为新文件。请告诉我是否需要包含更多示例或覆盖 CI / release 流程细节。
