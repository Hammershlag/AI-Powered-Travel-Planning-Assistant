import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import styles from './AuthCard.module.css';
import AuthCardGraphicPNG from '../assets/AuthCardGraphicPNG.png';
import Barcode from "./barcode/Barcode.jsx";
import HorizontalBarcode from "./barcode/HorizontalBarcode.jsx";
import { countries, languages } from 'countries-list';

const auth_api_url = import.meta.env.VITE_AUTH_BASE_URL;

export default function Registration() {
    const navigate = useNavigate();
    const [formData, setFormData] = useState({
        email: '',
        password: '',
        firstName: '',
        birthDate: '',
        country: '',
        language: ''
    });
    const [validationError, setValidationError] = useState(false);
    const [errorMessage, setErrorMessage] = useState('');


    const countryOptions = Object.entries(countries)
        .map(([code, data]) => ({ code, name: data.name }))
        .sort((a, b) => a.name.localeCompare(b.name));

    const languageOptions = Object.entries(languages)
        .map(([code, data]) => ({ code, name: data.name }))
        .sort((a, b) => a.name.localeCompare(b.name));

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData((prev) => ({ ...prev, [name]: value }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        try {
            setValidationError(false);
            setErrorMessage('');

            const response = await fetch(`${auth_api_url}/api/auth/register`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(formData)
            });

            if (!response.ok) {
                if(response.status === 401) {
                    setErrorMessage("Registration failed: Please ensure all details are correct.");
                } else {
                    const data = await response.json();
                    setErrorMessage("Registration failed: " + data.errorMessage);
                }

                setValidationError(true);
                return;
            }

            setValidationError(false);
            setErrorMessage('');
            navigate('/registration-success');

        } catch (error) {
            setValidationError(true);
            setErrorMessage('Unable to register: ' + error.message);
        }
    };

    return (
        <div className={styles.authCard}>
            <div className={styles.authCardContent}>
                <div className={styles.authCardGraphic}>
                    <img src={AuthCardGraphicPNG} alt="Create account" className={styles.authCardImg}/>
                    <div style={{position: "absolute", bottom: "30px", left: 0, width: "33%", height: "60px", zIndex: 1}}>
                        <HorizontalBarcode/>
                    </div>
                </div>
                <div className={styles.authCardBody}>
                    <div className={styles.inputs}>
                        <h2 className={styles.authTitle}>Create Account</h2>

                        <form onSubmit={handleSubmit} className={styles.authForm}>
                            <label>Email</label>
                            <input
                                name="email"
                                value={formData.email}
                                onChange={(e) => { handleChange(e); if (validationError) { setValidationError(false); setErrorMessage(''); } }}
                            />

                            <label>Password</label>
                            <input
                                type="password"
                                name="password"
                                value={formData.password}
                                onChange={(e) => { handleChange(e); if (validationError) { setValidationError(false); setErrorMessage(''); } }}
                            />

                            <label>First Name</label>
                            <input
                                name="firstName"
                                value={formData.firstName}
                                onChange={(e) => { handleChange(e); if (validationError) { setValidationError(false); setErrorMessage(''); } }}
                            />

                            <label>Birthdate</label>
                            <input
                                type="date"
                                name="birthDate"
                                value={formData.birthDate}
                                onChange={(e) => { handleChange(e); if (validationError) { setValidationError(false); setErrorMessage(''); } }}
                            />

                            <div className={styles.nationalityContainer}>
                                <div className={styles.nationalityInput}>
                                    <label>Country</label>
                                    <select
                                        name="country"
                                        value={formData.country}
                                        onChange={(e) => { handleChange(e); if (validationError) { setValidationError(false); setErrorMessage(''); } }}
                                    >
                                        <option value="">Select Country</option>
                                        {countryOptions.map((c) => (
                                            <option key={c.code} value={c.name}>{c.name}</option>
                                        ))}
                                    </select>
                                </div>
                                <div className={styles.nationalityInput}>
                                    <label>Language</label>
                                    <select
                                        name="language"
                                        value={formData.language}
                                        onChange={(e) => { handleChange(e); if (validationError) { setValidationError(false); setErrorMessage(''); } }}
                                    >
                                        <option value="">Select Language</option>
                                        {languageOptions.map((l) => (
                                            <option key={l.code} value={l.name}>{l.name}</option>
                                        ))}
                                    </select>
                                </div>
                            </div>

                            {validationError && (
                                <div style={{ color: 'red', margin: '8px 0' }}>
                                    {errorMessage}
                                </div>
                            )}

                            <button className={styles.authBtn} type="submit">
                                Register
                            </button>
                        </form>

                        <p className={styles.authToggle}>
                            Already have an account? <span onClick={() => navigate('/login')}>Log In</span>
                        </p>
                    </div>
                    <Barcode/>
                </div>
            </div>
        </div>
    );
}
