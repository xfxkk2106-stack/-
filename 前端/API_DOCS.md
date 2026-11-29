# API 接口文档

基础 URL: `http://127.0.0.1:8080`
WebSocket URL: `ws://127.0.0.1:7565/ws`

## 库存管理 (Inventory)

### 获取库存列表
- **接口地址**: `GET /inventory`
- **响应内容**: `InventoryRecord[]`
- **响应示例**:
  ```json
  [
    {
      "id": "1",
      "itemName": "工业电机 X500",
      "sku": "IM-500-A",
      "quantity": 5,
      "type": "IN",
      "timestamp": "2023-10-26 09:30",
      "handler": "张伟",
      "location": "A-12"
    }
  ]
  ```

### 添加库存记录
- **接口地址**: `POST /inventory`
- **请求体**: `Omit<InventoryRecord, 'id'>`
- **请求示例**:
  ```json
  {
    "itemName": "液压泵二代",
    "sku": "HP-G2-001",
    "quantity": 2,
    "type": "OUT",
    "timestamp": "2023-10-26 10:15",
    "handler": "李娜",
    "location": "B-04"
  }
  ```
- **响应内容**: `InventoryRecord`
- **响应示例**:
  ```json
  {
    "id": "2",
    "itemName": "液压泵二代",
    "sku": "HP-G2-001",
    "quantity": 2,
    "type": "OUT",
    "timestamp": "2023-10-26 10:15",
    "handler": "李娜",
    "location": "B-04"
  }
  ```

### 删除库存记录
- **接口地址**: `DELETE /inventory/:id`
- **请求示例**: `DELETE /inventory/1`
- **响应内容**: `void`

## 传感器管理 (Sensors)

### 获取传感器列表
- **接口地址**: `GET /sensors`
- **响应内容**: `Sensor[]`
- **响应示例**:
  ```json
  [
    {
      "id": "s1",
      "name": "主仓库 A区",
      "location": "Zone A",
      "thresholds": {
        "tempMax": 30
      }
    }
  ]
  ```

### 获取传感器历史数据
- **接口地址**: `GET /sensors/:id/data`
- **响应内容**: `SensorData[]`
- **注意**: 若无历史数据，返回空数组 `[]`。
- **响应示例**:
  ```json
  [
    {
      "time": "10:00",
      "temperature": 22.5,
      "humidity": 45.0,
      "sensorName": "主仓库 A区",
      "state": "normal"
    },
    {
      "time": "11:00",
      "temperature": 23.1,
      "humidity": 44.2,
      "sensorName": "主仓库 A区",
      "state": "normal"
    }
  ]
  ```

### 创建传感器
- **接口地址**: `POST /sensors`
- **请求体**: `Sensor`
- **请求示例**:
  ```json
  {
    "id": "s4",
    "name": "新仓库 D区"
  }
  ```
- **响应内容**: `Sensor`

### 更新传感器
- **接口地址**: `PUT /sensors/:id`
- **请求体**: `Sensor`
- **请求示例**:
  ```json
  {
    "id": "s1",
    "name": "主仓库 A区 (更新)",
    "thresholds": {
      "tempMin": 15,
      "tempMax": 35
    }
  }
  ```
- **响应内容**: `Sensor`

### 删除传感器
- **接口地址**: `DELETE /sensors/:id`
- **请求示例**: `DELETE /sensors/s1`
- **响应内容**: `void`

## 库区与货位管理 (Zones & Slots)

### 获取库区列表
- **接口地址**: `GET /zones`
- **响应内容**: `Zone[]`
- **响应示例**:
  ```json
  [
    {
      "id": "z1",
      "name": "A区 (重型区)",
      "slots": [
        {
          "id": "A-1",
          "code": "A-01",
          "status": "occupied",
          "item": "物品-X-100"
        }
      ]
    }
  ]
  ```

### 创建库区
- **接口地址**: `POST /zones`
- **请求体**: `Zone`
- **请求示例**:
  ```json
  {
    "id": "z4",
    "name": "D区",
    "slots": []
  }
  ```
- **响应内容**: `Zone`

### 更新库区
- **接口地址**: `PUT /zones/:id`
- **请求体**: `Zone`
- **响应内容**: `Zone`

### 删除库区
- **接口地址**: `DELETE /zones/:id`
- **响应内容**: `{ message?: string }` 或 `void` (204 No Content)
- **响应示例**:
  ```json
  {
    "message": "分区删除成功"
  }
  ```

### 更新货位状态
- **接口地址**: `PATCH /zones/:zoneId/slots/:slotId`
- **请求体**: `{ status: string, item?: string }`
- **请求示例**:
  ```json
  {
    "status": "occupied",
    "item": "新入库物品"
  }
  ```
- **响应内容**: `void`

## 用户管理 (Users)

