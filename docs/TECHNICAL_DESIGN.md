# 技术设计与数据模型

## 1. 技术选型

| 层面 | 方案 | 说明 |
|---|---|---|
| 语言 | Kotlin | Android 主开发语言 |
| UI | Jetpack Compose + Material 3 | 不再采用 RecyclerView/XML 作为主界面方案 |
| 架构 | MVVM + Repository | UI 与数据访问分离 |
| 本地数据库 | Room / SQLite | 习惯与打卡记录的唯一数据来源 |
| 页面状态 | ViewModel + StateFlow | 单向数据流 |
| 导航 | Navigation Compose | 页面间导航 |
| 设置 | DataStore Preferences | 保存主题、周起始日等轻量设置 |
| 提醒 | AlarmManager / WorkManager | 根据精度、系统限制和可靠性要求选择 |
| 依赖注入 | 首期手动依赖组装 | 避免为小项目过早引入复杂 DI 框架 |
| 异步 | Kotlin Coroutines | 数据库与后台任务 |

版本号和 Gradle 插件版本在工程初始化时选择兼容的稳定版本，并统一管理；不在多个文件中散落版本号。

## 2. 分层结构

建议目录：

```
app/
  src/main/java/<package>/
    app/                 # Application、导航、主题、依赖组装
    core/                # 日期、通用组件、错误处理
    data/
      local/             # Room Database、DAO、Entity
      repository/        # Repository 实现
    domain/
      model/             # 业务模型
      repository/        # Repository 接口
      usecase/           # 有明确复用或业务复杂度时再建立
    feature/
      today/             # 今日首页
      habits/            # 习惯管理
      calendar/          # 日历与历史
      statistics/        # 基础统计
      settings/          # 设置与提醒
    notification/        # 通知渠道与调度
```

不要求首期为每个简单操作都创建 UseCase 类。保持边界清楚，但避免无意义的抽象。

数据流：Compose UI → ViewModel → Repository → DAO / Room。UI 不直接访问 DAO 或数据库。

## 3. 数据模型

### 3.1 Habit（习惯）

建议字段：
- id: Long，主键。
- name: String，必填，长度设置合理上限。
- description: String?。
- iconKey: String?，保存图标标识，不保存 Drawable 资源对象。
- colorArgb: Long?。
- scheduleType: enum，首期 DAILY。
- targetCountPerWeek: Int?，为后续 WEEKLY_TARGET 预留。
- isPaused: Boolean。
- createdAt: Instant / Long。
- updatedAt: Instant / Long。
- archivedAt: Instant?，非空表示已归档。
- reminderEnabled: Boolean。
- reminderTime: LocalTime 编码值或分钟数（0–1439）。
- reminderId: 稳定调度标识；也可由 habitId 稳定生成。

约束：
- name 去除首尾空格后不能为空。
- 暂停和归档是不同状态：暂停保留在活跃管理中但不参与今日任务；归档从活跃列表隐藏。
- 首期不允许创建同名限制，避免不必要的业务限制。

### 3.2 CheckIn（打卡记录）

字段：
- id: Long，主键。
- habitId: Long，外键关联 Habit。
- localDate: String，ISO-8601 日期，如 2026-12-11。
- completedAt: Long，完成时刻的 epoch millis。
- timeZoneId: String，完成时设备时区 ID，可用于审计和后续时区策略。
- note: String?，预留。

约束：
- UNIQUE(habitId, localDate)。
- habitId 建立索引。
- 删除习惯时采用数据库外键 CASCADE；归档不删除历史。
- 取消打卡就是删除对应记录，不保存 completed=false 的记录。

### 3.3 设置（DataStore）

首期可保存：
- themeMode：system / light / dark。
- weekStartsOn：默认按产品统一规则，首期可使用周一。
- onboardingCompleted：是否完成首次引导。

## 4. 日期与时区规则

- 打卡归属日由用户操作当时设备的本地日期决定。
- localDate 存为 ISO 日期字符串，不将 UTC 时间戳截断后当作本地日期。
- completedAt 保存真实时间戳；timeZoneId 保存当时设备时区。
- 今日任务查询使用当前设备本地日期。
- 用户跨时区旅行时，既有打卡日期不自动迁移；新的打卡按新的本地日期归属。
- 日期逻辑集中在 DateProvider / Clock 抽象中，避免各个 ViewModel 自行调用系统时间导致难以复现边界问题。

## 5. 关键业务逻辑

### 今日任务
查询未暂停、未归档且计划适用于今天的习惯。首期 DAILY 计划均适用。

### 打卡
在数据库事务中插入记录；唯一约束防止重复。若记录已存在则返回当前状态，不产生重复数据。

### 取消打卡
按 habitId + localDate 删除记录。数据库变化通过 Flow 自动刷新 UI。

### 连续天数
仅对每日计划计算：
- 今天已完成：从今天向前逐日检查。
- 今天未完成：从昨天向前逐日检查。
- 遇到第一个未完成的应执行日期即停止。
- 习惯创建日期之前不计入。
- 暂停日期不应被误算为漏打卡；暂停期间如何跨越连续区间，在实现前按暂停起止日期统一规则，首期可先规定暂停会中断 streak，减少歧义。
- 最长连续天数按历史完成序列计算。

### 完成率
分子为周期内已完成次数，分母为周期内应完成次数；没有应完成日期时显示空状态，不进行除零。

## 6. 提醒设计

- 通知渠道在应用启动后建立。
- 运行时请求通知权限（Android 13+）。
- 通过统一 ReminderScheduler 接口封装调度和取消。
- 习惯新增/编辑/归档/删除时由业务层触发调度更新。
- 重启恢复、时区变化和系统时间变化需要重新评估并重排提醒。
- WorkManager 周期任务通常不是精确到分钟；如果产品要求每日某一时间提醒，应评估 AlarmManager 的非精确闹钟能力及 Android 版本限制。不要仅因“定时”二字就默认使用 WorkManager。
- 不申请不必要的精确闹钟权限。

## 7. 数据库迁移

- Room schema version 必须随结构变化递增。
- 提交 schema 导出文件（如果启用 schema 导出）。
- 正式版本使用明确 Migration。
- 仅允许在纯本地开发阶段、确认数据可丢弃时使用 destructive migration；不得把它作为正式升级方案。

## 8. 错误与状态

Repository 返回可识别的结果或抛出可处理异常；ViewModel 转换为 UI 状态。至少区分加载、内容、空状态和错误状态。通知权限拒绝不应阻断打卡业务。
