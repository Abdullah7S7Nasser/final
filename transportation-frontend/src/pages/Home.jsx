import { Link } from 'react-router-dom';
import './Home.css';

const Home = () => {
    return (
        <div className="home-container">
            {/* Hero Section */}
            <section className="hero-section">
                <div className="hero-content">
                    <h1 className="hero-title">
                        The Future of <br />
                        <span className="gradient-text">Urban Mobility</span>
                    </h1>
                    <p className="hero-subtitle">
                        Navigate Lebanon with real-time tracking, crowdsourced updates, and seamless route planning.
                    </p>
                    <div className="hero-cta">
                        <Link to="/routes" className="btn btn-primary glow-effect">View Live Map</Link>
                        <Link to="/register" className="btn btn-outline">Join Network</Link>
                    </div>
                </div>

                {/* Abstract Visual Element */}
                <div className="hero-visual">
                    <div className="floating-card c1">
                        <span className="icon">📍</span>
                        <div>
                            <strong>Live Tracking</strong>
                            <small>Real-time bus locations</small>
                        </div>
                    </div>
                    <div className="floating-card c2">
                        <span className="icon">⚡</span>
                        <div>
                            <strong>Instant Alerts</strong>
                            <small>Traffic & delays</small>
                        </div>
                    </div>
                </div>
            </section>

            {/* Stats Section */}
            <section className="stats-section">
                <div className="stat-card">
                    <h3 className="stat-number">5+</h3>
                    <p>Active Routes</p>
                </div>
                <div className="stat-card">
                    <h3 className="stat-number">24/7</h3>
                    <p>Real-time Updates</p>
                </div>
                <div className="stat-card">
                    <h3 className="stat-number">100%</h3>
                    <p>User Coverage</p>
                </div>
            </section>

            {/* Features Grid */}
            <section className="features-section">
                <h2 className="section-title">Why Use Our Platform?</h2>
                <div className="features-grid">
                    <div className="feature-box">
                        <div className="feature-icon-wrapper">🗺️</div>
                        <h3>Interactive Maps</h3>
                        <p> Visualize complex routes with our advanced mapping system powered by Leaflet.</p>
                    </div>
                    <div className="feature-box">
                        <div className="feature-icon-wrapper">📢</div>
                        <h3>Community Reports</h3>
                        <p>Stay ahead of delays with reports submitted by fellow commuters.</p>
                    </div>
                    <div className="feature-box">
                        <div className="feature-icon-wrapper">🛡️</div>
                        <h3>Trusted Drivers</h3>
                        <p>Verified drivers and vehicles ensure a safe and reliable journey.</p>
                    </div>
                </div>
            </section>
        </div>
    );
};

export default Home;
