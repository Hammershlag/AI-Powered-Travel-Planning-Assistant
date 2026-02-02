import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import styles from './ChatHistory.module.css';

const backend_api_url = import.meta.env.VITE_BACKEND_BASE_URL;

export default function ChatHistory() {
    const [error, setError] = useState(null);
    const [conversations, setConversations] = useState([]);
    const [isLoading, setIsLoading] = useState(false);
    const navigate = useNavigate();

    const fetchAllConversations = async () => {
        setIsLoading(true);
        setError(null);
        try {
            const response = await fetch(`${backend_api_url}/api/chat/all`, {
                method: "GET",
                credentials: "include",
                headers: {
                    "Content-Type": "application/json",
                }
            });

            if(!response.ok) {
                setError(`Error fetching conversations: ${response.statusText}`);
                return;
            }

            const data = await response.json();
            setConversations(data);
        } catch(err) {
            setError(`Error fetching conversations: ${err.message}`);
        } finally {
            setIsLoading(false);
        }
    }

    useEffect(() => {
        fetchAllConversations();
    }, []);

    const formatDate = (dateString) => {
        const date = new Date(dateString);
        const now = new Date();
        const diffMs = now - date;
        const diffMins = Math.floor(diffMs / 60000);
        const diffHours = Math.floor(diffMs / 3600000);
        const diffDays = Math.floor(diffMs / 86400000);

        if (diffMins < 1) return 'Just now';
        if (diffMins < 60) return `${diffMins}m ago`;
        if (diffHours < 24) return `${diffHours}h ago`;
        if (diffDays < 7) return `${diffDays}d ago`;

        return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
    };

    const handleConversationClick = (conversationId) => {
        navigate(`/chat/${conversationId}`);
    };

    const handleNewChat = async () => {
        setIsLoading(true);
        try {
            const response = await fetch(`${backend_api_url}/api/chat/new`, {
                method: "POST",
                credentials: "include",
                headers: {
                    "Content-Type": "application/json",
                }
            });

            if (!response.ok)
                alert("Failed to create chat");

            const uuid = (await response.text()).trim();
            navigate(`/chat/${uuid}`);
        } catch(e) {
            setError(e.message);
            setIsLoading(false);
        }
    };

    return (
        <div className={styles.chatHistoryContainer}>
            <div className={styles.header}>
                <button
                    onClick={handleNewChat}
                    className={styles.newChatButton}
                    title="Start new chat"
                >
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                        <path d="M12 5v14"/>
                        <path d="M5 12h14"/>
                    </svg>
                    New Chat
                </button>
                <button
                    onClick={fetchAllConversations}
                    className={styles.refreshButton}
                    disabled={isLoading}
                    title="Refresh conversations"
                >
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                        <path d="M21.5 2v6h-6M2.5 22v-6h6M2 11.5a10 10 0 0 1 18.8-4.3M22 12.5a10 10 0 0 1-18.8 4.2"/>
                    </svg>
                </button>
            </div>

            {error && (
                <div className={styles.error}>
                    {error}
                </div>
            )}

            {isLoading ? (
                <div className={styles.loading}>
                    <div className={styles.loadingSpinner}></div>
                    <span>Loading conversations...</span>
                </div>
            ) : conversations.length === 0 ? (
                <div className={styles.emptyState}>
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                        <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                    </svg>
                    <p>No conversations yet</p>
                    <span>Start a new chat to begin</span>
                </div>
            ) : (
                <div className={styles.conversationsList}>
                    {conversations.map((convo) => (
                        <div
                            key={convo.id}
                            className={styles.conversationCard}
                            onClick={() => handleConversationClick(convo.id)}
                        >
                            <div className={styles.conversationHeader}>
                                <div className={styles.conversationIcon}>
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                                        <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                                    </svg>
                                </div>
                                <div className={styles.conversationInfo}>
                                    <div className={styles.conversationTitle}>
                                        Conversation
                                    </div>
                                    <div className={styles.conversationMeta}>
                                        <span className={styles.messageCount}>
                                            {convo.messageCount} {convo.messageCount === 1 ? 'message' : 'messages'}
                                        </span>
                                        <span className={styles.dot}>•</span>
                                        <span className={styles.timestamp}>
                                            {formatDate(convo.updatedAt)}
                                        </span>
                                    </div>
                                </div>
                            </div>
                            <div className={styles.conversationBadges}>
                                {convo.itineraryGenerated && (
                                    <span className={styles.badge}>
                                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                                            <path d="M3 6h6l3 6 3-6h6"/>
                                            <path d="M3 6v12l6-3 6 3 6-3V6"/>
                                        </svg>
                                        Itinerary
                                    </span>
                                )}
                                {convo.finished && (
                                    <span className={`${styles.badge} ${styles.badgeSuccess}`}>
                                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                                            <path d="M20 6L9 17l-5-5"/>
                                        </svg>
                                        Finished
                                    </span>
                                )}
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
}