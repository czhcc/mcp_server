# 知识图谱分析平台 · UI/UX 设计语言与 Design Tokens 规范 V2.0

> 统一前端开发规范。所有子系统必须基于此文档的 Token、组件与布局纪律实现，严禁硬编码任意 CSS 值。
> 配套可视化卡：`design-tokens-visual-spec.html`（本规范即其文字版，二者编号、Token 表、章节完全对齐）。
> 版本基准：`design-tokens-visual-spec-20260807-1309.html`

---

## 目录

- PART 1 设计基础：`§1` 设计原则 · `§2` 色彩系统 · `§3` 布局网格/间距/圆角/阴影 · `§4` 排版系统
- PART 2 布局框架：`§5` 布局与核心框架 · `§6` 全局布局纪律
- PART 3 组件库：`§7` 组件库规范（`§7.1`–`§7.17`）
- PART 4 工程化：`§8` Tailwind 配置 · `§9` AI 约束指令

---

# PART 1 · 设计基础

## §1 设计原则

| # | 原则 | 说明 |
|---|---|---|
| 1 | 绝对一致性 | 间距、字体缩放、色彩、圆角必须严格绑定 Token，严禁硬编码（Hardcoding）。 |
| 2 | 信息层级化 | 依赖明度反差、字重变化与网格节奏建立视线引导，减少装饰性元素。 |
| 3 | 无障碍可访问 | 文本与背景对比度 ≥ WCAG AA（4.5:1），禁止仅依赖单一颜色传达状态。 |
| 4 | 主色克制 | 品牌蓝仅用于关键路径、高频核心操作与重点交互节点。 |
| 5 | 开箱即用 | 所有 Token 无缝映射至 Tailwind 原子类，降低跨团队协同成本。 |
| 6 | 框架结构统一 | 所有子系统必须基于统一 App Shell，严禁各模块自创布局体系。 |

---

## §2 色彩系统

**品牌主色 `#014DA4`**（HSL 212° / 99% / 32%），色相锚定科技与信任；邻近色 175°–190° 青/天蓝用于图谱关系；互补暖色 ≈32° 琥珀用于亲和力。策略：浅色清透开阔；深色采用暗夜蓝黑（`#0B1220`）降低眼疲劳；结构色低饱和、功能色高饱和。

### 2.1 浅色主题 Light Theme

中性色融入微量蓝紫（Slate 灰系），比纯灰更温润。

| Token | 值 | 角色 / 用途 |
|---|---|---|
| `--bg-base` | `#F7F9FC` | 全局最底层背景画布 |
| `--bg-surface` | `#FFFFFF` | 标准卡片 / 数据容器 / 侧栏底色 |
| `--bg-elevated` | `#FFFFFF` | 浮层容器（Modal / Popover） |
| `--bg-subtle` | `#EDF3FC` | 次级区块 / 输入框底 / Hover 高亮 |
| `--border-default` | `#E2E8F0` | 通用轻量分割线 / 容器外边框 |
| `--border-strong` | `#CBD5E1` | 悬浮态边框 / 输入框激活边框 |
| `--text-primary` | `#0F172A` | 一级标题 / 核心数据指标 |
| `--text-secondary` | `#475569` | 二级文本 / 正文 / Form Label |
| `--text-muted` | `#94A3B8` | 占位符 / 禁用态 / 次要信息 |
| `--primary` | `#014DA4` | 品牌主色 / 主要行动点 CTA |
| `--primary-hover` | `#013E83` | 主按钮 Hover（加深 10%） |
| `--primary-active` | `#012C5E` | 主按钮 Active 按下态 |
| `--primary-soft` | `#DBEAFE` | 主色高亮浅底（选中 / 节点高亮） |
| `--accent` | `#014DA4` | 智能分析 / 品牌蓝强高亮 |
| `--accent-soft` | `#DBEAFE` | 强高亮浅底（Badge / 特别标记） |
| `--danger` | `#EF4444` | 危险操作 |
| `--danger-hover` | `#DC2626` | 危险 Hover |
| `--danger-active` | `#B91C1C` | 危险 Active |

### 2.2 深色主题 Dark Theme

放弃纯黑，采用暗夜蓝黑 `#0B1220` 作基底；浮层面明度逐级抬升；深色主色提亮至 `#2C82E6` 保证 AA 对比。

