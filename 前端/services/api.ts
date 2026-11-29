import { 
  InventoryRecord, 
  Sensor, 
  SensorData, 
  Zone, 
  User, 
  SystemSettings 
} from '../types';

const API_BASE_URL = '/api';

async function fetchJson<T>(endpoint: string, options?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...options?.headers,
    },
  });

  if (!response.ok) {
    let errorMessage = `API Error: ${response.statusText}`;
    try {
      const errorBody = await response.json();
      if (errorBody && errorBody.message) {
        errorMessage = errorBody.message;
      }
    } catch (e) {
      // Ignore JSON parse error, use default message
    }
    throw new Error(errorMessage);
  }

  // Handle 204 No Content
  if (response.status === 204) {
    return {} as T;
  }

  // Handle 200 OK with potential empty body
  const text = await response.text();
  if (!text) {
    return {} as T;
  }

  try {
    return JSON.parse(text);
  } catch (e) {
    console.warn('Failed to parse JSON response:', e);
    return {} as T;
  }
}

export const api = {
  // Inventory
  getInventory: () => fetchJson<InventoryRecord[]>('/inventory'),
  addInventoryRecord: (record: Omit<InventoryRecord, 'id'>) => fetchJson<InventoryRecord>('/inventory', {
    method: 'POST',
    body: JSON.stringify(record),
  }),
  deleteInventoryRecord: (id: string) => fetchJson<void>(`/inventory/${id}`, {
    method: 'DELETE',
  }),

  // Sensors
  getSensors: () => fetchJson<Sensor[]>('/sensors'),
  getSensorData: (sensorId: string) => fetchJson<SensorData[]>(`/sensors/${sensorId}/data`),
  createSensor: (sensor: Sensor) => fetchJson<Sensor>('/sensors', {
    method: 'POST',
    body: JSON.stringify(sensor),
  }),
  updateSensor: (sensor: Sensor) => fetchJson<Sensor>(`/sensors/${sensor.id}`, {
    method: 'PUT',
    body: JSON.stringify(sensor),
  }),
  deleteSensor: (id: string) => fetchJson<void>(`/sensors/${id}`, {
    method: 'DELETE',
  }),

  // Zones & Slots
  getZones: () => fetchJson<Zone[]>('/zones'),
  createZone: (zone: Zone) => fetchJson<Zone>('/zones', {
    method: 'POST',
    body: JSON.stringify(zone),
  }),
  updateZone: (zone: Zone) => fetchJson<Zone>(`/zones/${zone.id}`, {
    method: 'PUT',
    body: JSON.stringify(zone),
  }),
  deleteZone: (id: string) => fetchJson<{ message?: string }>(`/zones/${id}`, {
    method: 'DELETE',
  }),
  updateSlotStatus: (zoneId: string, slotId: string, status: string, item?: string) => fetchJson<void>(`/zones/${zoneId}/slots/${slotId}`, {
    method: 'PATCH',
    body: JSON.stringify({ status, item }),
  }),

  // Users
  getUsers: () => fetchJson<User[]>('/users'),
  updateUser: (user: User) => fetchJson<User>(`/users/${user.id}`, {
    method: 'PUT',
    body: JSON.stringify(user),
  }),
  createUser: (user: Omit<User, 'id'>) => fetchJson<User>('/users', {
    method: 'POST',
    body: JSON.stringify(user),
  }),
  deleteUser: (id: string) => fetchJson<void>(`/users/${id}`, {
    method: 'DELETE',
  }),
  login: (username: string, password: string) => fetchJson<User>('/login', {
    method: 'POST',
    body: JSON.stringify({ username, password }),
  }),

  // Settings
  getSettings: () => fetchJson<SystemSettings>('/settings'),
  updateSettings: (settings: SystemSettings, codes?: { emailCode?: string; phoneCode?: string }) => fetchJson<SystemSettings>('/settings', {
    method: 'PUT',
    body: JSON.stringify({ ...settings, ...codes }),
  }),
  sendVerificationCode: (type: 'email' | 'phone', target: string) => fetchJson<void>('/settings/verify-code', {
    method: 'POST',
    body: JSON.stringify({ type, target }),
  }),
};
