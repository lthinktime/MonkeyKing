# MonkeyKing - 现代化 monkey 测试工具

![App Screenshot](screenshot.png)

采用Android 开发技术栈。

## 技术栈

- **语言**: Kotlin 100%
- **UI框架**: Jetpack Compose + Material Design 3
- **架构**: MVVM + Clean Architecture
- **依赖注入**: Hilt
- **数据库**: Room
- **异步处理**: Coroutines + Flow
- **导航**: Navigation Compose

## 功能特性

### ✅ 核心功能

- **应用选择**: 浏览和选择已安装应用进行测试
- **事件配置**: 灵活配置 Monkey 测试事件比例
  - 触摸事件、动作事件、轨迹球事件
  - 系统按键、应用切换、其他事件
  - 智能滑块，自动调整确保总和为 100%
- **测试参数**:
  - 按事件总数或运行时间两种模式
  - 固定延迟配置
  - 随机种子支持（可复现测试）
- **高级选项**:
  - 忽略崩溃/超时/安全异常
  - 监控原生崩溃
  - 错误后杀死进程
- **连接模式**:
  - 无线 WiFi ADB
  - USB 调试模式
- **测试报告**:
  - 完整的测试历史记录
  - 崩溃和 ANR 统计
  - 测试时长追踪
  - 报告管理（查看、删除）
- **设置界面**:
  - 主题切换（浅色/深色/跟随系统）
  - 数据管理

### 🎨 UI/UX 特点

- Material Design 3 设计语言
- 动态颜色支持（Android 12+）
- 流畅的动画和过渡
- 直观的卡片式布局
- 智能表单验证

## 项目结构

```
app/src/main/java/com/monkey/king/
├── di/                          # 依赖注入
│   ├── AppModule.kt
│   └── DatabaseModule.kt
│
├── data/                        # 数据层
│   ├── local/
│   │   └── database/           # Room 数据库
│   ├── models/                 # 数据模型
│   └── repository/             # 数据仓库
│
├── domain/                      # 业务逻辑层
│   ├── service/                # 服务
│   └── usecase/                # 用例
│
├── presentation/                # 展示层
│   ├── components/             # 可复用组件
│   ├── navigation/             # 导航
│   ├── screens/                # 界面
│   └── theme/                  # 主题
│
└── util/                        # 工具类
```

## 构建和运行

### 环境要求

- Android Studio Hedgehog | 2023.1.1+
- JDK 17
- Android SDK 34
- Minimum SDK: 24 (Android 7.0)

### 构建步骤

1. 克隆项目
```bash
git clone <repository-url>
cd MonkeyKing
```

2. 在 Android Studio 中打开项目

3. 同步 Gradle
```bash
./gradlew sync
```

4. 构建项目
```bash
./gradlew assembleDebug
```

5. 运行应用
```bash
./gradlew installDebug
```

## 使用说明

1. **选择应用**: 点击"选择测试应用"卡片，浏览并选择要测试的应用
2. **配置事件**: 使用滑块调整各类事件的比例（总和必须为 100%）
3. **设置参数**: 配置事件总数/运行时间、固定延迟等参数
4. **高级选项**: 根据需要启用忽略崩溃、超时等选项
5. **开始测试**: 点击"开始测试"按钮执行 Monkey 测试
6. **查看报告**: 在"报告"Tab 查看测试历史和详细结果

## 依赖库

```gradle
// UI
- Jetpack Compose 2024.01.00
- Material 3 1.2.0
- Navigation Compose 2.7.6

// Architecture
- Hilt 2.48
- Room 2.6.1
- ViewModel Compose
- Lifecycle Runtime Compose

// Async
- Coroutines 1.7.3

// Utils
- Coil 2.5.0 (Image Loading)
- Gson 2.10.1 (JSON)
```

## 开发计划

### 已完成 ✅
- [x] 项目基础架构
- [x] 数据库设计和实现
- [x] 测试配置界面
- [x] 应用选择器
- [x] 报告列表
- [x] 设置界面
- [x] 导航系统
- [x] Monkey 命令构建器

### 待实现 🚧
- [ ] 实时日志查看
- [ ] 图表可视化
- [ ] 截图功能
- [ ] 多设备并行测试
- [ ] 云端报告同步
- [ ] 自定义测试脚本

## 贡献

欢迎提交 Issue 和 Pull Request！

## 许可证

MIT License
