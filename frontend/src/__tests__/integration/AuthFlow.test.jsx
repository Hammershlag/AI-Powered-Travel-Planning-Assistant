/* global global */
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, waitFor, act } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import App from '../../App';
import { AuthProvider } from '../../context/AuthContext';
import { ChatProvider } from '../../context/ChatContext';

describe('Authentication Flow - Integration Tests', () => {
  let fetchMock;

  const renderApp = (initialRoute = '/') => {
    return render(
      <AuthProvider>
        <ChatProvider>
          <MemoryRouter initialEntries={[initialRoute]}>
            <App />
          </MemoryRouter>
        </ChatProvider>
      </AuthProvider>
    );
  };

  beforeEach(() => {
    vi.clearAllMocks();
    fetchMock = vi.fn();
    global.fetch = fetchMock;
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should redirect authenticated user from login page to home', async () => {
    fetchMock.mockResolvedValue({
      ok: true,
      status: 200,
      json: async () => ({
        email: 'test@example.com',
        firstName: 'Test'
      })
    });

    await act(async () => {
      renderApp('/login');
    });

    // Should redirect to home
    await waitFor(() => {
      expect(screen.getByText(/Escape with TravelAIde/i)).toBeInTheDocument();
    });
  });

  it('should prevent access to protected routes when not authenticated', async () => {
    fetchMock.mockResolvedValue({
      ok: false,
      status: 401
    });

    await act(async () => {
      renderApp('/home');
    });

    await waitFor(() => {
      expect(screen.getByText('Login')).toBeInTheDocument();
    });
  });
});
