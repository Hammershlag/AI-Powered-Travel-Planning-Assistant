/* global global */
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, Routes, Route } from 'react-router-dom';
import ItineraryPage from '../../dashboard/itinerary/ItineraryPage';
import { AuthProvider } from '../../context/AuthContext';
import { ChatProvider } from '../../context/ChatContext';


describe('Itinerary Feature Flow - Integration Tests', () => {
  let fetchMock;

  const mockUser = {
    email: 'test@example.com',
    firstName: 'Test',
    id: 1
  };

  beforeEach(() => {
    vi.clearAllMocks();
    fetchMock = vi.fn();
    global.fetch = fetchMock;

    fetchMock.mockResolvedValue({
      ok: true,
      status: 200,
      json: async () => mockUser
    });
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should show message when no itinerary data is available', async () => {
    const itineraryWithoutState = (
      <Routes>
        <Route
          path="/itinerary"
          element={<ItineraryPage />}
        />
      </Routes>
    );

    render(
      <AuthProvider>
        <ChatProvider>
          <MemoryRouter initialEntries={['/itinerary']}>
            {itineraryWithoutState}
          </MemoryRouter>
        </ChatProvider>
      </AuthProvider>
    );

    await waitFor(() => {
      expect(screen.getByText(/No itinerary data available/i)).toBeInTheDocument();
    });
  });

  it('should display failure message when itinerary generation fails', async () => {
    const failedItineraryData = {
      failureReason: 'Unable to generate itinerary due to insufficient information'
    };

    const itineraryWithFailure = (
      <Routes>
        <Route
          path="/itinerary"
          element={<ItineraryPage />}
        />
      </Routes>
    );

    render(
      <AuthProvider>
        <ChatProvider>
          <MemoryRouter initialEntries={[{
            pathname: '/itinerary',
            state: { itineraryData: failedItineraryData, conversationId: 'conv-456' }
          }]}>
            {itineraryWithFailure}
          </MemoryRouter>
        </ChatProvider>
      </AuthProvider>
    );

    await waitFor(() => {
      expect(screen.getByText('Unable to Generate Itinerary')).toBeInTheDocument();
      expect(screen.getByText(/Unable to generate itinerary due to insufficient information/i)).toBeInTheDocument();
    });
  });
});
