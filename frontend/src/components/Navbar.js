import React from 'react';
import { Link, useLocation } from 'react-router-dom';

const Navbar = () => {
    const location = useLocation();

    return (
        <nav className="navbar">
            <div className="nav-brand">
                CMS
            </div>
            <div className="nav-links">
                <Link 
                    to="/" 
                    className={`nav-link ${location.pathname === '/' ? 'active' : ''}`}
                >
                    Dashboard
                </Link>
                <Link 
                    to="/customers" 
                    className={`nav-link ${location.pathname === '/customers' ? 'active' : ''}`}
                >
                    Customers
                </Link>
                <Link 
                    to="/bulk-import" 
                    className={`nav-link ${location.pathname === '/bulk-import' ? 'active' : ''}`}
                >
                    Bulk Import
                </Link>
            </div>
        </nav>
    );
};

export default Navbar;
