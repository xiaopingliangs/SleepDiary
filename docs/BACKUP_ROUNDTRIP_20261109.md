# 备份导入/导出 Round-trip 验证

日期：2026-11-09
验证对象：

```text
D:\迅雷下载\SleepDiary_backup_20261109_210206.json   （导入前）
D:\迅雷下载\SleepDiary_backup_20261109_214058.json   （导入后重新导出）
D:\迅雷下载\SleepDiary_entries_20261109_214053.csv  （导入后 CSV）
```

## 1. 全量规范化比较

把两份 JSON 的 `exportedAtUtc` 固定为同一值后，做完整 JSON 规范化比较：

```text
normalized full canonical equal: true
sha256: dabc2b1b54d85064d2c2901ee19814418c0b9a720765d218af168241cd50b15a
```

结果：两份备份除导出时间外完全一致。

## 2. 集合计数

| 集合 | 导入前 | 导入后 |
|---|---:|---:|
| diaryEntries | 64 | 64 |
| safetyAssessments | 1 | 1 |
| weeklySummaries | 16 | 16 |
| workspaceRecords | 0 | 0 |
| inputSnapshots | 0 | 0 |
| treatmentEpisodes | 0 | 0 |
| treatmentAuditEvents | 0 | 0 |
| educationProgress | 7 | 7 |
| educationCommittedChoices | 0 | 0 |
| educationReviewStates | 0 | 0 |
| educationRecords | 0 | 0 |
| educationPositions | 1 | 1 |

逐项比较：所有集合均无新增、删除或字段变化。

## 3. CSV 对照

- CSV 行数：64
- 备份日记数：64
- 按 `id` 对照全部字段：`missing=0`，`mismatch=0`
- 包含中文 comment 字段，逐字段比较一致

结论：CSV 是导入后数据库日记的精确投影，没有丢行、串行或字段错位。

## 4. 结论

本次导入 → 重新导出是成功的，且是精确 round-trip：

- 日记、周总结、Safety、Education 状态与导入前一致；
- 没有因为恢复产生重复、缺失或字段重写；
- CSV 与备份日记一致；
- 备份仍为 `BACKUP_3.1`，未引入新字段。

注意：导入/导出没有包含本机认知联动“关闭/冷却”偏好，因为它按设计只存在本机 SharedPreferences，不进入备份。
