import { useState, useEffect } from 'react';
import { reportAPI } from '../services/api';
import './Reports.css';

const Reports = () => {
    const [reports, setReports] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchReports();
    }, []);

    const fetchReports = async () => {
        try {
            const response = await reportAPI.getAll();
            setReports(response.data.data || []);
        } catch (error) {
            console.error('Failed to fetch reports:', error);
        } finally {
            setLoading(false);
        }
    };

    if (loading) return <div className="loading">Loading...</div>;

    return (
        <div className="reports-page">
            <h1>All Reports</h1>
            {reports.length === 0 ? (
                <p className="no-data">No reports available.</p>
            ) : (
                <div className="reports-grid">
                    {reports.map(report => (
                        <div key={report.id} className={`report-card ${report.status.toLowerCase()}`}>
                            <div className="report-header">
                                <span className={`status ${report.status.toLowerCase()}`}>{report.status}</span>
                                <span className="type">{report.type}</span>
                            </div>
                            <h3>{report.routeName}</h3>
                            <p>{report.description}</p>
                            <div className="report-footer">
                                <small>By {report.username} • {new Date(report.timestamp).toLocaleString()}</small>
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
};

export default Reports;
