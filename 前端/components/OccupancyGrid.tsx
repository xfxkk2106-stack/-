import React, { useState, useEffect, useRef } from 'react';
import { Zone, Slot } from '../types';
import { api } from '../services/api';
import { Box, Wrench, Map, Plus, Settings, Trash2, X, Check, Edit2 } from 'lucide-react';

interface OccupancyGridProps {
  userRole?: string;
}

const OccupancyGrid: React.FC<OccupancyGridProps> = ({ userRole }) => {
  const [zones, setZones] = useState<Zone[]>([]);
  const [activeZoneId, setActiveZoneId] = useState<string>('');

  // Modal State
  const [showModal, setShowModal] = useState(false);
  const [modalMode, setModalMode] = useState<'ADD' | 'EDIT'>('ADD');
  const [editingZoneId, setEditingZoneId] = useState<string | null>(null);
  
  // Form State
  const [formName, setFormName] = useState('');
  const [formSlotCount, setFormSlotCount] = useState(20);

  // Slot Modal State
  const [showSlotModal, setShowSlotModal] = useState(false);
  const [selectedSlot, setSelectedSlot] = useState<{zoneId: string, slot: Slot} | null>(null);
  const [formSlotStatus, setFormSlotStatus] = useState<Slot['status']>('empty');
  const [formSlotItem, setFormSlotItem] = useState('');

  // WebSocket Ref
  const slotSocketRef = useRef<WebSocket | null>(null);

  const isAdmin = userRole === '仓库经理';

  const activeZone = zones.find(z => z.id === activeZoneId) || zones[0];

  useEffect(() => {
    fetchZones();
  }, []);

  // WebSocket Connection for Slots
  useEffect(() => {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsUrl = `${protocol}//${window.location.host}/ws-slots`;
    
    const connect = () => {
      const ws = new WebSocket(wsUrl);
      
      ws.onopen = () => {
        console.log('Connected to Slot WebSocket');
      };

      ws.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data);
          // Handle incoming slot update
          if (data.zoneId && data.slotId) {
             setZones(prevZones => prevZones.map(zone => {
               if (zone.id === data.zoneId) {
                 return {
                   ...zone,
                   slots: zone.slots.map(slot => {
                     if (slot.id === data.slotId) {
                       return { ...slot, status: data.status, item: data.item };
                     }
                     return slot;
                   })
                 };
               }
               return zone;
             }));
          }
        } catch (e) {
          console.error('Failed to parse slot WS message', e);
        }
      };

      ws.onclose = () => {
        console.log('Slot WebSocket closed, reconnecting...');
        setTimeout(connect, 3000);
      };

      slotSocketRef.current = ws;
    };

    connect();

    return () => {
      if (slotSocketRef.current) {
        slotSocketRef.current.close();
      }
    };
  }, []);

  const fetchZones = async () => {
    try {
      const data = await api.getZones();
      if (Array.isArray(data)) {
        setZones(data);
        if (data.length > 0 && !activeZoneId) {
          setActiveZoneId(data[0].id);
        }
      } else {
        console.warn('API returned non-array zones data:', data);
        setZones([]);
      }
    } catch (error) {
      console.error('Failed to fetch zones:', error);
    }
  };

  useEffect(() => {
    if (!activeZoneId && zones.length > 0) {
      setActiveZoneId(zones[0].id);
    }
  }, [zones, activeZoneId]);

  // Global Stats
  const allSlots = zones.flatMap(z => z.slots);
  const occupiedCount = allSlots.filter(s => s.status === 'occupied').length;
  const maintenanceCount = allSlots.filter(s => s.status === 'maintenance').length;
  const total = allSlots.length;
  const usagePercent = total > 0 ? Math.round((occupiedCount / total) * 100) : 0;

  // CRUD Operations
  const handleDeleteZone = async (id: string) => {
    if (confirm('确定要删除该分区吗？此操作无法撤销。')) {
      try {
        const response = await api.deleteZone(id);
        if (response && response.message) {
          alert(response.message);
        }
        const newZones = zones.filter(z => z.id !== id);
        setZones(newZones);
        if (activeZoneId === id && newZones.length > 0) {
          setActiveZoneId(newZones[0].id);
        } else if (newZones.length === 0) {
          setActiveZoneId('');
        }
      } catch (error) {
        console.error('Failed to delete zone:', error);
        alert('删除分区失败');
      }
    }
  };

  const openAddModal = () => {
    setModalMode('ADD');
    setFormName('');
    setFormSlotCount(24);
    setShowModal(true);
  };

  const openEditModal = (zone: Zone) => {
    setModalMode('EDIT');
    setEditingZoneId(zone.id);
    setFormName(zone.name);
    setFormSlotCount(zone.slots.length);
    setShowModal(true);
  };

  const handleSaveZone = async () => {
    if (!formName.trim() || formSlotCount < 1) return;

    if (modalMode === 'ADD') {
      const newId = `z-${Date.now()}`;
      // Basic prefix extraction from name or random char
      const prefix = formName.charAt(0).toUpperCase().replace(/[^A-Z]/g, '') || 'X';
      
      const newSlots: Slot[] = Array.from({ length: formSlotCount }, (_, i) => ({
        id: `${newId}-${i+1}`,
        code: `${prefix}-${(i+1).toString().padStart(2, '0')}`,
        status: 'empty',
      }));

      const newZone: Zone = {
        id: newId,
        name: formName,
        slots: newSlots
      };

      try {
        const createdZone = await api.createZone(newZone);
        setZones([...zones, createdZone]);
        setActiveZoneId(createdZone.id); // Use returned ID if possible, but here we generated it client side. Ideally backend generates ID.
        // If backend generates ID, we should use createdZone.id
      } catch (error) {
        console.error('Failed to create zone:', error);
      }

    } else if (modalMode === 'EDIT' && editingZoneId) {
      const zoneToUpdate = zones.find(z => z.id === editingZoneId);
      if (!zoneToUpdate) return;

      let updatedSlots = [...zoneToUpdate.slots];
      const currentCount = zoneToUpdate.slots.length;
      
      if (formSlotCount > currentCount) {
        // Add more slots
        const prefix = zoneToUpdate.slots[0]?.code.split('-')[0] || 'X';
        for (let i = currentCount; i < formSlotCount; i++) {
          updatedSlots.push({
            id: `${zoneToUpdate.id}-${i+1}`,
            code: `${prefix}-${(i+1).toString().padStart(2, '0')}`,
            status: 'empty'
          });
        }
      } else if (formSlotCount < currentCount) {
        // Remove slots from end
        updatedSlots = updatedSlots.slice(0, formSlotCount);
      }

      const updatedZone: Zone = { ...zoneToUpdate, name: formName, slots: updatedSlots };

      try {
        await api.updateZone(updatedZone);
        setZones(zones.map(z => z.id === editingZoneId ? updatedZone : z));
      } catch (error) {
        console.error('Failed to update zone:', error);
      }
    }

    setShowModal(false);
  };

  const handleSlotClick = (zoneId: string, slot: Slot) => {
    setSelectedSlot({ zoneId, slot });
    setFormSlotStatus(slot.status);
    setFormSlotItem(slot.item || '');
    setShowSlotModal(true);
  };

  const handleSaveSlot = () => {
    if (!selectedSlot || !slotSocketRef.current) return;

    const message = {
      zoneId: selectedSlot.zoneId,
      slotId: selectedSlot.slot.id,
      status: formSlotStatus,
      item: formSlotItem
    };

    if (slotSocketRef.current.readyState === WebSocket.OPEN) {
      slotSocketRef.current.send(JSON.stringify(message));
      
      // Optimistic update
      setZones(prevZones => prevZones.map(zone => {
         if (zone.id === selectedSlot.zoneId) {
           return {
             ...zone,
             slots: zone.slots.map(slot => {
               if (slot.id === selectedSlot.slot.id) {
                 return { ...slot, status: formSlotStatus, item: formSlotItem };
               }
               return slot;
             })
           };
         }
         return zone;
      }));
      
      setShowSlotModal(false);
    } else {
      alert('WebSocket connection is not open. Please try again.');
    }
  };

  const getSlotColor = (status: Slot['status']) => {
    switch (status) {
      case 'occupied': return 'bg-indigo-500 border-indigo-600 hover:bg-indigo-600';
      case 'maintenance': return 'bg-amber-400 border-amber-500 hover:bg-amber-500';
      case 'empty': return 'bg-slate-100 border-slate-200 hover:bg-slate-200';
      default: return 'bg-gray-100';
    }
  };

  return (
    <div className="space-y-6">
      {/* Global Stats Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-200">
           <p className="text-slate-500 text-sm font-medium">全仓容量使用率</p>
           <div className="flex items-end gap-2 mt-2">
             <h3 className="text-4xl font-bold text-slate-800">{usagePercent}%</h3>
             <span className="mb-1 text-sm text-slate-500">已占用</span>
           </div>
           <div className="w-full bg-slate-100 rounded-full h-2 mt-4">
             <div className="bg-indigo-500 h-2 rounded-full" style={{width: `${usagePercent}%`}}></div>
           </div>
        </div>
        
        <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-200">
           <p className="text-slate-500 text-sm font-medium">全仓空闲货位</p>
           <h3 className="text-4xl font-bold text-slate-800 mt-2">{total - occupiedCount - maintenanceCount}</h3>
           <p className="text-xs text-slate-400 mt-1">可立即存储</p>
        </div>

        <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-200">
           <p className="text-slate-500 text-sm font-medium">维护中</p>
           <h3 className="text-4xl font-bold text-slate-800 mt-2">{maintenanceCount}</h3>
           <p className="text-xs text-amber-500 mt-1">当前离线货位</p>
        </div>
      </div>

      {/* Main Grid View */}
      <div className="bg-white p-8 rounded-xl shadow-sm border border-slate-200 min-h-[500px]">
        {/* Controls Header */}
        <div className="flex flex-col md:flex-row items-start md:items-center justify-between mb-8 gap-4">
          <div className="flex flex-wrap gap-2">
            {zones.map(zone => (
              <button
                key={zone.id}
                onClick={() => setActiveZoneId(zone.id)}
                className={`px-4 py-2 rounded-lg text-sm font-medium transition-all ${
                  activeZoneId === zone.id
                    ? 'bg-indigo-600 text-white shadow-md shadow-indigo-200'
                    : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
                }`}
              >
                {zone.name}
              </button>
            ))}
          </div>

          {isAdmin && (
            <div className="flex items-center gap-2">
              <button
                onClick={openAddModal}
                className="flex items-center gap-2 px-3 py-2 bg-slate-900 text-white rounded-lg text-sm font-medium hover:bg-slate-800"
              >
                <Plus size={16} /> 新增分区
              </button>
            </div>
          )}
        </div>

        {activeZone ? (
          <div className="animate-in fade-in slide-in-from-bottom-2 duration-300">
            <div className="flex justify-between items-center mb-6">
              <h3 className="text-lg font-bold text-slate-800 flex items-center gap-2">
                <Map className="text-indigo-500" size={20} />
                {activeZone.name} 视图
                <span className="text-xs font-normal text-slate-400 bg-slate-100 px-2 py-1 rounded-full ml-2">
                  {activeZone.slots.length} 个货位
                </span>
              </h3>

              {isAdmin && (
                <div className="flex gap-2">
                  <button 
                    onClick={() => openEditModal(activeZone)}
                    className="p-2 text-slate-500 hover:text-indigo-600 hover:bg-indigo-50 rounded-lg transition-colors"
                    title="编辑分区"
                  >
                    <Edit2 size={18} />
                  </button>
                  <button 
                    onClick={() => handleDeleteZone(activeZone.id)}
                    className="p-2 text-slate-500 hover:text-rose-600 hover:bg-rose-50 rounded-lg transition-colors"
                    title="删除分区"
                  >
                    <Trash2 size={18} />
                  </button>
                </div>
              )}
            </div>

            {/* The Grid */}
            <div className="grid grid-cols-6 sm:grid-cols-8 md:grid-cols-10 lg:grid-cols-12 gap-3">
              {activeZone.slots.map((slot) => (
                <div 
                  key={slot.id}
                  onClick={() => handleSlotClick(activeZone.id, slot)}
                  className={`aspect-square rounded-md border-b-4 transition-all duration-200 group relative flex items-center justify-center cursor-pointer ${getSlotColor(slot.status)}`}
                >
                  <span className="text-[10px] font-bold text-slate-500/50 group-hover:text-white/80 select-none">{slot.code}</span>
                  
                  {/* Icon Overlay */}
                  {slot.status === 'occupied' && <Box className="absolute text-white/90 w-5 h-5" />}
                  {slot.status === 'maintenance' && <Wrench className="absolute text-white/90 w-4 h-4" />}

                  {/* Tooltip */}
                  <div className="absolute bottom-full left-1/2 -translate-x-1/2 mb-2 w-32 bg-slate-800 text-white text-xs rounded-md py-2 px-3 opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none z-10 shadow-xl">
                    <p className="font-semibold text-slate-300 border-b border-slate-700 pb-1 mb-1">货位 {slot.code}</p>
                    <p className="capitalize text-slate-400">状态: <span className="text-white">{slot.status === 'occupied' ? '已占用' : slot.status === 'maintenance' ? '维护中' : '空闲'}</span></p>
                    {slot.item && <p className="text-indigo-300 mt-1 truncate">{slot.item}</p>}
                    <div className="absolute top-full left-1/2 -translate-x-1/2 border-4 border-transparent border-t-slate-800"></div>
                  </div>
                </div>
              ))}
            </div>
            
            <div className="flex gap-6 mt-8 justify-center border-t border-slate-100 pt-6">
              <div className="flex items-center gap-2 text-sm text-slate-600">
                <div className="w-4 h-4 rounded bg-slate-100 border border-slate-200"></div> 空闲
              </div>
              <div className="flex items-center gap-2 text-sm text-slate-600">
                <div className="w-4 h-4 rounded bg-indigo-500"></div> 占用
              </div>
              <div className="flex items-center gap-2 text-sm text-slate-600">
                <div className="w-4 h-4 rounded bg-amber-400"></div> 维护
              </div>
            </div>
          </div>
        ) : (
          <div className="flex flex-col items-center justify-center h-64 text-slate-400">
            <Map size={48} className="mb-4 opacity-20" />
            <p>暂无分区数据</p>
            {isAdmin && <p className="text-sm mt-2">点击“新增分区”开始布局</p>}
          </div>
        )}
      </div>

      {/* Edit/Add Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-md overflow-hidden animate-in zoom-in-95 duration-200">
            <div className="bg-indigo-600 p-6 flex justify-between items-center text-white">
              <h3 className="font-bold text-lg flex items-center gap-2">
                <Settings size={20} />
                {modalMode === 'ADD' ? '新增分区' : '编辑分区'}
              </h3>
              <button onClick={() => setShowModal(false)} className="hover:bg-indigo-500 p-1 rounded transition-colors">
                <X size={20} />
              </button>
            </div>
            
            <div className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">分区名称</label>
                <input
                  type="text"
                  value={formName}
                  onChange={(e) => setFormName(e.target.value)}
                  placeholder="例如：D区 (冷藏)"
                  className="w-full px-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">货位数量</label>
                <input
                  type="number"
                  min="1"
                  max="500"
                  value={formSlotCount}
                  onChange={(e) => setFormSlotCount(parseInt(e.target.value) || 0)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                />
                <p className="text-xs text-slate-400 mt-1">系统将自动生成对应数量的货位网格。</p>
              </div>

              {modalMode === 'EDIT' && (
                <div className="bg-amber-50 text-amber-600 text-xs p-3 rounded-lg flex items-start gap-2">
                  <Settings size={14} className="mt-0.5 shrink-0" />
                  若减少货位数量，超出范围的现有货位数据将被移除。
                </div>
              )}
            </div>

            <div className="p-4 bg-slate-50 border-t border-slate-100 flex justify-end gap-3">
              <button
                onClick={() => setShowModal(false)}
                className="px-4 py-2 text-slate-600 font-medium hover:bg-slate-200 rounded-lg transition-colors"
              >
                取消
              </button>
              <button
                onClick={handleSaveZone}
                className="px-4 py-2 bg-indigo-600 text-white font-medium hover:bg-indigo-700 rounded-lg transition-colors flex items-center gap-2"
              >
                <Check size={16} /> 保存
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Slot Edit Modal */}
      {showSlotModal && selectedSlot && (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-sm overflow-hidden animate-in zoom-in-95 duration-200">
            <div className="bg-slate-900 p-5 flex justify-between items-center text-white">
              <h3 className="font-bold text-lg flex items-center gap-2">
                <Box size={20} />
                编辑货位 {selectedSlot.slot.code}
              </h3>
              <button onClick={() => setShowSlotModal(false)} className="hover:bg-slate-700 p-1 rounded transition-colors">
                <X size={20} />
              </button>
            </div>
            
            <div className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">状态</label>
                <select
                  value={formSlotStatus}
                  onChange={(e) => setFormSlotStatus(e.target.value as Slot['status'])}
                  className="w-full px-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 bg-white"
                >
                  <option value="empty">空闲</option>
                  <option value="occupied">占用</option>
                  <option value="maintenance">维护中</option>
                </select>
              </div>
              
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">存储物品</label>
                <input
                  type="text"
                  value={formSlotItem}
                  onChange={(e) => setFormSlotItem(e.target.value)}
                  placeholder="例如：电机 X500"
                  className="w-full px-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                  disabled={formSlotStatus === 'empty'}
                />
              </div>
            </div>

            <div className="p-4 bg-slate-50 border-t border-slate-100 flex justify-end gap-3">
              <button
                onClick={() => setShowSlotModal(false)}
                className="px-4 py-2 text-slate-600 font-medium hover:bg-slate-200 rounded-lg transition-colors"
              >
                取消
              </button>
              <button
                onClick={handleSaveSlot}
                className="px-4 py-2 bg-indigo-600 text-white font-medium hover:bg-indigo-700 rounded-lg transition-colors flex items-center gap-2"
              >
                <Check size={16} /> 保存
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default OccupancyGrid;