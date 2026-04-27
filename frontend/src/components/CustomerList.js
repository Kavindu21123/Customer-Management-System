import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axiosConfig';
import { toast } from 'react-toastify';
import { FaEdit, FaTrash, FaEye, FaSearch } from 'react-icons/fa';

const CustomerList = () => {
    const [customers, setCustomers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [searchTerm, setSearchTerm] = useState('');
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const navigate = useNavigate();

    useEffect(() => {
        if (searchTerm) {
            handleSearch();
        } else {
            fetchCustomers();
        }
    }, [page, searchTerm]);

    const fetchCustomers = async () => {
        try {
            setLoading(true);
            const response = await api.get(`/customers/page?page=${page}&size=10`);
            setCustomers(response.data.content || []);
            setTotalPages(response.data.totalPages || 0);
        } catch (error) {
            toast.error('Failed to fetch customers');
        } finally {
            setLoading(false);
        }
    };

    const handleSearch = async () => {
        if (!searchTerm) {
            setPage(0);
            fetchCustomers();
            return;
        }
        try {
            setLoading(true);
            const response = await api.get(`/customers/search?name=${searchTerm}`);
            setCustomers(response.data || []);
            setTotalPages(1); // Search returns a list, not paginated in current backend implementation
        } catch (error) {
            toast.error('Failed to search customers');
        } finally {
            setLoading(false);
        }
    };

    const handleDelete = async (id) => {
        if (window.confirm('Are you sure you want to delete this customer?')) {
            try {
                await api.delete(`/customers/${id}`);
                toast.success('Customer deleted successfully');
                fetchCustomers();
            } catch (error) {
                toast.error('Failed to delete customer');
            }
        }
    };

    return (
        <div className="container animate-fade-in">
            <div className="flex justify-between items-center mb-4">
                <h2>Customers</h2>
                <button className="btn btn-primary" onClick={() => navigate('/customers/new')}>
                    + Add New Customer
                </button>
            </div>

            <div className="card glass-panel mb-4">
                <div className="flex gap-2 items-center">
                    <input
                        type="text"
                        className="form-control"
                        placeholder="Search by name..."
                        value={searchTerm}
                        onChange={(e) => setSearchTerm(e.target.value)}
                    />
                    <button className="btn btn-outline" onClick={handleSearch}>
                        <FaSearch />
                    </button>
                </div>
            </div>

            <div className="table-container shadow-glass">
                {loading ? (
                    <div className="text-center p-4">Loading...</div>
                ) : (
                    <table className="table">
                        <thead>
                            <tr>
                                <th>Name</th>
                                <th>NIC</th>
                                <th>Date of Birth</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            {customers.length > 0 ? (
                                customers.map((customer) => (
                                    <tr key={customer.id}>
                                        <td>{customer.name}</td>
                                        <td>{customer.nic}</td>
                                        <td>{customer.dateOfBirth}</td>
                                        <td className="flex gap-2">
                                            <button 
                                                className="btn btn-outline" 
                                                title="View"
                                                onClick={() => navigate(`/customers/view/${customer.id}`)}
                                            >
                                                <FaEye />
                                            </button>
                                            <button 
                                                className="btn btn-outline" 
                                                title="Edit"
                                                onClick={() => navigate(`/customers/edit/${customer.id}`)}
                                            >
                                                <FaEdit />
                                            </button>
                                            <button 
                                                className="btn btn-danger" 
                                                title="Delete"
                                                onClick={() => handleDelete(customer.id)}
                                            >
                                                <FaTrash />
                                            </button>
                                        </td>
                                    </tr>
                                ))
                            ) : (
                                <tr>
                                    <td colSpan="4" className="text-center">No customers found.</td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                )}
            </div>

            {!searchTerm && totalPages > 1 && (
                <div className="pagination">
                    <button 
                        className="page-btn" 
                        disabled={page === 0} 
                        onClick={() => setPage(p => p - 1)}
                    >
                        Previous
                    </button>
                    <span className="page-btn active">{page + 1} of {totalPages}</span>
                    <button 
                        className="page-btn" 
                        disabled={page === totalPages - 1} 
                        onClick={() => setPage(p => p + 1)}
                    >
                        Next
                    </button>
                </div>
            )}
        </div>
    );
};

export default CustomerList;