### 获取用户列表
- **接口地址**: `GET /users`
- **响应内容**: `User[]`
- **响应示例**:
  ```json
  [
    {
      "id": "u1",
      "username": "admin",
      "name": "Admin User",
      "role": "仓库经理",
      "status": "active",
      "lastLogin": "2023-10-27 08:30",
      "assignedSensors": []
    },
    {
      "id": "u3",
      "username": "supervisor",
      "name": "Supervisor Li",
      "role": "主管",
      "status": "active",
      "lastLogin": "2023-10-27 09:00",
      "assignedSensors": ["s1", "s2"]
    }
  ]
  ```

### 创建用户
- **接口地址**: `POST /users`
- **请求体**: `Omit<User, 'id'>`
- **请求示例**:
  ```json
  {
    "username": "newuser",
    "name": "New User",
    "password": "password123",
    "role": "操作员",
    "status": "active",
    "assignedSensors": ["s1"],
    "supervisorId": "u3"
  }
  ```
- **响应内容**: `User`

### 更新用户
- **接口地址**: `PUT /users/:id`
- **请求体**: `User`
- **响应内容**: `User`

### 删除用户
- **接口地址**: `DELETE /users/:id`
- **响应内容**: `void`

### 用户登录
- **接口地址**: `POST /login`
- **请求体**: `{ username: string, password: string }`
- **请求示例**:
  ```json
  {
    "username": "admin",
    "password": "admin123"
  }
  ```
- **响应内容**: `User`

## 系统设置 (Settings)

### 获取系统设置
- **接口地址**: `GET /settings`
- **响应内容**: `SystemSettings`
- **响应示例**:
  ```json
  {
    "tempMin": 10,
    "tempMax": 28,
    "humMin": 30,
    "humMax": 60,
    "alertEmail": "admin@example.com",
    "alertPhone": "13800000000"
  }
  ```

### 更新系统设置
- **接口地址**: `PUT /settings`
- **请求体**: `SystemSettings & { emailCode?: string, phoneCode?: string }`
- **请求示例**:
  ```json
  {
    "tempMin": 12,
    "tempMax": 30,
    "humMin": 35,
    "humMax": 65,
    "alertEmail": "newadmin@example.com",
    "alertPhone": "13900000000",
    "emailCode": "123456",
    "phoneCode": "654321"
  }
  ```
- **响应内容**: `SystemSettings`

### 发送验证码
- **接口地址**: `POST /settings/verify-code`
- **请求体**: `{ type: 'email' | 'phone', target: string }`
- **请求示例**:
  ```json
  {
    "type": "email",
    "target": "admin@example.com"
  }
  ```
- **响应内容**: `void`

## WebSocket 实时通信

### 实时环境数据
- **连接地址**: `ws://127.0.0.1:7565/ws`
- **消息格式 (服务端推送到客户端)**:
  ```json
  {
    "sensorId": "s1",
    "data": {
      "time": "14:30",
      "temperature": 24.5,
      "humidity": 48.2
    }
  }
  ```

---

## 类型定义参考 (Types Reference)

```typescript
export type InventoryType = 'IN' | 'OUT'; // 入库 | 出库

export interface InventoryRecord {
  id: string;
  itemName: string; // 物品名称
  sku: string;      // 商品编号
  quantity: number; // 数量
  type: InventoryType; // 类型
  timestamp: string;   // 时间戳
  handler: string;     // 经办人
  location: string;    // 位置
}

export interface SensorData {
  time: string;        // 时间
  temperature: number; // 温度
  humidity: number;    // 湿度
  sensorName?: string; // 传感器名称 (可选)
  state?: string;      // 状态 (可选)
}

export interface SensorThresholds {
  tempMin?: number; // 温度下限
  tempMax?: number; // 温度上限
  humMin?: number;  // 湿度下限
  humMax?: number;  // 湿度上限
}

export interface Sensor {
  id: string;
  name: string;
  location?: string;
  thresholds?: SensorThresholds; // 阈值设置
}

export interface Slot {
  id: string;
  code: string; // 货位编号
  status: 'occupied' | 'empty' | 'maintenance'; // 状态：占用 | 空闲 | 维护
  item?: string; // 存储物品
}

export interface Zone {
  id: string;
  name: string; // 库区名称
  slots: Slot[]; // 包含的货位
}

export interface User {
  id: string;
  username: string; // 用户名
  name: string;     // 姓名
  role: '仓库经理' | '操作员' | '主管'; // 角色
  password?: string;
  status: 'active' | 'inactive'; // 状态：活跃 | 停用
  lastLogin?: string; // 最后登录时间
  assignedSensors?: string[]; // 分配的传感器ID列表 (操作员/主管)
  supervisorId?: string; // 主管ID
}

export interface SystemSettings {
  tempMin: number; // 全局温度下限
  tempMax: number; // 全局温度上限
  humMin: number;  // 全局湿度下限
  humMax: number;  // 全局湿度上限
  alertEmail: string; // 告警邮箱
  alertPhone: string; // 告警电话
}
```
