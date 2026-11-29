export type InventoryType = 'IN' | 'OUT';

export interface InventoryRecord {
  id: string;
  itemName: string;
  sku: string; // 商品编号
  quantity: number;
  type: InventoryType;
  timestamp: string;
  handler: string;
  location: string;
}

export interface SensorData {
  time: string;
  temperature: number;
  humidity: number;
  sensorName?: string;
  state?: string;
}

export interface SensorThresholds {
  tempMin?: number;
  tempMax?: number;
  humMin?: number;
  humMax?: number;
}

export interface Sensor {
  id: string;
  name: string;
  location?: string;
  thresholds?: SensorThresholds;
}

export interface Slot {
  id: string;
  code: string;
  status: 'occupied' | 'empty' | 'maintenance';
  item?: string;
}

export interface Zone {
  id: string;
  name: string;
  slots: Slot[];
}

export interface User {
  id: string;
  username: string;
  name: string;
  role: '仓库经理' | '操作员' | '主管';
  password?: string;
  status: 'active' | 'inactive';
  lastLogin?: string;
  assignedSensors?: string[];
  supervisorId?: string;
}

export interface SystemSettings {
  tempMin: number;
  tempMax: number;
  humMin: number;
  humMax: number;
  alertEmail: string;
  alertPhone: string;
}

export interface ChatMessage {
  id: string;
  role: 'user' | 'model';
  text: string;
  timestamp: Date;
}

export enum Tab {
  DASHBOARD = 'DASHBOARD',
  INVENTORY = 'INVENTORY',
  ENVIRONMENT = 'ENVIRONMENT',
  MAP = 'MAP',
  USERS = 'USERS',
  SETTINGS = 'SETTINGS',
}