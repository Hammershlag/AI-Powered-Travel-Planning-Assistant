import {useNavigate, Link} from "react-router-dom";
import {useAuth} from "../../context/AuthContext.jsx";
import styles from './Navbar.module.css';

export default function Navbar() {
    const { logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = async () => {
        await logout();
        navigate('/login');
    };

    return (
        <nav className={styles.navbar}>
            <div className={styles.navbarContent}>
                <div className={styles.navbarLogo} onClick={() => navigate('/home')}>
                    <h2>TravelAIde</h2>
                </div>
                <div className={styles.navLinks}>
                    <Link to="/chat" className={styles.navbarLink}>
                        Chat
                    </Link>
                    <Link to="/history" className={styles.navbarLink}>
                        History
                    </Link>
                </div>
                <button className={styles.logoutBtn} onClick={handleLogout}>
                    Logout
                </button>
            </div>
        </nav>
    );
}