# S2 Step 8.5b1：BIRD 20 题候选清单

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 目标：按固定规则生成 `formula_1` 10 题 + `student_club` 10 题候选，供人工审核
- 边界：本步只生成候选，不创建正式 `subset-20.jsonl`，不修改 manifest 选题状态

## 结论摘要

- 候选共 20 题，两个 `db_id` 各 10 题，题号唯一。
- 难度配额：16 challenging、3 moderate、1 simple。
- evidence 配额：14 题有 evidence、6 题为空 evidence。
- `formula_1` 为 9 challenging + 1 moderate；`student_club` 为 7 challenging + 2 moderate + 1 simple。
- 选题只使用 `question_id/db_id/question/evidence/difficulty`，未读取或使用参考 SQL、模型结果或历史分数。
- 候选文件不包含 `SQL` 字段；重复生成结果相同。

候选文件：

```text
path=target/s2-step-8.5b1/subset-20.candidate.jsonl
size_bytes=13979
sha256=D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12
```

## 来源与选题协议

locked annotations：

```text
revision=5b256b5a9c17478f06ed6912612e9a14d17065c8
path=eval/datasets/bird/annotations/mini_dev_mysql.jsonl
sha256=4012f6afbcbe12733e64ac563192ff80d87a2664d55f41fe55a3bc71e15cfdc6
```

固定 seed：

```text
s2-subset-v1
```

分层内按以下确定性哈希升序选择：

```text
sha256("s2-subset-v1:<db_id>:<question_id>")
```

选择顺序为先 `formula_1`、后 `student_club`；每个库内按 challenging、moderate、simple，再按分层内哈希排名排序。

两个库中 moderate/simple 题均没有 evidence，因此每库 7 条 evidence 配额只能分配给 challenging 层；其余 3 条空 evidence 配额由 moderate/simple 覆盖。

| db_id | 层级 | 池大小 | 选取 |
|---|---|---:|---:|
| formula_1 | challenging / evidence | 41 | 7 |
| formula_1 | challenging / empty | 13 | 2 |
| formula_1 | moderate / empty | 1 | 1 |
| student_club | challenging / evidence | 24 | 7 |
| student_club | moderate / empty | 3 | 2 |
| student_club | simple / empty | 1 | 1 |

## formula_1 候选

### 1. question_id=292

- difficulty：`challenging`
- evidence：有
- 分层排名：1

Question：For the 2017 Italian Grand Prix, I need the list of drivers who were eliminated after the first qualifying session. Give me one row per eliminated driver with their reference name, ordered by their first-segment time from slowest to fastest. If two eliminated drivers have the same first-segment time, list the one with the lower driverId first.

Evidence：Eliminated after the first qualifying session means the driver took part in qualifying but did not go out in the second qualifying session.

### 2. question_id=282

- difficulty：`challenging`
- evidence：有
- 分层排名：2

Question：I'm writing a season review piece and need the outright quickest Q2 time of the 2017 Formula One season – the fastest single Q2 time set at any race that year. Please give me the surname of the driver who set it and the name of the race where it was set. If two drivers share that fastest Q2 time, list every one of them along with the race names.

Evidence：Q2: the second of the three qualifying sessions of a Grand Prix weekend.

### 3. question_id=278

- difficulty：`challenging`
- evidence：有
- 分层排名：3

Question：For my monthly recap I need the fastest pit stop made during any F1 race held in September 2016. Please tell me the driver's full name, the pit stop time, the name of the race where it happened, the circuit name, and the circuit location. If two or more pit stops share the fastest time, list each of them with its own driver, race, circuit name and circuit location.

Evidence：By pit stop time I mean the elapsed time of a pit stop, from the car arriving at its pit to rejoining the race.

### 4. question_id=277

- difficulty：`challenging`
- evidence：有
- 分层排名：4

Question：For the 1995 season (races held in the calendar year 1995), how many drivers set a Q1 lap time of more than two minutes - i.e., strictly longer than 2:00.000? I just need the number of drivers.

