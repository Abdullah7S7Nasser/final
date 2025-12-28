import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { MapContainer, TileLayer, Marker, Popup, Polyline } from 'react-leaflet';
import { routeAPI } from '../services/api';
import { useTheme } from '../context/ThemeContext';
import 'leaflet/dist/leaflet.css';
import L from 'leaflet';
import axios from 'axios';
import './Routes.css';

// Fix Leaflet marker icons
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
    iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.7.1/images/marker-icon-2x.png',
    iconUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.7.1/images/marker-icon.png',
    shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.7.1/images/marker-shadow.png',
});

// Component to fetch and display real street geometry
const SmartRoute = ({ route, color, weight, opacity }) => {
    const [positions, setPositions] = useState([]);

    useEffect(() => {
        const fetchGeometry = async () => {
            if (!route.originLat || !route.destinationLat) return;

            // Construct coordinate string: lon,lat;lon,lat...
            let coords = `${route.originLng},${route.originLat}`;

            if (route.stopsCoordinates) {
                try {
                    const stops = JSON.parse(route.stopsCoordinates);
                    stops.forEach(s => {
                        coords += `;${s.lng},${s.lat}`;
                    });
                } catch (e) { }
            }

            coords += `;${route.destinationLng},${route.destinationLat}`;

            try {
                // Try to fetch real route from OSRM demo server
                const response = await axios.get(`https://router.project-osrm.org/route/v1/driving/${coords}?overview=full&geometries=geojson`);
                if (response.data.routes && response.data.routes[0]) {
                    // OSRM returns [lon, lat], Leaflet needs [lat, lon]
                    const geojsonCoords = response.data.routes[0].geometry.coordinates;
                    setPositions(geojsonCoords.map(c => [c[1], c[0]]));
                } else {
                    throw new Error('No route found');
                }
            } catch (error) {
                // Fallback to straight lines if OSRM fails
                const fallback = [[route.originLat, route.originLng]];
                if (route.stopsCoordinates) {
                    try {
                        JSON.parse(route.stopsCoordinates).forEach(s => fallback.push([s.lat, s.lng]));
                    } catch (e) { }
                }
                fallback.push([route.destinationLat, route.destinationLng]);
                setPositions(fallback);
            }
        };

        fetchGeometry();
    }, [route]);

    if (positions.length === 0) return null;

    return <Polyline positions={positions} color={color} weight={weight} opacity={opacity} />;
};

const SimulatedBus = ({ route }) => {
    // Keeping original linear logic for now as it's robust enough for "simulation" purposes
    const [position, setPosition] = useState(null);
    const [pathIndex, setPathIndex] = useState(0);
    const [progress, setProgress] = useState(0);

    const path = (() => {
        if (!route.originLat || !route.destinationLat) return [];
        const points = [[route.originLat, route.originLng]];
        if (route.stopsCoordinates) {
            try {
                const stops = JSON.parse(route.stopsCoordinates);
                stops.forEach(s => points.push([s.lat, s.lng]));
            } catch (e) { }
        }
        points.push([route.destinationLat, route.destinationLng]);
        return points;
    })();

    useEffect(() => {
        if (path.length < 2) return;
        if (!position) setPosition(path[0]);
        const speed = 0.02;
        const interval = setInterval(() => {
            setProgress(p => {
                const nextP = p + speed;
                if (nextP >= 1) {
                    setPathIndex(idx => {
                        const nextIdx = idx + 1;
                        if (nextIdx >= path.length - 1) return 0;
                        return nextIdx;
                    });
                    return 0;
                }
                return nextP;
            });
        }, 50);
        return () => clearInterval(interval);
    }, [path]);

    useEffect(() => {
        if (path.length < 2) return;
        if (pathIndex >= path.length - 1) {
            setPathIndex(0);
            setProgress(0);
            return;
        }
        const start = path[pathIndex];
        const end = path[pathIndex + 1];
        const lat = start[0] + (end[0] - start[0]) * progress;
        const lng = start[1] + (end[1] - start[1]) * progress;
        setPosition([lat, lng]);
    }, [progress, pathIndex, path]);

    if (!position) return null;

    const busIcon = L.divIcon({
        className: 'bus-marker-icon',
        html: '<div class="bus-emoji">🚌</div>',
        iconSize: [40, 40],
        iconAnchor: [20, 20]
    });

    return (
        <Marker position={position} icon={busIcon} zIndexOffset={1000}>
            <Popup>
                <strong>{route.name}</strong><br />
                <span className="live-badge">● LIVE</span>
            </Popup>
        </Marker>
    );
};

const Routes = () => {
    const [routes, setRoutes] = useState([]);
    const [loading, setLoading] = useState(true);
    const [selectedRoute, setSelectedRoute] = useState(null);
    // Theme is no longer used for map, but kept if needed for other UI elements
    // const { theme } = useTheme(); 

    useEffect(() => {
        fetchRoutes();
    }, []);

    const fetchRoutes = async () => {
        try {
            const response = await routeAPI.getAll();
            setRoutes(response.data.data || []);
        } catch (error) {
            console.error('Failed to fetch routes:', error);
        } finally {
            setLoading(false);
        }
    };

    if (loading) return <div className="loading">Loading routes...</div>;

    // Reverting to original "standard" map colors (OpenStreetMap standard style)
    const tileLayerUrl = 'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png';

    return (
        <div className="routes-page">
            <div className="routes-sidebar">
                <h2>🚌 Available Routes</h2>
                <div className="routes-list">
                    {routes.map((route) => (
                        <div
                            key={route.id}
                            className={`route-card ${selectedRoute?.id === route.id ? 'active' : ''}`}
                            onClick={() => setSelectedRoute(route)}
                        >
                            <h3>{route.name}</h3>
                            <p className="route-path">{route.origin} → {route.destination}</p>
                            <p className="route-stops">Stops: {route.stops || 'Direct'}</p>
                            <Link to={`/routes/${route.id}`} className="btn-view">View Details</Link>
                        </div>
                    ))}
                </div>
            </div>
            <div className="routes-map">
                <MapContainer center={[33.8938, 35.5018]} zoom={9} style={{ height: '100%', width: '100%' }}>
                    <TileLayer
                        url={tileLayerUrl}
                        attribution='&copy; OpenStreetMap contributors'
                    />
                    {routes.map((route) => (
                        route.originLat && (
                            <div key={route.id}>
                                {/* Smart Route Line (OSRM) */}
                                <SmartRoute
                                    route={route}
                                    color={selectedRoute?.id === route.id ? '#f43f5e' : '#0891b2'} /* Fixed blue color */
                                    weight={selectedRoute?.id === route.id ? 5 : 4}
                                    opacity={selectedRoute?.id === route.id ? 0.9 : 0.6}
                                />

                                <SimulatedBus route={route} />

                                {selectedRoute?.id === route.id && (
                                    <>
                                        <Marker position={[route.originLat, route.originLng]}>
                                            <Popup>Origin: {route.origin}</Popup>
                                        </Marker>
                                        <Marker position={[route.destinationLat, route.destinationLng]}>
                                            <Popup>Destination: {route.destination}</Popup>
                                        </Marker>
                                    </>
                                )}
                            </div>
                        )
                    ))}
                </MapContainer>
            </div>
        </div>
    );
};

export default Routes;
