# 志于学 Android

原生壳 + WebView，直接复用现有 Spring Boot 站点与端口（默认 `8090`）。应用名与图标与网页一致：「志于学」。

## 方案说明

采纳「快速落地」路线并做了一点增强：

- 列表 / 文章 / 编辑 / 公式 / 代码高亮：全部走现有前端页面（零二次渲染）
- 顶栏：返回、刷新、服务器地址设置
- 上传：WebView 文件选择器（作者发文可用）
- JWT / localStorage：与浏览器一致，登录态保存在 WebView 中
- 默认地址：模拟器 `http://10.0.2.2:8090`；真机请改为电脑局域网 IP；线上可填 `https://你的域名`

不另起一套原生富文本，避免 TipTap / KaTeX / 代码块样式漂移。

## 两种版本（Product Flavors）

| Flavor | 应用名 | 默认地址 | 说明 |
| --- | --- | --- | --- |
| `server` | 志于学 | `https://zhangjingliang.com` | 线上服务器版（推荐发布） |
| `local` | 志于学·本地 | `http://10.0.2.2:8090` | 本机/局域网调试 |

Android Studio 左上角 Build Variants 选 `serverDebug` 或 `localDebug` 再 Run。

命令行（需 JDK 17/21，勿用 Studio 自带 JDK 25）：

```bash
# 服务器版
gradle :app:assembleServerDebug
# 本地版
gradle :app:assembleLocalDebug
```

产物示例：`app/build/outputs/apk/server/debug/app-server-debug.apk`

## 环境

1. 安装 [Android Studio](https://developer.android.com/studio)（自带 SDK）
2. 本机或服务器先启动博客：`java -jar tech-blog-server-1.0.0.jar`（监听 `0.0.0.0:8090`）
3. **Windows 注意**：工程路径不要含中文。可直接打开桌面上的 `zhiyuxue-android`（从本目录复制），或在任意纯英文路径打开本工程。若必须放在中文目录下，已在 `gradle.properties` 开启 `android.overridePathCheck=true`。
4. 用 Android Studio 打开工程目录

## 运行

1. `File → Open` 选择 `tech-blog/android`
2. 等待 Gradle Sync
3. 选模拟器或真机 → Run

### 真机调试

手机与电脑同一 Wi‑Fi，应用内点右上角设置，填写例如：

```text
http://192.168.0.100:8090
```

### 线上

```text
https://zhangjingliang.com
```

无需改后端 CORS：页面与 API 同源加载。

## 打包 APK

Android Studio：`Build → Build Bundle(s) / APK(s) → Build APK(s)`  
或命令行（需已装 SDK，并配置 `local.properties` 中 `sdk.dir`）：

```bash
cd android
./gradlew :app:assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

## 目录

```
android/
├── app/                 # 应用模块
├── gradle/
├── build.gradle.kts
└── README.md
```

## 后续可演进（未做）

若以后要更深原生体验，可再拆：Compose 列表 + WebView 仅承载文章详情；离线缓存、推送等按需加。当前版本优先保证与网页功能一致、可维护。
