import ChatHistory from "./ChatHistory.jsx";
import Navbar from "../navbar/Navbar.jsx";
import styles from "./ChatPage.module.css";

export default function ChatHistoryPage() {
    return (
        <div className={styles.chatPageContainer}>
            <Navbar />
            <div className={styles.decorativeCircle}></div>
            <div className={styles.decorativeCircle}></div>

            <div className={styles.chatPageContent}>
                <h2>Chat History</h2>
                <ChatHistory />
            </div>
        </div>
    );
}

