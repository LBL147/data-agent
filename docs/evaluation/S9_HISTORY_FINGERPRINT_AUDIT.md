# S9 历史工件来源与指纹专项核查

2026-12-07（Asia/Shanghai）。两份 S5 派生汇总的脱敏来源均已核实。旧索引中两条 SHA-256 与脱敏前原字节相符，当前发布文件与 `fdb2d48` 内的脱敏字节相符。按现行严格规则，这两项仍算原始字节指纹不匹配。 [机器可核查证明](../../eval/runs/s9-history-fingerprint-audit-20261207-151657/s5-provenance-proof.json)

| 核查项 | 结果 |
| --- | --- |
| S9 功能性验收 | 完整矩阵 **10/10**，F3 单项 **3/3**。 |
| 历史工件完整性 | 按原字节精确核对 339/341。其余两项的脱敏转换均有原字节、发布字节和存档指纹的双向证明。 |
| 远端与资源终态 | 第三条 SQL 的精确 MySQL 终态、HTTP 连接归还池、真实模型供应商工作结束均为**未知**。 |
| 最终严格验收 | 原矩阵记录仍为 `accepted=false`。严格规则只接受原始字节哈希匹配。 |

[完整矩阵结果](../../eval/runs/s9-f3-matrix-20261207-150400/acceptance.json) · [F3 单项证据](../../eval/runs/s9-f3-aligned-20261207-150146/f3-verification.json) · [资源证据](../../eval/runs/s9-f3-matrix-20261207-150400/acceptance-report.md)

## 来源链

1. S8 历史索引第 6、7 条按发布路径记录了 `eval/reports/S5_PRE_S8_20261203/report.md`、`summary.json` 脱敏前的 SHA-256。S8 当期的 `history-verified.json` 记录核对 341 项、变动 0 项。当前索引文件自身 SHA-256 为 `fa1de79b919f5bc5b127316816635252eb1c02966d0735c5725932263221565f`。 [原历史索引](../../eval/runs/S8-full-regression-20261205-4217f79/history-fingerprints.jsonl) · [S8 当期核对记录](../../eval/runs/S8-full-regression-20261205-4217f79/history-verified.json)
2. 在三个现存的本地 Git 工作区快照树中，同一发布路径均指向相同的脱敏前 Git 对象。逐一读出对象字节后，两份 SHA-256 都精确匹配 S8 原存档索引。它们的来源是本地快照树，在当前 `main` 和 `origin/main` 提交历史里均无对应的未脱敏对象。证明文件保留三棵快照树 ID 与两份原对象 ID。 [Git 对象来源](../../eval/runs/s9-history-fingerprint-audit-20261207-151657/s5-provenance-proof.json)
3. `fdb2d4885d94bea4b4b426f2fc0daf2434c5fa4c` 是 2026-12-05 16:53:23（UTC+08:00）的 S8 交接提交，父提交为 `ce351b2cadb44d7846a0ccd831880d3075ab1f27`。相对父提交，两份发布路径均为新增，第一次进入该提交树时已经脱敏。当前工作区文件与该提交的对象逐字节相同。 [提交与字节证明](../../eval/runs/s9-history-fingerprint-audit-20261207-151657/s5-provenance-proof.json)

| 文件 | 脱敏前 Git blob（SHA-1） | `fdb2d48` 发布 Git blob（SHA-1） |
| --- | --- | --- |
| `report.md` | `d232ef3ffaf1a4f3b943ac57e95f4429472cc195` | `d47f1f75d6fc000f1952f74fcdde2984a92d0e1f` |
| `summary.json` | `8b869d773d3021faea4611c263fa3488360b2a0d` | `20cdc3634a5f8fc34e1fcb26c5419339702af9ed` |

## 字节差异与 SHA-256

