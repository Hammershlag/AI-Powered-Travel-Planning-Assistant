import React from 'react';
import { useNavigate } from 'react-router-dom';
import authStyles from '../AuthCard.module.css';
import styles from './PostRegistrationNote.module.css';

export default function PostRegistrationNote() {
    const navigate = useNavigate();

    return (
        <div className={`${authStyles.authCard} ${styles.postRegistrationNote}`}>
            <div className={styles.postRegistrationContent}>
                <h2 className={`${authStyles.authTitle} ${styles.postRegistrationTitle}`}>
                    Registration Successful
                </h2>
                <p className={styles.postRegistrationText}>
                    Before you can use your account, please activate it by clicking the activation link
                    we've sent to your email address. The activation link will remain valid for the next <b>15 minutes</b>.
                </p>
                <button
                    className={`${authStyles.authBtn} ${styles.postRegistrationBtn}`}
                    onClick={() => navigate('/login')}
                >
                    I Understand
                </button>
            </div>
        </div>
    );
}
