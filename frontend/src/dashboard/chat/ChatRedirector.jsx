import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import Loading from '../../loading/Loading';

const backend_api_url = import.meta.env.VITE_BACKEND_BASE_URL;

export default function ChatRedirector() {
    const navigate = useNavigate();

    useEffect(() => {
        const createAndRedirect = async () => {
            const createResponse = await fetch(`${backend_api_url}/api/chat/new`, {
                method: "POST",
                credentials: "include",
                headers: {
                    "Content-Type": "application/json",
                }
            });

            if (createResponse.ok) {
                const newId = (await createResponse.text()).trim();
                navigate(`/chat/${newId}`, { replace: true });
            } else {
                alert("Failed to create new chat");
            }
        };

        createAndRedirect();
    }, [navigate]);

    return <Loading />;
}