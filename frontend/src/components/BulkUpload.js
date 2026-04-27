import React, { useState } from 'react';
import api from '../api/axiosConfig';
import { toast } from 'react-toastify';
import { FaCloudUploadAlt, FaFileExcel, FaCheckCircle, FaExclamationCircle } from 'react-icons/fa';

const BulkUpload = () => {
    const [file, setFile] = useState(null);
    const [loading, setLoading] = useState(false);
    const [result, setResult] = useState(null);

    const handleFileChange = (e) => {
        const selectedFile = e.target.files[0];
        if (selectedFile) {
            // Check if it's an excel file
            if (selectedFile.name.endsWith('.xlsx') || selectedFile.name.endsWith('.xls')) {
                setFile(selectedFile);
                setResult(null); // Clear previous results
            } else {
                toast.error('Please select a valid Excel file (.xlsx or .xls)');
                e.target.value = null; // reset
            }
        }
    };

    const handleUpload = async () => {
        if (!file) {
            toast.error('Please select a file first');
            return;
        }

        const formData = new FormData();
        formData.append('file', file);

        try {
            setLoading(true);
            const response = await api.post('/customers/bulk/excel', formData, {
                headers: {
                    'Content-Type': 'multipart/form-data'
                }
            });
            
            setResult(response.data);
            
            if (response.data.failureCount === 0) {
                toast.success('All customers imported successfully!');
            } else {
                toast.warning(`Import completed with ${response.data.failureCount} errors.`);
            }
            
        } catch (error) {
            const errorMsg = error.response?.data?.error || 'Failed to upload file';
            toast.error(errorMsg);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="container animate-fade-in">
            <h2 className="mb-6 text-2xl font-bold">Bulk Customer Import</h2>

            <div className="card glass-panel max-w-3xl mx-auto">
                <div className="mb-6 border-2 border-dashed border-slate-600 rounded-lg p-10 text-center hover:bg-slate-800/30 transition-colors relative">
                    <input 
                        type="file" 
                        accept=".xlsx, .xls"
                        onChange={handleFileChange}
                        className="absolute inset-0 w-full h-full opacity-0 cursor-pointer"
                        disabled={loading}
                    />
                    
                    <div className="flex flex-col items-center justify-center gap-3">
                        {file ? (
                            <>
                                <FaFileExcel size={48} className="text-green-500" />
                                <p className="text-lg font-medium">{file.name}</p>
                                <p className="text-sm text-slate-400">{(file.size / 1024 / 1024).toFixed(2)} MB</p>
                            </>
                        ) : (
                            <>
                                <FaCloudUploadAlt size={48} className="text-slate-400" />
                                <p className="text-lg font-medium">Click or drag Excel file to upload</p>
                                <p className="text-sm text-slate-400">Supported formats: .xlsx, .xls</p>
                            </>
                        )}
                    </div>
                </div>

                <div className="text-center">
                    <button 
                        className="btn btn-primary px-8" 
                        onClick={handleUpload}
                        disabled={!file || loading}
                    >
                        {loading ? 'Processing...' : 'Upload and Import'}
                    </button>
                </div>
            </div>

            {result && (
                <div className="card glass-panel max-w-3xl mx-auto mt-6">
                    <h3 className="text-xl font-bold mb-4 border-b border-white/10 pb-2">Import Results</h3>
                    
                    <div className="dashboard-grid mb-6">
                        <div className="stat-card bg-slate-800/50 rounded-lg border border-slate-700/50">
                            <span className="stat-title">Total Rows</span>
                            <span className="stat-value">{result.totalRows}</span>
                        </div>
                        <div className="stat-card bg-emerald-900/20 rounded-lg border border-emerald-800/50">
                            <span className="stat-title text-emerald-400">Successful</span>
                            <span className="stat-value text-emerald-400 flex items-center gap-2">
                                <FaCheckCircle size={24} /> {result.successCount}
                            </span>
                        </div>
                        <div className="stat-card bg-rose-900/20 rounded-lg border border-rose-800/50">
                            <span className="stat-title text-rose-400">Failed</span>
                            <span className="stat-value text-rose-400 flex items-center gap-2">
                                <FaExclamationCircle size={24} /> {result.failureCount}
                            </span>
                        </div>
                    </div>

                    {result.errors && result.errors.length > 0 && (
                        <div>
                            <h4 className="font-semibold text-rose-400 mb-2">Error Details</h4>
                            <div className="bg-slate-900/80 rounded-lg p-4 max-h-60 overflow-y-auto font-mono text-sm border border-slate-800">
                                {result.errors.map((error, idx) => (
                                    <div key={idx} className="mb-1 text-slate-300 pb-1 border-b border-slate-800 last:border-0">
                                        {error}
                                    </div>
                                ))}
                            </div>
                        </div>
                    )}
                </div>
            )}
        </div>
    );
};

export default BulkUpload;
