import { createContext, useContext, useState } from 'react';

const ChatContext = createContext(null);

export const ChatProvider = ({ children }) => {
    const [messages, setMessages] = useState([]);
    const [latestItineraryData, setLatestItineraryData] = useState(null);

    const addMessage = (message) => {
        setMessages(prev => [...prev, message]);
    };

    const updateMessages = (newMessages) => {
        setMessages(newMessages);
    };

    const clearMessages = () => {
        setMessages([]);
        setLatestItineraryData(null);
    };

    return (
        <ChatContext.Provider value={{
            messages,
            setMessages,
            addMessage,
            updateMessages,
            clearMessages,
            latestItineraryData,
            setLatestItineraryData
        }}>
            {children}
        </ChatContext.Provider>
    );
};

// eslint-disable-next-line react-refresh/only-export-components
export const useChatContext = () => {
    const context = useContext(ChatContext);
    if (!context) {
        throw new Error('useChatContext must be used within a ChatProvider');
    }
    return context;
};

