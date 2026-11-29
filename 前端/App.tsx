import React, { useState, useEffect } from 'react';
import Sidebar from './components/Sidebar';
import InventoryTable from './components/InventoryTable';
import EnvironmentMonitor from './components/EnvironmentMonitor';
import OccupancyGrid from './components/OccupancyGrid';
import UserManagement from './components/UserManagement';
import SettingsPanel from './components/SettingsPanel';
import AIChat from './components/AIChat';
import Login from './components/Login';
import { Tab, User, SystemSettings, Sensor } from './types';
import { INITIAL_SETTINGS, INITIAL_SENSORS } from './constants';
import { Bell, Search, UserCircle } from 'lucide-react';
import { api } from './services/api';

const DashboardOverview: React.FC<{ user: User | null }> = ({ user }) => (
  <div className="space-y-6">
    <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <div className="bg-indigo-600 rounded-2xl p-8 text-white shadow-xl shadow-indigo-200 relative overflow-hidden">
         <div className="absolute top-0 right-0 w-64 h-64 bg-white opacity-5 rounded-full -mr-16 -mt-16 pointer-events-none"></div>
         <div className="relative z-10">
           <h2 className="text-3xl font-bold mb-2">欢迎回来，{user?.name || '用户'}</h2>
           <p className="text-indigo-100 mb-6 max-w-md">今日仓库运营效率达到 94%。请检查警报面板以获取维护计划。</p>
           <button className="bg-white text-indigo-600 px-6 py-2 rounded-lg font-semibold text-sm hover:bg-indigo-50 transition-colors">
             查看报告
           </button>
         </div>
      </div>
      
      <div className="grid grid-cols-2 gap-4">
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-slate-100 flex flex-col justify-center">
          <p className="text-slate-500 text-sm font-medium">今日入库</p>
          <p className="text-3xl font-bold text-slate-800 mt-2">1,204</p>
          <p className="text-emerald-500 text-xs mt-1 font-medium">较昨日 +12%</p>
        </div>
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-slate-100 flex flex-col justify-center">
          <p className="text-slate-500 text-sm font-medium">待处理订单</p>
          <p className="text-3xl font-bold text-slate-800 mt-2">48</p>
          <p className="text-amber-500 text-xs mt-1 font-medium">需要注意</p>
        </div>
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-slate-100 flex flex-col justify-center">
          <p className="text-slate-500 text-sm font-medium">在岗员工</p>
          <p className="text-3xl font-bold text-slate-800 mt-2">32</p>
          <p className="text-slate-400 text-xs mt-1">A 班</p>
        </div>
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-slate-100 flex flex-col justify-center">
          <p className="text-slate-500 text-sm font-medium">系统状态</p>
          <p className="text-3xl font-bold text-emerald-600 mt-2">在线</p>
          <p className="text-slate-400 text-xs mt-1">版本 2.4.0</p>
        </div>
      </div>
    </div>

    {/* Quick preview of inventory */}
    <InventoryTable currentUser={user} />
  </div>
);

