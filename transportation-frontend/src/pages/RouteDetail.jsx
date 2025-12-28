import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { MapContainer, TileLayer, Marker, Popup, Polyline } from 'react-leaflet';
import { routeAPI, reportAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import 'leaflet/dist/leaflet.css';
import './RouteDetail.css';

const RouteDetail = () => {
    const { id } = useParams();
    const [route, setRoute] = useState(null);
    const [reports, setReports] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showReportForm, setShowReportForm] = useState(false);
    const [reportType, setReportType] = useState('DELAY');
    const [description, setDescription] = useState('');
    const { user } = useAuth();

    useEffect(() => {
        fetchData();
    }, [id]);

    const fetchData = async () => {
        try {
            const [routeRes, reportsRes] = await Promise.all([
                routeAPI.getById(id),
                reportAPI.getByRoute(id)
            ]);
            setRoute(routeRes.data.data);
            setReports(reportsRes.data.data || []);
        } catch (error) {
            console.error('Failed to fetch data:', error);
        } finally {
            setLoading(false);
        }
    };

    const submitReport = async (e) => {
        e.preventDefault();
        try {
            await reportAPI.submit({ routeId: id, type: reportType, description });
            setShowReportForm(false);
            setDescription('');
            fetchData();
        } catch (error) {
            alert('Failed to submit report');
        }
    };

    const getRouteCoords = () => {
        if (!route?.originLat) return [];
        const coords = [[route.originLat, route.originLng]];
        if (route.stopsCoordinates) {
            try {
                JSON.parse(route.stopsCoordinates).forEach(s => coords.push([s.lat, s.lng]));
            } catch (e) { }
        }
        coords.push([route.destinationLat, route.destinationLng]);
        return coords;
    };

    if (loading) return <div className="loading">Loading...</div>;
    if (!route) return <div className="loading">Route not found</div>;

    return (
        <div className="route-detail">
            <div className="route-info">
                <Link to="/routes" className="back-link">← Back to Routes</Link>
                <h1>{route.name}</h1>
                <div className="route-meta">
                    <span className="origin">{route.origin}</span>
                    <span className="arrow">→</span>
                    <span className="destination">{route.destination}</span>
                </div>
                <p className="route-desc">{route.description}</p>
                <div className="route-details">
                    <p><strong>Stops:</strong> {route.stops || 'Direct'}</p>
                    <p><strong>Schedule:</strong> {route.schedule}</p>
                </div>

                <h3>Recent Reports</h3>
                {user && (
                    <button onClick={() => setShowReportForm(!showReportForm)} className="btn-report">
                        📢 Submit Report
                    </button>
                )}

                {showReportForm && (
                    <form onSubmit={submitReport} className="report-form">
                        <select value={reportType} onChange={(e) => setReportType(e.target.value)}>
                            <option value="DELAY">Delay</option>
                            <option value="TRAFFIC">Traffic</option>
                            <option value="VEHICLE_PASSED">Vehicle Passed</option>
                            <option value="OTHER">Other</option>
                        </select>
                        <textarea
                            value={description}
                            onChange={(e) => setDescription(e.target.value)}
                            placeholder="Describe the situation..."
                            required
                        />
                        <button type="submit">Submit</button>
                    </form>
                )}

                <div className="reports-list">
                    {reports.length === 0 ? (
                        <p className="no-reports">No reports yet</p>
                    ) : (
                        reports.map(report => (
                            <div key={report.id} className={`report-item ${report.type.toLowerCase()}`}>
                                <span className="report-type">{report.type}</span>
                                <p>{report.description}</p>
                                <small>By {report.username} • {new Date(report.timestamp).toLocaleString()}</small>
                            </div>
                        ))
                    )}
                </div>
            </div>

            <div className="route-map">
                {route.originLat && (
                    <MapContainer center={[route.originLat, route.originLng]} zoom={10} style={{ height: '100%' }}>
                        <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
                        <Marker position={[route.originLat, route.originLng]}>
                            <Popup>Origin: {route.origin}</Popup>
                        </Marker>
                        <Marker position={[route.destinationLat, route.destinationLng]}>
                            <Popup>Destination: {route.destination}</Popup>
                        </Marker>
                        <Polyline positions={getRouteCoords()} color="#4da8da" weight={4} />
                    </MapContainer>
                )}
            </div>
        </div>
    );
};

export default RouteDetail;
