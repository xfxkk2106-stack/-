import React, { useState, useEffect } from 'react';
import { api } from '../services/api';
import { InventoryRecord, InventoryType, User } from '../types';
import { Package, ArrowUpRight, ArrowDownLeft, Search, Plus, Minus, X, Check, MapPin, Tag, Hash, Download } from 'lucide-react';

interface InventoryTableProps {
  currentUser?: User | null;
}

const InventoryTable: React.FC<InventoryTableProps> = ({ currentUser }) => {
  const [filter, setFilter] = useState('');
  const [records, setRecords] = useState<InventoryRecord[]>([]);
  const [loading, setLoading] = useState(true);

  // Modal State
  const [showModal, setShowModal] = useState(false);
  const [modalType, setModalType] = useState<InventoryType>('IN');
  
  // Form State
  const [itemName, setItemName] = useState('');
  const [sku, setSku] = useState('');
  const [location, setLocation] = useState('');
  const [quantity, setQuantity] = useState<number>(1);

  useEffect(() => {
    fetchInventory();
  }, []);

  const fetchInventory = async () => {
    try {
      setLoading(true);
      const data = await api.getInventory();
      if (Array.isArray(data)) {
        setRecords(data);
      } else {
        console.warn('API returned non-array inventory data:', data);
        setRecords([]);
      }
    } catch (error) {
      console.error('Failed to fetch inventory:', error);
      // Fallback to empty or show error? For now just log.
    } finally {
      setLoading(false);
    }
  };

  const filteredRecords = records.filter(r => 
    r.itemName.toLowerCase().includes(filter.toLowerCase()) ||
    r.sku.toLowerCase().includes(filter.toLowerCase()) ||
    r.handler.toLowerCase().includes(filter.toLowerCase())
  );

  const openModal = (type: InventoryType) => {
    setModalType(type);
    setItemName('');
    setSku('');
    setLocation('');
    setQuantity(1);
    setShowModal(true);
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!itemName || !sku || !location || quantity <= 0) return;

    const now = new Date();
    // Format: YYYY-MM-DD HH:mm
    const timeString = `${now.getFullYear()}-${(now.getMonth()+1).toString().padStart(2, '0')}-${now.getDate().toString().padStart(2, '0')} ${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`;

    const newRecord: Omit<InventoryRecord, 'id'> = {
      itemName,
      sku,
      location,
      quantity,
      type: modalType,
      timestamp: timeString,
      handler: currentUser?.name || '未知用户',
    };

    try {
      const savedRecord = await api.addInventoryRecord(newRecord);
      setRecords([savedRecord, ...records]);
      setShowModal(false);
    } catch (error) {
      console.error('Failed to save inventory record:', error);
      alert('保存失败，请重试');
    }
  };

  const handleExportCSV = () => {
    if (filteredRecords.length === 0) return;

    // Define CSV Headers
    const headers = ['记录ID', '状态', '物品名称', '商品编号', '位置', '数量', '经办人', '时间'];
    
    // Construct CSV Content
    const csvRows = [
      headers.join(','), // Header Row
      ...filteredRecords.map(record => {
        const statusStr = record.type === 'IN' ? '入库' : '出库';
        
        return [
          record.id,
          statusStr,
          `"${record.itemName.replace(/"/g, '""')}"`, // Escape quotes
          `"${record.sku.replace(/"/g, '""')}"`,
          `"${record.location.replace(/"/g, '""')}"`,
          record.quantity,
          `"${record.handler.replace(/"/g, '""')}"`,
          record.timestamp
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
      link.setAttribute('download', `库存记录_${dateStr}.csv`);
      link.style.visibility = 'hidden';
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    }
  };

  return (
    <div className="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden flex flex-col h-full">
      <div className="p-5 border-b border-slate-100 flex flex-col xl:flex-row justify-between items-start xl:items-center gap-4">
        <div>
          <h2 className="text-lg font-bold text-slate-800 flex items-center gap-2">
            <Package className="text-indigo-600" />
            库存记录
          </h2>
          <p className="text-slate-500 text-sm">追踪所有入库和出库记录。</p>
        </div>
        
        <div className="flex flex-col sm:flex-row w-full xl:w-auto gap-3">
           <div className="flex items-center gap-2 flex-1 sm:flex-none">
              <button
                onClick={() => openModal('IN')}
                className="flex-1 sm:flex-none flex items-center justify-center gap-2 px-4 py-2 bg-emerald-600 text-white rounded-lg text-sm font-medium hover:bg-emerald-700 transition-colors shadow-sm whitespace-nowrap"
              >
                <Plus size={16} /> 入库登记
              </button>
              <button
                onClick={() => openModal('OUT')}
                className="flex-1 sm:flex-none flex items-center justify-center gap-2 px-4 py-2 bg-amber-500 text-white rounded-lg text-sm font-medium hover:bg-amber-600 transition-colors shadow-sm whitespace-nowrap"
              >
                <Minus size={16} /> 出库登记
              </button>
              <button
                onClick={handleExportCSV}
                disabled={filteredRecords.length === 0}
                className="flex items-center justify-center gap-2 px-3 py-2 bg-indigo-50 text-indigo-600 rounded-lg text-sm font-medium hover:bg-indigo-100 transition-colors shadow-sm disabled:opacity-50 disabled:cursor-not-allowed whitespace-nowrap"
                title="导出为Excel表格"
              >
                <Download size={16} /> <span className="hidden sm:inline">导出</span>
              </button>
           </div>
           
           <div className="relative flex-1 sm:flex-none">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
            <input 
              type="text" 
              placeholder="搜索物品、商品编号..." 
              className="pl-9 pr-4 py-2 border border-slate-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 w-full sm:w-64"
              value={filter}
              onChange={(e) => setFilter(e.target.value)}
            />
          </div>
        </div>
      </div>

      <div className="overflow-x-auto flex-1">
        <table className="w-full text-left text-sm text-slate-600">
          <thead className="bg-slate-50 text-xs uppercase font-semibold text-slate-500">
            <tr>
              <th className="px-6 py-4">状态</th>
              <th className="px-6 py-4">物品名称</th>
              <th className="px-6 py-4">商品编号</th>
              <th className="px-6 py-4">位置</th>
              <th className="px-6 py-4 text-right">数量</th>
              <th className="px-6 py-4">经办人</th>
              <th className="px-6 py-4">时间</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {filteredRecords.map((record) => (
              <tr key={record.id} className="hover:bg-slate-50 transition-colors">
                <td className="px-6 py-4">
                  <span className={`inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-medium ${
                    record.type === 'IN' 
                      ? 'bg-emerald-100 text-emerald-800' 
                      : 'bg-amber-100 text-amber-800'
                  }`}>
                    {record.type === 'IN' ? <ArrowDownLeft size={12} /> : <ArrowUpRight size={12} />}
                    {record.type === 'IN' ? '入库' : '出库'}
                  </span>
                </td>
                <td className="px-6 py-4 font-medium text-slate-900">{record.itemName}</td>
                <td className="px-6 py-4 font-mono text-xs">{record.sku}</td>
                <td className="px-6 py-4">{record.location}</td>
                <td className="px-6 py-4 text-right font-medium">{record.quantity}</td>
                <td className="px-6 py-4">
                  <div className="flex items-center gap-2">
                    <div className="w-6 h-6 rounded-full bg-slate-200 flex items-center justify-center text-xs font-bold text-slate-600">
                      {record.handler.charAt(0)}
                    </div>
                    {record.handler}
                  </div>
                </td>
                <td className="px-6 py-4 text-slate-500 text-xs">{record.timestamp}</td>
              </tr>
            ))}
            {filteredRecords.length === 0 && (
              <tr>
                <td colSpan={7} className="px-6 py-12 text-center text-slate-400">
                  未找到匹配的记录。
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {/* Operation Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-md overflow-hidden animate-in zoom-in-95 duration-200">
            <div className={`p-6 flex justify-between items-center text-white ${
              modalType === 'IN' ? 'bg-emerald-600' : 'bg-amber-500'
            }`}>
              <h3 className="font-bold text-lg flex items-center gap-2">
                {modalType === 'IN' ? <ArrowDownLeft size={20} /> : <ArrowUpRight size={20} />}
                {modalType === 'IN' ? '办理入库' : '办理出库'}
              </h3>
              <button onClick={() => setShowModal(false)} className="hover:bg-white/20 p-1 rounded transition-colors">
                <X size={20} />
              </button>
            </div>
            
            <form onSubmit={handleSave} className="p-6 space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">物品名称</label>
                <div className="relative">
                   <Tag className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
                   <input
                    type="text"
                    required
                    value={itemName}
                    onChange={(e) => setItemName(e.target.value)}
                    placeholder="例如：工业电机 X500"
                    className="w-full pl-9 pr-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                   />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">商品编号</label>
                  <div className="relative">
                    <Hash className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
                    <input
                      type="text"
                      required
                      value={sku}
                      onChange={(e) => setSku(e.target.value)}
                      placeholder="IM-500-A"
                      className="w-full pl-9 pr-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 font-mono text-sm"
                    />
                  </div>
                </div>

                <div>
                   <label className="block text-sm font-medium text-slate-700 mb-1">数量</label>
                   <input
                    type="number"
                    min="1"
                    required
                    value={quantity}
                    onChange={(e) => setQuantity(parseInt(e.target.value) || 0)}
                    className="w-full px-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                   />
                </div>
              </div>
              
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">存放位置</label>
                <div className="relative">
                  <MapPin className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
                  <input
                    type="text"
                    required
                    value={location}
                    onChange={(e) => setLocation(e.target.value)}
                    placeholder="例如：A-12"
                    className="w-full pl-9 pr-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                  />
                </div>
              </div>

              <div className="pt-4 flex justify-end gap-3 border-t border-slate-100 mt-6">
                <button
                  type="button"
                  onClick={() => setShowModal(false)}
                  className="px-4 py-2 text-slate-600 font-medium hover:bg-slate-100 rounded-lg transition-colors"
                >
                  取消
                </button>
                <button
                  type="submit"
                  className={`px-4 py-2 text-white font-medium rounded-lg transition-colors flex items-center gap-2 ${
                    modalType === 'IN' ? 'bg-emerald-600 hover:bg-emerald-700' : 'bg-amber-500 hover:bg-amber-600'
                  }`}
                >
                  <Check size={16} /> 确认{modalType === 'IN' ? '入库' : '出库'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default InventoryTable;