/* global global */
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, waitFor, act } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import App from '../../App';
import { AuthProvider } from '../../context/AuthContext';
import { ChatProvider } from '../../context/ChatContext';


describe('Registration and Login Flow - Integration Tests', () => {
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

    fetchMock.mockResolvedValue({
      ok: false,
      status: 401
    });
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should navigate from registration to login page', async () => {
    const user = userEvent.setup();

    await act(async () => {
      renderApp('/register');
    });

    await waitFor(() => {
      expect(screen.getByText('Create Account')).toBeInTheDocument();
    });

    const loginLink = screen.getByText(/already have an account\?/i)
      .closest('p')
      .querySelector('span');

    if (loginLink) {
      await user.click(loginLink);

      await waitFor(() => {
        expect(screen.getByText('Login')).toBeInTheDocument();
        expect(screen.getByRole('button', { name: /log in/i })).toBeInTheDocument();
      });
    }
  });
});
