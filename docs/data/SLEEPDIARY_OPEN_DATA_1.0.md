# SleepDiary Open Data 1.0

状态：DRAFT / 未发布
用途：给 AI、办公软件、其他 CBT-I 工具、研究者阅读/导入的**通用导出投影**。
不是完整备份，不是治疗协议，不是诊断记录。

## 1. 两层数据

```text
内部：Room（规范化、事务、迁移、约束）
  ↓ 投影
外部：SleepDiary Open Data（通用、可读、可迁移）
```

- 内部 Room 继续保证完整性与恢复；
- 外部 Open Data 追求通用、可读、可映射；
- 完整备份 `BACKUP_3.2` 仍是恢复合同，不是本文件替代物。

## 2. 文件形态

推荐一个 ZIP：

```text
SleepDiary_OpenData_20261119.zip
├── manifest.json
├── README.md
├── schema/
│   └── sleepdiary-open-1.0.schema.json
├── diary/
│   ├── entries.jsonl
│   └── entries.csv
├── learning/
│   ├── progress.jsonl
│   ├── choices.jsonl
│   └── records.jsonl
├── weekly/
│   └── summaries.jsonl
└── checksums.sha256
```

也可以额外给一个单文件 `sleepdiary-open.json`，方便直接交给 AI。  
JSONL 适合列表；CSV 适合 Excel/WPS；README 适合人和 AI 理解字段。

## 3. Manifest

```json
{
  "format": "SLEEPDIARY_OPEN_DATA",
  "schemaVersion": "1.0",
  "exportedAt": "2026-11-19T10:00:00+08:00",
  "appVersion": "0.4.0",
  "locale": "zh-CN",
  "timezone": "Asia/Shanghai",
  "privacyScope": "CORE",
  "counts": {
    "diaryEntries": 365,
    "weeklySummaries": 52,
    "learningProgress": 12,
    "learningRecords": 8
  }
}
```

## 4. 日记条目

```json
{
  "sleepDate": "2026-11-18",
  "timezone": "Asia/Shanghai",
  "bedEnteredAtLocal": "2026-11-18T23:00:00",
  "trySleepAtLocal": "2026-11-18T23:20:00",
  "sleepOnsetLatencyMin": 30,
  "awakeningCount": 2,
  "wakeAfterSleepOnsetMin": 45,
  "finalAwakeningAtLocal": "2026-11-19T06:10:00",
  "outOfBedAtLocal": "2026-11-19T07:00:00",
  "sleepQuality": { "code": 3, "label": "一般" },
  "comment": "可选的特殊情况",
  "source": "USER_ESTIMATE",
  "consistencyWarning": false,
  "createdAt": "2026-11-19T07:05:00+08:00",
  "updatedAt": "2026-11-19T07:05:00+08:00"
}
```

字段字典：

| 字段 | 类型 | 说明 |
|---|---|---|
| `sleepDate` | date | 这条记录对应的睡眠日 |
| `timezone` | string | 记录时的时区 |
| `bedEnteredAtLocal` | date-time | 进入睡觉位置 |
| `trySleepAtLocal` | date-time | 开始尝试入睡 |
| `sleepOnsetLatencyMin` | int ≥0 | 估计入睡耗时（分钟） |
| `awakeningCount` | int ≥0 | 夜醒次数 |
| `wakeAfterSleepOnsetMin` | int ≥0 | 夜间清醒总时长（分钟） |
| `finalAwakeningAtLocal` | date-time | 最后醒来 |
| `outOfBedAtLocal` | date-time | 真正离床 |
| `sleepQuality.code` | 1–5 | 很差/较差/一般/较好/很好 |
| `sleepQuality.label` | string | 对应中文标签 |
| `comment` | string? | 用户可选备注；敏感 |
| `source` | enum | `USER_ESTIMATE` / `DEVICE` / `IMPORTED` |
| `consistencyWarning` | bool | 保存时用户确认过逻辑不一致提示 |
| `createdAt` / `updatedAt` | date-time | 记录时间 |

## 5. 学习数据

```json
{
  "learning": {
    "contentVersions": ["EDUCATION_CONTENT_2.0"],
    "progress": [
      {
        "contentId": "S1-01",
        "contentVersion": "EDUCATION_CONTENT_2.0",
        "state": "COMPLETED",
        "updatedAt": "2026-11-19T10:00:00+08:00",
        "completedAt": "2026-11-19T10:00:00+08:00"
      }
    ],
    "choices": [
      {
        "contentId": "S1-01",
        "contentVersion": "EDUCATION_CONTENT_2.0",
        "optionId": "B",
        "committedAt": "2026-11-19T10:00:00+08:00",
        "updatedAt": "2026-11-19T10:00:00+08:00"
      }
    ],
    "records": [
      {
        "recordId": "uuid",
        "contentId": "S1-01",
        "contentVersion": "EDUCATION_CONTENT_2.0",
        "promptId": null,
        "recordKind": "REFLECTION",
        "title": "我的想法",
        "text": "用户自己写的内容",
        "createdAt": "2026-11-19T10:00:00+08:00",
        "updatedAt": "2026-11-19T10:00:00+08:00",
        "revision": 1
      }
    ],
    "reviewStates": [
      {
        "contentId": "S1-01",
        "contentVersion": "EDUCATION_CONTENT_2.0",
        "reviewState": "SAVED_FOR_REVIEW",
        "updatedAt": "2026-11-19T10:00:00+08:00",
        "reviewedAt": null
      }
    ]
  }
}
```