| Token | 值 | 角色 / 用途 |
|---|---|---|
| `--bg-base` | `#0B1220` | 暗色最底层画布 |
| `--bg-surface` | `#111A2E` | 暗色卡片 / 仪表盘容器 |
| `--bg-elevated` | `#18233D` | 浮动层 / 弹窗面板（提高明度） |
| `--bg-subtle` | `#1A2540` | 次级输入框 / 列表 Hover |
| `--border-default` | `#243049` | 通用暗色边界线 |
| `--border-strong` | `#324263` | 激活与高亮容器边框 |
| `--text-primary` | `#E6EDF7` | 暗色主文字（高对比） |
| `--text-secondary` | `#9FB0C9` | 暗色次级正文 |
| `--text-muted` | `#6B7C99` | 暗色弱化文本 / 占位符 |
| `--primary` | `#2C82E6` | 深色提亮主色（AA 对比） |
| `--primary-hover` | `#4F9BF0` | 深色主色 Hover |
| `--primary-active` | `#5BA0F5` | 深色主色 Active |
| `--primary-soft` | `rgba(44,130,230,.18)` | 深色主色半透明背景 |
| `--accent` | `#2C82E6` | 深色强调蓝 |
| `--accent-soft` | `rgba(44,130,230,.18)` | 深色强调蓝半透明底 |
| `--danger` | `#F87171` | 危险操作（提亮） |
| `--danger-hover` | `#EF4444` | 危险 Hover |
| `--danger-active` | `#DC2626` | 危险 Active |

> **暗黑模式机制**：本系统暗黑态由 `[data-theme="dark"]` + CSS 变量自动驱动；所有颜色类名须用 §8 映射的原生类（如 `bg-surface`、`text-text-primary`），编译后即引用 `var(--*)`，**禁止**使用 Tailwind `dark:` 变体或 `bg-[var(--...)]` 任意值 / 十六进制字面量。

### 2.3 语义色 Semantic Colors

| 语义 | 500 | 50 | 700 | 场景 |
|---|---|---|---|---|
| Success 成功 | `#22C55E` | `#DCFCE7` | `#15803D` | 节点同步成功、服务正常、通过校验 |
| Warning 警告 | `#F59E0B` | `#FEF3C7` | `#B45309` | 关系异常、容量临界、风险提示 |
| Danger 危险 | `#EF4444` | `#FEE2E2` | `#B91C1C` | 节点删除、链路断开、系统错误 |
| Info 信息 | `#0EA5E9` | `#E0F2FE` | `#0369A1` | 状态说明、提示气泡、常规消息 |

### 2.3.1 强调色 Accent System

`#014DA4` 高饱和品牌蓝「活力点睛色」，用于智能推荐节点、AI 归纳徽标及全局特殊行动点，打破传统数据平台严肃感。

### 2.4 图谱节点配色 Knowledge Graph Palette

高区分度、兼顾色盲友好。约束：相邻渲染节点色相差 ≥ 30°；Hover 叠加 2px `#FFFFFF` 外描边并提升 8% 明度。

| 类别 | 颜色 | 示例实体 |
|---|---|---|
| A | `#014DA4` | 核心机构 / 企业 (Organization) |
| B | `#0EA5E9` | 人物 / 个人 (Person) |
| C | `#14B8A6` | 地理位置 / 空间 (Location) |
| D | `#F59E0B` | 事件 / 行动 (Event) |
| E | `#8B5CF6` | 概念 / 领域标签 (Concept/Tag) |
| F | `#EC4899` | 资产 / 资金账号 (Asset/Account) |
| G | `#22C55E` | 设备 / IP 节点 (Device/IP) |
| H | `#F43F5E` | 风险 / 敏感实体 (Risk Node) |

### 2.5 文本色使用规范 Text Color Usage

| 文本 | 浅色 | 深色 | 用途 |
|---|---|---|---|
| text-primary | `#0F172A` | `#E6EDF7` | 标题、核心数据 |
| text-secondary | `#475569` | `#9FB0C9` | 正文、表格、描述 |
| text-muted | `#94A3B8` | `#6B7C99` | 占位符、时间戳 |
| text-link | `#014DA4` | `#2C82E6` | 链接 |
| text-on-primary | `#FFFFFF` | `#FFFFFF` | 仅深底（主按钮）反白 |

**硬规则**
1. **严禁混用**：在彩色浅底（`primary-soft` / `accent-soft`）上，文本必须选 `text-text-primary` 或深语义字，**绝对禁止白字**。
2. **多重传达**：状态指示文本严禁仅依靠颜色区分，必须搭配图标（Icon）或显式文本标签（Badge）。

---

## §3 布局网格、间距、圆角与阴影

### 3.1 布局网格 Layout Grid

主内容区外层固定 `p-6`（24px）画布内边距；模块间 `space-y-6`（24px）纵向间距；同级卡片 `gap-6`（24px）横向间距。

### 3.2 间距系统 Spacing · 8px Grid

严禁写死非网格数值（7/11/13px 等）。

