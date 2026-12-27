# 指挥官 · 全能版 (GameBoost)

游戏加速工具 + WebView 界面 + 跨年系统通知。

## 目录结构
```
GameBoost/
├── config.json                          # 远程配置（改公告/祝福/跨年时段，无需重装）
├── app/src/main/assets/commander/index.html   # App 界面（网页）
├── app/src/main/java/.../               # Android 原生代码
│   ├── MainActivity.kt                  # WebView 容器
│   ├── Bridge.kt                        # JS↔原生桥
│   ├── NotifyUtils.kt                   # 系统通知
│   ├── BlessingManager.kt               # 跨年祝福时段判断
│   ├── MemoryUtils.kt / GameModeUtils.kt / FloatService.kt
├── .github/workflows/android-build.yml  # 自动编译
├── settings.gradle.kts / build.gradle.kts / app/build.gradle.kts
```

## 怎么改内容（不用重新编译）
改仓库根目录 `config.json` 提交即可，App 下次打开自动生效：
- `version` 版本号
- `notice` 更新公告（按版本号只弹一次）
- `blessings` 日常随机祝福（页面顶部横幅）
- `newYear` 跨年系统通知（时段内、每年只弹一次，走系统通知栏）

## 编译
推送到 GitHub 后 Actions 自动编译，绿✓ 后在 Artifacts 下载 GameBoost-debug-apk。

## 权限
通知(13+动态申请)、悬浮窗、前台服务、勿扰、清理后台进程。
