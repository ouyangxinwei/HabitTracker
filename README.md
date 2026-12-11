# HabitTracker

一个以 Android 为首发平台的本地优先（Local-first）习惯管理应用。

## 当前状态

- [x] 项目方向、产品需求与技术约束
- [x] Phase 0：Android 工程骨架与基础数据层
- [x] Phase 1：习惯创建、编辑、今日列表与打卡闭环（源码已实现，待统一验证）
- [ ] Phase 2：习惯生命周期与历史
- [ ] Phase 3：日历与统计
- [ ] Phase 4：本地提醒
- [ ] Phase 5：UI 与体验完善
- [ ] Phase 6：源码开发收尾
- [ ] Phase 7：统一构建、测试与部署

## 技术栈

Kotlin、Android、Jetpack Compose + Material 3、MVVM + Repository、Room / SQLite、Navigation Compose、DataStore Preferences。

## 开发约束

- 直接在 `main` 分支开发。
- Phase 0–6 优先完成源码，不安排常规构建、部署和真机测试。
- Phase 7 集中构建、必要测试、APK 生成、安装和验收。
- 未执行的构建或测试明确标记为“未验证”，不声称已经通过。