| Token | px | rem | Tailwind | 场景 |
|---|---|---|---|---|
| space-1 | 4px | 0.25rem | `p-1 / gap-1` | 图标与文字微间距、微型 Tag |
| space-2 | 8px | 0.5rem | `p-2 / gap-2` | 紧凑表单控件内距、按钮内部元素 |
| space-3 | 16px | 1.0rem | `p-4 / gap-4` | 标准卡片 Padding、仪表盘 Grid |
| space-4 | 24px | 1.5rem | `p-6 / gap-6` | 页面模块间距、侧栏组间距 |
| space-5 | 32px | 2.0rem | `p-8 / gap-8` | 画布外边距、大区块留白 |

### 3.3 圆角 Token Radius

| Token | px | Tailwind | 用途 |
|---|---|---|---|
| radius-xs | 2px | `rounded-xs` | 多选框 Checkbox、Alert 警告提示（HTML 实测 `border-radius:2px`） |
| radius-sm | 4px | `rounded-sm` | 标准按钮、Input 输入框、下拉菜单、数据表格 |
| radius-md | 8px | `rounded-md` | 中等容器（Modal/Drawer 内嵌面板、分段控件外框） |
| radius-lg | 12px | `rounded-lg` | 业务卡片、图谱控制面板 |
| radius-xl | 16px | `rounded-xl` | Modal 弹窗、大型 Drawer |
| radius-full | 9999px | `rounded-full` | 头像、胶囊 Tab、状态圆点 |

### 3.4 阴影与层级 Elevation & Shadows

浅色靠分层阴影建立深度；深色靠 `bg-elevated` 明度 + 1px 微弱描边构建空间感。

| Token | 值（浅） | 用途 |
|---|---|---|
| `--shadow-sm` | `0 1px 2px rgba(15,23,42,.06), 0 1px 3px rgba(15,23,42,.04)` | 轻量控件 / 小按钮 |
| `--shadow-md` | `0 4px 6px -1px rgba(15,23,42,.08), 0 2px 4px -2px rgba(15,23,42,.05)` | Hover 卡片 / 下拉菜单 |
| `--shadow-lg` | `0 10px 15px -3px rgba(15,23,42,.10), 0 4px 6px -4px rgba(15,23,42,.06)` | Modal 对话框 / 浮动面板 |
| ring-focus | `0 0 0 2px rgba(1,77,164,.35)` | 键盘焦点聚焦指示环 |

---

## §4 排版系统

### 4.1 字体家族 Font Family

- **font-sans（全局默认）**：`-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, "PingFang SC", "Microsoft YaHei", "Noto Sans SC", sans-serif`
- **font-mono（数字/代码）**：`"SF Mono", "Fira Code", "Cascadia Code", "JetBrains Mono", Consolas, monospace`

> **字体策略**：采用系统级字体栈，刻意不引入网络字体（Google Fonts 等）。各平台自动调用原生系统字体（macOS → SF Mono / 苹方，Windows → Cascadia Code / Consolas / 微软雅黑，Linux → Fira Code / JetBrains Mono / Noto Sans SC），跨平台零依赖。禁止 `@import` 或 `<link>` 引入网络字体。

### 4.2 字号梯度 Type Scale

| 级别 | 字号 | 行高 | 字重 | Tailwind | 场景 |
|---|---|---|---|---|---|
| Display | 32px | 40px (1.25) | Bold 700 | `text-3xl font-bold leading-10` | 统计大屏核心数字 |
| H2 | 24px | 32px (1.33) | SemiBold 600 | `text-2xl font-semibold leading-8` | 页面级大标题 |
| H3 | 20px | 28px (1.40) | SemiBold 600 | `text-xl font-semibold leading-7` | 模态框 / 独立卡片标题 |
| Title | 16px | 24px (1.50) | SemiBold 600 | `text-base font-semibold leading-6` | 分组标题 / 表单 Group 头 |
| Body-L | 16px | 24px (1.50) | Regular 400 | `text-base leading-6` | 宽松长文本阅读 |
| Body | 14px | 20px (1.43) | Regular 400 | `text-sm leading-5` | **全局默认正文 / 表单输入** |
| Body-S | 13px | 18px (1.38) | Regular 400 | `text-[13px] leading-[18px]` | 表单辅助说明 / 数据表格 |
| Caption | 12px | 16px (1.33) | Regular 400 | `text-xs leading-4` | 图谱属性 Key / 时间戳 |
| Label | 12px | 16px (1.33) | Medium 500 | `text-xs font-medium leading-4` | 表单字段标签 / Badge |

---

# PART 2 · 布局框架

## §5 布局与核心框架

### 5.1 响应式断点策略 Breakpoints

| 断点 | 最小宽度 | 侧边栏与布局行为 |
|---|---|---|
| `< 640px` | — | 侧栏转 Drawer 抽屉菜单；顶部栏仅留核心 Icon |
| sm | 640px | 侧栏强制收起为 64px 极简图标态；内容单/双列 |
| md | 768px | 侧栏允许展开至 240px；内容双列网格 |
| lg | 1024px | 标准桌面态，完整双栏；内容区支持三列卡片 |
| xl | 1280px | 大屏模式，Main 保持 100% 全宽流式布局（w-full flex-1 min-w-0），仅保留 p-6 边距 |