- `contentId` 可能是新场景 ID，也可能是旧版内容 ID；用 `contentVersion` 区分。
- 用户文字只来自 `WorkspaceRecord`，不复制到内容目录。
- 不包含 Safety、Treatment、AppState、内容正文。

## 6. 周总结

周总结是派生数据：

```json
{
  "periodIndex": 12,
  "periodStartDate": "2026-11-12",
  "periodEndDate": "2026-11-18",
  "validEntryCount": 5,
  "avgSleepOnsetLatencyMin": 28.0,
  "avgAwakeningCount": 2.2,
  "avgWakeAfterSleepOnsetMin": 40.0,
  "avgTerminalWakefulnessMin": 25.0,
  "avgTimeInBedMin": 480.0,
  "avgSleepQuality": 3.2,
  "sourceEntryIds": ["uuid1", "uuid2"],
  "ruleVersion": "WEEKLY_1.0",
  "derived": true,
  "generatedAt": "2026-11-19T00:00:00+08:00",
  "revision": 1,
  "isCurrent": true
}
```

- `derived: true`；
- `ruleVersion` 必填；
- 原始日记仍是 source of truth；
- 不把周总结当原始数据导入。

## 7. CSV

```csv
sleepDate,timezone,bedEnteredAtLocal,trySleepAtLocal,sleepOnsetLatencyMin,awakeningCount,wakeAfterSleepOnsetMin,finalAwakeningAtLocal,outOfBedAtLocal,sleepQualityCode,sleepQualityLabel,comment,source,consistencyWarning,createdAt,updatedAt
2026-11-18,Asia/Shanghai,2026-11-18T23:00:00,2026-11-18T23:20:00,30,2,45,2026-11-19T06:10:00,2026-11-19T07:00:00,3,一般,,USER_ESTIMATE,false,2026-11-19T07:05:00+08:00,2026-11-19T07:05:00+08:00
```

- UTF-8 BOM，Excel/WPS 直接打开；
- 逗号/引号/换行按 RFC 4180 转义；
- 学习记录另有 `learning/records.csv`。

## 8. 隐私范围

| 范围 | 内容 | 用途 |
|---|---|---|
| `CORE` | 8 项日记 + 学习进度/选择 + 周总结 | AI、其他软件、研究 |
| `PERSONAL` | 备注、学习笔记、就诊问题 | 用户主动分享/医生 |
| `FULL` | 以上 + Safety + AppState + 内容版本 | 本 App 完整恢复 |

- 默认 `CORE`；
- `PERSONAL`/`FULL` 必须明确选择并提示明文隐私；
- 不自动上传；
- AI 使用意味着数据离开本机，由用户主动决定。

## 9. AI 可读性

- UTF-8；
- JSON/CSV/Markdown，不用二进制；
- 英文稳定字段名；
- 值里有 `code` + `label`；
- 时间 ISO 8601，时长带 `_min`；
- 文件内附 `README.md` + `schema.json`；
- 不把关键信息只放在不透明 ID 里。

AI 可以直接回答：

- 最近 7 天平均入睡耗时；
- 哪几天夜醒最多；
- 学习进度到哪；
- 用户在哪一节选了什么；
- 哪些笔记是用户自己写的。

## 10. 与其他 CBT-I 软件互操作

目前没有统一的 CBT-I 数据标准。我们做的是：

1. 公开 `sleepdiary-open-1.0.schema.json`；
2. 提供字段字典和示例；
3. 使用通用字段名（SOL/WASO/觉醒次数/睡眠质量）；
4. 其他软件愿意的话，按 schema 映射即可。

不能保证所有 App 直接导入；字段映射层仍然必要。  
本文档不声称已获得任何外部标准认证。

## 11. 数据量

- 一年 365 条日记约 100–200 KB JSON；
- 十年约 1–2 MB；
- 学习记录取决于用户输入；
- 不存储音频/视频/图片；
- 不需要为了体积做压缩或二进制。

## 12. 实现位置

```text
schemas/sleepdiary-open-1.0.schema.json
app/src/main/java/app/sleepdiary/offline/domain/export/opendata/
  OpenDataModels.kt
  OpenDataJson.kt
  OpenDataCsv.kt
app/src/main/java/app/sleepdiary/offline/data/export/opendata/
  OpenDataExportBuilder.kt
```

## 13. 非目标

- 不是完整备份；
- 不是治疗协议；
- 不是诊断记录；
- 不包含 Safety/Treatment，除非用户明确选择 `FULL`；
- 不替代 `BACKUP_3.2` 的严格恢复合同；
- 不承诺外部产品一定兼容。
