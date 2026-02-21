import { useState } from 'react';
import './AdminPage.css'
import { FaSpinner } from "react-icons/fa";
import { Outlet } from 'react-router';

// Admin Page Component (Layout)
const AdminPage = () => {
    const [loading] = useState(false);

    return (
        <div className='admin-page'>
            {/* Main Content */}
            <main className='admin-main'>
                {loading && (
                    <div className='loading-overlay'>
                        <div className='loading-spinner'>
                            <FaSpinner className='spinner-icon' />
                            <p>Loading...</p>
                        </div>
                    </div>
                )}

                <Outlet />
            </main>
        </div>
    );
};

export default AdminPage;