### 5.2 顶部导航栏 TopBar

- **结构**：左区（Logo + 品牌名 w-60）· 中区（全局搜索）· 右区（通知红点 / 主题切换 / 语言 / 后台入口），右区 `gap-3` 右对齐。
- **吸顶**：`sticky top-0 z-30`。
- **子元素**：Logo `h-8 w-8 rounded-md`；搜索套 Input(sm) `h-8`；通知 Icon Button `h-9 w-9 rounded-md` 带 `bg-danger` 未读红点；主题/语言同尺寸；头像 `rounded-full h-8 w-8`。
- **状态矩阵**：Default `bg-surface` / 深色由 `data-theme` 自动切换同 Token / 吸顶滚动叠加 `shadow-sm` / 窄屏 <640px 转 Drawer。

### 5.3 侧边菜单栏 Sidebar

- **顶部无品牌 Logo 区**，直接从分组标题开始；底部放置折叠按钮（与菜单区以分隔线隔开）。
- **菜单项**：`h-10 px-3 rounded-md gap-3`，Icon 20px；Hover `bg-subtle`，Active `bg-primary text-white`，Disabled `text-text-muted`。
- **二级菜单·下钻**：父项 Chevron `ml-auto`（展开 `rotate-90`）；子项缩进 `pl-11`、Icon 20px、高度 `h-9`；子项激活时父项自动 `font-medium` 高亮。
- **折叠按钮**：`h-9 w-9 rounded-md`；展开态 `w-60` / 收起态 `w-16`（仅 Icon，Hover Tooltip）。
- **状态记忆**：折叠态 `localStorage['app:sidebar-collapsed']`；深色 `app:theme`；选中由路由驱动。

### 5.4 App Shell 应用骨架

`TopBar (h-14 · sticky · z-30)` + `Sidebar (展开 w-60 / 收起 w-16)` + `Main (w-full min-w-0 p-4 sm:p-6 flex-1)`。所有页面必须包裹在 App Shell 中。

### 5.5 全局 Z-Index 金字塔

| Token | 值 | 用途 |
|---|---|---|
| z-toast | 100 | 全局 Toast / 提示（始终最上层） |
| z-modal | 50 | 对话弹窗 Modal |
| z-navbar | 30 | 吸顶 Header |
| z-popover | 30 | 下拉浮层 Dropdown / Popover |
| z-sidebar | 20 | 全局导航 / 侧栏 |
| z-toolbar | 10 | 工具栏 |
| z-canvas | 0 | 主画布 / 背景 |

---

## §6 全局布局纪律（强制红线）

所有功能页面必须遵守以下红线，任一违反即视为「布局失控」。每行左为 ❌ 反模式，右为 ✅ 正解。

| # | 红线 | 规则 |
|---|---|---|
| 1 | 卡片一致性 | 同类卡片必须等高、同内边距、同圆角，标签锚定同一位置；禁止各行其是。 |
| 2 | 序列与对齐 | 流程 / 步骤 / 列表节点必须等宽、等距、垂直居中；连线水平或垂直贯通对齐。 |
| 3 | 信息层级 | 单卡片强制 Header/Body/Footer 三段 + 统一间距阶梯；一屏文字层级 ≤ 3 级。 |
| 4 | 信息密度与收纳 | 单卡片信息块 ≤ 5；标签 > 3 用「+N」收纳；长列表默认折叠。 |
| 5 | 多栏等高 | 并排面板默认等高；否则明确「一栏滚动、一栏固定」，栏宽比例固定。 |
| 6 | 组件复用 | 同类 UI 只能引用统一组件，禁止裸 `<div>` 重写样式。 |
| 7 | 色彩与强调克制 | 同视图非中性高饱和色 ≤ 2 处；业务标签统一灰底，禁止彩色图标齐飞。 |
| 8 | 内容区撑满与四边距 | Main 主画布强制采用 100% 流式宽度（w-full flex-1 min-w-0），四边固定内边距 24px（p-6），严禁添加 max-w-*（如 max-w-1440px / max-w-7xl）限制画布总宽！ |

---

# PART 3 · 组件库（§7）

> **控件尺寸体系（基准 32px / md）**：按钮与输入框共用以下 CSS 变量修饰类，挂在控件根节点即可联动高度、内边距、字号。
> `:root` 默认 `--ctl-h:32px; --ctl-py:7px; --ctl-fs:14px;`
> `.ctl-xs{--ctl-h:24px;--ctl-py:3px;--ctl-fs:12px}`
> `.ctl-sm{--ctl-h:28px;--ctl-py:5px;--ctl-fs:13px}`
> `.ctl-md{--ctl-h:32px;--ctl-py:7px;--ctl-fs:14px}`
> `.ctl-lg{--ctl-h:40px;--ctl-py:10px;--ctl-fs:16px}`
> **Tailwind 映射**：xs→`h-6` / sm→`h-7` / md→`h-8` / lg→`h-10`。

