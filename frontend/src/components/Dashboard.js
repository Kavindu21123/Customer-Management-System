import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axiosConfig';
import { FaUsers, FaUpload, FaUserPlus } from 'react-icons/fa';

const Dashboard = () => {
    const navigate = useNavigate();
    const [stats, setStats] = useState({
        totalCustomers: 0,
        loading: true
    });

    useEffect(() => {
        const fetchStats = async () => {
            try {
                // Fetch page 0, size 1 to just get totalElements
                const response = await api.get('/customers/page?page=0&size=1');
                setStats({
                    totalCustomers: response.data.totalElements || 0,
                    loading: false
                });
            } catch (error) {
                console.error("Failed to fetch stats", error);
                setStats(prev => ({ ...prev, loading: false }));
            }
        };

        fetchStats();
    }, []);

    return (
        <div className="container animate-fade-in">
            <h1 className="mb-6">Dashboard</h1>
            
            <div className="dashboard-grid">
                <div className="card glass-panel flex-col gap-4">
                    <div className="flex items-center gap-4">
                        <div className="p-4 bg-blue-500/20 rounded-lg">
                            <FaUsers size={32} className="text-blue-400" />
                        </div>
                        <div>
                            <p className="text-slate-400 text-sm font-medium uppercase tracking-wider">Total Customers</p>
                            <h2 className="text-4xl font-bold mt-1">
                                {stats.loading ? '...' : stats.totalCustomers.toLocaleString()}
                            </h2>
                        </div>
                    </div>
                </div>
            </div>

            <h2 className="mb-4 mt-8">Quick Actions</h2>
            <div className="dashboard-grid">
                <div 
                    className="card glass-panel cursor-pointer hover:bg-slate-800/50 transition-colors flex items-center gap-4"
                    onClick={() => navigate('/customers/new')}
                >
                    <div className="p-4 bg-emerald-500/20 rounded-lg">
                        <FaUserPlus size={24} className="text-emerald-400" />
                    </div>
                    <div>
                        <h3 className="text-lg font-semibold mb-1">Add Customer</h3>
                        <p className="text-sm text-slate-400">Create a new customer profile manually</p>
                    </div>
                </div>

                <div 
                    className="card glass-panel cursor-pointer hover:bg-slate-800/50 transition-colors flex items-center gap-4"
                    onClick={() => navigate('/bulk-import')}
                >
                    <div className="p-4 bg-purple-500/20 rounded-lg">
                        <FaUpload size={24} className="text-purple-400" />
                    </div>
                    <div>
                        <h3 className="text-lg font-semibold mb-1">Bulk Import</h3>
                        <p className="text-sm text-slate-400">Upload an Excel file with multiple records</p>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Dashboard;
