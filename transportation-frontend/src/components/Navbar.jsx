import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import './Navbar.css';

const Navbar = () => {
    const { user, logout, isAdmin } = useAuth();
    const { theme, toggleTheme } = useTheme();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate('/');
    };

    return (
        <nav className="navbar">
            <div className="navbar-brand">
                <Link to="/">🚌 Lebanon Transport</Link>
            </div>
            <div className="navbar-menu">
                <Link to="/routes">Routes</Link>
                {user ? (
                    <>
                        <Link to="/reports">Reports</Link>
                        <Link to="/my-reports">My Reports</Link>
                        {isAdmin() && <Link to="/admin">Admin</Link>}
                        <span className="user-info">👤 {user.username}</span>
                        <button onClick={handleLogout} className="btn-logout">Logout</button>
                    </>
                ) : (
                    <>
                        <Link to="/login">Login</Link>
                        <Link to="/register">Register</Link>
                    </>
                )}
                <button onClick={toggleTheme} className="theme-toggle" title="Toggle Theme">
                    {theme === 'dark' ? '☀️' : '🌙'}
                </button>
            </div>
        </nav>
    );
};

export default Navbar;
