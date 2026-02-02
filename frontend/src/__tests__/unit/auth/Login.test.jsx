import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import {render, screen, fireEvent, waitFor, act} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { BrowserRouter } from 'react-router-dom';
import Login from '../../../auth/Login';
import { AuthProvider } from '../../../context/AuthContext';

const mockNavigate = vi.fn();

vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual('react-router-dom');
  return {
    ...actual,
    useNavigate: () => mockNavigate,
  };
});

describe('Login Component - Unit Tests', () => {
  const renderLogin = () => {
    let renderResult;
    act(() => {
      renderResult = render(
          <AuthProvider>
            <BrowserRouter>
              <Login />
            </BrowserRouter>
          </AuthProvider>
      );
    });
    return renderResult;
  };

  beforeEach(() => {
    vi.clearAllMocks();
    global.fetch = vi.fn(() =>
      Promise.resolve({
        ok: false,
        status: 401
      })
    );
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  describe('Rendering', () => {
    it('should render login form with email and password inputs', () => {
      renderLogin();

      const inputs = document.querySelectorAll('input');
      const emailField = Array.from(inputs).find(input => input.type === 'email');
      const passwordField = Array.from(inputs).find(input => input.type === 'password');

      expect(emailField).toBeInTheDocument();
      expect(passwordField).toBeInTheDocument();
      expect(screen.getByText('Email')).toBeInTheDocument();
      expect(screen.getByText('Password')).toBeInTheDocument();
    });

    it('should render submit button', () => {
      renderLogin();

      const submitButton = screen.getByRole('button', { name: /log in/i });
      expect(submitButton).toBeInTheDocument();
    });

    it('should render login title', () => {
      renderLogin();

      expect(screen.getByRole('heading', { name: /login/i })).toBeInTheDocument();
    });

    it('should render register link', () => {
      renderLogin();

      expect(screen.getByText(/don't have an account\?/i)).toBeInTheDocument();
      expect(screen.getByText(/register/i)).toBeInTheDocument();
    });

    it('should render authentication graphic', () => {
      renderLogin();

      const img = screen.getByAltText(/authentication/i);
      expect(img).toBeInTheDocument();
    });
  });

  describe('Input Handling', () => {
    it('should update email input value when user types', async () => {
      const user = userEvent.setup();
      renderLogin();

      const emailInput = screen.getByRole('textbox', { name: '' });
      await user.type(emailInput, 'test@example.com');

      expect(emailInput).toHaveValue('test@example.com');
    });

    it('should update password input value when user types', async () => {
      const user = userEvent.setup();
      renderLogin();

      const passwordInput = document.querySelector('input[type="password"]');
      await user.type(passwordInput, 'password123');

      expect(passwordInput).toHaveValue('password123');
    });

    it('should clear error message when user types in email field', async () => {
      const user = userEvent.setup();
      global.fetch = vi.fn(() =>
          Promise.resolve({
            ok: false,
            status: 401,
            json: () => Promise.resolve({ message: 'Invalid email or password' })
          })
      );

      renderLogin();

      const emailInput = screen.getByRole('textbox', { name: '' });
      const passwordInput = document.querySelector('input[type="password"]');
      const submitButton = screen.getByRole('button', { name: /log in/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'wrongpassword');
      await user.click(submitButton);

      await waitFor(() => {
        expect(screen.getByText(/unable to login: invalid email or password/i)).toBeInTheDocument();
      });

      await user.type(emailInput, 'a');

      await waitFor(() => {
        expect(screen.queryByText(/unable to login/i)).not.toBeInTheDocument();
      });
    });

    it('should clear error message when user types in password field', async () => {
      const user = userEvent.setup();
      global.fetch = vi.fn(() =>
          Promise.resolve({
            ok: false,
            status: 401,
            json: () => Promise.resolve({ message: 'Invalid email or password' })
          })
      );

      renderLogin();

      const emailInput = screen.getByRole('textbox', { name: '' });
      const passwordInput = document.querySelector('input[type="password"]');
      const submitButton = screen.getByRole('button', { name: /log in/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'wrongpassword');
      await user.click(submitButton);

      await waitFor(() => {
        expect(screen.getByText(/unable to login: invalid email or password/i)).toBeInTheDocument();
      });

      await user.type(passwordInput, 'a');

      await waitFor(() => {
        expect(screen.queryByText(/unable to login/i)).not.toBeInTheDocument();
      });
    });
  });

  describe('Form Submission', () => {
    it('should call API with correct credentials on form submit', async () => {
      const user = userEvent.setup();
      global.fetch.mockResolvedValueOnce({
        ok: true,
      });

      renderLogin();

      const emailInput = screen.getByRole('textbox', { name: '' });
      const passwordInput = document.querySelector('input[type="password"]');
      const submitButton = screen.getByRole('button', { name: /log in/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'password123');
      await user.click(submitButton);

      await waitFor(() => {
        expect(global.fetch).toHaveBeenCalledWith(
            expect.stringContaining('/api/auth/login'),
            expect.objectContaining({
              method: 'POST',
              credentials: 'include',
              headers: {
                'Content-Type': 'application/json',
              },
              body: JSON.stringify({
                email: 'test@example.com',
                password: 'password123'
              }),
            })
        );
      });
    });

    it('should prevent default form submission', async () => {
      global.fetch.mockResolvedValueOnce({
        ok: true,
      });

      renderLogin();

      const form = screen.getByRole('button', { name: /log in/i }).closest('form');
      const submitEvent = new Event('submit', { bubbles: true, cancelable: true });
      const preventDefaultSpy = vi.spyOn(submitEvent, 'preventDefault');

      fireEvent(form, submitEvent);

      expect(preventDefaultSpy).toHaveBeenCalled();
    });
  });

  describe('Success Scenarios', () => {
    it('should navigate to home page on successful login', async () => {
      const user = userEvent.setup();

      renderLogin();

      global.fetch.mockResolvedValueOnce({
        ok: true,
      });
      global.fetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve({ email: 'test@example.com' })
      });

      const emailInput = screen.getByRole('textbox', { name: '' });
      const passwordInput = document.querySelector('input[type="password"]');
      const submitButton = screen.getByRole('button', { name: /log in/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'password123');
      await user.click(submitButton);

      await waitFor(() => {
        expect(mockNavigate).toHaveBeenCalledWith('/home');
      });

      expect(screen.queryByText(/unable to login/i)).not.toBeInTheDocument();
    });
  });

  describe('Error Handling', () => {
    it('should display error message for 401 unauthorized', async () => {
      const user = userEvent.setup();
      global.fetch = vi.fn(() =>
          Promise.resolve({
            ok: false,
            status: 401,
            json: () => Promise.resolve({ message: 'Invalid email or password' })
          })
      );

      renderLogin();

      const emailInput = screen.getByRole('textbox', { name: '' });
      const passwordInput = document.querySelector('input[type="password"]');
      const submitButton = screen.getByRole('button', { name: /log in/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'wrongpassword');
      await user.click(submitButton);

      await waitFor(() => {
        expect(screen.getByText(/unable to login: invalid email or password/i)).toBeInTheDocument();
      });
    });

    it('should display error message for other server errors', async () => {
      const user = userEvent.setup();
      global.fetch = vi.fn(() =>
          Promise.resolve({
            ok: false,
            status: 500,
            json: async () => ({ errorMessage: 'some other error occured' })
          })
      );

      renderLogin();

      const emailInput = screen.getByRole('textbox', { name: '' });
      const passwordInput = document.querySelector('input[type="password"]');
      const submitButton = screen.getByRole('button', { name: /log in/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'password123');
      await user.click(submitButton);

      await waitFor(() => {
        expect(screen.getByText(/unable to login: some other error occured/i)).toBeInTheDocument();
      });
    });

    it('should not navigate on login failure', async () => {
      const user = userEvent.setup();
      global.fetch.mockResolvedValueOnce({
        ok: false,
        status: 401,
      });

      renderLogin();

      const emailInput = screen.getByRole('textbox', { name: '' });
      const passwordInput = document.querySelector('input[type="password"]');
      const submitButton = screen.getByRole('button', { name: /log in/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'wrongpassword');
      await user.click(submitButton);

      await waitFor(() => {
        expect(screen.getByText(/unable to login/i)).toBeInTheDocument();
      });

      expect(mockNavigate).not.toHaveBeenCalled();
    });
  });

  describe('Navigation', () => {
    it('should navigate to register page when register link is clicked', async () => {
      const user = userEvent.setup();
      renderLogin();

      const registerLink = screen.getByText(/register/i);
      await user.click(registerLink);

      expect(mockNavigate).toHaveBeenCalledWith('/register');
    });
  });

  describe('Input Types', () => {
    it('should have email input with type email', () => {
      renderLogin();

      const emailInput = screen.getByRole('textbox', { name: '' });
      expect(emailInput).toHaveAttribute('type', 'email');
    });

    it('should have password input with type password', () => {
      renderLogin();

      const passwordInput = document.querySelector('input[type="password"]');
      expect(passwordInput).toHaveAttribute('type', 'password');
    });
  });
});

