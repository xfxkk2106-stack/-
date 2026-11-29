import React from 'react';
import { LayoutDashboard, Package, ThermometerSun, Map, Settings, LogOut, Warehouse, Users } from 'lucide-react';
import { Tab } from '../types';

interface SidebarProps {
  currentTab: Tab;
  onTabChange: (tab: Tab) => void;
  onLogout: () => void;
  userRole?: string;
}

const Sidebar: React.FC<SidebarProps> = ({ currentTab, onTabChange, onLogout, userRole }) => {
  const navItems = [
    { id: Tab.DASHBOARD, label: '仪表板', icon: LayoutDashboard },
    { id: Tab.INVENTORY, label: '库存记录', icon: Package },
    { id: Tab.ENVIRONMENT, label: '环境监测', icon: ThermometerSun },
    { id: Tab.MAP, label: '仓库地图', icon: Map },
  ];

  // Allow User Management for Admins and Supervisors
  if (userRole === '仓库经理' || userRole === '主管') {
    navItems.push({ id: Tab.USERS, label: '用户管理', icon: Users });
  }

  return (
    <aside className="w-20 lg:w-64 bg-slate-900 h-screen fixed left-0 top-0 flex flex-col transition-all duration-300 z-40">
      <div className="h-16 flex items-center justify-center lg:justify-start lg:px-6 border-b border-slate-800">
        <Warehouse className="text-indigo-500 w-8 h-8" />
        <span className="hidden lg:block ml-3 font-bold text-white tracking-wide">云哨系统</span>
      </div>

      <nav className="flex-1 py-6 space-y-2 px-3">
        {navItems.map((item) => (
          <button
            key={item.id}
            onClick={() => onTabChange(item.id)}
            className={`w-full flex items-center justify-center lg:justify-start px-3 py-3 rounded-xl transition-all duration-200 group ${
              currentTab === item.id
                ? 'bg-indigo-600 text-white shadow-lg shadow-indigo-900/20'
                : 'text-slate-400 hover:bg-slate-800 hover:text-white'
            }`}
          >
            <item.icon size={20} className={currentTab === item.id ? 'text-white' : 'text-slate-400 group-hover:text-white'} />
            <span className="hidden lg:block ml-3 text-sm font-medium">{item.label}</span>
          </button>
        ))}
      </nav>

      <div className="p-3 border-t border-slate-800 space-y-2">
        <button 
          onClick={() => onTabChange(Tab.SETTINGS)}
          className={`w-full flex items-center justify-center lg:justify-start px-3 py-3 rounded-xl transition-colors ${
            currentTab === Tab.SETTINGS 
              ? 'bg-indigo-600 text-white shadow-lg shadow-indigo-900/20' 
              : 'text-slate-400 hover:bg-slate-800 hover:text-white'
          }`}
        >
          <Settings size={20} className={currentTab === Tab.SETTINGS ? 'text-white' : 'text-slate-400'} />
          <span className="hidden lg:block ml-3 text-sm font-medium">设置</span>
        </button>
        <button 
          onClick={onLogout}
          className="w-full flex items-center justify-center lg:justify-start px-3 py-3 rounded-xl text-rose-400 hover:bg-rose-900/20 transition-colors"
        >
          <LogOut size={20} />
          <span className="hidden lg:block ml-3 text-sm font-medium">退出</span>
        </button>
      </div>
    </aside>
  );
};

export default Sidebar;