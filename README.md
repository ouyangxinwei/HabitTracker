# HabitTracker

一个以 Android 为首发平台的本地优先（Local-first）习惯管理应用。

## 项目目标

先完成完整的应用源码开发，再统一进行构建、部署和测试。开发期间优先实现业务功能，不反复切换到环境配置和设备验收。

## 当前阶段

<PRIVATE_PERSON>：项目设计与开发约束已完成，源码开发尚未开始。

- [x] 项目方向与开发约束确定
- [x] 产品需求、技术方案、数据模型及开发路线文档建立
- [ ] Phase 0：Android 工程骨架
- [ ] Phase 1：习惯创建、编辑、今日列表与打卡闭环
- [ ] Phase 2：习惯生命周期与历史
- [ ] Phase 3：日历与统计
- [ ] Phase 4：本地提醒
- [ ] Phase 5：UI 与体验完善
- [ ] Phase 6：源码开发收尾
- [ ] Phase 7：统一构建、测试与部署

## 文档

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

## 开发与验收原则

- 直接在 `main` 分支开发。
- Phase 0–6 以源码开发为主，暂不安排常规构建、部署和真机测试。
- Phase 7 集中执行构建、必要测试、APK 生成、安装和验收。
- 未执行的构建或测试明确标记为“未验证”，不声称已经通过。
- 测试可以延后，但代码质量、业务正确性和配置一致性不能省略。
