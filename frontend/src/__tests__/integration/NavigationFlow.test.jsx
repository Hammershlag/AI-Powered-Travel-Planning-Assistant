/* global global */
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, waitFor, act } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import App from '../../App';
import { AuthProvider } from '../../context/AuthContext';
import { ChatProvider } from '../../context/ChatContext';


describe('Navigation Flow - Integration Tests', () => {
  let fetchMock;

  const mockAuthenticatedUser = {
    email: 'test@example.com',
    firstName: 'Test',
    id: 1
  };

  const renderAuthenticatedApp = (initialRoute = '/home') => {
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
      ok: true,
      status: 200,
      json: async () => mockAuthenticatedUser
    });
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should navigate from home to itinerary page via feature card', async () => {
    const user = userEvent.setup();

    await act(async () => {
      renderAuthenticatedApp('/home');
    });

    await waitFor(() => {
      expect(screen.getByText(/Escape with TravelAIde/i)).toBeInTheDocument();
    });

    const startPlanningButton = screen.getByRole('button', { name: /start planning/i });
    await user.click(startPlanningButton);

    await waitFor(() => {
      expect(global.fetch).toHaveBeenCalled();
    });
  });
});
