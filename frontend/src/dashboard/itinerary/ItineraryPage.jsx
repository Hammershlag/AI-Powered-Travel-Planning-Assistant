import React from 'react';
import {useLocation, useNavigate} from 'react-router-dom';
import itinerary from "./ItineraryPage.module.css";
import TravelResponseDisplay from "./TravelResponseDisplay.jsx";
import Navbar from "../navbar/Navbar.jsx";

export default function ItineraryPage() {
    const navigate = useNavigate();
    const location = useLocation();

    const itineraryData = location.state?.itineraryData;
    const conversationId = location.state?.conversationId;

    const handleBackToChat = () => {
        if (conversationId) {
            navigate(`/chat/${conversationId}`);
        } else {
            navigate('/chat');
        }
    };

    return (
        <div className={itinerary.itineraryPageContainer}>
            <Navbar />
            <div className={itinerary.itineraryContent}>
                <button
                    onClick={handleBackToChat}
                    className={itinerary.buttons}
                >
                    Back to Chat
                </button>

                {!itineraryData && (
                    <div style={{ padding: '40px', textAlign: 'center', color: '#666' }}>
                        <p>No itinerary data available. Please return to chat and generate an itinerary.</p>
                        <button
                            onClick={handleBackToChat}
                            className={itinerary.buttons}
                        >
                            Back to Chat
                        </button>
                    </div>
                )}

                {itineraryData?.failureReason && (
                    <div style={{ padding: '40px', textAlign: 'center', color: '#d32f2f' }}>
                        <h2>Unable to Generate Itinerary</h2>
                        <p style={{ marginTop: '10px', fontSize: '1.1em' }}>{itineraryData.failureReason}</p>
                        <p style={{ marginTop: '20px', color: '#666' }}>Please try refining your request in the chat.</p>
                        <button
                            onClick={handleBackToChat}
                            className={itinerary.buttons}
                            style={{ marginTop: '20px' }}
                        >
                            Back to Chat
                        </button>
                    </div>
                )}

                {itineraryData && !itineraryData.failureReason && (
                    <>
                        <h2>Your Generated Itinerary</h2>
                        <div style={{ marginTop: '20px' }}>
                            <TravelResponseDisplay data={itineraryData} />
                        </div>
                    </>
                )}
            </div>
        </div>
    );
}