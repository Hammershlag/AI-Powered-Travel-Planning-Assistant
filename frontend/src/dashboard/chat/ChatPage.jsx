import styles from "./ChatPage.module.css";
import Chat from "./Chat.jsx";
import React, { useState, useEffect } from "react";
import Navbar from "../navbar/Navbar.jsx";
import {useNavigate, useParams} from "react-router-dom";
import { useChatContext } from "../../context/ChatContext.jsx";
import { parseBackendResponse } from "../itinerary/TravelResponseParser.js";

const backend_api_url = import.meta.env.VITE_BACKEND_BASE_URL;

export default function ChatPage() {
    const { latestItineraryData, setLatestItineraryData, clearMessages, updateMessages } = useChatContext();
    const [resetTrigger, setResetTrigger] = useState(0);
    const [finished, setFinished] = useState(false);
    const [isLoadingMessages, setIsLoadingMessages] = useState(false);

    const navigate = useNavigate();
    const {conversationId} = useParams();

    useEffect(() => {
        const loadConversation = async (convId) => {
            clearMessages();
            setIsLoadingMessages(true);
            try {
                const response = await fetch(`${backend_api_url}/api/chat/${convId}`, {
                    method: "GET",
                    credentials: "include",
                    headers: {
                        "Content-Type": "application/json",
                    }
                });

                if (!response.ok) {
                    alert(`Error loading conversation. Please try again. Status: ${response.status}`);
                }

                const conversationData = await response.json();
                setFinished(conversationData.finished);

                const messagesArray = conversationData.messages || [];
                let lastItineraryData = null;

                const transformedMessages = messagesArray.map(msg => {
                    let sender = 'assistant';
                    let text = null;
                    let type = 'text';
                    let travelData = null;

                    if (msg.type === 'USER') {
                        sender = 'user';
                        text = msg.message_json;

                    } else if (msg.type === 'ASSISTANT') {
                        sender = 'assistant';
                        if (typeof msg.message_json === 'object' && msg.message_json !== null) {
                            text = msg.message_json.response;
                        } else {
                            text = String(msg.message_json);
                        }

                    } else if (msg.type === 'ITINERARY') {
                        sender = 'assistant';
                        type = 'itinerary';
                        const rawData = msg.message_json;

                        if (rawData && (rawData.days || rawData.tripTitle)) {
                            travelData = rawData;
                            text = rawData.response || null;
                        } else if (rawData) {
                            travelData = parseBackendResponse(rawData);
                            text = rawData.response || null;
                        }

                        if (travelData) {
                            lastItineraryData = travelData;
                        }
                    }

                    return {
                        sender,
                        text,
                        type,
                        travelData
                    };
                });

                updateMessages(transformedMessages);

                if (lastItineraryData) {
                    setLatestItineraryData(lastItineraryData);
                }
            } catch (error) {
                console.error("Error loading conversation:", error);
                updateMessages([{
                    sender: "assistant",
                    text: "Error loading conversation. Please try again.",
                    type: 'text'
                }]);
            } finally {
                setIsLoadingMessages(false);
            }
        };

        if(conversationId) {
            loadConversation(conversationId);
        }
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [conversationId]);

    const handleNavigateToItinerary = () => {
        navigate('/itinerary', {
            state: {
                itineraryData: latestItineraryData,
                conversationId: conversationId
            }
        });
    };

    const handleNavigateToAnalytics = () => {
        navigate('/analytics', {
            state: {
                itineraryData: latestItineraryData,
                conversationId: conversationId
            }
        });
    };

    const handleEndChat = async () => {
        if (!conversationId) {
            alert("No active conversation to finish.");
            return;
        }

        try {
            const response = await fetch(`${backend_api_url}/api/chat/${conversationId}/end`, {
                method: "POST",
                credentials: "include",
                headers: {
                    "Content-Type": "application/json",
                }
            });

            if (!response.ok) {
                alert("Error finalizing chat: ");
            }

            setFinished(true);
        } catch (error) {
            alert(`Failed to finalize the conversation: ${error.message}. Please try again.`);
        }
    };

    const handleNewConversation = async () => {
        try {
            const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/api/chat/new`, {
                method: "POST",
                credentials: "include",
                headers: {
                    "Content-Type": "application/json",
                }
            });
            if (!response.ok) {
                alert("Error. Please try again.");
            }

            const uuid = (await response.text()).trim();

            clearMessages();
            setResetTrigger(prev => prev + 1);

            navigate(`/chat/${uuid}`);
            return uuid;
        } catch(error) {
            console.error("Failed to start new conversation:", error);
            return null;
        }
    };

    return(
    <div className={styles.chatPageContainer}>
        <Navbar />
        <div className={styles.decorativeCircle}></div>
        <div className={styles.decorativeCircle}></div>

        <div className={styles.bookmarkButtons}>
            <button
                className={styles.bookmarkButton}
                onClick={handleNewConversation}
                title="Start New Conversation"
            >
                <span className={styles.bookmarkIcon}>
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                        <path d="M12 5v14"/>
                        <path d="M5 12h14"/>
                    </svg>
                </span>
                <span className={styles.bookmarkLabel}>New Chat</span>
            </button>
            <button
                className={styles.bookmarkButton}
                onClick={handleNavigateToItinerary}
                title="View Itinerary"
            >
                <span className={styles.bookmarkIcon}>
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                        <path d="M3 6h6l3 6 3-6h6"/>
                        <path d="M3 6v12l6-3 6 3 6-3V6"/>
                        <path d="M9 3v15"/>
                        <path d="M15 3v15"/>
                    </svg>
                </span>
                <span className={styles.bookmarkLabel}>Itinerary</span>
            </button>
            <button
                className={styles.bookmarkButton}
                onClick={handleNavigateToAnalytics}
                title="View Analytics"
            >
                <span className={styles.bookmarkIcon}>
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                        <rect x="3" y="3" width="18" height="18" rx="2"/>
                        <path d="M8 17V12"/>
                        <path d="M12 17V7"/>
                        <path d="M16 17v-8"/>
                    </svg>
                </span>
                <span className={styles.bookmarkLabel}>Analytics</span>
            </button>
            {!finished && (
                <button
                    className={`${styles.bookmarkButton} ${styles.bookmarkButton}`}
                    onClick={handleEndChat}
                    title="End Chat"
                >
                    <span className={styles.bookmarkIcon}>
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                            <circle cx="12" cy="12" r="10"/>
                            <path d="M9 9l6 6"/>
                            <path d="M15 9l-6 6"/>
                        </svg>
                    </span>
                    <span className={styles.bookmarkLabel}>End Chat</span>
                </button>
            )}
        </div>

        <div className={styles.chatPageContent}>
            <h2>Start chatting - what are your next travel preferences? </h2>
            {isLoadingMessages ? (
                <div style={{ textAlign: 'center', padding: '2rem' }}>
                    <p>Loading conversation...</p>
                </div>
            ) : (
                <Chat
                    key={resetTrigger}
                    conversationId={conversationId}
                    onItineraryGenerated={setLatestItineraryData}
                    onNewConversation={handleNewConversation}
                    finished={finished}
                />
            )}
        </div>
    </div>
    );
}
