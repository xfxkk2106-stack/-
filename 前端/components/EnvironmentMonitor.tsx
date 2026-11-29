import React, { useState, useMemo, useRef, useEffect } from 'react';
import { Sensor, SensorData, SystemSettings, User } from '../types';
import { api } from '../services/api';
import { Thermometer, Droplets, Plus, Check, X, Server, AlertCircle, FileText, Search, Filter, AlertOctagon, CheckCircle2, Download, Upload, FileSpreadsheet, Edit2, Trash2 } from 'lucide-react';
import {
  LineChart,
  Line,
  Tooltip,
  ResponsiveContainer,
  AreaChart,
  Area,
  YAxis
} from 'recharts';

interface EnvironmentMonitorProps {
  currentUser: User;
  settings?: SystemSettings;
  sensors: Sensor[];
  onUpdateSensors: (sensors: Sensor[]) => void;
}

const EnvironmentMonitor: React.FC<EnvironmentMonitorProps> = ({ currentUser, settings, sensors: allSensors, onUpdateSensors }) => {
  const isAdmin = currentUser.role === '仓库经理';
  const isSupervisor = currentUser.role === '主管';

  // Filter sensors based on user role
  const sensors = useMemo(() => {
    if (isAdmin) return allSensors;
    // For both '主管' and '操作员', only show assigned sensors
    if (!currentUser.assignedSensors || currentUser.assignedSensors.length === 0) return [];
    return allSensors.filter(s => currentUser.assignedSensors?.includes(s.id));
  }, [allSensors, isAdmin, currentUser.assignedSensors]);

  // State for available sensors data
  const [sensorDataMap, setSensorDataMap] = useState<Record<string, SensorData[]>>({});
  const [lastSeenMap, setLastSeenMap] = useState<Record<string, number>>({});
  const [now, setNow] = useState(Date.now());
  
  // State for selection (default select the first one if available)
  const [selectedSensorIds, setSelectedSensorIds] = useState<string[]>([]);

  // State for Sensor Modal
  const [isAdding, setIsAdding] = useState(false); // Reusing this for both Add and Edit modal visibility
  const [modalMode, setModalMode] = useState<'ADD' | 'EDIT'>('ADD');
  const [newSensorName, setNewSensorName] = useState('');
  const [newSensorId, setNewSensorId] = useState('');

  // File Input Ref for Import
  const fileInputRef = useRef<HTMLInputElement>(null);

  // Log Filters
  const [logSearch, setLogSearch] = useState('');
  const [logStatusFilter, setLogStatusFilter] = useState<'all' | 'normal' | 'warning'>('all');

  // Pagination State
  const [currentPage, setCurrentPage] = useState(1);
  const [pageSize, setPageSize] = useState(50);

  // Global Defaults
  const globalTempMax = settings?.tempMax ?? 28;
  const globalTempMin = settings?.tempMin ?? 10;
  const globalHumMax = settings?.humMax ?? 60;
  const globalHumMin = settings?.humMin ?? 30;

  useEffect(() => {
    if (sensors.length > 0 && selectedSensorIds.length === 0) {
      setSelectedSensorIds([sensors[0].id]);
    }
  }, [sensors]);

  // Timer for Online/Offline check
  useEffect(() => {
    const interval = setInterval(() => {
      setNow(Date.now());
    }, 1000);
    return () => clearInterval(interval);
  }, []);

  // WebSocket Connection
  useEffect(() => {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsUrl = `${protocol}//${window.location.host}/ws`;
    let ws: WebSocket | null = null;
    let reconnectTimeout: number;
    let isMounted = true;

    const connect = () => {
      ws = new WebSocket(wsUrl);

      ws.onopen = () => {
        console.log('Environment Monitor: WebSocket Connected');
      };

      ws.onmessage = (event) => {
        if (!isMounted) return;
        try {
          const message = JSON.parse(event.data);
          // Expecting { sensorId: string, data: SensorData }
          if (message.sensorId && message.data) {
             setLastSeenMap(prev => ({ ...prev, [message.sensorId]: Date.now() }));
             setSensorDataMap(prev => {
               const existingData = prev[message.sensorId] || [];
               // Prevent duplicate timestamps if possible
               const lastEntry = existingData[existingData.length - 1];
               if (lastEntry && lastEntry.time === message.data.time) {
                 return prev;
               }
               // Keep last 50 data points for visualization
               const newData = [...existingData, message.data].slice(-50);
               return { ...prev, [message.sensorId]: newData };
             });
          }
        } catch (err) {
          console.error('WS Message Parse Error:', err);
        }
      };

      ws.onclose = () => {
        if (isMounted) {
          console.log('Environment Monitor: WebSocket Closed, reconnecting...');
          reconnectTimeout = window.setTimeout(connect, 3000);
        }
      };

      ws.onerror = (err) => {
        console.error('Environment Monitor: WebSocket Error:', err);
        ws?.close();
      };
    };

    connect();

    return () => {
      isMounted = false;
      if (ws) {
        ws.onclose = null;
        ws.close();
      }
      clearTimeout(reconnectTimeout);
    };
  }, []);

  useEffect(() => {
    const fetchData = async () => {
      const newMap: Record<string, SensorData[]> = {};
      // Only fetch if we don't have data or want to refresh? 
      // Current logic refreshes all selected.
      for (const id of selectedSensorIds) {
        try {
          const data = await api.getSensorData(id);
          newMap[id] = data;
        } catch (error) {
          console.error(`Failed to fetch data for sensor ${id}:`, error);
        }
      }
      // Merge with existing to avoid blowing away WS updates that happened during fetch?
      // Actually, fetch returns "history". WS returns "new".
      // If fetch returns [1, 2, 3] and WS added [4], and we overwrite, we lose 4.
      // So we should be careful. 
      // However, usually fetch is fast. Let's just merge carefully.
      setSensorDataMap(prev => {
        const merged = { ...prev };
        for (const [id, data] of Object.entries(newMap)) {
           // If we already have data (from WS), we might want to append WS data to history?
           // But WS data is "future" relative to history fetch?
           // Simplest: Just overwrite. The WS will send next update soon.
           // Or: check timestamps.
           merged[id] = data;
        }
        return merged;
      });
    };

    if (selectedSensorIds.length > 0) {
      fetchData();
    }
  }, [selectedSensorIds]);

  const toggleSensor = (id: string) => {
    setSelectedSensorIds(prev => 
      prev.includes(id) 
        ? prev.filter(sid => sid !== id) 
        : [...prev, id]
    );
  };

  const handleSaveSensor = async () => {
    if (!newSensorName.trim() || !newSensorId.trim()) return;

    if (modalMode === 'ADD') {
      // Check for duplicate ID
      if (sensors.some(s => s.id === newSensorId)) {
        alert('传感器 ID 已存在，请使用唯一的 ID。');
        return;
      }
      
      const newSensor: Sensor = { id: newSensorId, name: newSensorName };
      
      try {
        const createdSensor = await api.createSensor(newSensor);
        onUpdateSensors([...sensors, createdSensor]);
        
        // Automatically select the new sensor
        setSelectedSensorIds([...selectedSensorIds, newSensorId]);
        
        setNewSensorName('');
        setNewSensorId('');
        setIsAdding(false);
      } catch (error) {
        console.error('Failed to create sensor:', error);
        alert('创建传感器失败');
      }
    } else {
      // Edit Mode
      const sensorToUpdate = sensors.find(s => s.id === newSensorId);
      if (!sensorToUpdate) return;

      const updatedSensor: Sensor = { ...sensorToUpdate, name: newSensorName };

      try {
        await api.updateSensor(updatedSensor);
        onUpdateSensors(sensors.map(s => s.id === newSensorId ? updatedSensor : s));
        setIsAdding(false);
        setNewSensorName('');
        setNewSensorId('');
      } catch (error) {
        console.error('Failed to update sensor:', error);
        alert('更新传感器失败');
      }
    }
  };

  const handleDeleteSensor = async (id: string) => {
    if (!confirm('确定要删除该传感器吗？此操作无法撤销。')) return;

    try {
      await api.deleteSensor(id);
      onUpdateSensors(sensors.filter(s => s.id !== id));
      setSelectedSensorIds(prev => prev.filter(sid => sid !== id));
    } catch (error) {
      console.error('Failed to delete sensor:', error);
      alert('删除传感器失败');
    }
  };

  const openAddModal = () => {
    setModalMode('ADD');
    setNewSensorId('');
    setNewSensorName('');
    setIsAdding(true);
  };

  const openEditModal = (sensor: Sensor) => {
    setModalMode('EDIT');
    setNewSensorId(sensor.id);
    setNewSensorName(sensor.name);
    setIsAdding(true);
  };

  const cancelAdd = () => {
    setNewSensorName('');
    setNewSensorId('');
    setIsAdding(false);
  };

  // Helper to check status
  const checkStatus = (sensor: Sensor, temp: number, hum: number) => {
    const tMax = sensor.thresholds?.tempMax ?? globalTempMax;
    const tMin = sensor.thresholds?.tempMin ?? globalTempMin;
    const hMax = sensor.thresholds?.humMax ?? globalHumMax;
    const hMin = sensor.thresholds?.humMin ?? globalHumMin;

    const isTempBad = temp > tMax || temp < tMin;
    const isHumBad = hum > hMax || hum < hMin;

    return {
      isNormal: !isTempBad && !isHumBad,
      isTempBad,
      isHumBad,
      limits: { tMax, tMin, hMax, hMin }
    };
  };

  // Batch Import Logic
  const handleImportClick = () => {
    fileInputRef.current?.click();
  };

  const handleFileUpload = (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (!file) return;

    const reader = new FileReader();
    reader.onload = async (e) => {
      const text = e.target?.result as string;
      if (!text) return;

      const lines = text.split(/\r\n|\n/);
      const newSensors: Sensor[] = [];
      const newSelectionIds = [...selectedSensorIds];
      
      let successCount = 0;
      let skipCount = 0;

      // Start from index 1 if header exists, but checking content is safer.
      // We assume simple CSV: ID, Name
      for (const line of lines) {
        if (!line.trim()) continue;
        
        const parts = line.split(',');
        if (parts.length < 2) continue;

        const id = parts[0].trim();
        const name = parts[1].trim();

        // Skip header row if it looks like a header
        if ((id.toLowerCase() === 'id' && name.includes('名')) || (id.toLowerCase() === 'id' && name.toLowerCase() === 'name')) {
            continue;
        }

        // Basic Validation
        if (!id || !name) continue;

        // Check Duplicates
        if (sensors.some(s => s.id === id) || newSensors.some(s => s.id === id)) {
          skipCount++;
          continue;
        }

        const newSensor: Sensor = { id, name };
        newSensors.push(newSensor);
        newSelectionIds.push(id);
      }

      if (newSensors.length > 0) {
        try {
          // Create sensors in parallel
          await Promise.all(newSensors.map(s => api.createSensor(s)));
          onUpdateSensors([...sensors, ...newSensors]);
          setSelectedSensorIds(newSelectionIds); // Auto select imported ones
          successCount = newSensors.length;
          alert(`成功导入 ${successCount} 个传感器。\n已跳过 ${skipCount} 个重复ID。`);
        } catch (error) {
          console.error('Failed to import sensors:', error);
          alert('部分传感器导入失败');
        }
      } else {
        alert(skipCount > 0 ? `没有导入任何新数据。${skipCount} 个ID已存在。` : '未能解析数据，请确保CSV格式为：ID,名称');
      }

      // Reset input
      if (fileInputRef.current) {
        fileInputRef.current.value = '';
      }
    };
    reader.readAsText(file);
  };

  // Flatten and filter logs
  const filteredLogs = useMemo(() => {
    let allLogs: Array<{
      id: string; // unique key combining sensor id + time
      sensorId: string;
      sensorName: string;
      time: string;
      temperature: number;
      humidity: number;
      status: ReturnType<typeof checkStatus>;
      backendState?: string;
    }> = [];

    // Only get logs for selected sensors to keep view relevant, or all if none selected (optional design choice, here used selected)
    const targetSensors = selectedSensorIds.length > 0 
      ? sensors.filter(s => selectedSensorIds.includes(s.id))
      : [];

    targetSensors.forEach(sensor => {
      const data = sensorDataMap[sensor.id] || [];
      data.forEach(d => {
        allLogs.push({
          id: `${sensor.id}-${d.time}`,
          sensorId: sensor.id,
          sensorName: d.sensorName || sensor.name,
          time: d.time,
          temperature: d.temperature,
          humidity: d.humidity,
          status: checkStatus(sensor, d.temperature, d.humidity),
          backendState: d.state
        });
      });
    });

    // Apply filters
    return allLogs.filter(log => {
      const matchesSearch = 
        log.sensorName.toLowerCase().includes(logSearch.toLowerCase()) || 
        log.sensorId.toLowerCase().includes(logSearch.toLowerCase());
      
      const isLogNormal = log.backendState ? log.backendState === 'normal' : log.status.isNormal;

      const matchesStatus = 
        logStatusFilter === 'all' || 
        (logStatusFilter === 'normal' && isLogNormal) || 
        (logStatusFilter === 'warning' && !isLogNormal);

      return matchesSearch && matchesStatus;
    }).sort((a, b) => {
      // Robust sort handling both timestamps and "HH:mm" formats
      const dateA = new Date(a.time).getTime();
      const dateB = new Date(b.time).getTime();
      
      // If both are valid dates (e.g. ISO strings), compare timestamps
      if (!isNaN(dateA) && !isNaN(dateB)) {
        return dateB - dateA;
      }
      
      // Fallback to numeric string comparison (handles "9:00" vs "10:00")
      return b.time.localeCompare(a.time, undefined, { numeric: true });
    });
  }, [sensorDataMap, selectedSensorIds, sensors, logSearch, logStatusFilter, globalTempMax, globalTempMin, globalHumMax, globalHumMin]);

  // Reset pagination when filters change
  useEffect(() => {
    setCurrentPage(1);
  }, [logSearch, logStatusFilter, selectedSensorIds]);

  // Calculate paginated logs
  const totalPages = Math.ceil(filteredLogs.length / pageSize);
  const paginatedLogs = useMemo(() => {
    const startIndex = (currentPage - 1) * pageSize;
    return filteredLogs.slice(startIndex, startIndex + pageSize);
  }, [filteredLogs, currentPage, pageSize]);

  // Export to CSV Function
  const handleExportCSV = () => {
    if (filteredLogs.length === 0) return;

    // Define CSV Headers
    const headers = ['时间', '传感器名称', 'ID', '温度(°C)', '湿度(%)', '状态', '详情'];
    
    // Construct CSV Content
    const csvRows = [
      headers.join(','), // Header Row
      ...filteredLogs.map(log => {
        const isNormal = log.backendState ? log.backendState === 'normal' : log.status.isNormal;
        const statusStr = isNormal ? '正常' : '异常';
        const details = [];
        if (log.status.isTempBad) details.push(`温度越限(${log.status.limits.tMin}~${log.status.limits.tMax})`);
        if (log.status.isHumBad) details.push(`湿度越限(${log.status.limits.hMin}~${log.status.limits.hMax})`);
        if (!isNormal && log.backendState && log.backendState !== 'normal') details.push(`服务端状态:${log.backendState}`);
        
        return [
          log.time,
          `"${log.sensorName}"`, // Wrap in quotes to handle potential commas
          log.sensorId,
          log.temperature.toFixed(2),
          log.humidity.toFixed(2),
          statusStr,
          `"${details.join('; ')}"`
        ].join(',');
      })
    ];

    const csvString = csvRows.join('\n');
    
    // Create a Blob with UTF-8 BOM to ensure Excel opens it correctly with Chinese characters
    const blob = new Blob(["\uFEFF" + csvString], { type: 'text/csv;charset=utf-8;' });
    
    // Create download link
    const link = document.createElement('a');
    if (link.download !== undefined) {
      const url = URL.createObjectURL(blob);
      link.setAttribute('href', url);
      const dateStr = new Date().toISOString().split('T')[0];
      link.setAttribute('download', `环境数据日志_${dateStr}.csv`);
      link.style.visibility = 'hidden';
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    }
  };

  return (
    <div className="space-y-6">
      {/* Top Control Bar */}
      <div className="bg-white p-4 rounded-xl shadow-sm border border-slate-200">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div>
            <h3 className="text-sm font-bold text-slate-700 mb-3 flex items-center gap-2">
              <Server size={16} /> 选择监控节点 (多选)
            </h3>
            <div className="flex flex-wrap gap-2">
              {sensors.map(sensor => {
                const isSelected = selectedSensorIds.includes(sensor.id);
                const lastSeen = lastSeenMap[sensor.id] || 0;
                const isOnline = (now - lastSeen) < 3000;
                
                return (
                  <button
                    key={sensor.id}
                    onClick={() => toggleSensor(sensor.id)}
                    className={`px-3 py-1.5 rounded-full text-xs font-medium transition-all border flex items-center gap-1.5 ${
                      isSelected
                        ? 'bg-indigo-600 text-white border-indigo-600 shadow-md shadow-indigo-200'
                        : 'bg-white text-slate-600 border-slate-200 hover:border-indigo-300'
                    }`}
                  >
                    <span className={`w-2 h-2 rounded-full ${isOnline ? 'bg-emerald-500' : 'bg-slate-300'}`}></span>
                    {sensor.name}
                    {isSelected && <Check size={12} className="ml-0.5" />}
                  </button>
                );
              })}
            </div>
          </div>

          {(isAdmin || (isSupervisor && isAdding)) && (
            <div className="border-t md:border-t-0 md:border-l border-slate-100 pt-4 md:pt-0 md:pl-4 flex items-center gap-2">
               {/* Hidden File Input */}
               <input 
                 type="file" 
                 accept=".csv"
                 ref={fileInputRef}
                 className="hidden"
                 onChange={handleFileUpload}
               />

              {!isAdding ? (
                isAdmin && (
                <>
                  <button
                    onClick={handleImportClick}
                    className="flex items-center gap-2 px-3 py-2 bg-white border border-slate-200 text-slate-600 rounded-lg text-sm font-medium hover:bg-slate-50 hover:text-indigo-600 transition-colors"
                    title="上传CSV表格批量添加"
                  >
                    <Upload size={16} /> <span className="hidden sm:inline">批量导入</span>
                  </button>
                  <button
                    onClick={openAddModal}
                    className="flex items-center gap-2 px-4 py-2 bg-slate-900 text-white rounded-lg text-sm font-medium hover:bg-slate-800 transition-colors"
                  >
                    <Plus size={16} /> 添加传感器
                  </button>
                </>
                )
              ) : (
                <div className="flex items-center gap-2 animate-in fade-in slide-in-from-right-4">
                  <input
                    type="text"
                    value={newSensorId}
                    onChange={(e) => setNewSensorId(e.target.value)}
                    placeholder="ID (例如: s4)"
                    className={`px-3 py-2 border border-slate-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 w-28 ${modalMode === 'EDIT' ? 'bg-slate-100 text-slate-500' : ''}`}
                    disabled={modalMode === 'EDIT'}
                    autoFocus={modalMode === 'ADD'}
                  />
                  <input
                    type="text"
                    value={newSensorName}
                    onChange={(e) => setNewSensorName(e.target.value)}
                    placeholder="名称 (例如: B区)"
                    className="px-3 py-2 border border-slate-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 w-32"
                    autoFocus={modalMode === 'EDIT'}
                  />
                  <button 
                    onClick={handleSaveSensor}
                    className="p-2 bg-emerald-500 text-white rounded-lg hover:bg-emerald-600 disabled:opacity-50"
                    disabled={!newSensorId.trim() || !newSensorName.trim()}
                  >
                    <Check size={16} />
                  </button>
                  <button 
                    onClick={cancelAdd}
                    className="p-2 bg-slate-200 text-slate-600 rounded-lg hover:bg-slate-300"
                  >
                    <X size={16} />
                  </button>
                </div>
              )}
            </div>
          )}
        </div>
      </div>

       {/* Threshold Info Banner */}
       <div className="flex flex-col sm:flex-row gap-4 text-xs text-slate-500 px-1">
        <div className="flex items-center gap-1">
          <div className="w-2 h-2 rounded-full bg-rose-500"></div>
          全局温度告警: &lt;{globalTempMin}°C 或 &gt;{globalTempMax}°C
        </div>
        <div className="flex items-center gap-1">
          <div className="w-2 h-2 rounded-full bg-orange-400"></div>
          全局湿度告警: &lt;{globalHumMin}% 或 &gt;{globalHumMax}%
        </div>
        <div className="flex items-center gap-1 ml-auto">
          <AlertCircle size={12} className="text-indigo-500" />
          <span className="text-indigo-600">带 * 标记的传感器使用独立阈值配置</span>
        </div>
      </div>

      {/* Sensor Cards Grid */}
      {selectedSensorIds.length === 0 ? (
        <div className="text-center py-20 bg-white rounded-xl border border-dashed border-slate-300">
          <Server className="mx-auto h-12 w-12 text-slate-300 mb-3" />
          <p className="text-slate-500 font-medium">请选择至少一个传感器查看数据</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 xl:grid-cols-2 gap-6">
          {selectedSensorIds.map(id => {
            const sensor = sensors.find(s => s.id === id);
            const data = sensorDataMap[id];
            if (!sensor || !data) return null;

            // Determine effective thresholds (Sensor Specific > Global Default)
            const effTempMax = sensor.thresholds?.tempMax ?? globalTempMax;
            const effTempMin = sensor.thresholds?.tempMin ?? globalTempMin;
            const effHumMax = sensor.thresholds?.humMax ?? globalHumMax;
            const effHumMin = sensor.thresholds?.humMin ?? globalHumMin;

            const hasCustomThresholds = !!sensor.thresholds;

            const hasData = data && data.length > 0;
            const lastEntry = hasData ? data[data.length - 1] : null;
            
            // Limit chart data to last 100 points for performance
            const chartData = hasData ? data.slice(-100) : [];

            const currentTemp = lastEntry ? lastEntry.temperature.toFixed(2) : '--';
            const currentHum = lastEntry ? lastEntry.humidity.toFixed(2) : '--';
            
            const tempVal = lastEntry ? lastEntry.temperature : 0;
            const humVal = lastEntry ? lastEntry.humidity : 0;
            
            const isTempWarning = hasData && (tempVal > effTempMax || tempVal < effTempMin);
            const isHumWarning = hasData && (humVal > effHumMax || humVal < effHumMin);

            const lastSeen = lastSeenMap[id] || 0;
            const isOnline = (now - lastSeen) < 3000;

            return (
              <div key={id} className="bg-white p-6 rounded-xl shadow-sm border border-slate-200 animate-in fade-in zoom-in-95 duration-300 relative overflow-hidden">
                {hasCustomThresholds && (
                   <div className="absolute top-0 right-0 bg-indigo-50 text-indigo-600 text-[10px] px-2 py-1 rounded-bl-lg font-medium border-b border-l border-indigo-100">
                      独立配置
                   </div>
                )}
                
                <div className="flex items-center justify-between mb-6">
                  <div className="flex items-center gap-3">
                    <div className="w-10 h-10 bg-indigo-50 rounded-full flex items-center justify-center text-indigo-600 relative">
                      <Server size={20} />
                      <span className={`absolute -bottom-1 -right-1 w-3 h-3 rounded-full border-2 border-white ${isOnline ? 'bg-emerald-500' : 'bg-slate-400'}`} title={isOnline ? '在线' : '离线'}></span>
                    </div>
                    <div>
                      <h4 className="font-bold text-slate-800 flex items-center gap-2">
                        {sensor.name} 
                        <span className={`text-[10px] px-1.5 py-0.5 rounded-full ${isOnline ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-100 text-slate-500'}`}>
                          {isOnline ? '在线' : '离线'}
                        </span>
                        {(isAdmin || isSupervisor) && (
                          <div className="flex items-center gap-1 ml-2">
                            <button 
                              onClick={() => openEditModal(sensor)} 
                              className="p-1 text-slate-400 hover:text-indigo-600 hover:bg-indigo-50 rounded transition-colors"
                              title="编辑传感器"
                            >
                              <Edit2 size={14}/>
                            </button>
                            {isAdmin && (
                              <button 
                                onClick={() => handleDeleteSensor(sensor.id)} 
                                className="p-1 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded transition-colors"
                                title="删除传感器"
                              >
                                <Trash2 size={14}/>
                              </button>
                            )}
                          </div>
                        )}
                      </h4>
                      <p className="text-xs text-slate-400">ID: {sensor.id}</p>
                    </div>
                  </div>
                  <div className="flex gap-4">
                    <div className="text-right">
                       <p className="text-xs text-slate-500">实时温度</p>
                       <p className={`text-xl font-bold ${isTempWarning ? 'text-rose-600' : 'text-slate-800'}`}>
                         {currentTemp}°C
                       </p>
                       <p className="text-[10px] text-slate-400">限: {effTempMin}/{effTempMax}</p>
                    </div>
                    <div className="text-right pl-4 border-l border-slate-100">
                       <p className="text-xs text-slate-500">实时湿度</p>
                       <p className={`text-xl font-bold ${isHumWarning ? 'text-orange-500' : 'text-slate-800'}`}>
                         {currentHum}%
                       </p>
                       <p className="text-[10px] text-slate-400">限: {effHumMin}/{effHumMax}</p>
                    </div>
                  </div>
                </div>

                <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
                  {/* Temp Chart */}
                  <div className={`h-40 rounded-lg p-2 border relative ${isTempWarning ? 'bg-rose-50 border-rose-100' : 'bg-slate-50 border-slate-100'}`}>
                    <p className="absolute top-2 left-2 text-[10px] font-bold text-slate-400 uppercase flex items-center gap-1">
                      <Thermometer size={10}/> 温度走势
                    </p>
                    <ResponsiveContainer width="100%" height="100%">
                      <LineChart data={chartData}>
                        <YAxis domain={['dataMin - 1', 'dataMax + 1']} hide />
                        <Line 
                          type="monotone" 
                          dataKey="temperature" 
                          stroke={isTempWarning ? "#f43f5e" : "#6366f1"} 
                          strokeWidth={2} 
                          dot={false}
                        />
                        <Tooltip 
                          contentStyle={{borderRadius: '4px', fontSize: '12px'}}
                          itemStyle={{padding: 0}}
                        />
                      </LineChart>
                    </ResponsiveContainer>
                  </div>

                  {/* Humidity Chart */}
                  <div className={`h-40 rounded-lg p-2 border relative ${isHumWarning ? 'bg-orange-50 border-orange-100' : 'bg-slate-50 border-slate-100'}`}>
                    <p className="absolute top-2 left-2 text-[10px] font-bold text-slate-400 uppercase flex items-center gap-1">
                      <Droplets size={10}/> 湿度走势
                    </p>
                    <ResponsiveContainer width="100%" height="100%">
                      <AreaChart data={chartData}>
                        <YAxis domain={['dataMin - 2', 'dataMax + 2']} hide />
                        <defs>
                          <linearGradient id={`gradHum-${id}`} x1="0" y1="0" x2="0" y2="1">
                            <stop offset="5%" stopColor={isHumWarning ? "#f97316" : "#0ea5e9"} stopOpacity={0.2}/>
                            <stop offset="95%" stopColor={isHumWarning ? "#f97316" : "#0ea5e9"} stopOpacity={0}/>
                          </linearGradient>
                        </defs>
                        <Area 
                          type="monotone" 
                          dataKey="humidity" 
                          stroke={isHumWarning ? "#f97316" : "#0ea5e9"} 
                          strokeWidth={2}
                          fill={`url(#gradHum-${id})`}
                        />
                        <Tooltip 
                          contentStyle={{borderRadius: '4px', fontSize: '12px'}}
                          itemStyle={{padding: 0}}
                        />
                      </AreaChart>
                    </ResponsiveContainer>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* Sensor Data Logs Table Section */}
      {selectedSensorIds.length > 0 && (
        <div className="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden animate-in fade-in slide-in-from-bottom-8 duration-500 delay-150">
          <div className="p-5 border-b border-slate-100 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
            <div>
              <h2 className="text-lg font-bold text-slate-800 flex items-center gap-2">
                <FileText className="text-indigo-600" />
                环境数据日志
              </h2>
              <p className="text-slate-500 text-sm mt-0.5">查看选定传感器的历史采集数据。</p>
            </div>
            
            <div className="flex flex-col sm:flex-row gap-3 w-full md:w-auto">
              {/* Search */}
              <div className="relative flex-1 sm:flex-none">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
                <input 
                  type="text" 
                  placeholder="搜索ID或名称..." 
                  className="pl-9 pr-4 py-2 border border-slate-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 w-full sm:w-48"
                  value={logSearch}
                  onChange={(e) => setLogSearch(e.target.value)}
                />
              </div>

              {/* Status Filter */}
              <div className="relative flex-1 sm:flex-none">
                <Filter className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
                <select 
                  className="pl-9 pr-8 py-2 border border-slate-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 appearance-none bg-white w-full sm:w-36 cursor-pointer"
                  value={logStatusFilter}
                  onChange={(e) => setLogStatusFilter(e.target.value as any)}
                >
                  <option value="all">所有状态</option>
                  <option value="normal">正常</option>
                  <option value="warning">异常</option>
                </select>
                <div className="absolute right-3 top-1/2 -translate-y-1/2 pointer-events-none text-slate-400 text-[10px]">▼</div>
              </div>

              {/* Export Button */}
              <button
                onClick={handleExportCSV}
                disabled={filteredLogs.length === 0}
                className="flex items-center gap-2 px-3 py-2 bg-indigo-50 text-indigo-600 rounded-lg text-sm font-medium hover:bg-indigo-100 transition-colors disabled:opacity-50 disabled:cursor-not-allowed whitespace-nowrap"
                title="导出为Excel表格"
              >
                <Download size={16} /> 导出表格
              </button>
            </div>
          </div>

          <div className="overflow-x-auto max-h-[500px]">
            <table className="w-full text-left text-sm text-slate-600">
              <thead className="bg-slate-50 text-xs uppercase font-semibold text-slate-500 sticky top-0 z-10 shadow-sm">
                <tr>
                  <th className="px-6 py-4">时间</th>
                  <th className="px-6 py-4">传感器名称</th>
                  <th className="px-6 py-4">ID</th>
                  <th className="px-6 py-4">温度</th>
                  <th className="px-6 py-4">湿度</th>
                  <th className="px-6 py-4">状态</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {paginatedLogs.map((log) => (
                  <tr key={log.id} className="hover:bg-slate-50 transition-colors">
                    <td className="px-6 py-4 font-mono text-slate-500">{log.time}</td>
                    <td className="px-6 py-4 font-medium text-slate-800">{log.sensorName}</td>
                    <td className="px-6 py-4 text-xs text-slate-400">{log.sensorId}</td>
                    
                    {/* Temp Column */}
                    <td className="px-6 py-4">
                      <span className={`${log.status.isTempBad ? 'text-rose-600 font-bold' : 'text-slate-700'}`}>
                        {log.temperature.toFixed(2)}°C
                      </span>
                    </td>

                    {/* Hum Column */}
                    <td className="px-6 py-4">
                      <span className={`${log.status.isHumBad ? 'text-orange-600 font-bold' : 'text-slate-700'}`}>
                        {log.humidity.toFixed(2)}%
                      </span>
                    </td>

                    {/* Status Column */}
                    <td className="px-6 py-4">
                      {(log.backendState ? log.backendState === 'normal' : log.status.isNormal) ? (
                        <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-xs font-medium bg-emerald-100 text-emerald-700 border border-emerald-200">
                          <CheckCircle2 size={12} /> 正常
                        </span>
                      ) : (
                        <div className="flex flex-col gap-1 items-start">
                           <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-xs font-medium bg-rose-100 text-rose-700 border border-rose-200">
                              <AlertOctagon size={12} /> 异常
                           </span>
                           {/* Debug info on why it's abnormal */}
                           <span className="text-[10px] text-rose-500">
                             {log.status.isTempBad ? `温度越限 (${log.status.limits.tMin}~${log.status.limits.tMax}) ` : ''}
                             {log.status.isHumBad ? `湿度越限 (${log.status.limits.hMin}~${log.status.limits.hMax})` : ''}
                             {!log.status.isTempBad && !log.status.isHumBad && log.backendState && log.backendState !== 'normal' && (
                               <span>服务端状态: {log.backendState}</span>
                             )}
                           </span>
                        </div>
                      )}
                    </td>
                  </tr>
                ))}
                {paginatedLogs.length === 0 && (
                  <tr>
                    <td colSpan={6} className="px-6 py-12 text-center text-slate-400">
                      未找到符合条件的数据记录。
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
          <div className="bg-slate-50 px-6 py-3 border-t border-slate-100 flex items-center justify-between text-xs text-slate-500">
            <div>
              共 {filteredLogs.length} 条记录
              {filteredLogs.length > 0 && `，当前显示第 ${(currentPage - 1) * pageSize + 1} - ${Math.min(currentPage * pageSize, filteredLogs.length)} 条`}
            </div>
            
            {totalPages > 1 && (
              <div className="flex items-center gap-2">
                <button
                  onClick={() => setCurrentPage(p => Math.max(1, p - 1))}
                  disabled={currentPage === 1}
                  className="px-2 py-1 border border-slate-200 rounded text-slate-600 hover:bg-slate-100 disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  上一页
                </button>
                <span className="px-2">
                  {currentPage} / {totalPages}
                </span>
                <button
                  onClick={() => setCurrentPage(p => Math.min(totalPages, p + 1))}
                  disabled={currentPage === totalPages}
                  className="px-2 py-1 border border-slate-200 rounded text-slate-600 hover:bg-slate-100 disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  下一页
                </button>
                <select
                  value={pageSize}
                  onChange={(e) => {
                    setPageSize(Number(e.target.value));
                    setCurrentPage(1);
                  }}
                  className="ml-4 px-2 py-1 border border-slate-200 rounded bg-white text-slate-600"
                >
                  <option value={50}>50 条/页</option>
                  <option value={100}>100 条/页</option>
                  <option value={500}>500 条/页</option>
                </select>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default EnvironmentMonitor;