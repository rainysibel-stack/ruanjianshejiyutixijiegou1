# 智慧校园能耗监测与管理平台 (Smart Campus Energy Monitoring System)

## 项目简介
本项目是一个基于 Spring Boot + Vue 3 的全栈应用，旨在模拟和管理校园内的智能电表设备。系统能够实时采集、存储能耗数据（电压、电流、功率），并具备异常告警功能。

## 技术栈
- **后端**: Spring Boot 2.7, Spring Data JPA, Spring Security, JWT
- **前端**: Vue 3, Vite, Element Plus, ECharts, Axios
- **数据库**: MySQL 5.7/8.0
- **设计模式**: 
  - **策略模式 (Strategy Pattern)**: 用于不同时间段（白天/夜间）的功率模拟算法。
  - **观察者模式 (Observer Pattern)**: 用于实时监测能耗数据并触发告警。
  - **工厂模式 (Factory Pattern)**: 用于创建不同类型的告警对象。

## 目录结构
```
project/
├── backend/            # 后端 Spring Boot 项目
│   ├── src/main/java/com/energy/
│   │   ├── config/     # 配置类 (Security, Swagger, Init)
│   │   ├── controller/ # 控制层
│   │   ├── entity/     # 实体类 (Building, Device, EnergyData, Alarm)
│   │   ├── pattern/    # 设计模式实现 (Strategy, Observer, Factory)
│   │   ├── exception/  # 全局异常处理
│   │   ├── repository/ # DAO 层
│   │   ├── service/    # 业务层
│   │   └── security/   # JWT 认证工具
├── frontend/           # 前端 Vue 3 项目
│   ├── src/
│   │   ├── views/      # 页面组件 (Dashboard, BuildingList, DeviceList, AlarmList)
│   │   ├── components/ # 公共组件
│   │   ├── router/     # 路由配置
│   │   └── utils/      # 工具类 (Axios)
└── README.md
```

## 快速开始

### 1. 数据库配置
1. 确保已安装 MySQL 5.7 或 8.0。
2. 创建数据库 `energy_2021001` (或者修改 `backend/src/main/resources/application.properties` 中的配置)。
   ```sql
   CREATE DATABASE energy_2021001 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
3. 修改数据库连接配置：
   打开 `backend/src/main/resources/application.properties`，更新 `username` 和 `password`。

### 2. 启动后端
1. 进入 `backend` 目录。
2. 使用 Maven 运行项目 (或直接在 IDE 中运行 `SmartCampusEnergyApplication.java`)。
   ```bash
   mvn spring-boot:run
   ```
3. 后端启动后运行在 `http://localhost:8081`。
   - 系统会自动初始化必要的建筑和 10 台设备数据。
   - 默认管理员账号: `admin` / `admin123`
   - 默认普通用户: `student` / `123456`
   - API 文档 (如有集成 Knife4j): `http://localhost:8081/doc.html`

### 3. 启动前端
1. 进入 `frontend` 目录。
2. 安装依赖并启动。
   ```bash
   npm install
   npm run dev
   ```
3. 访问 `http://localhost:5173` (具体端口见终端输出)。

## 功能说明

### 1. 模拟器 (Simulator)
- 后端启动了一个定时任务 (`@Scheduled`)，每 5 秒生成一次能耗数据。
- **数据逻辑**: `P = U * I`。
- **波动模拟**: 电压在 220V 附近波动；功率根据时间段（白天/夜间）应用不同策略。
- **异常注入**: 系统会随机生成“过载”或“电压不稳”的异常数据以测试告警功能。

### 2. 设计模式应用
- **策略模式 (Strategy Pattern)**: 位于 `com.energy.pattern.strategy`。`PowerSimulationStrategy` 接口定义了计算功率的算法，`DayTimeStrategy` 和 `NightTimeStrategy` 分别实现了日间和夜间的模拟逻辑。
- **观察者模式 (Observer Pattern)**: 位于 `com.energy.pattern.observer`。`EnergyDataSubject` 被 `EnergyDataSimulator` 继承。每当生成新数据时，通知所有观察者（如 `AlarmMonitor`）。`AlarmMonitor` 负责检查数据是否异常并生成告警。
- **工厂模式 (Factory Pattern)**: 位于 `com.energy.pattern.factory`。`AlarmFactory` 封装了告警对象的创建逻辑，提供 `createPowerOverloadAlarm()` 和 `createVoltageUnstableAlarm()` 等工厂方法，便于扩展新的告警类型。

### 3. 全局异常处理
- 系统使用 `GlobalExceptionHandler` (`@RestControllerAdvice`) 统一处理各类异常，返回规范化的 `Result` 响应结构。

### 4. 告警机制
- **功率超限**: 当实时功率 > 额定功率时触发。
- **电压异常**: 当电压偏离 220V 超过 10% (<198V 或 >242V) 时触发。

## 提交信息
- 学号: [20231120310]
- 姓名: [杨雨昕]
