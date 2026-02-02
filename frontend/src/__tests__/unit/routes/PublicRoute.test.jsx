import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import { BrowserRouter, MemoryRouter } from 'react-router-dom';
import { PublicRoute } from '../../../routes/PublicRoute';
import * as AuthContext from '../../../context/AuthContext';

vi.mock('../../../loading/Loading', () => ({
  default: () => <div>Loading...</div>
}));

vi.mock('../../../context/AuthContext', () => ({
  useAuth: vi.fn()
}));


describe('PublicRoute Component - Unit Tests', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  describe('Unauthenticated User', () => {
    it('should render children when not authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      const { container } = render(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(container.textContent).toContain('Public Content');
    });

    it('should render multiple children when not authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <PublicRoute>
            <div>Login Form</div>
            <div>Register Link</div>
            <div>Footer</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Login Form')).toBeInTheDocument();
      expect(screen.getByText('Register Link')).toBeInTheDocument();
      expect(screen.getByText('Footer')).toBeInTheDocument();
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
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.queryByText('Loading...')).not.toBeInTheDocument();
      expect(screen.getByText('Public Content')).toBeInTheDocument();
    });
  });

  describe('Authenticated User', () => {
    it('should redirect to /home when authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: true,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      const { container } = render(
        <MemoryRouter initialEntries={['/login']}>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </MemoryRouter>
      );

      expect(container.textContent).not.toContain('Public Content');
    });

    it('should not render children when authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: true,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.queryByText('Public Content')).not.toBeInTheDocument();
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
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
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
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Loading...')).toBeInTheDocument();
      expect(screen.queryByText('Public Content')).not.toBeInTheDocument();
    });

    it('should show loading component when loading is true even if not authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: true,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Loading...')).toBeInTheDocument();
      expect(screen.queryByText('Public Content')).not.toBeInTheDocument();
    });

    it('should prioritize loading state over authentication state', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: true,
        loading: true,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Loading...')).toBeInTheDocument();
    });
  });

  describe('Edge Cases', () => {
    it('should handle null children gracefully when not authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      const { container } = render(
        <BrowserRouter>
          <PublicRoute>
            {null}
          </PublicRoute>
        </BrowserRouter>
      );

      expect(container).toBeInTheDocument();
    });

    it('should handle complex nested children when not authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <PublicRoute>
            <div>
              <h1>Welcome</h1>
              <form>
                <input type="email" placeholder="Email" />
                <input type="password" placeholder="Password" />
                <button type="submit">Login</button>
              </form>
              <footer>
                <p>Don't have an account?</p>
              </footer>
            </div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Welcome')).toBeInTheDocument();
      expect(screen.getByPlaceholderText('Email')).toBeInTheDocument();
      expect(screen.getByPlaceholderText('Password')).toBeInTheDocument();
      expect(screen.getByText('Login')).toBeInTheDocument();
      expect(screen.getByText("Don't have an account?")).toBeInTheDocument();
    });

    it('should handle fragment children when not authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <PublicRoute>
            <>
              <div>Fragment Child 1</div>
              <div>Fragment Child 2</div>
            </>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Fragment Child 1')).toBeInTheDocument();
      expect(screen.getByText('Fragment Child 2')).toBeInTheDocument();
    });

    it('should not render any public content when authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: true,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      render(
        <BrowserRouter>
          <PublicRoute>
            <div>Login Form</div>
            <div>Registration Form</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.queryByText('Login Form')).not.toBeInTheDocument();
      expect(screen.queryByText('Registration Form')).not.toBeInTheDocument();
    });

    it('should handle undefined children when not authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      const { container } = render(
        <BrowserRouter>
          <PublicRoute>
            {undefined}
          </PublicRoute>
        </BrowserRouter>
      );

      expect(container).toBeInTheDocument();
    });

    it('should handle empty string children when not authenticated', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      const { container } = render(
        <BrowserRouter>
          <PublicRoute>
            {''}
          </PublicRoute>
        </BrowserRouter>
      );

      expect(container).toBeInTheDocument();
    });
  });

  describe('Authentication State Transitions', () => {
    it('should handle transition from loading to unauthenticated', () => {
      const { rerender } = render(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: true,
        login: vi.fn(),
        logout: vi.fn(),
      });

      rerender(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Loading...')).toBeInTheDocument();

      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      rerender(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.queryByText('Loading...')).not.toBeInTheDocument();
      expect(screen.getByText('Public Content')).toBeInTheDocument();
    });

    it('should handle transition from loading to authenticated', () => {
      const { rerender } = render(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: true,
        login: vi.fn(),
        logout: vi.fn(),
      });

      rerender(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Loading...')).toBeInTheDocument();

      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: true,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      rerender(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.queryByText('Loading...')).not.toBeInTheDocument();
      expect(screen.queryByText('Public Content')).not.toBeInTheDocument();
    });
  });

  describe('User Context Property', () => {
    it('should work correctly with user property present in context', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
        user: null,
      });

      render(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.getByText('Public Content')).toBeInTheDocument();
    });

    it('should redirect when authenticated with user data', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: true,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
        user: { id: 1, email: 'test@example.com' },
      });

      render(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(screen.queryByText('Public Content')).not.toBeInTheDocument();
    });
  });

  describe('Multiple Rerenders', () => {
    it('should handle multiple rerenders without errors', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      const { rerender } = render(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      for (let i = 0; i < 5; i++) {
        rerender(
          <BrowserRouter>
            <PublicRoute>
              <div>Public Content</div>
            </PublicRoute>
          </BrowserRouter>
        );
      }

      expect(screen.getByText('Public Content')).toBeInTheDocument();
    });
  });

  describe('Component Stability', () => {
    it('should not call login/logout functions during render', () => {
      const mockLogin = vi.fn();
      const mockLogout = vi.fn();

      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: mockLogin,
        logout: mockLogout,
      });

      render(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(mockLogin).not.toHaveBeenCalled();
      expect(mockLogout).not.toHaveBeenCalled();
    });

    it('should render consistently with same props', () => {
      AuthContext.useAuth.mockReturnValue({
        isAuthenticated: false,
        loading: false,
        login: vi.fn(),
        logout: vi.fn(),
      });

      const { container: container1 } = render(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      const { container: container2 } = render(
        <BrowserRouter>
          <PublicRoute>
            <div>Public Content</div>
          </PublicRoute>
        </BrowserRouter>
      );

      expect(container1.textContent).toBe(container2.textContent);
    });
  });
});