---

## §7.1 按钮体系 Button System

xs / sm / md / lg 四档；Primary / Secondary / Danger 三类；五态全覆盖。

**尺寸与类型**

| 档位 | 高度 | 内边距 | 字号 | Tailwind | 字体字重 | 圆角 |
|---|---|---|---|---|---|---|
| xs | 24px | 0 8px | 12px | `h-6` | 400 | 4px (`rounded`) |
| sm | 28px | 0 12px | 13px | `h-7` | 400 | 4px |
| md | 32px | 0 14px | 14px | `h-8` | 400 | 4px |
| lg | 40px | 0 20px | 16px | `h-10` | 400 | 4px |

> 按钮 `font-weight:400`（非 600）；圆角统一 4px (`radius-xs`)。

**状态矩阵（以 md 为例）**

| 类型 | Default | Hover / Active | Focus | Disabled |
|---|---|---|---|---|
| Primary | `bg-primary` 白字 | `bg-primary-hover` + `scale(.98)` | `ring-2 ring-primary/40` | `opacity-.55` 不可点 |
| Secondary | `bg-white border border-border-strong` | `bg-subtle` + `scale(.98)` | `ring-2 ring-primary/25` | 灰底不可点 |
| Danger | `bg-danger` 白字 | `bg-danger-hover` + `scale(.98)` | `ring-2 ring-danger/40` | 灰底不可点 |

**图标按钮**：在 `.btn` 内嵌 SVG（如 `+ 新增`、`导入`），与文字 `gap-6px`。

**交互约定**：按钮点击直接生效，**不弹右下角 Toast 提示**（与 §7.8 / §7.4 一致）。

---

## §7.2 输入框 Input

Default / Hover-Focus / Error / Disabled 四态；边框 + 焦点光晕 + 辅助文本联动。

- **基准样式**：`height:var(--ctl-h)`（默认 32px），`padding:var(--ctl-py) 12px`，`border-radius:4px`，`border:1px solid var(--border-strong)`，字号 `var(--ctl-fs)`。
- **四态**：
  - Default：灰边框，placeholder `text-text-muted`。
  - Hover：`border-color: var(--text-muted)`。
  - Focus：`border-color: primary` + `box-shadow:0 0 0 2px rgba(1,77,164,.2)`。
  - Error：`border-color: danger` + 同色光晕，`color:#9F1239`，辅助文本 `text-danger`。
  - Disabled：`bg-subtle` + 灰边框 + `text-text-muted`，`cursor:not-allowed`。
- **四档尺寸**：与按钮 §7.1 体系一致（xs24 / sm28 / md32 / lg40），通过 `.input.ctl-xs/sm/md/lg` 切换。

**变体**

| 变体 | 类 | 说明 |
|---|---|---|
| 搜索框 Search Input | `.search-input` | 内嵌搜索 Icon；`focus-within` 主色光晕 |
| 搜索框+按钮 Search Attached | `.search-attached` | 左侧过滤下拉 + 输入 + 右侧主色搜索按钮（`.sa-btn`，`border-radius:0 4px 4px 0`） |
| 输入框组合 Input Group | `.input-group` | 前置/后置 `.ig-addon`（下拉：Between / Sign Up / 级联 Home / URL 协议+后缀）；`focus-within` 主色光晕；不使用 `overflow:hidden` 以便下拉浮层逃逸 |
| 远程搜索自动补全 Remote Search | `.ac-input` + `.ac-dropdown` | 右侧搜索 Icon；支持高亮匹配、键盘上下键导航、加载态、空结果态 |

**交互约定**：输入框、远程搜索操作直接生效，不弹 Toast。

---

## §7.3 卡片与数据表格 Cards & Table Rows

- **可点击卡片三态**：Hover（`shadow-md` + `translateY(-2px)`）、Active（`bg-primary-soft` + `border-2 primary`）、Disabled（`bg-subtle` 灰字）。
- **表格行反馈**：Hover `bg-subtle`；Active 行 `bg-primary-soft` + 首列 4px 主色左边条；Disabled 行灰底。
- **表格圆角**：`thead th` 首列 `border-top-left-radius:4px`、末列 `border-top-right-radius:4px`（radius-xs）。

---

## §7.4 Select 下拉选择

单选 / 多选（Tag 回显）/ 可搜索；用于图谱实体类型、关系边筛选。

