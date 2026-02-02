import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { BrowserRouter } from 'react-router-dom';
import Home from '../../../dashboard/Home';

const mockNavigate = vi.fn();
const mockLogout = vi.fn();

vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual('react-router-dom');
  return {
    ...actual,
    useNavigate: () => mockNavigate,
  };
});

vi.mock('../../../context/AuthContext', async () => {
  const actual = await vi.importActual('../../../context/AuthContext');
  return {
    ...actual,
    useAuth: () => ({
      logout: mockLogout,
      isAuthenticated: true,
      user: { email: 'test@example.com' }
    })
  };
});

describe('Home Component - Unit Tests', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  const renderHome = () => {
    return render(
      <BrowserRouter>
        <Home />
      </BrowserRouter>
    );
  };

  describe('Rendering', () => {
    it('should render without crashing', () => {
      renderHome();
      expect(screen.getByText('Escape with TravelAIde')).toBeInTheDocument();
    });

    it('should render the hero section', () => {
      renderHome();
      expect(screen.getByText('Escape with TravelAIde')).toBeInTheDocument();
      expect(screen.getByText(/Your AI-powered travel companion/i)).toBeInTheDocument();
    });

    it('should render hero description text', () => {
      renderHome();
      expect(screen.getByText(/transforms your travel dreams into reality/i)).toBeInTheDocument();
    });

    it('should render hero call-to-action button', () => {
      renderHome();
      expect(screen.getByRole('button', { name: /start your journey/i })).toBeInTheDocument();
    });

    it('should render all three feature cards', () => {
      renderHome();
      expect(screen.getByText('Plan Your Journey')).toBeInTheDocument();
      expect(screen.getByText('Chat Assistant')).toBeInTheDocument();
      expect(screen.getByText('Rediscover Your Journeys')).toBeInTheDocument();
    });
  });

  describe('Feature Cards', () => {
    it('should render Plan Your Journey card with correct content', () => {
      renderHome();
      expect(screen.getByText('Plan Your Journey')).toBeInTheDocument();
      expect(screen.getByText(/Personalized travel itineraries/i)).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /start planning/i })).toBeInTheDocument();
    });

    it('should render Chat Assistant card with correct content', () => {
      renderHome();
      expect(screen.getByText('Chat Assistant')).toBeInTheDocument();
      expect(screen.getByText(/Ask questions and get instant travel recommendations/i)).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /chat now/i })).toBeInTheDocument();
    });

    it('should render Rediscover Your Journeys card with correct content', () => {
      renderHome();
      expect(screen.getByText('Rediscover Your Journeys')).toBeInTheDocument();
      expect(screen.getByText(/Look back at your previous travel plans/i)).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /view/i })).toBeInTheDocument();
    });

    it('should render feature card images', () => {
      renderHome();
      const images = screen.getAllByAltText(/Plan Your Journey|Chat Assistant|Rediscover Your Journeys/);
      expect(images).toHaveLength(3);
    });
  });

  describe('Navigation', () => {
    it('should navigate to chat page when hero button is clicked', async () => {
      const user = userEvent.setup();
      renderHome();

      const heroButton = screen.getByRole('button', { name: /start your journey/i });
      await user.click(heroButton);

      expect(mockNavigate).toHaveBeenCalledWith('/chat');
    });

    it('should navigate to itinerary page when Plan Your Journey button is clicked', async () => {
      const user = userEvent.setup();
      renderHome();

      const planButton = screen.getByRole('button', { name: /start planning/i });
      await user.click(planButton);

      expect(mockNavigate).toHaveBeenCalledWith('/itinerary');
    });

    it('should navigate to chat page when Chat Now button is clicked', async () => {
      const user = userEvent.setup();
      renderHome();

      const chatButton = screen.getByRole('button', { name: /chat now/i });
      await user.click(chatButton);

      expect(mockNavigate).toHaveBeenCalledWith('/chat');
    });

    it('should navigate to history page when View button is clicked', async () => {
      const user = userEvent.setup();
      renderHome();

      const viewButton = screen.getByRole('button', { name: /view/i });
      await user.click(viewButton);

      expect(mockNavigate).toHaveBeenCalledWith('/history');
    });
  });

  describe('Navbar', () => {
    it('should render the navbar component', () => {
      renderHome();
      expect(screen.getByText('TravelAIde')).toBeInTheDocument();
    });

    it('should render logout button in navbar', () => {
      renderHome();
      expect(screen.getByRole('button', { name: /logout/i })).toBeInTheDocument();
    });
  });
});

