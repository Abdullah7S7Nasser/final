import { useState, useEffect } from 'react';
import { routeAPI, reportAPI, driverAPI } from '../services/api';
import './Admin.css';

const Admin = () => {
    const [activeTab, setActiveTab] = useState('routes');
    const [routes, setRoutes] = useState([]);
    const [reports, setReports] = useState([]);
    const [drivers, setDrivers] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchData();
    }, [activeTab]);

    const fetchData = async () => {
        setLoading(true);
        try {
            if (activeTab === 'routes') {
                const res = await routeAPI.getAll();
                setRoutes(res.data.data || []);
            } else if (activeTab === 'reports') {
                const res = await reportAPI.getAll();
                setReports(res.data.data || []);
            } else if (activeTab === 'drivers') {
                const res = await driverAPI.getAll();
                setDrivers(res.data.data || []);
            }
        } catch (error) {
            console.error('Failed to fetch data:', error);
        } finally {
            setLoading(false);
        }
    };

    const updateReportStatus = async (id, status) => {
        try {
            await reportAPI.updateStatus(id, status);
            fetchData();
        } catch (error) {
            alert('Failed to update status');
        }
    };

    const updateDriverStatus = async (id, status) => {
        try {
            await driverAPI.updateStatus(id, status);
            fetchData();
        } catch (error) {
            alert('Failed to update status');
        }
    };

    const deleteRoute = async (id) => {
        if (window.confirm('Delete this route?')) {
            try {
                await routeAPI.delete(id);
                fetchData();
            } catch (error) {
                alert('Failed to delete route');
            }
        }
    };

    return (
        <div className="admin-page">
            <div className="admin-sidebar">
                <h2>Admin Panel</h2>
                <nav>
                    <button className={activeTab === 'routes' ? 'active' : ''} onClick={() => setActiveTab('routes')}>
                        🗺️ Routes
                    </button>
                    <button className={activeTab === 'reports' ? 'active' : ''} onClick={() => setActiveTab('reports')}>
                        📢 Reports
                    </button>
                    <button className={activeTab === 'drivers' ? 'active' : ''} onClick={() => setActiveTab('drivers')}>
                        🚗 Drivers
                    </button>
                </nav>
            </div>

            <div className="admin-content">
                {loading ? (
                    <p>Loading...</p>
                ) : (
                    <>
                        {activeTab === 'routes' && (
                            <div>
                                <h2>Manage Routes ({routes.length})</h2>
                                <table className="admin-table">
                                    <thead>
                                        <tr>
                                            <th>Name</th>
                                            <th>Origin</th>
                                            <th>Destination</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {routes.map(route => (
                                            <tr key={route.id}>
                                                <td>{route.name}</td>
                                                <td>{route.origin}</td>
                                                <td>{route.destination}</td>
                                                <td>
                                                    <button className="btn-danger" onClick={() => deleteRoute(route.id)}>Delete</button>
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        )}

                        {activeTab === 'reports' && (
                            <div>
                                <h2>Manage Reports ({reports.length})</h2>
                                <table className="admin-table">
                                    <thead>
                                        <tr>
                                            <th>Route</th>
                                            <th>Type</th>
                                            <th>User</th>
                                            <th>Status</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {reports.map(report => (
                                            <tr key={report.id}>
                                                <td>{report.routeName}</td>
                                                <td>{report.type}</td>
                                                <td>{report.username}</td>
                                                <td><span className={`status ${report.status.toLowerCase()}`}>{report.status}</span></td>
                                                <td>
                                                    <button className="btn-success" onClick={() => updateReportStatus(report.id, 'APPROVED')}>✓</button>
                                                    <button className="btn-danger" onClick={() => updateReportStatus(report.id, 'REJECTED')}>✗</button>
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        )}

                        {activeTab === 'drivers' && (
                            <div>
                                <h2>Manage Drivers ({drivers.length})</h2>
                                <table className="admin-table">
                                    <thead>
                                        <tr>
                                            <th>Username</th>
                                            <th>License</th>
                                            <th>Vehicle</th>
                                            <th>Status</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {drivers.map(driver => (
                                            <tr key={driver.id}>
                                                <td>{driver.username}</td>
                                                <td>{driver.licenseNumber}</td>
                                                <td>{driver.vehicleType} - {driver.plateNumber}</td>
                                                <td><span className={`status ${driver.status.toLowerCase()}`}>{driver.status}</span></td>
                                                <td>
                                                    <button className="btn-success" onClick={() => updateDriverStatus(driver.id, 'APPROVED')}>Approve</button>
                                                    <button className="btn-danger" onClick={() => updateDriverStatus(driver.id, 'REJECTED')}>Reject</button>
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        )}
                    </>
                )}
            </div>
        </div>
    );
};

export default Admin;