Evidence：Q1: the first of the qualifying sessions; a Q1 time is the lap time a driver set in that session.

### 5. question_id=268

- difficulty：`challenging`
- evidence：有
- 分层排名：5

Question：I'm putting together a trivia fact about Italian drivers in Formula 1. Who holds the fastest lap time set in Q3 - the third and final part of qualifying - by an Italian driver, across the sport's entire history? Please give me the driver's forename, surname, and the fastest Q3 lap time exactly as it appears in the data. Only consider drivers who have a Q3 lap time recorded for some race, and if several Italian drivers share the exact same fastest Q3 time, list all of them.

Evidence：Q3 is the third and final part of qualifying.

### 6. question_id=294

- difficulty：`challenging`
- evidence：有
- 分层排名：6

Question：For the 1957 British Grand Prix, what percentage of the drivers who took part in the race were classified finishers, rounded to two decimals? By classified finisher I mean a driver whose race record shows them finishing the race, whether on the lead lap or one or more laps behind the winner. I just need the one percentage figure.

Evidence：classified finisher: a driver whose race record shows them finishing the race, whether on the lead lap or one or more laps behind the winner

### 7. question_id=258

- difficulty：`challenging`
- evidence：有
- 分层排名：7

Question：I'm writing an article about the Italian Grand Prix and want to know which first names recur among the drivers who finished second in that race. For every forename carried by two or more runners-up of the Italian Grand Prix across all its editions in the data, please give me one row with the forename and the number of runners-up who carried it. Order the rows from the most runners-up to the fewest, and alphabetically by forename when two forenames are tied. Leave out any forename held by only one runner-up.

Evidence：A runner-up is the driver who finished second in an edition of the Italian Grand Prix.

### 8. question_id=241

- difficulty：`challenging`
- evidence：空
- 分层排名：1

Question：What percentage of Lewis Hamilton's recorded race entries from 2010 onward were not victories? Round to two decimals.

Evidence：无

### 9. question_id=246

- difficulty：`challenging`
- evidence：空
- 分层排名：2

Question：From 2000 through 2005, what percentage of race results were by drivers born before 1985 who completed more than 50 laps?

Evidence：无

### 10. question_id=242

- difficulty：`moderate`
- evidence：空
- 分层排名：1

Question：Which driver won the most recorded races? Give their first name, last name, nationality, and highest recorded driver-standings points total.

Evidence：无

## student_club 候选

### 11. question_id=322

- difficulty：`challenging`
- evidence：有
- 分层排名：1

Question：I'm reconciling what we budgeted for September events against what we actually spent. Can you give me the total amount budgeted for the September 2019 events that served pizza? By September 2019 I mean events dated September 1 through September 30, 2019. An event counts as having served pizza if pizza was among the expenses booked to it. Please include every budget line for those events, whatever the category - not just the food lines. All I need back is the single dollar figure for that total.

Evidence：A pizza expense means an expense whose description is Pizza.

### 12. question_id=330

- difficulty：`challenging`
- evidence：有
- 分层排名：2

Question：I'm putting together the end-of-term spending review. Who bought the most different kinds of items in October or November 2019? Please give me that member's full name, how many different kinds of items they bought in those two months, and their total spending in dollars over the same period. If two members tie for the most kinds, list every tied member with their kind count and spending.

Evidence：An item is one of the individual things a purchase covered, such as a pizza or a bottle of water.

### 13. question_id=307

- difficulty：`challenging`
- evidence：有
- 分层排名：3

Question：I'm putting together our year-end budget summary. How much did we collect in membership dues, in total dollars, from the students who attended the Football game? Membership dues are the payments recorded under the source 'Dues'.

Evidence：membership dues: payments recorded under the source 'Dues'

### 14. question_id=327

- difficulty：`challenging`
- evidence：有
- 分层排名：4

