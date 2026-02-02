import { createContext, useContext, useState, useEffect } from 'react';

const AuthContext = createContext(null);

const auth_api_url = import.meta.env.VITE_AUTH_BASE_URL;

export const AuthProvider = ({ children }) => {
    const [isAuthenticated, setIsAuthenticated] = useState(false);
    const [loading, setLoading] = useState(true);
    const [user, setUser] = useState(null);

    useEffect(() => {
        checkAuth();
    }, []);

    const checkAuth = async () => {
        try {
            const response = await fetch(`${auth_api_url}/api/auth/current-user`, {
                method: 'GET',
                credentials: 'include'
            });

            if (response.ok) {
                const userData = await response.json();
                setIsAuthenticated(true);
                setUser(userData);
            } else { // 401 or 406 status code received
                setIsAuthenticated(false);
                setUser(null);
            }
        } catch {
            setIsAuthenticated(false);
            setUser(null);
        } finally {
            setLoading(false);
        }
    };

    const logout = async () => {
        try {

            await fetch(`${auth_api_url}/api/auth/logout`, {
                method: 'POST',
                credentials: 'include',
            });

        } finally {
            setIsAuthenticated(false);
            setUser(null);
        }
    };

    const login = () => {
        checkAuth();
    };

    return (
        <AuthContext.Provider value={{
            isAuthenticated,
            loading,
            logout,
            login,
            user,
            checkAuth
        }}>
            {children}
        </AuthContext.Provider>
    );
};

// eslint-disable-next-line react-refresh/only-export-components
export const useAuth = () => {
    const context = useContext(AuthContext);
    if (!context) {
        throw new Error('useAuth must be used within AuthProvider');
    }
    return context;
};
