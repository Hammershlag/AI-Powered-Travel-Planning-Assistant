import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import styles from './AuthCard.module.css';
import AuthCardGraphicPNG from '../assets/AuthCardGraphicPNG.png';
import Barcode from "./barcode/Barcode.jsx";
import HorizontalBarcode from "./barcode/HorizontalBarcode.jsx";
import {useAuth} from "../context/AuthContext.jsx";

const auth_api_url = import.meta.env.VITE_AUTH_BASE_URL;

export default function Login() {
    const { login } = useAuth();
    const navigate = useNavigate();
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [validationError, setValidationError] = useState(false);
    const [errorMessage, setErrorMessage] = useState('');

    const handleSubmit = async (e) => {
        e.preventDefault();

        try {
            setValidationError(false);
            setErrorMessage('');

            const response = await fetch(`${auth_api_url}/api/auth/login`, {
                method: 'POST',
                credentials: 'include',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ email, password })
            });


            if (!response.ok) {
                if(response.status === 401) {
                    setErrorMessage('Unable to login: Invalid email or password');
                } else {
                    const data = await response.json();
                    setErrorMessage('Unable to login: ' + data.errorMessage);
                }

                setValidationError(true);
                return;
            }

            setValidationError(false);
            setErrorMessage('');
            await login();
            navigate('/home');

        } catch (error) {
            setValidationError(true);
            setErrorMessage('Unable to login: ' + error.message);
        }
    };

    return (
        <div className={styles.authCard}>
            <div className={styles.authCardContent}>
                <div className={styles.authCardGraphic}>
                    <img src={AuthCardGraphicPNG} alt="Authentication" className={styles.authCardImg} />
                    <div style={{position: "absolute", bottom: "30px", left: 0, width: "33%", height: "60px", zIndex: 1}}>
                        <HorizontalBarcode/>
                    </div>
                </div>
                <div className={styles.authCardBody}>
                    <div className={styles.inputs}>
                        <h2 className={styles.authTitle}>Login</h2>

                        <form onSubmit={handleSubmit} className={styles.authForm}>
                            <label>Email</label>
                            <input
                                type="email"
                                value={email}
                                onChange={(e) => { setEmail(e.target.value); if (validationError) { setValidationError(false); setErrorMessage(''); } }}
                            />

                            <label>Password</label>
                            <input
                                type="password"
                                value={password}
                                onChange={(e) => { setPassword(e.target.value); if (validationError) { setValidationError(false); setErrorMessage(''); } }}
                            />

                            {validationError && (
                                <div style={{ color: 'red', margin: '8px 0' }}>
                                    {errorMessage}
                                </div>
                            )}

                            <button className={styles.authBtn} type="submit">
                                Log In
                            </button>
                        </form>

                        <p className={styles.authToggle}>
                            Don't have an account? <span onClick={() => navigate('/register')}>Register</span>
                        </p>
                    </div>
                    <Barcode/>
                </div>
            </div>
        </div>
    );
}