| 文件 | 脱敏前原字节／S8 存档指纹 | 当前字节／`fdb2d48` 发布版本 | 内存还原后的规范化哈希 |
| --- | --- | --- | --- |
| `report.md` | `93cd397de1755e65552a4adc362c1c4d46ac3976a5d1275439e5cd40341a292c` | `1f062bb1f0bec91298ef28c486c96553290c9796029be68aed35cf0db52674cb` | `93cd397de1755e65552a4adc362c1c4d46ac3976a5d1275439e5cd40341a292c` |
| `summary.json` | `736eaf76e6c0819082c8c2f62a545399d37e02439890c8385c70e444376ac4b5` | `8705f29b1f183d29565f7531b3184fadc8c8617eb2af5bf6d24de9b09ed28092` | `736eaf76e6c0819082c8c2f62a545399d37e02439890c8385c70e444376ac4b5` |

- `report.md` 的差异只在第 22、23、24 行，各有一处原数据库地址替换为 `<业务库地址>`。文件从 34,913 字节变成 34,922 字节。
- `summary.json` 的差异只在第 224、247、271 行，对应 JSON Pointer `/runtime/history/database/0`、`/runtime/ready/database/0`、`/runtime/native_refusal/database/0`。文件从 13,553 字节变成 13,562 字节。逐字段比较确认其余内容一致。
- 正向校验只把原字节中三处同一地址替换为占位符，得到与发布版本完全相同的字节。反向只在内存将三处占位符还原，结果与本地原对象逐字节相同。两项均未做 JSON 重排、换行转换或其他内容替换。原地址仅参与内存比较。
- 同目录其余五个历史工件 `HANDOFF.md`、`coverage.jsonl`、`failures.jsonl`、`new-results.jsonl`、`new-scores.jsonl` 均精确匹配原索引。现存 341 条索引项与最终矩阵的跑前和跑后快照逐项一致，另有 98 份 S8 受保护工件当前字节与两份快照相同。专项核查对 741 个受保护文件做了前后比对，变化为 0。 [机器证明](../../eval/runs/s9-history-fingerprint-audit-20261207-151657/s5-provenance-proof.json) · [矩阵跑前快照](../../eval/runs/s9-f3-matrix-20261207-150400/history-before.json) · [矩阵跑后快照](../../eval/runs/s9-f3-matrix-20261207-150400/history-after.json)

### 与 S5 存档目录的关系

`report-recheck` 和 `report-verified` 里的 `summary.json` 都与脱敏前发布汇总逐字节相同，并与该发布路径在历史索引中的哈希相符。两份副本路径没有独立索引行。两个目录下的 `report.md` 都是可用于对照的报告版本，其原始哈希各不相同。`report-verified/report.md` 对齐行文本后有 42 行不同，遮盖 Markdown 链接目标后行文本一致。`report-recheck/report.md` 有 53 行不同，遮盖链接目标后仍有 22 行不同。脱敏前发布版 `report.md` 的原字节以本地 Git 快照对象和 S8 原索引的匹配结果为准。 [四个存档副本的 SHA-256](../../eval/runs/s9-history-fingerprint-audit-20261207-151657/s5-provenance-proof.json)

## 严格规则与处理建议

`check_history` 直接对当前文件的 `read_bytes()` 计算 SHA-256，并与索引值作十六进制比较。它同时检查本轮跑前与跑后的字节是否变化。跑前就存在的差异可以记录，测试继续运行。最终 `accepted` 还要求完整矩阵全过且 `archive_mismatches` 为空。代码既没有读取来源证明的入口，也没有把有证据的脱敏转换认定为匹配的分支。 [匹配与运行内保护](../../eval/scripts/run-s9-validation.py#L164) · [最终判定](../../eval/scripts/run-s9-validation.py#L919)

建议先签收本专项的来源核查，保留原机器结果和这份独立证明。如果后续确认严格验收可以接纳这两项脱敏，宜在单独版本的验收记录中明确批准范围。该版本应逐文件绑定精确路径、现存索引哈希、当前原始哈希、发布提交、三处替换及还原哈希，并同时输出原始差异和已核实的脱敏。其他文件继续走原字节比较，新增差异仍按严格规则阻断。原矩阵的 `accepted=false`、失败记录、历史 SHA-256 和原证据保留供审计。本专项只交付报告和证明，是否采用新的验收口径由后续确认决定。
