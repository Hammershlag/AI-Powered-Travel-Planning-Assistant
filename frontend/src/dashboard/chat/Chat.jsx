import {useEffect, useRef, useState} from "react";
import {useNavigate} from "react-router-dom";
import {useChatContext} from "../../context/ChatContext.jsx";
import styles from './Chat.module.css';

const backend_api_url = import.meta.env.VITE_BACKEND_BASE_URL;

export default function Chat({ conversationId, onItineraryGenerated, onNewConversation, finished }) {
    const [input, setInput] = useState("");
    const { messages, updateMessages } = useChatContext();
    const [isProcessing, setIsProcessing] = useState(false);
    const messagesEndRef = useRef(null);
    const inputRef = useRef(null);
    const navigate = useNavigate();

    const scrollToBottom = () => {
        messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
    };

    useEffect(() => {
        scrollToBottom();
    }, [messages]);

    // Poll for initial assistant message when conversation is created
    useEffect(() => {
        if (!conversationId || messages.length > 0) return;

        setIsProcessing(true);
        let pollActive = true;

        const pollMessages = setInterval(async () => {
            try {
                const response = await fetch(`${backend_api_url}/api/chat/${conversationId}`, {
                    method: "GET",
                    credentials: "include",
                    headers: {
                        "Content-Type": "application/json",
                    }
                });

                if(response.ok) {
                    const conversationData = await response.json();
                    const messagesArray = conversationData.messages || [];
                    if (messagesArray.length > 0) {
                        pollActive = false;
                        clearInterval(pollMessages);
                        setIsProcessing(false);
                        updateMessages([{
                            sender: "assistant",
                            text: messagesArray[0].message_json,
                            type: messagesArray[0].type.toLowerCase(),
                            travelData: null
                        }]);
                    }
                }

            } catch (error) {
                console.error("Error polling for initial message:", error);
            }
        }, 5000);

        const timeout = setTimeout(() => {
            if (pollActive) {
                clearInterval(pollMessages);
                setIsProcessing(false);
                alert("Timeout: Failed to receive initial message from assistant.");
            }
        }, 60000);

        return () => {
            clearInterval(pollMessages);
            clearTimeout(timeout);
        };
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [conversationId]);

    const handleUserInputSend = async () => {
        if(isProcessing) return;
        if (!input.trim()) return;

        let currentConversationId = conversationId;
        if(messages.length === 0 && !currentConversationId && onNewConversation) {
            currentConversationId = await onNewConversation();

            if (!currentConversationId) {
                updateMessages([...messages, { sender: "assistant", text: "Error: Failed to start conversation", type: 'text' }]);
            }
            return;
        }

        const newMessages = [...messages, { sender: "user", text: input }];
        updateMessages(newMessages);
        setIsProcessing(true);
        setInput("");

        try {
            const response = await fetch(`${backend_api_url}/api/chat/${currentConversationId}`, {
                method: "POST",
                credentials: "include",
                headers: {
                    "Content-Type": "application/json",
                },
                body: input,
            });

            console.log("Chatting in conversation ID:", currentConversationId);

            if (!response.ok) {
                alert("Session expired. Please log in again.");
            }

            const responseText = await response.text();

            let data;
            try {
                data = JSON.parse(responseText);
            } catch (parseError) {
                alert("Error parsing server response: " + parseError.status);
            }

            const isItinerary = data && (
                (data.days && Array.isArray(data.days)) ||
                (data.failureReason) ||
                (data.accommodation || data.activity || data.transportation)
            );

            const updatedMessages = [
                ...newMessages,
                {
                    sender: "assistant",
                    text: data.response || null,
                    travelData: data,
                    type: isItinerary ? 'itinerary' : 'text'
                }
            ];
            updateMessages(updatedMessages);

            if (isItinerary && onItineraryGenerated) {
                onItineraryGenerated(data);
            }

        } catch (error) {
            updateMessages([
                ...newMessages,
                { sender: "assistant", text: "Error: " + error.message, type: 'text' }
            ]);
        } finally {
            setIsProcessing(false);
        }

        setTimeout(() => {
            inputRef.current?.focus();
        }, 0);
    };

    return (
        <>
            <div>
                {finished && (
                    <div className={styles.finishedNotice}>
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" className={styles.finishedIcon}>
                            <circle cx="12" cy="12" r="10"/>
                            <path d="M12 16v-4"/>
                            <path d="M12 8h.01"/>
                        </svg>
                        <span>This conversation has ended and is now in view-only mode.</span>
                    </div>
                )}
                <div className={styles.chatwindowMessagesWrapper}>
                    <div className={styles.chatwindowMessages}>
                        {messages.map((msg, idx) => (
                            <div key={idx}
                                 className={`${styles.chatwindowMessage} 
                                 ${msg.sender === "user" ?
                                     styles.chatwindowMessageUser : styles.chatwindowMessageAssistant}`}>
                                <div className={styles.messageContainer}>
                                    <div className={styles.messageLabel}>
                                        {msg.sender === "user" ? "You" : "Assistant"}
                                    </div>
                                    <div className={styles.messageBubble}>
                                        {msg.type === "itinerary" ? (
                                            <span>
                                                {msg.travelData.failureReason ? (
                                                    <span style={{color: '#d32f2f'}}>
                                                        {msg.travelData.failureReason}
                                                    </span>
                                                ) : (
                                                    <>
                                                        Please find your generated response{' '}
                                                        <a
                                                            href="#"
                                                            onClick={(e) => {
                                                                e.preventDefault();
                                                                navigate('/itinerary', {
                                                                    state: {
                                                                        itineraryData: msg.travelData,
                                                                        conversationId: conversationId }
                                                                });
                                                            }}
                                                            className={styles.itineraryLink}
                                                        >
                                                            here
                                                        </a>
                                                    </>
                                                )}
                                            </span>
                                        ) : (
                                            msg.text
                                        )}
                                    </div>
                                </div>
                            </div>
                        ))}
                        {isProcessing && (
                            <div className={`${styles.chatwindowMessage} ${styles.chatwindowMessageAssistant}`}>
                                <div className={styles.messageContainer}>
                                    <div className={styles.messageLabel}>
                                        Assistant
                                    </div>
                                    <div className={styles.messageBubble}>
                                        <div className={styles.loadingDots}>
                                            <span></span>
                                            <span></span>
                                            <span></span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        )}
                        <div ref={messagesEndRef}/>
                    </div>
                </div>
                {!finished && (
                    <>
                        <input
                            type="text"
                            placeholder="Type your message here..."
                            value={input}
                            onChange={(e) => setInput(e.target.value)}
                            className={styles.chatwindowInput}
                            onKeyDown={(e) => {
                                if (e.key === "Enter") {
                                    e.preventDefault();
                                    if (!isProcessing) {
                                        handleUserInputSend();
                                    }
                                }
                            }}
                            readOnly={isProcessing}
                            ref={inputRef}
                        />
                        <button
                            onClick={handleUserInputSend}
                            className={`${styles.chatwindowSendbtn} ${isProcessing ? styles.chatwindowSendbtnDisabled : ""}`.trim()}
                            disabled={isProcessing}
                        >
                            Enter
                        </button>
                    </>
                )}
            </div>
        </>
    );
}