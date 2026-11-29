import React, { useState, useEffect } from 'react';
import { SystemSettings, User, Sensor } from '../types';
import { api } from '../services/api';
import { Settings, Thermometer, Droplets, Save, AlertTriangle, Check, Mail, Phone, ShieldCheck, Timer, UserCircle, Briefcase, Hash, Lock, Server, Edit3, Trash, RotateCcw } from 'lucide-react';

interface SettingsPanelProps {
  settings: SystemSettings;
  onUpdateSettings: (settings: SystemSettings) => void;
  currentUser: User;
  sensors: Sensor[];
  onUpdateSensors: (sensors: Sensor[]) => void;
}

const SettingsPanel: React.FC<SettingsPanelProps> = ({ settings, onUpdateSettings, currentUser, sensors, onUpdateSensors }) => {
  const [formData, setFormData] = useState<SystemSettings>(settings);
  const [isSaved, setIsSaved] = useState(false);
  const [localSensors, setLocalSensors] = useState<Sensor[]>(sensors);

  // Batch Editing State
  const [selectedSensorIds, setSelectedSensorIds] = useState<Set<string>>(new Set());
  const [batchTempMax, setBatchTempMax] = useState<string>('');
  const [batchTempMin, setBatchTempMin] = useState<string>('');
  const [batchHumMax, setBatchHumMax] = useState<string>('');
  const [batchHumMin, setBatchHumMin] = useState<string>('');

  // Verification Code State
  const [emailCode, setEmailCode] = useState('');
  const [phoneCode, setPhoneCode] = useState('');
  
  // Timer State
  const [emailTimer, setEmailTimer] = useState(0);
  const [phoneTimer, setPhoneTimer] = useState(0);

  // Check permissions
  const isManager = currentUser.role === '仓库经理';
  const isSupervisor = currentUser.role === '主管';
  const canEdit = isManager || isSupervisor;

  // Sync props to local state
  useEffect(() => {
    if (isManager) {
      setLocalSensors(sensors);
    } else if (isSupervisor) {
      const assignedIds = currentUser.assignedSensors || [];
      setLocalSensors(sensors.filter(s => assignedIds.includes(s.id)));
    } else {
      setLocalSensors([]);
    }
  }, [sensors, isManager, isSupervisor, currentUser.assignedSensors]);

  // Effect to handle countdowns
  useEffect(() => {
    let emailInterval: number;
    if (emailTimer > 0) {
      emailInterval = window.setInterval(() => {
        setEmailTimer((prev) => prev - 1);
      }, 1000);
    }
    return () => clearInterval(emailInterval);
  }, [emailTimer]);

  useEffect(() => {
    let phoneInterval: number;
    if (phoneTimer > 0) {
      phoneInterval = window.setInterval(() => {
        setPhoneTimer((prev) => prev - 1);
      }, 1000);
    }
    return () => clearInterval(phoneInterval);
  }, [phoneTimer]);

  const startEmailTimer = async () => {
    if (!isManager) return; // Only manager can trigger this
    if (!formData.alertEmail) {
      alert('请先填写邮箱地址');
      return;
    }
    try {
      await api.sendVerificationCode('email', formData.alertEmail);
      setEmailTimer(60);
      alert(`验证码已发送至 ${formData.alertEmail}`);
    } catch (error: any) {
      console.error('Failed to send email verification code:', error);
      alert(`发送验证码失败: ${error.message || '未知错误'}`);
    }
  };

  const startPhoneTimer = async () => {
    if (!isManager) return; // Only manager can trigger this
    if (!formData.alertPhone) {
      alert('请先填写手机号码');
      return;
    }
    try {
      await api.sendVerificationCode('phone', formData.alertPhone);
      setPhoneTimer(60);
      alert(`验证码已发送至 ${formData.alertPhone}`);
    } catch (error: any) {
      console.error('Failed to send phone verification code:', error);
      alert(`发送验证码失败: ${error.message || '未知错误'}`);
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (!isManager) return; // Prevent changes if not manager
    const { name, value } = e.target;
    if (['tempMin', 'tempMax', 'humMin', 'humMax'].includes(name)) {
      setFormData(prev => ({ ...prev, [name]: parseFloat(value) || 0 }));
    } else {
      setFormData(prev => ({ ...prev, [name]: value }));
    }
    setIsSaved(false);
  };

  const handleSensorChange = (id: string, field: keyof NonNullable<Sensor['thresholds']>, value: string) => {
    setLocalSensors(prev => prev.map(s => {
      if (s.id !== id) return s;
      
      const currentThresholds = s.thresholds || {};
      const numValue = value === '' ? undefined : parseFloat(value);
      
      // If value is empty, remove the key to fallback to global
      const newThresholds = { ...currentThresholds, [field]: numValue };
      
      // Clean up undefined keys
      if (numValue === undefined) {
         delete newThresholds[field];
      }

      // If object is empty, set to undefined
      const finalThresholds = Object.keys(newThresholds).length > 0 ? newThresholds : undefined;

      return { ...s, thresholds: finalThresholds };
    }));
    setIsSaved(false);
  };

  const toggleSensorSelection = (id: string) => {
    const newSet = new Set(selectedSensorIds);
    if (newSet.has(id)) newSet.delete(id);
    else newSet.add(id);
    setSelectedSensorIds(newSet);
  };

  const selectAllSensors = (checked: boolean) => {
    if (checked) {
      setSelectedSensorIds(new Set(localSensors.map(s => s.id)));
    } else {
      setSelectedSensorIds(new Set());
    }
  };

  const applyBatchSettings = () => {
    if (selectedSensorIds.size === 0) return;

    setLocalSensors(prev => prev.map(s => {
      if (!selectedSensorIds.has(s.id)) return s;

      const newThresholds = { ...s.thresholds };
      
      if (batchTempMax !== '') newThresholds.tempMax = parseFloat(batchTempMax);
      if (batchTempMin !== '') newThresholds.tempMin = parseFloat(batchTempMin);
      if (batchHumMax !== '') newThresholds.humMax = parseFloat(batchHumMax);
      if (batchHumMin !== '') newThresholds.humMin = parseFloat(batchHumMin);

      return { ...s, thresholds: newThresholds };
    }));

    // Clear batch inputs
    setBatchTempMax('');
    setBatchTempMin('');
    setBatchHumMax('');
    setBatchHumMin('');
    alert(`已将设置应用到 ${selectedSensorIds.size} 个传感器`);
    setIsSaved(false);
  };

  const clearSensorSettings = (id: string) => {
    setLocalSensors(prev => prev.map(s => s.id === id ? { ...s, thresholds: undefined } : s));
    setIsSaved(false);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    try {
      // Update Settings - Only Manager
      if (isManager) {
        await api.updateSettings(formData, { emailCode, phoneCode });
        onUpdateSettings(formData);
      }

      // Update Sensors
      await Promise.all(localSensors.map(sensor => api.updateSensor(sensor)));
      
      // Merge updates back to parent
      if (isSupervisor) {
        const updatedIds = new Set(localSensors.map(s => s.id));
        const mergedSensors = sensors.map(s => {
          if (updatedIds.has(s.id)) {
            return localSensors.find(ls => ls.id === s.id) || s;
          }
          return s;
        });
        onUpdateSensors(mergedSensors);
      } else {
        onUpdateSensors(localSensors);
      }

      setIsSaved(true);
      setEmailCode('');
      setPhoneCode('');
      setTimeout(() => setIsSaved(false), 3000);
    } catch (error) {
      console.error('Failed to save settings:', error);
      alert('保存设置失败，请重试');
    }
  };

  return (
    <div className="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden flex flex-col h-full animate-in fade-in slide-in-from-bottom-2 duration-300">
      <div className="p-6 border-b border-slate-100">
        <h2 className="text-lg font-bold text-slate-800 flex items-center gap-2">
          <Settings className="text-indigo-600" />
          系统设置
        </h2>
        <p className="text-slate-500 text-sm mt-1">
          {isManager ? '查看个人信息及配置环境告警参数。' : '查看个人账户信息。'}
        </p>
      </div>

      <div className="flex-1 overflow-y-auto p-6 md:p-8">
        <div className="max-w-4xl mx-auto space-y-8">
          
          {/* User Profile Card */}
          <div className="bg-gradient-to-br from-indigo-50 to-white border border-indigo-100 rounded-2xl p-6 flex flex-col sm:flex-row items-center sm:items-start gap-6 shadow-sm">
            <div className="shrink-0">
               <div className="w-20 h-20 bg-white rounded-full flex items-center justify-center text-indigo-200 shadow-md border-4 border-white">
                 <UserCircle size={64} className="text-indigo-400" />
               </div>
            </div>
            <div className="flex-1 text-center sm:text-left space-y-3 w-full">
              <div className="flex flex-col sm:flex-row items-center justify-between gap-2">
                 <div>
                   <h3 className="text-xl font-bold text-slate-800">{currentUser.name}</h3>
                   <p className="text-sm text-slate-500">最后登录: {currentUser.lastLogin || '刚刚'}</p>
                 </div>
                 <span className={`px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wide ${
                   currentUser.role === '仓库经理' 
                     ? 'bg-purple-100 text-purple-700 border border-purple-200' 
                     : 'bg-blue-100 text-blue-700 border border-blue-200'
                 }`}>
                   {currentUser.role}
                 </span>
              </div>
              
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2">
                <div className="bg-white/60 p-2 rounded-lg border border-slate-100 flex items-center gap-3">
                   <div className="p-1.5 bg-slate-100 rounded-md text-slate-500">
                     <Hash size={16} />
                   </div>
                   <div className="text-left">
                     <p className="text-[10px] text-slate-400 uppercase font-bold">系统账号</p>
                     <p className="text-sm font-medium text-slate-700">{currentUser.username}</p>
                   </div>
                </div>
                <div className="bg-white/60 p-2 rounded-lg border border-slate-100 flex items-center gap-3">
                   <div className="p-1.5 bg-slate-100 rounded-md text-slate-500">
                     <Briefcase size={16} />
                   </div>
                   <div className="text-left">
                     <p className="text-[10px] text-slate-400 uppercase font-bold">职位信息</p>
                     <p className="text-sm font-medium text-slate-700">{currentUser.role}</p>
                   </div>
                </div>
              </div>
            </div>
          </div>

          {canEdit ? (
            <form onSubmit={handleSubmit} className="space-y-10 animate-in fade-in slide-in-from-bottom-2 duration-500">
              
              {/* GLOBAL THRESHOLDS - Manager Only */}
              {isManager && (
                <div className="space-y-6">
                  <h3 className="text-sm font-bold text-slate-400 uppercase tracking-wider flex items-center gap-2">
                    <AlertTriangle size={16} /> 全局默认告警阈值
                  </h3>
                  
                  <div className="bg-white p-6 rounded-xl border border-slate-200 shadow-sm grid grid-cols-1 md:grid-cols-2 gap-8">
                    {/* Temperature */}
                    <div className="space-y-4">
                      <div className="flex items-center gap-2 mb-2 text-indigo-600 font-medium">
                        <Thermometer size={18} /> 温度限制 (°C)
                      </div>
                      <div className="grid grid-cols-2 gap-4">
                        <div>
                          <label className="block text-xs font-medium text-slate-500 mb-1">最低 (下限)</label>
                          <input
                            type="number"
                            name="tempMin"
                            value={formData.tempMin}
                            onChange={handleChange}
                            className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                          />
                        </div>
                        <div>
                          <label className="block text-xs font-medium text-slate-500 mb-1">最高 (上限)</label>
                          <input
                            type="number"
                            name="tempMax"
                            value={formData.tempMax}
                            onChange={handleChange}
                            className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                          />
                        </div>
                      </div>
                    </div>

                    {/* Humidity */}
                    <div className="space-y-4">
                      <div className="flex items-center gap-2 mb-2 text-sky-600 font-medium">
                        <Droplets size={18} /> 湿度限制 (%)
                      </div>
                      <div className="grid grid-cols-2 gap-4">
                        <div>
                          <label className="block text-xs font-medium text-slate-500 mb-1">最低 (下限)</label>
                          <input
                            type="number"
                            name="humMin"
                            value={formData.humMin}
                            onChange={handleChange}
                            className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                          />
                        </div>
                        <div>
                          <label className="block text-xs font-medium text-slate-500 mb-1">最高 (上限)</label>
                          <input
                            type="number"
                            name="humMax"
                            value={formData.humMax}
                            onChange={handleChange}
                            className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                          />
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              )}

              {/* INDIVIDUAL SENSOR CONFIG */}
              <div className="space-y-6">
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                  <h3 className="text-sm font-bold text-slate-400 uppercase tracking-wider flex items-center gap-2">
                    <Server size={16} /> 传感器独立配置
                  </h3>
                  {selectedSensorIds.size > 0 && (
                     <div className="bg-indigo-50 border border-indigo-100 px-3 py-1.5 rounded-lg flex items-center gap-3 animate-in fade-in slide-in-from-right-4">
                        <span className="text-xs font-bold text-indigo-700">批量设置 ({selectedSensorIds.size})</span>
                        <div className="h-4 w-px bg-indigo-200"></div>
                        <input type="number" placeholder="Temp Min" className="w-16 h-7 text-xs px-2 border border-indigo-200 rounded focus:outline-none" onChange={e => setBatchTempMin(e.target.value)} value={batchTempMin}/>
                        <input type="number" placeholder="Temp Max" className="w-16 h-7 text-xs px-2 border border-indigo-200 rounded focus:outline-none" onChange={e => setBatchTempMax(e.target.value)} value={batchTempMax}/>
                        <input type="number" placeholder="Hum Min" className="w-16 h-7 text-xs px-2 border border-indigo-200 rounded focus:outline-none" onChange={e => setBatchHumMin(e.target.value)} value={batchHumMin}/>
                        <input type="number" placeholder="Hum Max" className="w-16 h-7 text-xs px-2 border border-indigo-200 rounded focus:outline-none" onChange={e => setBatchHumMax(e.target.value)} value={batchHumMax}/>
                        <button type="button" onClick={applyBatchSettings} className="bg-indigo-600 text-white p-1 rounded hover:bg-indigo-700"><Check size={14}/></button>
                     </div>
                  )}
                </div>

                <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
                  <div className="overflow-x-auto">
                    <table className="w-full text-sm text-left">
                      <thead className="bg-slate-50 text-xs text-slate-500 uppercase font-semibold">
                        <tr>
                          <th className="px-4 py-3 w-10">
                            <input 
                              type="checkbox" 
                              className="rounded border-slate-300 text-indigo-600 focus:ring-indigo-500"
                              onChange={(e) => selectAllSensors(e.target.checked)}
                              checked={localSensors.length > 0 && selectedSensorIds.size === localSensors.length}
                            />
                          </th>
                          <th className="px-4 py-3">传感器名称</th>
                          <th className="px-4 py-3 text-center">Temp Min</th>
                          <th className="px-4 py-3 text-center">Temp Max</th>
                          <th className="px-4 py-3 text-center">Hum Min</th>
                          <th className="px-4 py-3 text-center">Hum Max</th>
                          <th className="px-4 py-3 text-right">操作</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-100">
                        {localSensors.map((sensor) => {
                          const isCustom = !!sensor.thresholds;
                          return (
                            <tr key={sensor.id} className={`hover:bg-slate-50 group transition-colors ${isCustom ? 'bg-indigo-50/30' : ''}`}>
                              <td className="px-4 py-3">
                                <input 
                                  type="checkbox" 
                                  checked={selectedSensorIds.has(sensor.id)}
                                  onChange={() => toggleSensorSelection(sensor.id)}
                                  className="rounded border-slate-300 text-indigo-600 focus:ring-indigo-500"
                                />
                              </td>
                              <td className="px-4 py-3">
                                <div className="font-medium text-slate-800">{sensor.name}</div>
                                <div className="text-xs text-slate-400">{sensor.id}</div>
                              </td>
                              {/* Temp Min */}
                              <td className="px-4 py-2">
                                <input 
                                  type="number" 
                                  className={`w-full text-center bg-transparent border-b focus:border-indigo-500 focus:outline-none py-1 ${sensor.thresholds?.tempMin !== undefined ? 'font-bold text-indigo-600 border-indigo-200' : 'text-slate-400 border-transparent placeholder:text-slate-300'}`}
                                  placeholder={`${formData.tempMin}`}
                                  value={sensor.thresholds?.tempMin ?? ''}
                                  onChange={(e) => handleSensorChange(sensor.id, 'tempMin', e.target.value)}
                                />
                              </td>
                              {/* Temp Max */}
                              <td className="px-4 py-2">
                                <input 
                                  type="number" 
                                  className={`w-full text-center bg-transparent border-b focus:border-indigo-500 focus:outline-none py-1 ${sensor.thresholds?.tempMax !== undefined ? 'font-bold text-indigo-600 border-indigo-200' : 'text-slate-400 border-transparent placeholder:text-slate-300'}`}
                                  placeholder={`${formData.tempMax}`}
                                  value={sensor.thresholds?.tempMax ?? ''}
                                  onChange={(e) => handleSensorChange(sensor.id, 'tempMax', e.target.value)}
                                />
                              </td>
                              {/* Hum Min */}
                              <td className="px-4 py-2">
                                <input 
                                  type="number" 
                                  className={`w-full text-center bg-transparent border-b focus:border-indigo-500 focus:outline-none py-1 ${sensor.thresholds?.humMin !== undefined ? 'font-bold text-sky-600 border-sky-200' : 'text-slate-400 border-transparent placeholder:text-slate-300'}`}
                                  placeholder={`${formData.humMin}`}
                                  value={sensor.thresholds?.humMin ?? ''}
                                  onChange={(e) => handleSensorChange(sensor.id, 'humMin', e.target.value)}
                                />
                              </td>
                              {/* Hum Max */}
                              <td className="px-4 py-2">
                                <input 
                                  type="number" 
                                  className={`w-full text-center bg-transparent border-b focus:border-indigo-500 focus:outline-none py-1 ${sensor.thresholds?.humMax !== undefined ? 'font-bold text-sky-600 border-sky-200' : 'text-slate-400 border-transparent placeholder:text-slate-300'}`}
                                  placeholder={`${formData.humMax}`}
                                  value={sensor.thresholds?.humMax ?? ''}
                                  onChange={(e) => handleSensorChange(sensor.id, 'humMax', e.target.value)}
                                />
                              </td>
                              <td className="px-4 py-3 text-right">
                                {isCustom && (
                                  <button
                                    type="button"
                                    onClick={() => clearSensorSettings(sensor.id)}
                                    className="text-slate-400 hover:text-amber-600 p-1 rounded-md transition-colors"
                                    title="重置为全局默认"
                                  >
                                    <RotateCcw size={16} />
                                  </button>
                                )}
                              </td>
                            </tr>
                          );
                        })}
                      </tbody>
                    </table>
                  </div>
                  <div className="px-4 py-2 bg-slate-50 border-t border-slate-100 text-xs text-slate-500 flex justify-between">
                     <span>提示: 若输入框为空，则自动使用上方全局默认阈值。</span>
                     <span>已选 {selectedSensorIds.size} 项</span>
                  </div>
                </div>
              </div>

              <div className="border-t border-slate-100 my-8"></div>

              {/* Contact Info - Manager Only */}
              {isManager && (
                <div className="space-y-6">
                  <h3 className="text-sm font-bold text-slate-400 uppercase tracking-wider flex items-center gap-2">
                    <ShieldCheck size={16} /> 告警通知设置
                  </h3>
                  
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
                    {/* Email Section */}
                    <div className="space-y-4">
                      <div>
                        <label className="block text-sm font-medium text-slate-700 mb-2 flex items-center gap-2">
                          <Mail size={16} className="text-slate-400" /> 告警通知邮箱
                        </label>
                        <input
                          type="email"
                          name="alertEmail"
                          value={formData.alertEmail}
                          onChange={handleChange}
                          placeholder="admin@example.com"
                          className="w-full px-4 py-2.5 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                        />
                      </div>
                      
                      <div className="flex gap-2">
                        <div className="flex-1 relative">
                           <ShieldCheck className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-300" size={16} />
                           <input
                             type="text"
                             value={emailCode}
                             onChange={(e) => setEmailCode(e.target.value)}
                             placeholder="邮箱验证码"
                             className="w-full pl-9 pr-3 py-2.5 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 text-sm"
                           />
                        </div>
                        <button
                          type="button"
                          onClick={startEmailTimer}
                          disabled={emailTimer > 0}
                          className="w-28 flex items-center justify-center bg-slate-100 text-slate-600 text-xs font-medium rounded-lg hover:bg-slate-200 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
                        >
                          {emailTimer > 0 ? (
                            <span className="flex items-center gap-1 font-mono">
                              <Timer size={12} /> {emailTimer}s
                            </span>
                          ) : '获取验证码'}
                        </button>
                      </div>
                      <p className="text-xs text-slate-400">用于接收系统严重异常告警邮件。</p>
                    </div>

                    {/* Phone Section */}
                    <div className="space-y-4">
                      <div>
                        <label className="block text-sm font-medium text-slate-700 mb-2 flex items-center gap-2">
                          <Phone size={16} className="text-slate-400" /> 紧急联系电话
                        </label>
                        <input
                          type="tel"
                          name="alertPhone"
                          value={formData.alertPhone}
                          onChange={handleChange}
                          placeholder="13800000000"
                          className="w-full px-4 py-2.5 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                        />
                      </div>

                      <div className="flex gap-2">
                        <div className="flex-1 relative">
                           <ShieldCheck className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-300" size={16} />
                           <input
                             type="text"
                             value={phoneCode}
                             onChange={(e) => setPhoneCode(e.target.value)}
                             placeholder="短信验证码"
                             className="w-full pl-9 pr-3 py-2.5 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 text-sm"
                           />
                        </div>
                        <button
                          type="button"
                          onClick={startPhoneTimer}
                          disabled={phoneTimer > 0}
                          className="w-28 flex items-center justify-center bg-slate-100 text-slate-600 text-xs font-medium rounded-lg hover:bg-slate-200 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
                        >
                          {phoneTimer > 0 ? (
                            <span className="flex items-center gap-1 font-mono">
                              <Timer size={12} /> {phoneTimer}s
                            </span>
                          ) : '获取验证码'}
                        </button>
                      </div>
                      <p className="text-xs text-slate-400">用于接收紧急情况下的短信通知。</p>
                    </div>
                  </div>
                </div>
              )}

              <div className="pt-8 flex items-center justify-end gap-4 sticky bottom-0 bg-white/95 backdrop-blur-sm p-4 border-t border-slate-100">
                 {isSaved && (
                   <span className="text-emerald-600 text-sm font-medium animate-in fade-in slide-in-from-right-4 flex items-center gap-1">
                     <Check size={16} /> 设置已保存
                   </span>
                 )}
                 <button
                  type="submit"
                  className="flex items-center gap-2 px-8 py-3 bg-indigo-600 text-white rounded-xl font-bold shadow-lg shadow-indigo-200 hover:bg-indigo-700 hover:shadow-xl transition-all active:scale-95"
                 >
                   <Save size={18} />
                   保存全部设置
                 </button>
              </div>
            </form>
          ) : (
            <div className="bg-slate-50 border border-slate-100 rounded-xl p-8 flex flex-col items-center justify-center text-center animate-in fade-in slide-in-from-bottom-2 duration-500 delay-100">
               <div className="w-12 h-12 bg-slate-200 rounded-full flex items-center justify-center mb-4 text-slate-400">
                 <Lock size={24} />
               </div>
               <h3 className="text-slate-800 font-medium mb-1">系统设置受限</h3>
               <p className="text-slate-500 text-sm max-w-sm">您当前的账户权限为“{currentUser.role}”，无权修改系统告警阈值及通知方式。如需调整，请联系仓库经理。</p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default SettingsPanel;