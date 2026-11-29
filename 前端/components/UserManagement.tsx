import React, { useState, useEffect } from 'react';
import { User, Sensor } from '../types';
import { api } from '../services/api';
import { Users, UserPlus, Edit2, Trash2, Search, X, Check, Shield, User as UserIcon, Lock, Server } from 'lucide-react';

interface UserManagementProps {
  currentUser: User;
  sensors: Sensor[];
}

const UserManagement: React.FC<UserManagementProps> = ({ currentUser, sensors }) => {
  const [users, setUsers] = useState<User[]>([]);
  const [filter, setFilter] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [modalMode, setModalMode] = useState<'ADD' | 'EDIT'>('ADD');
  
  // Form State
  const [editingId, setEditingId] = useState<string | null>(null);
  const [formName, setFormName] = useState('');
  const [formUsername, setFormUsername] = useState('');
  const [formPassword, setFormPassword] = useState('');
  const [formRole, setFormRole] = useState<'仓库经理' | '操作员' | '主管'>('操作员');
  const [formStatus, setFormStatus] = useState<'active' | 'inactive'>('active');
  const [formAssignedSensors, setFormAssignedSensors] = useState<string[]>([]);
  const [formSupervisorId, setFormSupervisorId] = useState<string>('');

  useEffect(() => {
    fetchUsers();
  }, []);

  const fetchUsers = async () => {
    try {
      const data = await api.getUsers();
      if (Array.isArray(data)) {
        setUsers(data);
      } else {
        console.warn('API returned non-array users data:', data);
        setUsers([]);
      }
    } catch (error) {
      console.error('Failed to fetch users:', error);
    }
  };

  const filteredUsers = users.filter(u => 
    u.name.toLowerCase().includes(filter.toLowerCase()) || 
    u.username.toLowerCase().includes(filter.toLowerCase()) ||
    u.role.toLowerCase().includes(filter.toLowerCase())
  );

  // Determine available sensors for assignment based on current user's role
  const availableSensors = currentUser.role === '仓库经理' 
    ? sensors 
    : sensors.filter(s => currentUser.assignedSensors?.includes(s.id));

  // Supervisors can only see users they supervise
  const visibleUsers = currentUser.role === '主管'
    ? filteredUsers.filter(u => String(u.supervisorId) === String(currentUser.id))
    : filteredUsers;

  const openAddModal = () => {
    setModalMode('ADD');
    setFormName('');
    setFormUsername('');
    setFormPassword('');
    setFormRole('操作员');
    setFormStatus('active');
    setFormAssignedSensors([]);
    // If supervisor, auto-assign self as supervisor
    setFormSupervisorId(currentUser.role === '主管' ? currentUser.id : '');
    setShowModal(true);
  };

  const openEditModal = (user: User) => {
    if (currentUser.role === '主管' && user.role === '仓库经理') {
      alert('无权编辑管理员账户');
      return;
    }
    setModalMode('EDIT');
    setEditingId(user.id);
    setFormName(user.name);
    setFormUsername(user.username);
    setFormPassword(user.password || ''); // Show current password for demo simplicity
    setFormRole(user.role);
    setFormStatus(user.status);
    
    // When editing, we need to handle sensors carefully.
    // The form should only show sensors that the CURRENT USER can manage.
    // But the user being edited might have other sensors assigned that the current user cannot see.
    // We filter the form state to only show manageable sensors.
    const manageableSensors = user.assignedSensors?.filter(sid => 
      availableSensors.some(as => as.id === sid)
    ) || [];
    
    setFormAssignedSensors(manageableSensors);
    setFormSupervisorId(user.supervisorId ? String(user.supervisorId) : '');
    setShowModal(true);
  };

  const handleDelete = async (id: string) => {
    if (currentUser.role === '主管') {
      alert('主管无权删除用户。');
      return;
    }
    if (id === currentUser.id) {
      alert('无法删除当前登录的账户。');
      return;
    }
    if (confirm('确定要删除该用户吗？此操作无法撤销。')) {
      try {
        await api.deleteUser(id);
        setUsers(users.filter(u => u.id !== id));
      } catch (error: any) {
        console.error('Failed to delete user:', error);
        alert(`删除用户失败: ${error.message || '未知错误'}`);
      }
    }
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!formUsername || !formName || !formPassword) return;

    // Calculate final assigned sensors
    // If supervisor, we must preserve sensors that they cannot see/manage
    let finalAssignedSensors = formAssignedSensors;
    
    // Force supervisor assignment if current user is a supervisor
    // This prevents supervisors from creating "orphaned" users that they cannot see
    const finalSupervisorId = currentUser.role === '主管' ? currentUser.id : (formSupervisorId || undefined);
    
    if (currentUser.role === '主管' && modalMode === 'EDIT' && editingId) {
      const originalUser = users.find(u => u.id === editingId);
      if (originalUser && originalUser.assignedSensors) {
        // Find sensors that the supervisor CANNOT manage (i.e., not in availableSensors)
        const unmanagedSensors = originalUser.assignedSensors.filter(
          sid => !availableSensors.some(as => as.id === sid)
        );
        // Merge: what they selected + what they can't touch
        finalAssignedSensors = [...new Set([...formAssignedSensors, ...unmanagedSensors])];
      }
    }

    if (modalMode === 'ADD') {
      if (users.some(u => u.username === formUsername)) {
        alert('用户名已存在，请使用其他用户名。');
        return;
      }
      const newUser: Omit<User, 'id'> = {
        username: formUsername,
        name: formName,
        password: formPassword,
        role: formRole,
        status: formStatus,
        lastLogin: '从未登录',
        assignedSensors: (formRole === '操作员' || formRole === '主管') ? finalAssignedSensors : undefined,
        supervisorId: finalSupervisorId
      };
      try {
        const createdUser = await api.createUser(newUser);
        setUsers([...users, createdUser]);
      } catch (error: any) {
        console.error('Failed to create user:', error);
        alert(`添加用户失败: ${error.message || '未知错误'}`);
        return;
      }
    } else if (modalMode === 'EDIT' && editingId) {
      const updatedUser: User = {
        id: editingId,
        username: formUsername,
        name: formName,
        password: formPassword,
        role: formRole,
        status: formStatus,
        lastLogin: users.find(u => u.id === editingId)?.lastLogin,
        assignedSensors: (formRole === '操作员' || formRole === '主管') ? finalAssignedSensors : undefined,
        supervisorId: finalSupervisorId
      };
      try {
        await api.updateUser(updatedUser);
        setUsers(users.map(u => u.id === editingId ? updatedUser : u));
      } catch (error: any) {
        console.error('Failed to update user:', error);
        alert(`更新用户失败: ${error.message || '未知错误'}`);
        return;
      }
    }
    setShowModal(false);
  };

  return (
    <div className="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden flex flex-col h-full animate-in fade-in slide-in-from-bottom-2 duration-300">
      <div className="p-5 border-b border-slate-100 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h2 className="text-lg font-bold text-slate-800 flex items-center gap-2">
            <Users className="text-indigo-600" />
            用户管理
          </h2>
          <p className="text-slate-500 text-sm">管理系统访问权限和用户角色。</p>
        </div>
        
        <div className="flex items-center gap-3 w-full sm:w-auto">
          <div className="relative flex-1 sm:flex-none">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
            <input 
              type="text" 
              placeholder="搜索用户..." 
              className="pl-9 pr-4 py-2 border border-slate-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 w-full sm:w-64"
              value={filter}
              onChange={(e) => setFilter(e.target.value)}
            />
          </div>
          <button
            onClick={openAddModal}
            className="flex items-center gap-2 px-4 py-2 bg-slate-900 text-white rounded-lg text-sm font-medium hover:bg-slate-800 transition-colors whitespace-nowrap"
          >
            <UserPlus size={16} /> <span className="hidden sm:inline">添加用户</span>
          </button>
        </div>
      </div>

      <div className="overflow-x-auto flex-1">
        <table className="w-full text-left text-sm text-slate-600">
          <thead className="bg-slate-50 text-xs uppercase font-semibold text-slate-500">
            <tr>
              <th className="px-6 py-4">用户</th>
              <th className="px-6 py-4">角色</th>
              <th className="px-6 py-4">主管</th>
              <th className="px-6 py-4">状态</th>
              <th className="px-6 py-4">最后登录</th>
              <th className="px-6 py-4 text-right">操作</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {visibleUsers.map((user) => (
              <tr key={user.id} className="hover:bg-slate-50 transition-colors">
                <td className="px-6 py-4">
                  <div className="flex items-center gap-3">
                    <div className="w-8 h-8 rounded-full bg-slate-200 flex items-center justify-center text-slate-600 font-bold">
                      {user.name.charAt(0)}
                    </div>
                    <div>
                      <p className="font-medium text-slate-900">{user.name}</p>
                      <p className="text-xs text-slate-400">@{user.username}</p>
                    </div>
                  </div>
                </td>
                <td className="px-6 py-4">
                  <span className={`inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-xs font-medium ${
                    user.role === '仓库经理' 
                      ? 'bg-purple-100 text-purple-800' 
                      : user.role === '主管'
                      ? 'bg-amber-100 text-amber-800'
                      : 'bg-blue-100 text-blue-800'
                  }`}>
                    {user.role === '仓库经理' ? <Shield size={12} /> : user.role === '主管' ? <UserIcon size={12} /> : <UserIcon size={12} />}
                    {user.role}
                  </span>
                </td>
                <td className="px-6 py-4 text-sm text-slate-600">
                  {(() => {
                    const supervisor = user.supervisorId ? users.find(u => String(u.id) === String(user.supervisorId)) : null;
                    return supervisor ? (
                      <span className="flex items-center gap-1">
                        <UserIcon size={12} className="text-slate-400" />
                        {supervisor.name}
                      </span>
                    ) : (
                      <span className="text-slate-400 text-xs">-</span>
                    );
                  })()}
                </td>
                <td className="px-6 py-4">
                  <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${
                    user.status === 'active'
                      ? 'bg-emerald-100 text-emerald-800'
                      : 'bg-slate-100 text-slate-600'
                  }`}>
                    {user.status === 'active' ? '活跃' : '停用'}
                  </span>
                </td>
                <td className="px-6 py-4 text-slate-500 text-xs">
                  {user.lastLogin || '从未登录'}
                </td>
                <td className="px-6 py-4 text-right">
                  <div className="flex items-center justify-end gap-2">
                    <button 
                      onClick={() => openEditModal(user)}
                      className="p-1.5 text-slate-500 hover:text-indigo-600 hover:bg-indigo-50 rounded transition-colors"
                      title="编辑"
                    >
                      <Edit2 size={16} />
                    </button>
                    {user.id !== currentUser.id && (
                      <button 
                        onClick={() => handleDelete(user.id)}
                        className="p-1.5 text-slate-500 hover:text-rose-600 hover:bg-rose-50 rounded transition-colors"
                        title="删除"
                      >
                        <Trash2 size={16} />
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
            {visibleUsers.length === 0 && (
              <tr>
                <td colSpan={6} className="px-6 py-12 text-center text-slate-400">
                  没有找到匹配的用户。
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {/* Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-md overflow-hidden animate-in zoom-in-95 duration-200">
            <div className="bg-slate-900 p-6 flex justify-between items-center text-white">
              <h3 className="font-bold text-lg flex items-center gap-2">
                {modalMode === 'ADD' ? <UserPlus size={20} /> : <Edit2 size={20} />}
                {modalMode === 'ADD' ? '添加新用户' : '编辑用户'}
              </h3>
              <button onClick={() => setShowModal(false)} className="hover:bg-slate-700 p-1 rounded transition-colors">
                <X size={20} />
              </button>
            </div>
            
            <form onSubmit={handleSave} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">显示名称</label>
                <div className="relative">
                  <UserIcon className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
                  <input
                    type="text"
                    required
                    value={formName}
                    onChange={(e) => setFormName(e.target.value)}
                    placeholder="例如：张三"
                    className="w-full pl-9 pr-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                  />
                </div>
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">用户名 (登录ID)</label>
                <input
                  type="text"
                  required
                  value={formUsername}
                  onChange={(e) => setFormUsername(e.target.value)}
                  placeholder="例如：zhangsan"
                  className="w-full px-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                  disabled={modalMode === 'EDIT'} // Prevent changing username when editing
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">密码</label>
                <div className="relative">
                  <Lock className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
                  <input
                    type="text"
                    required
                    value={formPassword}
                    onChange={(e) => setFormPassword(e.target.value)}
                    placeholder="设置登录密码"
                    className="w-full pl-9 pr-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 font-mono"
                  />
                </div>
              </div>
              
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">角色</label>
                  <select
                    value={formRole}
                    onChange={(e) => setFormRole(e.target.value as any)}
                    className="w-full px-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 bg-white"
                  >
                    <option value="操作员">操作员</option>
                    <option value="主管">主管</option>
                    <option value="仓库经理" disabled={currentUser.role === '主管'}>仓库经理 (管理员)</option>
                  </select>
                </div>

                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">主管</label>
                  <select
                    value={formSupervisorId}
                    onChange={(e) => setFormSupervisorId(e.target.value)}
                    className="w-full px-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 bg-white"
                  >
                    <option value="">-- 无 --</option>
                    {users
                      .filter(u => {
                        if (u.id === editingId) return false;
                        // Supervisors can only assign themselves as supervisor
                        if (currentUser.role === '主管') {
                          return u.id === currentUser.id;
                        }
                        return u.role === '仓库经理' || u.role === '主管';
                      })
                      .map(u => (
                        <option key={u.id} value={String(u.id)}>
                          {u.name} ({u.role})
                        </option>
                      ))}
                  </select>
                </div>

                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">账户状态</label>
                  <select
                    value={formStatus}
                    onChange={(e) => setFormStatus(e.target.value as any)}
                    className="w-full px-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 bg-white"
                  >
                    <option value="active">活跃</option>
                    <option value="inactive">停用</option>
                  </select>
                </div>
              </div>

              {/* Allow sensor assignment for both '操作员' and '主管' */}
              {(formRole === '操作员' || formRole === '主管') && (
                <div>
                  <div className="flex justify-between items-center mb-2">
                    <label className="block text-sm font-medium text-slate-700">分配传感器权限</label>
                    <div className="flex gap-2">
                      <button
                        type="button"
                        onClick={() => setFormAssignedSensors(availableSensors.map(s => s.id))}
                        className="text-xs text-indigo-600 hover:text-indigo-800"
                      >
                        全选
                      </button>
                      <button
                        type="button"
                        onClick={() => setFormAssignedSensors([])}
                        className="text-xs text-slate-500 hover:text-slate-700"
                      >
                        清空
                      </button>
                    </div>
                  </div>
                  <div className="border border-slate-200 rounded-lg p-3 max-h-40 overflow-y-auto bg-slate-50">
                    {availableSensors.length === 0 ? (
                      <p className="text-xs text-slate-400 text-center py-2">
                        {currentUser.role === '主管' ? '您没有可分配的传感器权限' : '暂无可用传感器'}
                      </p>
                    ) : (
                      <div className="space-y-2">
                        {availableSensors.map(sensor => (
                          <label key={sensor.id} className="flex items-center gap-2 cursor-pointer hover:bg-slate-100 p-1 rounded">
                            <input
                              type="checkbox"
                              checked={formAssignedSensors.includes(sensor.id)}
                              onChange={(e) => {
                                if (e.target.checked) {
                                  setFormAssignedSensors([...formAssignedSensors, sensor.id]);
                                } else {
                                  setFormAssignedSensors(formAssignedSensors.filter(id => id !== sensor.id));
                                }
                              }}
                              className="rounded text-indigo-600 focus:ring-indigo-500"
                            />
                            <span className="text-sm text-slate-700">{sensor.name} <span className="text-xs text-slate-400">({sensor.id})</span></span>
                          </label>
                        ))}
                      </div>
                    )}
                  </div>
                  <p className="text-xs text-slate-500 mt-1">
                    {currentUser.role === '主管' 
                      ? '只能分配您拥有的传感器权限。' 
                      : '选中的传感器将对该用户可见。'}
                  </p>
                </div>
              )}

              <div className="pt-4 flex justify-end gap-3">
                <button
                  type="button"
                  onClick={() => setShowModal(false)}
                  className="px-4 py-2 text-slate-600 font-medium hover:bg-slate-100 rounded-lg transition-colors"
                >
                  取消
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-slate-900 text-white font-medium hover:bg-slate-800 rounded-lg transition-colors flex items-center gap-2"
                >
                  <Check size={16} /> 保存
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default UserManagement;