Question：I'm wrapping up the October Meeting and need the final numbers broken down by what we actually bought, not just by budget category. For every item bought with approved money for the October Meeting, can you give me: the item's name, the budget category of the purchase that included the item, and the total cost in dollars of the approved October Meeting purchases that included the item? Only expenses marked as approved count - an expense without an approval mark doesn't. If an item was included in approved purchases recorded under more than one budget category, give me one row per category. Costs should be plain sums in US dollars with no rounding, and please sort the list by category and then by item name.

Evidence：An item is a single thing bought with club money, such as water, pizza or posters. A purchase is an expense recorded for the event.

### 15. question_id=310

- difficulty：`challenging`
- evidence：有
- 分层排名：5

Question：For every budget review event the club has held, can you give me the event name, its location, and the number of members who attended? I need this for the year-end report.

Evidence：'Budget' is the club's event type for its budget review events, such as the Fall Budget Review and the Spring Budget Review.

### 16. question_id=314

- difficulty：`challenging`
- evidence：有
- 分层排名：6

Question：I'm finalizing the semester wrap-up report and need one number: how many different kinds of things the club bought for events that went over budget this semester. A few things to keep in mind: an event counts as over budget if, in at least one of its budgeted categories, we spent more than we budgeted for that category - the budgeted amount minus what was actually spent came out below zero. Also, a single purchase can cover several kinds of things at once, and the purchase description lists what it bought, so make sure each kind is counted. The answer should cover the whole semester shown in the records, and I just need the single integer count, nothing else.

Evidence：went over budget: a budgeted category of the event ended with more spent than was budgeted for it, i.e. the amount budgeted minus the amount spent is below zero; kind of thing: a type of item bought, like water, pizza or posters

### 17. question_id=305

- difficulty：`challenging`
- evidence：有
- 分层排名：7

Question：I'm putting together a financial overview for the college that houses the Electrical and Computer Engineering Department. For each department of that college, can you tell me the total dues the club actually received from that department's enrolled members who took part in the club's events, in dollars? Please include every department of the college, showing zero if we received no such dues from it. Just the department name and the total dues per department.

Evidence：'Dues' is the income source label for membership dues a member pays to the club; 'Member' is the club position of an enrolled member, as opposed to officer or inactive positions.

### 18. question_id=296

- difficulty：`moderate`
- evidence：空
- 分层排名：1

Question：What is the total amount spent on Student Club events in 2019 minus the total spent on events in 2020?

Evidence：无

### 19. question_id=300

- difficulty：`moderate`
- evidence：空
- 分层排名：2

Question：List the name of students that have attended more than 7 events.

Evidence：无

### 20. question_id=297

- difficulty：`simple`
- evidence：空
- 分层排名：1

Question：What note was recorded for the fundraising proceeds received on September 14, 2019?

Evidence：无

## 初步可读性检查

- 20 题均有非空题目。
- 20 个 `question_id` 全部唯一，且均存在于锁定的 annotations。
- 未发现候选 JSONL 缺失目标映射或 evidence 标志。
- 题目复杂度保持原始数据分布，没有为了“更容易出分”而删除长题或 challenging 题。
- 本报告只做可读性和结构初筛；最终语义合理性仍需用户审核。

## 确定性验证

- 使用同一 seed、同一排序规则和同一输入重复构建，候选字节流一致。
- 候选文件 13,979 bytes，SHA-256 为 `D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12`。
- 候选 JSONL 字段不包含 `SQL`，报告中也不包含参考 SQL。
- 未连接数据库、未操作 Docker、未调用 LLM、未执行参考 SQL。

## 验收状态

`ACCEPTED_2026-11-28`

用户已明确回复「验收通过 Step 8.5b1」。本结论覆盖候选生成、分层配额、确定性、无参考 SQL 泄露和审核材料完整性；不表示 `subset-20.jsonl` 已冻结。只有用户另行批准 Step 8.5b2 后，才写正式子集、更新 manifest 选题状态和进入 8.6。
