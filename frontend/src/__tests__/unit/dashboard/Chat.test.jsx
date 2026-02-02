import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { BrowserRouter } from 'react-router-dom';
import Chat from '../../../dashboard/chat/Chat.jsx';
import { ChatProvider } from '../../../context/ChatContext.jsx';

const mockNavigate = vi.fn();
vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual('react-router-dom');
  return {
    ...actual,
    useNavigate: () => mockNavigate,
  };
});


describe('Chat Component - Unit Tests', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    window.fetch = vi.fn();
    Element.prototype.scrollIntoView = vi.fn();
  });

  const renderChat = () => {
    return render(
      <BrowserRouter>
        <ChatProvider>
          <Chat />
        </ChatProvider>
      </BrowserRouter>
    );
  };

  describe('Rendering', () => {
    it('should render chat input field', () => {
      renderChat();

      const input = screen.getByRole('textbox');
      expect(input).toBeInTheDocument();
    });

    it('should render send button', () => {
      renderChat();

      const sendButton = screen.getByRole('button', { name: /enter/i });
      expect(sendButton).toBeInTheDocument();
    });

    it('should render input with placeholder text', () => {
      renderChat();

      const input = screen.getByPlaceholderText(/type your message here/i);
      expect(input).toBeInTheDocument();
    });

    it('should have send button enabled initially', () => {
      renderChat();

      const sendButton = screen.getByRole('button', { name: /enter/i });
      expect(sendButton).not.toBeDisabled();
    });
  });

  describe('Input Interaction', () => {
    it('should update input value when user types', async () => {
      const user = userEvent.setup();
      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Hello');

      expect(input).toHaveValue('Hello');
    });

    it('should clear input after sending message', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({ response: 'Test response', results: {} }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      const sendButton = screen.getByRole('button', { name: /enter/i });

      await user.type(input, 'Hello');
      await user.click(sendButton);

      await waitFor(() => {
        expect(input).toHaveValue('');
      });
    });

    it('should send message when Enter key is pressed', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({ response: 'Test response', results: {} }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Hello{Enter}');

      await waitFor(() => {
        expect(window.fetch).toHaveBeenCalledWith(
          expect.stringContaining('/api/chat'),
          expect.objectContaining({
            method: 'POST',
            body: 'Hello',
          })
        );
      });
    });

    it('should not send empty message', async () => {
      const user = userEvent.setup();
      renderChat();

      const sendButton = screen.getByRole('button', { name: /enter/i });
      await user.click(sendButton);

      expect(window.fetch).not.toHaveBeenCalled();
    });

    it('should not send message with only whitespace', async () => {
      const user = userEvent.setup();
      renderChat();

      const input = screen.getByRole('textbox');
      const sendButton = screen.getByRole('button', { name: /enter/i });

      await user.type(input, '   ');
      await user.click(sendButton);

      expect(window.fetch).not.toHaveBeenCalled();
    });
  });

  describe('Message Display', () => {
    it('should display user message after sending', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        json: async () => ({ response: 'Test response', results: {} }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      const sendButton = screen.getByRole('button', { name: /enter/i });

      await user.type(input, 'Hello World');
      await user.click(sendButton);

      await waitFor(() => {
        expect(screen.getByText('Hello World')).toBeInTheDocument();
      });
    });

    it('should display assistant response after API call', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({ response: 'AI Response', results: {} }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      const sendButton = screen.getByRole('button', { name: /enter/i });

      await user.type(input, 'Test message');
      await user.click(sendButton);

      await waitFor(() => {
        expect(screen.getByText('AI Response')).toBeInTheDocument();
      });
    });

    it('should display "You" label for user messages', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({ response: 'Test', results: {} }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Test{Enter}');

      await waitFor(() => {
        expect(screen.getByText('You')).toBeInTheDocument();
      });
    });

    it('should display "Assistant" label for assistant messages', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({ response: 'AI Response', results: {} }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Test{Enter}');

      await waitFor(() => {
        expect(screen.getByText('Assistant')).toBeInTheDocument();
      });
    });

    it('should display multiple messages in order', async () => {
      const user = userEvent.setup();
      window.fetch
        .mockResolvedValueOnce({
          ok: true,
          text: async () => JSON.stringify({ response: 'First response', results: {} }),
        })
        .mockResolvedValueOnce({
          ok: true,
          text: async () => JSON.stringify({ response: 'Second response', results: {} }),
        });

      renderChat();

      const input = screen.getByRole('textbox');
      const sendButton = screen.getByRole('button', { name: /enter/i });

      await user.type(input, 'First message');
      await user.click(sendButton);

      await waitFor(() => {
        expect(screen.getByText('First response')).toBeInTheDocument();
      });

      await user.type(input, 'Second message');
      await user.click(sendButton);

      await waitFor(() => {
        expect(screen.getByText('Second response')).toBeInTheDocument();
      });

      expect(screen.getByText('First message')).toBeInTheDocument();
      expect(screen.getByText('Second message')).toBeInTheDocument();
    });
  });

  describe('Processing State', () => {
    it('should disable input while processing', async () => {
      const user = userEvent.setup();
      window.fetch.mockImplementation(
        () => new Promise(resolve => setTimeout(() => resolve({
          ok: true,
          text: async () => JSON.stringify({ response: 'Test', results: {} }),
        }), 100))
      );

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Test{Enter}');

      expect(input).toHaveAttribute('readonly');
    });

    it('should disable send button while processing', async () => {
      const user = userEvent.setup();
      window.fetch.mockImplementation(
        () => new Promise(resolve => setTimeout(() => resolve({
          ok: true,
          text: async () => JSON.stringify({ response: 'Test', results: {} }),
        }), 100))
      );

      renderChat();

      const input = screen.getByRole('textbox');
      const sendButton = screen.getByRole('button', { name: /enter/i });

      await user.type(input, 'Test');
      await user.click(sendButton);

      expect(sendButton).toBeDisabled();
    });

    it('should re-enable input after processing completes', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({ response: 'Test', results: {} }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Test{Enter}');

      await waitFor(() => {
        expect(input).not.toHaveAttribute('readonly');
      });
    });

    it('should not send message when Enter is pressed during processing', async () => {
      const user = userEvent.setup();
      let resolveFirst;
      const firstPromise = new Promise(resolve => {
        resolveFirst = resolve;
      });

      window.fetch.mockImplementationOnce(() => firstPromise);

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'First{Enter}');

      await waitFor(() => {
        expect(input).toHaveAttribute('readonly');
      });

      await user.keyboard('{Enter}');

      expect(window.fetch).toHaveBeenCalledTimes(1);

      resolveFirst({
        ok: true,
        text: async () => JSON.stringify({ response: 'Test', results: {} }),
      });
    });
  });

  describe('API Calls', () => {
    it('should call API with correct endpoint', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({ response: 'Test', results: {} }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Test message{Enter}');

      await waitFor(() => {
        expect(window.fetch).toHaveBeenCalledWith(
          expect.stringContaining('/api/chat'),
          expect.any(Object)
        );
      });
    });

    it('should call API with correct headers', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({ response: 'Test', results: {} }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Test{Enter}');

      await waitFor(() => {
        expect(window.fetch).toHaveBeenCalledWith(
          expect.any(String),
          expect.objectContaining({
            method: 'POST',
            credentials: 'include',
            headers: {
              'Content-Type': 'application/json',
            },
          })
        );
      });
    });

    it('should send user message as request body', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({ response: 'Test', results: {} }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'My test message{Enter}');

      await waitFor(() => {
        expect(window.fetch).toHaveBeenCalledWith(
          expect.any(String),
          expect.objectContaining({
            body: 'My test message',
          })
        );
      });
    });
  });

  describe('Error Handling', () => {
    it('should display error message when API call fails', async () => {
      const user = userEvent.setup();
      window.fetch.mockRejectedValueOnce(new Error('Network error'));

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Test{Enter}');

      await waitFor(() => {
        expect(screen.getByText(/Error: Network error/i)).toBeInTheDocument();
      });
    });

    it('should re-enable controls after error', async () => {
      const user = userEvent.setup();
      window.fetch.mockRejectedValueOnce(new Error('Network error'));

      renderChat();

      const input = screen.getByRole('textbox');
      const sendButton = screen.getByRole('button', { name: /enter/i });

      await user.type(input, 'Test{Enter}');

      await waitFor(() => {
        expect(input).not.toHaveAttribute('readonly');
        expect(sendButton).not.toBeDisabled();
      });
    });
  });

  describe('Itinerary', () => {
    it('should display itinerary link when travel data is present', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({
          response: 'Here is your itinerary',
          activity: { museums: { attractions: [{ name: 'Activity 1' }] } },
        }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Plan my trip{Enter}');

      await waitFor(() => {
        expect(screen.getByText(/Please find your generated response/i)).toBeInTheDocument();
      });
    });

    it('should navigate to itinerary page when itinerary link is clicked', async () => {
      const user = userEvent.setup();
      const travelData = {
        response: 'Itinerary',
        activity: { museums: { attractions: [{ name: 'Activity 1' }] } },
      };

      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify(travelData),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Plan trip{Enter}');

      await waitFor(() => {
        expect(screen.getByRole('link', { name: /here/i })).toBeInTheDocument();
      });

      const itineraryLink = screen.getByRole('link', { name: /here/i });
      await user.click(itineraryLink);

      expect(mockNavigate).toHaveBeenCalledWith('/itinerary', {
        state: expect.objectContaining({ itineraryData: travelData }),
      });
    });

    it('should identify itinerary data with accommodationCollector', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({
          response: 'Hotel booking',
          accommodation: [{ entries: [{ key: 'hotel', value: 'hotels=[CleanedHotel{name=Hotel}])' }] }],
        }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Find hotels{Enter}');

      await waitFor(() => {
        expect(screen.getByRole('link', { name: /here/i })).toBeInTheDocument();
      });
    });

    it('should identify itinerary data with transportationCollector', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({
          response: 'Flight booking',
          transportation: { entries: [{ key: 'flight', value: '[FlightAgentResponse(message=null, flightDetails=test)]' }] },
        }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Book flight{Enter}');

      await waitFor(() => {
        expect(screen.getByRole('link', { name: /here/i })).toBeInTheDocument();
      });
    });

    it('should display text response when no travel data is present', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({
          response: 'Just a regular response',
        }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Hello{Enter}');

      await waitFor(() => {
        expect(screen.getByText('Just a regular response')).toBeInTheDocument();
        expect(screen.queryByRole('link', { name: /here/i })).not.toBeInTheDocument();
      });
    });
  });

  describe('Focus', () => {
    it('should have input focused after sending message', async () => {
      const user = userEvent.setup();
      window.fetch.mockResolvedValueOnce({
        ok: true,
        text: async () => JSON.stringify({ response: 'Test', results: {} }),
      });

      renderChat();

      const input = screen.getByRole('textbox');
      await user.type(input, 'Test{Enter}');

      await waitFor(() => {
        expect(input).toHaveFocus();
      });
    });
  });
});