const App: React.FC = () => {
  const [activeTab, setActiveTab] = useState<Tab>(Tab.DASHBOARD);
  const [currentUser, setCurrentUser] = useState<User | null>(null);
  const [settings, setSettings] = useState<SystemSettings>(INITIAL_SETTINGS);
  
  // Lifted sensors state so it can be modified in SettingsPanel and viewed in EnvironmentMonitor
  const [sensors, setSensors] = useState<Sensor[]>(INITIAL_SENSORS);

  useEffect(() => {
    if (currentUser) {
      fetchInitialData();
    }
  }, [currentUser]);

  const fetchInitialData = async () => {
    try {
      const [settingsData, sensorsData] = await Promise.all([
        api.getSettings(),
        api.getSensors()
      ]);
      setSettings(settingsData || INITIAL_SETTINGS);
      if (Array.isArray(sensorsData)) {
        setSensors(sensorsData);
      } else {
        console.warn('API returned non-array sensors data:', sensorsData);
        setSensors([]);
      }
    } catch (error) {
      console.error('Failed to fetch initial data:', error);
    }
  };

  const handleLogin = (user: User) => {
    setCurrentUser(user);
  };

  const handleLogout = () => {
    setCurrentUser(null);
    setActiveTab(Tab.DASHBOARD);
  };

  const renderContent = () => {
    switch (activeTab) {
      case Tab.DASHBOARD:
        return <DashboardOverview user={currentUser} />;
      case Tab.INVENTORY:
        return <InventoryTable currentUser={currentUser} />;
      case Tab.ENVIRONMENT:
        return <EnvironmentMonitor 
          currentUser={currentUser} 
          settings={settings} 
          sensors={sensors}
          onUpdateSensors={setSensors}
        />;
      case Tab.MAP:
        return <OccupancyGrid userRole={currentUser?.role} />;
      case Tab.USERS:
        // Only allow access if admin or supervisor
        if (currentUser?.role !== '仓库经理' && currentUser?.role !== '主管') return <DashboardOverview user={currentUser} />;
        return <UserManagement currentUser={currentUser} sensors={sensors} />;
      case Tab.SETTINGS:
        // Pass currentUser to SettingsPanel
        if (!currentUser) return null; // Should not happen due to login guard
        return <SettingsPanel 
          settings={settings} 
          onUpdateSettings={setSettings} 
          currentUser={currentUser} 
          sensors={sensors}
          onUpdateSensors={setSensors}
        />;
      default:
        return <DashboardOverview user={currentUser} />;
    }
  };

  const getTitle = () => {
    switch(activeTab) {
      case Tab.DASHBOARD: return '仪表板';
      case Tab.INVENTORY: return '库存管理';
      case Tab.ENVIRONMENT: return '环境控制';
      case Tab.MAP: return '仓库地图';
      case Tab.USERS: return '用户管理';
      case Tab.SETTINGS: return '系统设置';
    }
  };

  if (!currentUser) {
    return <Login onLogin={handleLogin} />;
  }

  return (
    <div className="flex bg-slate-50 min-h-screen">
      <Sidebar 
        currentTab={activeTab} 
        onTabChange={setActiveTab} 
        onLogout={handleLogout}
        userRole={currentUser.role}
      />
      
      <main className="flex-1 ml-20 lg:ml-64 transition-all duration-300">
        {/* Top Header */}
        <header className="h-16 bg-white border-b border-slate-200 sticky top-0 z-30 px-8 flex items-center justify-between">
          <h1 className="text-xl font-bold text-slate-800">{getTitle()}</h1>
          
          <div className="flex items-center gap-6">
            <div className="relative hidden md:block">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
              <input 
                type="text" 
                placeholder="全局搜索..." 
                className="pl-9 pr-4 py-2 bg-slate-100 border-none rounded-full text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 w-64"
              />
            </div>
            
            <button className="relative p-2 text-slate-500 hover:bg-slate-100 rounded-full transition-colors">
              <Bell size={20} />
              <span className="absolute top-2 right-2 w-2 h-2 bg-rose-500 rounded-full border-2 border-white"></span>
            </button>
            
            <div className="flex items-center gap-3 pl-6 border-l border-slate-200">
              <div className="text-right hidden md:block">
                <p className="text-sm font-semibold text-slate-800">{currentUser.name}</p>
                <p className="text-xs text-slate-500">{currentUser.role}</p>
              </div>
              <div className="w-10 h-10 bg-indigo-100 rounded-full flex items-center justify-center text-indigo-600">
                <UserCircle size={24} />
              </div>
            </div>
          </div>
        </header>

        {/* Page Content */}
        <div className="p-8 pb-24">
          <div className="max-w-7xl mx-auto animate-in fade-in slide-in-from-bottom-4 duration-500">
            {renderContent()}
          </div>
        </div>
      </main>

      <AIChat />
    </div>
  );
};

export default App;