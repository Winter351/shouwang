# 守望

做了个梦，醒来 App 就出来了。

梦里老人走丢了，手机没电了，怎么找都找不到。醒来想：要是手机自己会发位置就好了，主号打开就能看到小号在哪。于是就有了守望。

给老人、小孩、家人朋友的位置共享 App。不用注册、不用部署服务器、不用配数据库，填同一个房间码就能用。别人复制过去，改改东西就能用。

## 为什么做这个

市面上的位置共享，要么要注册账号，要么要老人自己点开 App 操作。老人小孩哪会弄这些。

守望的想法很简单：

- 小号（老人/小孩的手机）只设置一次，后续什么都不用管
- 后台常驻、开机自启，关掉 App 也继续发位置
- 主号（家人的手机）打开就能看到小号的位置、轨迹
- 平时半小时发一次，不费电
- 电量 5% 以下，每掉 1% 发一次位置，关机前最后的位置和轨迹都留着

## 功能

- 主号 / 小号切换（一个 App，里面切换）
  - 小号界面大字极简，适合老人
  - 主号界面完整，看位置、轨迹、地图
- 房间码加入（四位以上，家人填同一个，比如手机号后四位，方便好记）
- 后台常驻 + 开机自启
- 内置地图，可放大缩小拖动，实时查看位置
- 多人显示，一个房间可以多个家人
- 电子围栏：设一个范围，离开/回到自动通知
- SOS 一键求助
- 房间内聊天
- 低电量加密发送：5% 以下每掉 1% 发一次

## 使用

1. 两台手机都装守望
2. 填同一个房间码，填名字，点「加入房间」
3. 小号选「小号」，点「开始共享」，之后不用再管
4. 主号选「主号」，打开自动显示位置，每 30 秒刷新

## 技术说明

- 安卓原生壳 + WebView 单页，无 Gradle，`build.sh` 直接打包
- 位置和聊天走公共通道 [ntfy.sh](https://ntfy.sh)，所以不用自己部署服务器
- 房间码就是钥匙，知道房间码就能看位置，别用太简单的
- 地图用 OpenStreetMap 内嵌

## 自己改

想改成自己的：

- 换名字：改 `app/AndroidManifest.xml` 的 label 和 `app/res/values/strings.xml`
- 换通道：搜代码里的 `ntfy.sh/shouwang-`，改成自己的前缀或自己的服务器
- 换发送频率：改 `LocationService.java` 里的定位间隔（默认半小时）
- 打包：`./build.sh`，需要 JDK 17 和 Android SDK 34

## 注意

- 第一次要给定位权限，选「始终允许」后台才能发
- 国产手机可能杀后台，建议把守望加到电池白名单、允许自启动
- 公共通道在国内可能不稳定，介意的可以换自己的服务器

## 想法来源

去年就有这个想法：Docker 部署，分主号跟小号，针对上岁数的老人迷路走失。主号打开就能看到小号位置，小号没电了，电量 5% 以下每 1% 发送一次。

后来想：不一定只针对老人小孩，朋友共享也挺好。也不用 Docker 那么复杂，不注册不部署，填房间码就能用，别人复制改改就能用。

然后做了个梦，醒来 App 就出来了。

---

# Shouwang (守望)

I had a dream, and when I woke up, the app was there.

In the dream, an elderly person got lost, their phone ran out of battery, and no one could find them. I woke up thinking: what if the phone sent its location by itself, and the main phone could just open and see where the other phone is? So Shouwang was born.

A location sharing app for elderly parents, kids, family and friends. No registration, no server to deploy, no database to configure. Just enter the same room code and it works. Copy it, tweak it, make it yours.

## Why

Existing location sharing apps either require accounts, or require the elderly person to open the app and tap things. They can't do that.

Shouwang is simple:

- The sub phone (elderly/kid) is set up once, then never touched again
- Runs in background, starts on boot, keeps sending even if the app is closed
- The main phone (family) opens and sees location and track
- Sends every 30 minutes normally, easy on battery
- Below 5% battery, sends every 1% drop, so the last location before shutdown is kept

## Features

- Main / Sub switch in one app
  - Sub: large text, minimal UI for elderly
  - Main: full UI with location, track and map
- Room code (4+ characters, same for family, e.g. last 4 digits of phone number)
- Background service + boot autostart
- Built-in map, zoom and drag, live location
- Multiple members in one room
- Geofence: leave/arrive notifications
- SOS button
- In-room chat
- Low battery mode: below 5%, send every 1%

## Usage

1. Install Shouwang on both phones
2. Enter the same room code and a name, tap Join Room
3. Sub phone: select Sub, tap Start Sharing, done forever
4. Main phone: select Main, opens to live location, refreshes every 30s

## Tech

- Android native shell + WebView single page, no Gradle, `build.sh` builds directly
- Location and chat go through public channel [ntfy.sh](https://ntfy.sh), no server needed
- Room code is the key, anyone who knows it can see the location, don't use a simple one
- Map via OpenStreetMap embed

## Make it yours

- Rename: `app/AndroidManifest.xml` label and `app/res/values/strings.xml`
- Change channel: search `ntfy.sh/shouwang-` in code, use your own prefix or server
- Change interval: location interval in `LocationService.java` (default 30 min)
- Build: `./build.sh`, needs JDK 17 and Android SDK 34

## Notes

- Grant location permission, choose Always Allow for background
- Some phones kill background apps, whitelist Shouwang in battery settings and allow autostart
- Public channel may be unstable in some regions, switch to your own server if needed

## Origin

I had this idea last year: Docker deployment, main and sub accounts, for elderly people getting lost. Main opens and sees sub location. Sub below 5% battery sends every 1%.

Later I thought: not just for elderly and kids, friends sharing is nice too. And no need for Docker complexity. No registration, no deployment, room code only. Copy, tweak, use.

Then I had a dream, and when I woke up, the app was there.