- **触发器**：`.sel` 与圆角 4px、`height:var(--ctl-h)`、四档尺寸同 Input；右侧箭头 `rotate(180deg)` 表示展开。
- **浮层**：`.sel-menu`（`rounded` 4px + `shadow-lg`），单选回填并关闭，多选以 Tag 回显（× 可移除），点击空白关闭。
- **尺寸档**：单选/多选均支持 `.ctl-xs/sm/md/lg`（md=32px / lg=40px 已演示）。
- **交互约定**：选择直接生效，**不弹「已选择：xxx」Toast**。

---

## §7.5 Checkbox 多选框

- **尺寸**：sm16 / md18 / lg20（`border:1px solid var(--border-strong)`）。
- **状态**：Checked → `bg-primary` + 白勾；Indeterminate 半选 → 主色短横（绝对定位居中）；Hover → 边框加深；Disabled → 灰底。
- `.box.chk` 圆角 2px（radius-sm）。

---

## §7.6 Radio 单选框

- **单选**：互斥，Checked → 主色填充白点。Disabled 灰底。
- **分段控件 Radio.Button**：胶囊外形（`border-radius:999px`、内部 `overflow:hidden`），选中段 `bg-primary text-white`。

---

## §7.7 Switch 开关

即时生效布尔设置（实时同步、显示标签）。

- **尺寸**：sm（`w-8 h-5`）/ md（`w-11 h-6`）。
- **状态**：Off `bg-border-strong`；On `bg-primary`；Disabled 灰；`.sw::after` 圆形滑块 `shadow-sm`。
- **无障碍**：`role=switch` + `aria-checked`。

---

## §7.8 InputNumber 数字输入

阈值、权重、Top-N；min/max 限制步进。

- **基准**：`.inumb` = `height:var(--ctl-h)`（默认 32px）、`border:1px solid var(--border-strong)`、`border-radius:4px`，右侧内嵌上下步进按钮（宽 30px，上/下箭头 SVG）。
- **交互**：步进按钮 Hover（`bg-subtle` + `primary`）；达 min/max 时 `disabled` 降透明度；支持前置/后置 addon（如「权重」前缀）。
- **状态**：继承 §7.2（Focus 主色光晕、Disabled 灰底）。
- **交互约定**：点击步进直接加减，**不弹「值：xxx」Toast**。

---

## §7.9 DatePicker / RangePicker 日期选择

按时间筛选图谱快照、事件区间。

- **单日期**：触发器同 Select；弹单月日历面板（`rounded` 4px + `shadow-lg`）；今日 `primary` 字重、选中 `bg-primary` 白字、Dim 灰。
- **范围 RangePicker**：统一输入框「开始 ~ 结束」+ 双月并排面板（`.cal-range` 宽 ≥540px），顶部范围栏 + «‹ 年月 ›» 导航。
  - 范围态：起始日（非结束）`透明底 + 主色 2px 边框环`；结束日（非起始）`实心主色白字`；中间 `primary-soft` 浅蓝背景。
- **无障碍**：`role=dialog/grid`。

---

## §7.10 Slider 滑块

连续数值调节（相似度阈值、力导向强度）。

- 轨道极细线（`h-1/h-1.5`，`bg-border-default`），填充 `bg-primary`；拖柄 16px 圆形 `border-2 primary`。
- Hover 拖柄放大；Active `ring-2`；Disabled 灰不可拖（`opacity` + 灰拖柄）。

---

## §7.11 Alert 警告提示

页面/区块级状态说明，4 语义变体（info / success / warning / danger）。

- 样式：`border-radius:2px`（radius-sm）、左侧 4px 语义色边框、浅色语义底、图标 + 标题 + 描述。
- 可关闭（右上 × 按钮）。
- **纪律**：同视图 Alert ≤ 1 条；必须图标 + 文字双传达；`role=alert`。

---

## §7.12 Progress 进度条

任务进度、同步百分比；线性 + 环形。

- 线性：`h-1.5` 极细线 + `bg-primary` 填充；成功 `bg-success`、异常 `bg-danger`。
- 环形：`.ring` 44px，`border-4 bg-subtle` + `border-top-color primary`。
- 百分比 `font-mono tabular-nums`；低透明、禁止荧光粗条。

---

## §7.13 Skeleton 骨架屏

加载占位，避免布局跳动。`.sk` 浅底 + `pulse` 呼吸动画；变体：`.sk.line`（行高 12px）、`.sk.av`（40px 圆形头像占位）。

---

## §7.14 Spin 加载中

区块/整页加载、按钮 loading。三档：sm(16) / md(24) / lg(36)；按钮内 Spin 反白色描边。

---

## §7.15 Avatar 头像

实体负责人、协作者；图片/文字/图标 + 状态点 + 头像组。

- **尺寸**：xs24 / sm32 / md40 / lg48 / xl64（文字头像 `bg-primary-soft text-text-primary`）。
- **头像组**：`av-group` 重叠 `-space-x-2`，末位 `+N` 收纳（`bg-subtle text-text-secondary`）。

