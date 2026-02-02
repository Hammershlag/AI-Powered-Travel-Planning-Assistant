/* global global */
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, waitFor, act } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import App from '../../App';
import { AuthProvider } from '../../context/AuthContext';
import { ChatProvider } from '../../context/ChatContext';


describe('Chat and Context Management - Integration Tests', () => {
  let fetchMock;

  const mockAuthenticatedUser = {
    email: 'test@example.com',
    firstName: 'Test',
    id: 1
  };

  const mockConversationData = {
    id: 'conv-123',
    finished: false,
    messages: [
      {
        type: 'USER',
        message_json: 'I want to plan a trip to Paris'
      },
      {
        type: 'ASSISTANT',
        message_json: {
          response: 'Great choice! Paris is a wonderful destination. What dates are you considering?'
        }
      }
    ]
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

  it('should load conversation history when navigating to specific chat', async () => {
    fetchMock.mockResolvedValueOnce({
      ok: true,
      status: 200,
      json: async () => mockConversationData
    });

    await act(async () => {
      renderAuthenticatedApp('/chat/conv-123');
    });

    await waitFor(() => {
      const conversationCalls = fetchMock.mock.calls.filter(
        call => call[0] && call[0].includes('/api/chat/conv-123')
      );
      expect(conversationCalls.length).toBeGreaterThan(0);
    });
  });
});
