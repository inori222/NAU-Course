# 南京审计大学页面适配说明

## 样本来源和边界

用户提供了两个脱敏 HTML：顶层学生页面包含 `iframe#FrameContent`，iframe 内含课程列表 `table#content` 与课表网格 `table#kb`。脱敏后的 iframe 样本保存在 `app/src/test/resources/sample_nau_timetable.html`，共有 11 行课程、18 条排课；用户原始文件仍保留在项目根目录并被 `.gitignore` 忽略。

学生页面的 URL 查询参数可能属于登录会话，不保存、不提交、不硬编码。应用从[学校公开登录首页](https://jwc.nau.edu.cn/)进入，用户自行认证。

2026-12-02 匿名 GET 检查与用户提供的报错一致：教务首页链接到 `http://cas.nau.edu.cn/authserver/logi`，相同路径使用 HTTPS 返回 404。教务站自己的 `/login_single.aspx` 匿名回跳指向 CAS 的 `/authserver/login`。对这个完整路径和原始 service 使用 HTTPS 返回 200，登录表单目标也使用 HTTPS。WebView 仅对这两条路径、原始教务 service 和主窗口 GET 导航修正入口。登录后的强制改密及带票据回跳仍需真实账户验证。

`network_security_config.xml` 只为历史统一认证入口 `sso.nau.edu.cn` 和教务回跳 `jwc.nau.edu.cn` 保留精确主机名的 HTTP 例外。CAS 主机走 HTTPS。HTTP 页面会向用户提示明文传输风险。

## 已依据样本实现

- `NauDomCapture` 在教务站当前文档或同源 `FrameContent` 内识别课表表头，仅读取学期标题和课程表格。考试导入读取已识别的考试表格。两种导入遇到密码表单都会跳过。
- `NauStudentPageAdapter` 用课程列表标题和结构判断页面，将每个时间 span 解析为一条排课；从同一行读取课程和教师，并从当前时间前的地点文本读取地点。
- 学期标题形如 `2026-2027学年第一学期`，转换为本地稳定 code `2026-2027-1`；该 code 是应用内部标识，不假称学校接口编码。
- 样本的 `1-16之双周`、`1-18之单周`、`第10周` 由周次解析器处理。星期、起止节次和地点按真实样本字段提取。
- 导入保存为 Room 事务，只有用户确认后才覆盖已有学期；局部损坏记录会产生 warnings，空结果不写库。

## 样本覆盖和未确认事项

自动测试使用静态脱敏样本验证 18 条排课、单双周、连堂、不同地点、教师、缺失字段、重复、冲突、错误网页和空结果，并验证本地数据库保存及回滚。

静态样本没有 iframe 的原始 src 和页面 JavaScript。用户反馈 Android 16 上手动执行零高度页面布局修复后可以查看并导入课表，同源 iframe 在该次诊断中可读取。自动触发版本、其他设备、学期切换、重新导入确认、重启及断网查看仍需进一步验证；若 iframe 跨域，需在不绕过浏览器同源策略的前提下进一步设计。

[学校公开课表查询](https://jwc.nau.edu.cn/coursearrangeInfosearch.aspx)列出 13 节上课时间，应用当前以该表为默认；是否适用于特定校区需用户核对。课表显示节数可在设置中调整，但具体的每节起止时间尚不支持由用户修改。
