import React from 'react';
import {Route, Routes, Navigate} from "react-router-dom";
import Login from "./auth/Login.jsx";
import Registration from "./auth/Registration.jsx";
import PostRegistrationNote from "./auth/postRegistrationNote/PostRegistrationNote.jsx";
import Home from "./dashboard/Home.jsx";
import ItineraryPage from "./dashboard/itinerary/ItineraryPage.jsx";
import AnalyticsPage from "./dashboard/analytics/AnalyticsPage.jsx";
import {PublicRoute} from "./routes/PublicRoute.jsx";
import {ProtectedRoute} from "./routes/ProtectedRoute.jsx";
import {useAuth} from "./context/AuthContext.jsx";
import Loading from "./loading/Loading.jsx";
import ChatPage from "./dashboard/chat/ChatPage.jsx";
import ChatHistoryPage from "./dashboard/chat/ChatHistoryPage.jsx";
import ChatRedirector from "./dashboard/chat/ChatRedirector.jsx";

function App() {
    const { isAuthenticated, loading } = useAuth();

    if (loading) {
        return <Loading />;
    }

    return (
      <Routes>
          <Route path="/" element={<Navigate to={isAuthenticated ? "/home" : "/login"} replace />}
          />
          <Route path="/home" element={
              <ProtectedRoute>
                  <Home />
              </ProtectedRoute>
          } />
          <Route path="/chat" element={
              <ProtectedRoute>
                  <ChatRedirector />
              </ProtectedRoute>
          } />
          <Route path="/chat/:conversationId" element={
              <ProtectedRoute>
                  <ChatPage />
              </ProtectedRoute>
          } />
          <Route path="/itinerary" element={
              <ProtectedRoute>
                  <ItineraryPage />
              </ProtectedRoute>
          } />
          <Route path="/analytics" element={
              <ProtectedRoute>
                  <AnalyticsPage />
              </ProtectedRoute>
          } />
          <Route path="/history" element={
              <ProtectedRoute>
                  <ChatHistoryPage />
              </ProtectedRoute>
          } />
          <Route path="/login" element={
              <PublicRoute>
                <Login />
              </PublicRoute>
          } />
          <Route path="/register" element={
              <PublicRoute>
                  <Registration />
              </PublicRoute>
          } />
          <Route path="/registration-success" element={
              <PublicRoute>
                  <PostRegistrationNote />
              </PublicRoute>
          } />
      </Routes>
  )
}

export default App