---

## §7.16 Statistic 统计数值

看板核心指标（节点总数、关系边数、在线率）。

- 数值 Display 梯度（`text-3xl font-bold font-mono tabular-nums`）；趋势 ↑`success` ↓`danger` 需配箭头（禁仅颜色）。

---

## §7.17 Empty 空状态

表格无数据、搜索无结果、未授权节点。图标 + 描述文本 + 可选「重置」按钮。

---

# PART 4 · 工程化

## §8 Tailwind CSS 拓展配置

```js
/** @type {import('tailwindcss').Config} */
module.exports = {
  // 已删除 darkMode: 'class'，改用 [data-theme="dark"] + CSS 变量驱动双主题
  content: ['./src/**/*.{tsx,vue,html}'],
  theme: {
    extend: {
      colors: {
        // 直接映射 CSS 变量：开发者 / AI 写 bg-surface 而非 bg-[var(--bg-surface)]
        base: 'var(--bg-base)',
        surface: 'var(--bg-surface)',
        elevated: 'var(--bg-elevated)',
        subtle: 'var(--bg-subtle)',
        border: {
          default: 'var(--border-default)',
          strong: 'var(--border-strong)',
        },
        text: {
          primary: 'var(--text-primary)',
          secondary: 'var(--text-secondary)',
          muted: 'var(--text-muted)',
        },
        primary: {
          DEFAULT: 'var(--primary)',
          hover: 'var(--primary-hover)',
          active: 'var(--primary-active)',
          soft: 'var(--primary-soft)',
        },
        accent: {
          DEFAULT: 'var(--accent)',
          soft: 'var(--accent-soft)',
        },
        danger: {
          DEFAULT: 'var(--danger)',
          hover: 'var(--danger-hover)',
          active: 'var(--danger-active)',
        },
      },
      borderRadius: { xs:'2px', sm:'4px', md:'8px', lg:'12px', xl:'16px', full:'9999px' },
      screens: { sm:'640px', md:'768px', lg:'1024px', xl:'1280px', '2xl':'1536px' },
    },
  },
}
```

> 注：`borderRadius` 各档键值与 §3.3 圆角 Token 一一对应且数值完全一致（xs=2px / sm=4px / md=8px / lg=12px / xl=16px / full=9999px）；其中 `xs=2px` 为最小圆角（Checkbox / Alert 专用），`sm=4px` 为按钮 / 输入框 / 下拉 / 表格主用。Token 后缀语义严格递增（xs < sm < md < lg < xl）。
>
> **颜色映射要点**：`colors` 已把全部 CSS 变量映射为 Tailwind 原生类，开发 / AI 直接写 `bg-surface`、`text-text-primary`、`border-border-default`、`bg-primary` 即可（编译后等于 `var(--*)`），**禁止**再写 `bg-[var(--bg-surface)]` 任意值或十六进制。已删除 `darkMode: 'class'`，双主题改由 `[data-theme="dark"]` + 变量驱动。

---

## §9 代码生成与 AI 强约束指令（System Prompt 铁律）

所有大语言模型在根据本规范生成前端代码时，必须严格遵守以下规则。违反任一条即视为不合格输出。

### 核心规则（6 条，违反即不合格）

| # | 规则 | 要点 |
| --- | --- | --- |
| 1 | **Token & 样式严控** | 颜色一律走语义 Token，须用 §8 映射的原生类（`bg-surface`、`text-text-primary`、`border-border-default`、`bg-primary`）。**禁止**写死任意 CSS 值（`h-[37px]`、`p-[13px]`）、内联 `style`、十六进制字面量（`bg-[#123456]`），以及冗余的 `bg-[var(--bg-surface)]` 任意值写法（已由原生类替代）。 |
| 2 | **暗黑模式** | 由 `[data-theme="dark"]` + CSS 变量自动驱动；原生颜色类（如 `bg-surface`）编译后即引用 `var(--*)`，随主题切换自动生效。**禁止** Tailwind `dark:` 变体。 |
| 3 | **状态完整性** | 任何控件必须包含 Hover、Active、Disabled、Focus 四态样式。 |
| 4 | **DOM 骨架红线** | 页面必须包裹在 App Shell；业务卡片统一采用三段式骨架（见下方模板），禁止用 Grid/absolute 重构卡片头部；主画布 `w-full flex-1 min-w-0`，**绝对禁止** `max-w-*` / `mx-auto`。 |
| 5 | **间距与断点** | 外层纵向仅 `space-y-6`(24px)；网格/卡片间距仅 `gap-6`(24px)；控件内部仅 `gap-2`(8px)/`gap-3`(12px)。响应式断点仅 `sm / md / lg / xl`。 |
| 6 | **A11y** | 输入框必须有 `aria-label` 或显式 `Label`；图标按钮必须包含无障碍 `Title`。 |

