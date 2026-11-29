import { InventoryRecord, SensorData, Slot, Sensor, Zone, User, SystemSettings } from './types';

// Mock Inventory Data
export const MOCK_INVENTORY: InventoryRecord[] = [
  { id: '1', itemName: '工业电机 X500', sku: 'IM-500-A', quantity: 5, type: 'IN', timestamp: '2023-10-26 09:30', handler: '张伟', location: 'A-12' },
  { id: '2', itemName: '液压泵二代', sku: 'HP-G2-001', quantity: 2, type: 'OUT', timestamp: '2023-10-26 10:15', handler: '李娜', location: 'B-04' },
  { id: '3', itemName: '控制面板 V3', sku: 'CP-V3-X', quantity: 10, type: 'IN', timestamp: '2023-10-26 11:00', handler: '王强', location: 'A-01' },
  { id: '4', itemName: '护目镜盒', sku: 'SG-BOX-20', quantity: 50, type: 'IN', timestamp: '2023-10-26 13:45', handler: '刘芳', location: 'C-09' },
  { id: '5', itemName: '工业电机 X500', sku: 'IM-500-A', quantity: 1, type: 'OUT', timestamp: '2023-10-26 14:20', handler: '张伟', location: 'A-12' },
  { id: '6', itemName: '钢制轴承套件', sku: 'SB-SET-99', quantity: 100, type: 'IN', timestamp: '2023-10-27 08:15', handler: '陈杰', location: 'B-15' },
  { id: '7', itemName: '铜线卷', sku: 'CW-SPL-500', quantity: 12, type: 'IN', timestamp: '2023-10-27 09:45', handler: '马丽', location: 'C-02' },
];

// Helper to generate sensor data based on a base temperature/humidity
export const generateSensorHistory = (baseTemp: number, baseHum: number): SensorData[] => {
  return Array.from({ length: 24 }, (_, i) => ({
    time: `${i}:00`,
    temperature: baseTemp + Math.random() * 4 - 2, 
    humidity: baseHum + Math.random() * 10 - 5,
  }));
};

// Initial Sensors
export const INITIAL_SENSORS: Sensor[] = [
  { id: 's1', name: '主仓库 A区' },
  { 
    id: 's2', 
    name: '冷链存储室',
    // Custom thresholds for cold storage
    thresholds: {
      tempMin: -10,
      tempMax: 5,
      humMin: 20,
      humMax: 80
    }
  },
  { id: 's3', name: '卸货平台' },
];

// Initial Data Map
export const INITIAL_SENSOR_DATA_MAP: Record<string, SensorData[]> = {
  's1': generateSensorHistory(22, 45), // Normal
  's2': generateSensorHistory(-5, 60), // Cold
  's3': generateSensorHistory(25, 55), // Outdoorish
};

// Mock Warehouse Slots Helper
const createSlotsForZone = (zonePrefix: string, count: number): Slot[] => {
  const slots: Slot[] = [];
  for (let c = 1; c <= count; c++) {
    const isOccupied = Math.random() > 0.4;
    const isMaintenance = !isOccupied && Math.random() > 0.9;
    slots.push({
      id: `${zonePrefix}-${c}`,
      code: `${zonePrefix}-${c.toString().padStart(2, '0')}`,
      status: isMaintenance ? 'maintenance' : isOccupied ? 'occupied' : 'empty',
      item: isOccupied ? `物品-X-${Math.floor(Math.random() * 1000)}` : undefined,
    });
  }
  return slots;
};

// Initial Zones
export const INITIAL_ZONES: Zone[] = [
  { id: 'z1', name: 'A区 (重型区)', slots: createSlotsForZone('A', 48) },
  { id: 'z2', name: 'B区 (分拣区)', slots: createSlotsForZone('B', 32) },
  { id: 'z3', name: 'C区 (暂存区)', slots: createSlotsForZone('C', 24) },
];

// Initial Users
export const INITIAL_USERS: User[] = [
  { id: 'u1', username: 'admin', name: 'Admin User', role: '仓库经理', password: 'admin123', status: 'active', lastLogin: '2023-10-27 08:30' },
  { id: 'u3', username: 'supervisor', name: 'Supervisor Li', role: '主管', password: 'sup123', status: 'active', lastLogin: '2023-10-27 09:00' },
  { id: 'u2', username: 'user', name: 'John Doe', role: '操作员', password: 'user123', status: 'active', lastLogin: '2023-10-26 17:45', assignedSensors: ['s1'], supervisorId: 'u3' },
];

// Default System Settings
export const INITIAL_SETTINGS: SystemSettings = {
  tempMin: 10,
  tempMax: 28,
  humMin: 30,
  humMax: 60,
  alertEmail: '',
  alertPhone: '',
};

// Legacy export compatibility (flattens all slots for default view if needed)
export const MOCK_SLOTS = INITIAL_ZONES.flatMap(z => z.slots);

// Legacy export for compatibility if needed elsewhere
export const MOCK_SENSOR_DATA = INITIAL_SENSOR_DATA_MAP['s1'];