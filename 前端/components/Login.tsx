import React, { useState } from 'react';
import { Warehouse, Lock, User as UserIcon, ArrowRight, Info } from 'lucide-react';
import { User } from '../types';
import { api } from '../services/api';

interface LoginProps {
  onLogin: (user: User) => void;
}

const Login: React.FC<LoginProps> = ({ onLogin }) => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const user = await api.login(username, password);
      if (user.status === 'inactive') {
        setError('该账户已被禁用，请联系管理员');
      } else {
        onLogin(user);
      }
    } catch (err) {
      setError('用户名或密码错误');
    } finally {
      setLoading(false);
    }
  };

  const fillDemoAccount = (u: string, p: string) => {
    setUsername(u);
    setPassword(p);
    setError('');
  };

  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-2xl shadow-xl w-full max-w-md overflow-hidden border border-slate-100 flex flex-col">
        
        {/* Header Section */}
        <div className="bg-indigo-600 p-8 text-center relative overflow-hidden">
          <div className="absolute top-0 left-0 w-full h-full bg-white opacity-10 transform -skew-y-12 scale-150"></div>
          <div className="relative z-10 flex flex-col items-center">
            <div className="w-16 h-16 bg-white/20 backdrop-blur-sm rounded-xl flex items-center justify-center mb-4 shadow-lg">
              <Warehouse className="text-white w-8 h-8" />
            </div>
            <h1 className="text-2xl font-bold text-white tracking-wide">云哨系统</h1>
            <p className="text-indigo-100 text-sm mt-1">智能仓储管理系统</p>
          </div>
        </div>

        {/* Form Section */}
        <div className="p-8 pb-6">
          <h2 className="text-xl font-semibold text-slate-800 mb-6 text-center">欢迎回来</h2>
          
          <form onSubmit={handleSubmit} className="space-y-5">
            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1.5 ml-1">用户名</label>
              <div className="relative">
                <UserIcon className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                <input
                  type="text"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  className="w-full pl-10 pr-4 py-2.5 border border-slate-200 rounded-lg text-slate-800 focus:outline-none focus:ring-2 focus:ring-indigo-500/20 focus:border-indigo-500 transition-all"
                  placeholder="请输入用户名"
                />
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1.5 ml-1">密码</label>
              <div className="relative">
                <Lock className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                <input
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="w-full pl-10 pr-4 py-2.5 border border-slate-200 rounded-lg text-slate-800 focus:outline-none focus:ring-2 focus:ring-indigo-500/20 focus:border-indigo-500 transition-all"
                  placeholder="请输入密码"
                />
              </div>
            </div>

            {error && (
              <div className="text-rose-500 text-sm bg-rose-50 px-3 py-2 rounded-lg border border-rose-100 text-center animate-in fade-in slide-in-from-top-1">
                {error}
              </div>
            )}

            <button
              type="submit"
              disabled={loading}
              className="w-full bg-indigo-600 hover:bg-indigo-700 text-white font-semibold py-3 rounded-lg shadow-md hover:shadow-lg hover:shadow-indigo-500/30 transition-all flex items-center justify-center gap-2 group disabled:opacity-70 disabled:cursor-not-allowed"
            >
              {loading ? (
                <div className="w-5 h-5 border-2 border-white/30 border-t-white rounded-full animate-spin"></div>
              ) : (
                <>
                  登录系统
                  <ArrowRight size={18} className="group-hover:translate-x-1 transition-transform" />
                </>
              )}
            </button>
          </form>
        </div>

        {/* Demo Accounts Section */}
        <div className="bg-slate-50 p-4 border-t border-slate-100">
          <div className="flex items-start gap-2 text-xs text-slate-500 mb-2">
            <Info size={14} className="mt-0.5 text-indigo-500" />
            <span className="font-medium">演示账号 (点击直接填入):</span>
          </div>
          <div className="grid grid-cols-2 gap-2">
            <button 
              onClick={() => fillDemoAccount('admin', 'admin123')}
              className="text-left p-2 bg-white border border-slate-200 rounded hover:border-indigo-300 hover:shadow-sm transition-all group"
            >
              <div className="font-semibold text-slate-700 group-hover:text-indigo-600">管理员</div>
              <div className="text-xs text-slate-400">admin / admin123</div>
            </button>
            <button 
              onClick={() => fillDemoAccount('user', 'user123')}
              className="text-left p-2 bg-white border border-slate-200 rounded hover:border-indigo-300 hover:shadow-sm transition-all group"
            >
              <div className="font-semibold text-slate-700 group-hover:text-indigo-600">普通用户</div>
              <div className="text-xs text-slate-400">user / user123</div>
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Login;