### 标准卡片 DOM 骨架（第 4 条强制套用）

```html
<div class="rounded-md border border-border-default bg-surface p-6 shadow-sm flex flex-col gap-4">
  <div class="flex items-center justify-between pb-3 border-b border-border-default">
    <h3 class="text-base font-semibold text-text-primary flex items-center gap-2"><!-- 标题 --></h3>
    <div class="flex items-center gap-2"><!-- 操作区 --></div>
  </div>
  <div class="flex-1"><!-- 内容区 --></div>
</div>
```

### 9.1 布局预设 Class Presets

生成代码时优先直接复用以下组合类，禁止手动重复拼装长字符串（颜色已映射为原生类：`bg-surface` / `text-text-primary` / `border-border-default` / `bg-primary`，由 §8 `tailwind.config.js` 驱动）：

| 抽象组件 | 必须使用的 Tailwind 原子类组合字符串 |
| --- | --- |
| **App Shell** | `flex h-screen overflow-hidden` |
| **App Main View** | `w-full flex-1 min-w-0 p-6 space-y-6` |
| **Standard Card** | `rounded-md border border-border-default bg-surface p-6 shadow-sm` |
| **Card Header** | `flex items-center justify-between pb-3 border-b border-border-default` |
| **Input Base** | `h-8 px-3 rounded-sm text-sm bg-surface border border-border-strong text-text-primary focus:outline-none focus:ring-2 focus:ring-primary/20` |
| **Button Primary** | `h-8 px-3.5 rounded-sm text-sm font-normal bg-primary text-white hover:bg-primary-hover active:scale-[0.98] transition-all disabled:opacity-50` |
| **Button Secondary** | `h-8 px-3.5 rounded-sm text-sm font-normal bg-surface border border-border-strong text-text-secondary hover:bg-subtle transition-all` |

---

## §10 规范标准代码范例（Few-Shot Template）

当要求生成页面或组件时，生成的代码结构、类名习惯与层级必须 100% 对齐以下范例（已改写为本规范 Token 语言：**无 `max-w`** / **无 `dark:` 变体** / **无十六进制字面量** / **无 `bg-[var(--...)]` 任意值**，颜色统一用原生映射类，暗黑态由 `data-theme` 自动驱动）：

```html
<!-- 标准知识图谱节点控制面板示例 -->
<main class="w-full flex-1 min-w-0 p-6 space-y-6">
  <!-- 顶栏控制区 -->
  <header class="flex items-center justify-between">
    <div>
      <h2 class="text-2xl font-semibold text-text-primary">图谱实体分析</h2>
      <p class="text-xs text-text-muted mt-1">实时展示核心机构与关联风险节点</p>
    </div>
    <div class="flex items-center gap-3">
      <button class="h-8 px-3.5 rounded-sm text-sm font-normal bg-surface border border-border-strong text-text-secondary hover:bg-subtle transition-all">导出数据</button>
      <button class="h-8 px-3.5 rounded-sm text-sm font-normal bg-primary text-white hover:bg-primary-hover active:scale-[0.98] transition-all">+ 新增节点</button>
    </div>
  </header>

  <!-- 内容网格区 -->
  <div class="grid grid-cols-12 gap-6">
    <!-- 左侧 8 列：主图谱容器 -->
    <section class="col-span-8 rounded-md border border-border-default bg-surface p-6 shadow-sm flex flex-col gap-4 min-h-[400px]">
      <div class="flex items-center justify-between pb-3 border-b border-border-default">
        <h3 class="text-base font-semibold text-text-primary">关系网络画布</h3>
        <span class="text-xs text-text-muted">节点数: 1,280 | 关系数: 3,420</span>
      </div>
      <div class="flex-1 bg-base rounded-sm border border-border-default flex items-center justify-center">
        <span class="text-xs text-text-muted">Canvas Rendering Area</span>
      </div>
    </section>

    <!-- 右侧 4 列：属性筛选面板 -->
    <aside class="col-span-4 rounded-md border border-border-default bg-surface p-6 shadow-sm flex flex-col gap-4">
      <div class="flex items-center justify-between pb-3 border-b border-border-default">
        <h3 class="text-base font-semibold text-text-primary">过滤与筛选</h3>
      </div>
      <div class="space-y-4">
        <div class="space-y-1.5">
          <label class="text-xs font-medium text-text-secondary">实体名称</label>
          <input type="text" placeholder="输入节点关键字..." class="w-full h-8 px-3 rounded-sm text-sm bg-surface border border-border-strong text-text-primary focus:outline-none focus:ring-2 focus:ring-primary/20">
        </div>
      </div>
    </aside>
  </div>
</main>
```

---

— 文档结束 · 知识图谱分析平台 UI/UX 设计语言与 Design Tokens 规范 V2.0 —
