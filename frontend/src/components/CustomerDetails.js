import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../api/axiosConfig';
import { toast } from 'react-toastify';
import { FaArrowLeft, FaEdit } from 'react-icons/fa';

const CustomerDetails = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const [customer, setCustomer] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchCustomer();
    }, [id]);

    const fetchCustomer = async () => {
        try {
            setLoading(true);
            const response = await api.get(`/customers/${id}`);
            setCustomer(response.data);
        } catch (error) {
            toast.error('Failed to fetch customer details');
            navigate('/customers');
        } finally {
            setLoading(false);
        }
    };

    if (loading) return <div className="container text-center mt-8">Loading...</div>;
    if (!customer) return <div className="container text-center mt-8">Customer not found</div>;

    return (
        <div className="container animate-fade-in">
            <div className="flex justify-between items-center mb-6">
                <button className="btn btn-outline" onClick={() => navigate('/customers')}>
                    <FaArrowLeft /> Back to List
                </button>
                <button className="btn btn-primary" onClick={() => navigate(`/customers/edit/${customer.id}`)}>
                    <FaEdit /> Edit Customer
                </button>
            </div>

            <div className="card glass-panel mb-6">
                <h2 className="text-2xl font-bold mb-4 border-b border-white/10 pb-4">Customer Details</h2>
                <div className="dashboard-grid">
                    <div>
                        <p className="form-label">Full Name</p>
                        <p className="text-xl font-semibold mb-4">{customer.name}</p>
                    </div>
                    <div>
                        <p className="form-label">NIC</p>
                        <p className="text-xl font-semibold mb-4">{customer.nic}</p>
                    </div>
                    <div>
                        <p className="form-label">Date of Birth</p>
                        <p className="text-xl font-semibold mb-4">{customer.dateOfBirth}</p>
                    </div>
                </div>
            </div>

            <div className="dashboard-grid">
                <div className="card glass-panel">
                    <h3 className="text-xl font-semibold mb-4 border-b border-white/10 pb-2">Contact Information</h3>
                    
                    <div className="mb-4">
                        <p className="form-label mb-2">Phone Numbers</p>
                        {customer.phoneNumbers && customer.phoneNumbers.length > 0 ? (
                            <ul className="list-disc pl-5">
                                {customer.phoneNumbers.map((phone, i) => (
                                    <li key={i} className="mb-1">{phone}</li>
                                ))}
                            </ul>
                        ) : (
                            <p className="text-slate-400 italic">No phone numbers available</p>
                        )}
                    </div>

                    <div>
                        <p className="form-label mb-2">Addresses</p>
                        {customer.addresses && customer.addresses.length > 0 ? (
                            <div className="flex flex-col gap-3">
                                {customer.addresses.map((address, i) => (
                                    <div key={i} className="p-3 bg-slate-800/40 rounded border border-slate-700/50">
                                        <p>{address.addressLine1}</p>
                                        {address.addressLine2 && <p>{address.addressLine2}</p>}
                                        <p className="text-sm text-slate-400 mt-1">
                                            {[address.cityName, address.countryName].filter(Boolean).join(', ')}
                                        </p>
                                    </div>
                                ))}
                            </div>
                        ) : (
                            <p className="text-slate-400 italic">No addresses available</p>
                        )}
                    </div>
                </div>

                <div className="card glass-panel">
                    <h3 className="text-xl font-semibold mb-4 border-b border-white/10 pb-2">Family Members</h3>
                    {customer.familyMembers && customer.familyMembers.length > 0 ? (
                        <div className="flex flex-col gap-3">
                            {customer.familyMembers.map((member) => (
                                <div 
                                    key={member.id} 
                                    className="p-3 bg-slate-800/40 rounded border border-slate-700/50 cursor-pointer hover:bg-slate-700/40 transition-colors"
                                    onClick={() => navigate(`/customers/view/${member.id}`)}
                                >
                                    <p className="font-semibold">{member.name}</p>
                                    <div className="flex justify-between text-sm text-slate-400 mt-1">
                                        <span>NIC: {member.nic}</span>
                                        <span>DOB: {member.dateOfBirth}</span>
                                    </div>
                                </div>
                            ))}
                        </div>
                    ) : (
                        <p className="text-slate-400 italic">No family members registered</p>
                    )}
                </div>
            </div>
        </div>
    );
};

export default CustomerDetails;
