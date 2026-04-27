import React, { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import api from '../api/axiosConfig';
import { toast } from 'react-toastify';
import { FaTrash, FaPlus } from 'react-icons/fa';

const CustomerForm = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const isEditMode = !!id;

    const [loading, setLoading] = useState(false);
    const [formData, setFormData] = useState({
        name: '',
        dateOfBirth: '',
        nicType: 'NEW',
        nic: '',
        phoneNumbers: [''], // Array of strings
        addresses: [], // Array of address objects
        familyMemberNics: []
    });

    useEffect(() => {
        if (isEditMode) {
            fetchCustomer();
        }
    }, [id]);

    const fetchCustomer = async () => {
        try {
            setLoading(true);
            const response = await api.get(`/customers/${id}`);
            const customer = response.data;
            setFormData({
                name: customer.name,
                dateOfBirth: customer.dateOfBirth,
                nicType: customer.nic.length <= 10 ? 'OLD' : 'NEW',
                nic: customer.nic,
                phoneNumbers: customer.phoneNumbers.length > 0 ? customer.phoneNumbers : [''],
                addresses: customer.addresses || [],
                familyMemberNics: customer.familyMembers ? customer.familyMembers.map(fm => fm.nic) : []
            });
        } catch (error) {
            toast.error('Failed to fetch customer details');
            navigate('/customers');
        } finally {
            setLoading(false);
        }
    };

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData({ ...formData, [name]: value });
    };

    const handlePhoneChange = (index, value) => {
        const newPhones = [...formData.phoneNumbers];
        newPhones[index] = value;
        setFormData({ ...formData, phoneNumbers: newPhones });
    };

    const addPhone = () => {
        setFormData({ ...formData, phoneNumbers: [...formData.phoneNumbers, ''] });
    };

    const removePhone = (index) => {
        const newPhones = [...formData.phoneNumbers];
        newPhones.splice(index, 1);
        setFormData({ ...formData, phoneNumbers: newPhones.length > 0 ? newPhones : [''] });
    };

    const handleAddressChange = (index, field, value) => {
        const newAddresses = [...formData.addresses];
        newAddresses[index] = { ...newAddresses[index], [field]: value };
        setFormData({ ...formData, addresses: newAddresses });
    };

    const handleFamilyMemberNicChange = (index, value) => {
        const newNics = [...formData.familyMemberNics];
        newNics[index] = value;
        setFormData({ ...formData, familyMemberNics: newNics });
    };

    const addFamilyMemberNic = () => {
        setFormData({ ...formData, familyMemberNics: [...formData.familyMemberNics, ''] });
    };

    const removeFamilyMemberNic = (index) => {
        const newNics = [...formData.familyMemberNics];
        newNics.splice(index, 1);
        setFormData({ ...formData, familyMemberNics: newNics });
    };

    const addAddress = () => {
        setFormData({ ...formData, addresses: [...formData.addresses, { addressLine1: '', addressLine2: '', cityName: '', countryName: '' }] });
    };

    const removeAddress = (index) => {
        const newAddresses = [...formData.addresses];
        newAddresses.splice(index, 1);
        setFormData({ ...formData, addresses: newAddresses });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        
        if (formData.nicType === 'OLD' && !/^[0-9]{9}[vVxX]$/i.test(formData.nic)) {
            toast.error("Old NIC must be exactly 9 digits followed by 'V' or 'X'");
            return;
        }
        if (formData.nicType === 'NEW' && !/^[0-9]{12}$/.test(formData.nic)) {
            toast.error("New NIC must be exactly 12 digits");
            return;
        }

        const invalidPhones = formData.phoneNumbers.filter(p => p.trim() !== '' && !/^[0-9]{10}$/.test(p.trim()));
        if (invalidPhones.length > 0) {
            toast.error("Phone numbers must be exactly 10 digits");
            return;
        }

        const invalidFamilyNics = formData.familyMemberNics.filter(n => n.trim() !== '' && !/^([0-9]{9}[vVxX]|[0-9]{12})$/i.test(n.trim()));
        if (invalidFamilyNics.length > 0) {
            toast.error("Family Member NICs must be in valid format (Old or New)");
            return;
        }

        // Filter out empty phone numbers and NICs
        const cleanedData = {
            ...formData,
            phoneNumbers: formData.phoneNumbers.filter(phone => phone.trim() !== ''),
            familyMemberNics: formData.familyMemberNics.filter(nic => nic.trim() !== '')
        };

        try {
            setLoading(true);
            if (isEditMode) {
                await api.put(`/customers/${id}`, cleanedData);
                toast.success('Customer updated successfully');
            } else {
                await api.post('/customers', cleanedData);
                toast.success('Customer created successfully');
            }
            navigate('/customers');
        } catch (error) {
            const errorMsg = error.response?.data?.error || error.response?.data?.message || 'Operation failed';
            toast.error(`Error: ${errorMsg}`);
            
            // Handle validation details if present
            if (error.response?.data?.details) {
                Object.values(error.response.data.details).forEach(err => toast.error(err));
            }
        } finally {
            setLoading(false);
        }
    };

    if (loading && isEditMode) return <div className="container text-center mt-4">Loading...</div>;

    return (
        <div className="container">
            <div className="card glass-panel max-w-3xl mx-auto">
                <h2 className="mb-4 text-2xl font-bold">{isEditMode ? 'Edit Customer' : 'Create New Customer'}</h2>
                
                <form onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label className="form-label">Full Name *</label>
                        <input
                            type="text"
                            name="name"
                            className="form-control"
                            value={formData.name}
                            onChange={handleChange}
                            required
                        />
                    </div>

                    <div className="dashboard-grid" style={{ gridTemplateColumns: '1fr 2fr 2fr' }}>
                        <div className="form-group">
                            <label className="form-label">NIC Type *</label>
                            <select
                                name="nicType"
                                className="form-control"
                                value={formData.nicType}
                                onChange={handleChange}
                                required
                            >
                                <option value="NEW">New (12 Digits)</option>
                                <option value="OLD">Old (9 Digits + V/X)</option>
                            </select>
                        </div>
                        <div className="form-group">
                            <label className="form-label">NIC *</label>
                            <input
                                type="text"
                                name="nic"
                                className="form-control"
                                value={formData.nic}
                                onChange={handleChange}
                                placeholder={formData.nicType === 'OLD' ? 'e.g. 990515001V' : 'e.g. 200112345678'}
                                required
                            />
                        </div>
                        <div className="form-group">
                            <label className="form-label">Date of Birth *</label>
                            <input
                                type="date"
                                name="dateOfBirth"
                                className="form-control"
                                value={formData.dateOfBirth}
                                onChange={handleChange}
                                required
                            />
                        </div>
                    </div>

                    <div className="mt-4 mb-2">
                        <h3 className="text-lg font-semibold flex justify-between items-center">
                            Phone Numbers
                            <button type="button" className="btn btn-outline" onClick={addPhone} style={{ padding: '0.25rem 0.5rem' }}>
                                <FaPlus size={12} /> Add
                            </button>
                        </h3>
                    </div>
                    {formData.phoneNumbers.map((phone, index) => (
                        <div key={index} className="flex gap-2 mb-2 items-center">
                            <input
                                type="text"
                                className="form-control"
                                placeholder={`Phone Number ${index + 1}`}
                                value={phone}
                                onChange={(e) => handlePhoneChange(index, e.target.value)}
                            />
                            <button type="button" className="btn btn-danger" onClick={() => removePhone(index)} style={{ padding: '0.75rem' }}>
                                <FaTrash />
                            </button>
                        </div>
                    ))}

                    <div className="mt-4 mb-2">
                        <h3 className="text-lg font-semibold flex justify-between items-center">
                            Family Members (NICs)
                            <button type="button" className="btn btn-outline" onClick={addFamilyMemberNic} style={{ padding: '0.25rem 0.5rem' }}>
                                <FaPlus size={12} /> Add
                            </button>
                        </h3>
                    </div>
                    {formData.familyMemberNics.map((nic, index) => (
                        <div key={index} className="flex gap-2 mb-2 items-center">
                            <input
                                type="text"
                                className="form-control"
                                placeholder={`Family Member NIC ${index + 1}`}
                                value={nic}
                                onChange={(e) => handleFamilyMemberNicChange(index, e.target.value)}
                            />
                            <button type="button" className="btn btn-danger" onClick={() => removeFamilyMemberNic(index)} style={{ padding: '0.75rem' }}>
                                <FaTrash />
                            </button>
                        </div>
                    ))}

                    <div className="mt-4 mb-2">
                        <h3 className="text-lg font-semibold flex justify-between items-center">
                            Addresses
                            <button type="button" className="btn btn-outline" onClick={addAddress} style={{ padding: '0.25rem 0.5rem' }}>
                                <FaPlus size={12} /> Add
                            </button>
                        </h3>
                    </div>
                    {formData.addresses.map((address, index) => (
                        <div key={index} className="p-4 mb-4 rounded bg-slate-800/50 border border-slate-700 relative">
                            <button 
                                type="button" 
                                className="btn btn-danger absolute top-2 right-2" 
                                onClick={() => removeAddress(index)}
                                style={{ padding: '0.4rem' }}
                            >
                                <FaTrash size={12} />
                            </button>
                            <div className="form-group mb-2 mt-2">
                                <input
                                    type="text"
                                    className="form-control"
                                    placeholder="Address Line 1"
                                    value={address.addressLine1}
                                    onChange={(e) => handleAddressChange(index, 'addressLine1', e.target.value)}
                                />
                            </div>
                            <div className="form-group mb-2">
                                <input
                                    type="text"
                                    className="form-control"
                                    placeholder="Address Line 2 (Optional)"
                                    value={address.addressLine2 || ''}
                                    onChange={(e) => handleAddressChange(index, 'addressLine2', e.target.value)}
                                />
                            </div>
                            <div className="dashboard-grid mb-0" style={{ gridTemplateColumns: '1fr 1fr' }}>
                                <div className="form-group mb-0">
                                    <input
                                        type="text"
                                        className="form-control"
                                        placeholder="City"
                                        value={address.cityName || ''}
                                        onChange={(e) => handleAddressChange(index, 'cityName', e.target.value)}
                                    />
                                </div>
                                <div className="form-group mb-0">
                                    <input
                                        type="text"
                                        className="form-control"
                                        placeholder="Country"
                                        value={address.countryName || ''}
                                        onChange={(e) => handleAddressChange(index, 'countryName', e.target.value)}
                                    />
                                </div>
                            </div>
                        </div>
                    ))}

                    <div className="flex gap-4 mt-6">
                        <button type="button" className="btn btn-outline w-full" onClick={() => navigate('/customers')}>
                            Cancel
                        </button>
                        <button type="submit" className="btn btn-primary w-full" disabled={loading}>
                            {loading ? 'Saving...' : 'Save Customer'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default CustomerForm;
