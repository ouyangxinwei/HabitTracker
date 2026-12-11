# HabitTracker

一个以 Android 为首发平台的本地优先（Local-first）习惯管理应用。

## 项目目标

先完成一条可真实使用的最小业务闭环，再逐步扩展。首期不做账号、云同步、复杂图表和社交功能。

## 当前阶段

- [x] 项目方向与开发约束确定
- [x] 产品需求、技术方案、数据模型及开发路线文档建立
- [ ] Android 工程初始化
- [ ] 习惯创建、编辑、归档
- [ ] 今日任务与打卡
- [ ] 历史日历与基础统计
- [ ] 本地提醒
- [ ] APK 构建与基本验收

详细文档：

- [产品需求与范围](docs/PRODUCT_SPEC.md)
- [技术设计与数据模型](docs/TECHNICAL_DESIGN.md)
- [开发路线与任务清单](docs/DEVELOPMENT_PLAN.md)
- [开发规则](docs/DEVELOPMENT_RULES.md)

## 首期技术方向

- Kotlin
- Android 原生应用
- Jetpack Compose + Material 3
- Room / SQLite
- ViewModel + StateFlow
- Navigation Compose
- DataStore（轻量设置）
- WorkManager 或 AlarmManager（按提醒精度需求选择）

## 开发原则

**优先开发，测试能省则省，但不能省掉关键业务正确性。**

允许直接提交到 `main`。以小批量、可运行、可继续开发为目标，不为流程而增加分支、PR 或文档。
