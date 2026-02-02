import React from 'react';
import { useNavigate } from 'react-router-dom';
import styles from './Home.module.css';
import Navbar from "./navbar/Navbar.jsx";

export default function Home() {
    const navigate = useNavigate();

    const features = [
        {
            title: 'Plan Your Journey',
            description: 'Personalized travel itineraries tailored to your preferences and interests.',
            image: '/plane-view.jpg',
            buttonText: 'Start Planning',
            path: '/itinerary'
        },
        {
            title: 'Chat Assistant',
            description: 'Ask questions and get instant travel recommendations powered by AI.',
            image: '/plane-view.jpg',
            buttonText: 'Chat Now',
            path: '/chat'
        },
        {
            title: 'Rediscover Your Journeys',
            description: 'Look back at your previous travel plans and browse through your full conversation history.',
            image: '/plane-view.jpg',
            buttonText: 'View',
            path: '/history'
        }
    ];

    return (
        <div className={styles.homeContainer}>
            <Navbar />
            <div className={styles.contentWrapper}>
                <div className={styles.heroSection}>
                    <div className={styles.heroContent}>
                        <h1 className={styles.heroTitle}>
                            Escape with TravelAIde
                        </h1>
                        <p className={styles.heroDescription}>
                            Your AI-powered travel companion that transforms your travel dreams into reality.
                            Get personalized recommendations, smart itineraries, and discover amazing destinations
                            tailored just for you.
                        </p>
                        <button
                            className={styles.heroButton}
                            onClick={() => navigate('/chat')}
                        >
                            Start Your Journey
                        </button>
                    </div>
                </div>

                <div className={styles.featuresSection}>
                    {features.map((feature, index) => (
                        <div key={index} className={styles.featureCard}>
                            <div className={styles.cardImage}>
                                <img src={feature.image} alt={feature.title} />
                            </div>
                            <div className={styles.cardContent}>
                                <h3 className={styles.cardTitle}>{feature.title}</h3>
                                <p className={styles.cardDescription}>{feature.description}</p>
                                <button
                                    className={styles.cardButton}
                                    onClick={() => navigate(feature.path)}
                                >
                                    {feature.buttonText}
                                </button>
                            </div>
                        </div>
                    ))}
                </div>
            </div>
        </div>
    );
}
