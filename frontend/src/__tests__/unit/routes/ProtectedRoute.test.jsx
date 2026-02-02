import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import { BrowserRouter, MemoryRouter } from 'react-router-dom';
import { ProtectedRoute } from '../../../routes/ProtectedRoute';
import * as AuthContext from '../../../context/AuthContext';

vi.mock('../../../loading/Loading', () => ({
  default: () => <div>Loading...</div>
}));

vi.mock('../../../context/AuthContext', () => ({
  useAuth: vi.fn()
}));


describe('ProtectedRoute Component - Unit Tests', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  describe('Authenticated User', () => {
    it('should render children when authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: true,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      const { container } = render(
        <BrowserRouter>
          <ProtectedRoute>
            <div>Protected Content</div>
          </ProtectedRoute>
        </BrowserRouter>
      );

      expect(container.textContent).toContain('Protected Content');
    });

    it('should render multiple children when authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: true,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <ProtectedRoute>
            <div>First Child</div>
            <div>Second Child</div>
            <div>Third Child</div>
          </ProtectedRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('First Child')).toBeInTheDocument();
      expect(screen.getByText('Second Child')).toBeInTheDocument();
      expect(screen.getByText('Third Child')).toBeInTheDocument();
    });

    it('should not show loading when authenticated and not loading', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: true,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <ProtectedRoute>
            <div>Protected Content</div>
          </ProtectedRoute>
        </BrowserRouter>
      );

      expect(screen.queryByText('Loading...')).not.toBeInTheDocument();
      expect(screen.getByText('Protected Content')).toBeInTheDocument();
    });
  });

  describe('Unauthenticated User', () => {
    it('should redirect to /login when not authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      const { container } = render(
        <MemoryRouter initialEntries={['/protected']}>
          <ProtectedRoute>
            <div>Protected Content</div>
          </ProtectedRoute>
        </MemoryRouter>
      );

      expect(container.textContent).not.toContain('Protected Content');
    });

    it('should not render children when not authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <ProtectedRoute>
            <div>Protected Content</div>
          </ProtectedRoute>
        </BrowserRouter>
      );

      expect(screen.queryByText('Protected Content')).not.toBeInTheDocument();
    });

    it('should not show loading when not authenticated and not loading', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <ProtectedRoute>
            <div>Protected Content</div>
          </ProtectedRoute>
        </BrowserRouter>
      );

      expect(screen.queryByText('Loading...')).not.toBeInTheDocument();
    });
  });

  describe('Loading State', () => {
    it('should show loading component when loading is true', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: true,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <ProtectedRoute>
            <div>Protected Content</div>
          </ProtectedRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Loading...')).toBeInTheDocument();
      expect(screen.queryByText('Protected Content')).not.toBeInTheDocument();
    });

    it('should show loading component when loading is true even if authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: true,
        loading: true,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <ProtectedRoute>
            <div>Protected Content</div>
          </ProtectedRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Loading...')).toBeInTheDocument();
      expect(screen.queryByText('Protected Content')).not.toBeInTheDocument();
    });

    it('should prioritize loading state over authentication state', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: true,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <ProtectedRoute>
            <div>Protected Content</div>
          </ProtectedRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Loading...')).toBeInTheDocument();
    });
  });

  describe('Edge Cases', () => {
    it('should handle null children gracefully when authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: true,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      const { container } = render(
        <BrowserRouter>
          <ProtectedRoute>
            {null}
          </ProtectedRoute>
        </BrowserRouter>
      );

      expect(container).toBeInTheDocument();
    });

    it('should handle complex nested children when authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: true,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <ProtectedRoute>
            <div>
              <h1>Dashboard</h1>
              <nav>
                <a href="/home">Home</a>
                <a href="/profile">Profile</a>
              </nav>
              <main>
                <p>Content goes here</p>
              </main>
            </div>
          </ProtectedRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Dashboard')).toBeInTheDocument();
      expect(screen.getByText('Home')).toBeInTheDocument();
      expect(screen.getByText('Profile')).toBeInTheDocument();
      expect(screen.getByText('Content goes here')).toBeInTheDocument();
    });

    it('should handle fragment children when authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: true,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <ProtectedRoute>
            <>
              <div>Fragment Child 1</div>
              <div>Fragment Child 2</div>
            </>
          </ProtectedRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Fragment Child 1')).toBeInTheDocument();
      expect(screen.getByText('Fragment Child 2')).toBeInTheDocument();
    });
  });
});

