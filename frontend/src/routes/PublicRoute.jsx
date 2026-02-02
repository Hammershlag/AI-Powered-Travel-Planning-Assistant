import { Navigate } from "react-router-dom";
import { useAuth } from '../context/AuthContext';
import Loading from "../loading/Loading.jsx";

export const PublicRoute = ({ children }) => {
    const { isAuthenticated, loading } = useAuth();

    if (loading) {
        return <Loading/>;
    }

    return !isAuthenticated ? children : <Navigate to="/home" replace />;
};