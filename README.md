# HabitTracker

一个以 Android 为首发平台的本地优先（Local-first）习惯管理应用。

## 当前状态

- [x] 项目方向、产品需求与技术约束
- [x] Phase 0：Android 工程骨架与基础数据层
- [x] Phase 1：习惯创建、编辑、今日列表与打卡闭环（源码已实现，待统一验证）
- [x] Phase 2：习惯生命周期与历史（源码已实现，待统一验证）
- [ ] Phase 3：日历与统计
- [ ] Phase 4：本地提醒
- [ ] Phase 5：UI 与体验完善
- [ ] Phase 6：源码开发收尾
- [ ] Phase 7：统一构建、测试与部署

## Phase 2 已实现

- 暂停/恢复习惯；暂停状态下不能打卡。
- 归档/恢复归档；归档不删除历史打卡记录。
- 永久删除前二次确认；Room 外键级联删除关联打卡记录。
- 历史页面支持按日切换，查看当天所有习惯的完成状态。
- 历史日期允许补打卡/取消打卡；未来日期不可选择、不可打卡。
- 历史记录显示归档习惯，归档和暂停状态下的历史数据仍可查看。

## 技术栈

Kotlin、Android、Jetpack Compose + Material 3、MVVM + Repository、Room / SQLite、Navigation Compose、DataStore Preferences。

## 开发约束

- 直接在 `main` 分支开发。
- Phase 0–6 优先完成源码，不安排常规构建、部署和真机测试。
- Phase 7 集中构建、必要测试、APK 生成、安装和验收。
- 未执行的构建或测试明确标记为“未验证”，不声称已经通过。
