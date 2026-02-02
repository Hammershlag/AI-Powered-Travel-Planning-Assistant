import React from 'react';
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext.jsx';
import { ChatProvider } from './context/ChatContext.jsx';
import App from './App.jsx'
import '@fontsource/amaranth';
import './index.css';

const container = document.getElementById('root');
const root = createRoot(container);

root.render(
    <React.StrictMode>
        <AuthProvider>
            <ChatProvider>
                <BrowserRouter>
                    <App />
                </BrowserRouter>
            </ChatProvider>
        </AuthProvider>
    </React.StrictMode>
);
