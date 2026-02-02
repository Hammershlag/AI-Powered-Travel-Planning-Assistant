import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import userEvent from '@testing-library/user-event';
import Registration from '../../../auth/Registration';

const mockNavigate = vi.fn();
vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual('react-router-dom');
  return {
    ...actual,
    useNavigate: () => mockNavigate,
  };
});

describe('Registration Component - Unit Tests', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    global.fetch = vi.fn();
  });

  const renderRegistration = () => {
    return render(
      <BrowserRouter>
        <Registration />
      </BrowserRouter>
    );
  };

  describe('Rendering', () => {
    it('should render registration form with required fields', () => {
      renderRegistration();

      expect(screen.getByRole('button', { name: /register/i })).toBeInTheDocument();

      const emailInput = document.querySelector('input[name="email"]');
      const passwordInput = document.querySelector('input[type="password"]');
      const firstNameInput = document.querySelector('input[name="firstName"]');
      const birthDateInput = document.querySelector('input[type="date"]');
      const countrySelect = document.querySelector('select[name="country"]');
      const languageSelect = document.querySelector('select[name="language"]');

      expect(emailInput).toBeInTheDocument();
      expect(passwordInput).toBeInTheDocument();
      expect(firstNameInput).toBeInTheDocument();
      expect(birthDateInput).toBeInTheDocument();
      expect(countrySelect).toBeInTheDocument();
      expect(languageSelect).toBeInTheDocument();
    });

    it('should render registration title', () => {
      renderRegistration();
      expect(screen.getByText(/create account/i)).toBeInTheDocument();
    });

    it('should render login link', () => {
      renderRegistration();
      expect(screen.getByText(/already have an account/i)).toBeInTheDocument();
      expect(screen.getByText(/log in/i)).toBeInTheDocument();
    });

    it('should render authentication graphic', () => {
      renderRegistration();
      const img = screen.getByAltText(/create account/i);
      expect(img).toBeInTheDocument();
    });
  });

  describe('Form Input', () => {
    it('should update email input value when user types', async () => {
      const user = userEvent.setup();
      renderRegistration();

      const emailInput = document.querySelector('input[name="email"]');
      await user.type(emailInput, 'test@example.com');

      expect(emailInput).toHaveValue('test@example.com');
    });

    it('should update password input value when user types', async () => {
      const user = userEvent.setup();
      renderRegistration();

      const passwordInput = document.querySelector('input[name="password"]');
      await user.type(passwordInput, 'password123');

      expect(passwordInput).toHaveValue('password123');
    });

    it('should update first name input value when user types', async () => {
      const user = userEvent.setup();
      renderRegistration();

      const firstNameInput = document.querySelector('input[name="firstName"]');
      await user.type(firstNameInput, 'John');

      expect(firstNameInput).toHaveValue('John');
    });

    it('should update birthdate input value when user types', async () => {
      const user = userEvent.setup();
      renderRegistration();

      const birthDateInput = document.querySelector('input[name="birthDate"]');
      await user.type(birthDateInput, '1990-01-15');

      expect(birthDateInput).toHaveValue('1990-01-15');
    });

    it('should update country select value when user selects', async () => {
      const user = userEvent.setup();
      renderRegistration();

      const countrySelect = document.querySelector('select[name="country"]');
      await user.selectOptions(countrySelect, 'United States');

      expect(countrySelect).toHaveValue('United States');
    });

    it('should update language select value when user selects', async () => {
      const user = userEvent.setup();
      renderRegistration();

      const languageSelect = document.querySelector('select[name="language"]');
      await user.selectOptions(languageSelect, 'English');

      expect(languageSelect).toHaveValue('English');
    });

    it('should have password input with type password', () => {
      renderRegistration();
      const passwordInput = document.querySelector('input[name="password"]');
      expect(passwordInput).toHaveAttribute('type', 'password');
    });

    it('should have birthdate input with type date', () => {
      renderRegistration();
      const birthDateInput = document.querySelector('input[name="birthDate"]');
      expect(birthDateInput).toHaveAttribute('type', 'date');
    });
  });

  describe('Form Submission', () => {
    it('should call API with correct data on form submit', async () => {
      const user = userEvent.setup();
      global.fetch.mockResolvedValueOnce({
        ok: true,
      });

      renderRegistration();

      const emailInput = document.querySelector('input[name="email"]');
      const passwordInput = document.querySelector('input[name="password"]');
      const firstNameInput = document.querySelector('input[name="firstName"]');
      const birthDateInput = document.querySelector('input[name="birthDate"]');
      const countrySelect = document.querySelector('select[name="country"]');
      const languageSelect = document.querySelector('select[name="language"]');
      const submitButton = screen.getByRole('button', { name: /register/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'password123');
      await user.type(firstNameInput, 'John');
      await user.type(birthDateInput, '1990-01-15');
      await user.selectOptions(countrySelect, 'United States');
      await user.selectOptions(languageSelect, 'English');
      await user.click(submitButton);

      expect(global.fetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/auth/register'),
        expect.objectContaining({
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            email: 'test@example.com',
            password: 'password123',
            firstName: 'John',
            birthDate: '1990-01-15',
            country: 'United States',
            language: 'English',
          }),
        })
      );
    });

    it('should prevent default form submission', async () => {
      const user = userEvent.setup();
      global.fetch.mockResolvedValueOnce({
        ok: true,
      });

      renderRegistration();

      const form = screen.getByRole('button', { name: /register/i }).closest('form');
      const preventDefaultSpy = vi.fn();

      form.addEventListener('submit', preventDefaultSpy);

      const submitButton = screen.getByRole('button', { name: /register/i });
      await user.click(submitButton);

      expect(preventDefaultSpy).toHaveBeenCalled();
    });
  });

  describe('Success Scenarios', () => {
    it('should navigate to registration success page on successful registration', async () => {
      const user = userEvent.setup();
      global.fetch.mockResolvedValueOnce({
        ok: true,
      });

      renderRegistration();

      const emailInput = document.querySelector('input[name="email"]');
      const passwordInput = document.querySelector('input[name="password"]');
      const firstNameInput = document.querySelector('input[name="firstName"]');
      const birthDateInput = document.querySelector('input[name="birthDate"]');
      const submitButton = screen.getByRole('button', { name: /register/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'password123');
      await user.type(firstNameInput, 'John');
      await user.type(birthDateInput, '1990-01-15');
      await user.click(submitButton);

      await waitFor(() => {
        expect(mockNavigate).toHaveBeenCalledWith('/registration-success');
      });
    });

    it('should not display error message on successful registration', async () => {
      const user = userEvent.setup();
      global.fetch.mockResolvedValueOnce({
        ok: true,
      });

      renderRegistration();

      const emailInput = document.querySelector('input[name="email"]');
      const passwordInput = document.querySelector('input[name="password"]');
      const firstNameInput = document.querySelector('input[name="firstName"]');
      const birthDateInput = document.querySelector('input[name="birthDate"]');
      const submitButton = screen.getByRole('button', { name: /register/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'password123');
      await user.type(firstNameInput, 'John');
      await user.type(birthDateInput, '1990-01-15');
      await user.click(submitButton);

      await waitFor(() => {
        expect(mockNavigate).toHaveBeenCalled();
      });

      expect(screen.queryByText(/registration failed/i)).not.toBeInTheDocument();
    });
  });

  describe('Error Handling', () => {
    it('should display error message for 401 unauthorized', async () => {
      const user = userEvent.setup();
      global.fetch = vi.fn(() =>
        Promise.resolve({
          ok: false,
          status: 401,
        })
      );

      renderRegistration();

      const emailInput = document.querySelector('input[name="email"]');
      const passwordInput = document.querySelector('input[name="password"]');
      const firstNameInput = document.querySelector('input[name="firstName"]');
      const submitButton = screen.getByRole('button', { name: /register/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'weakpass');
      await user.type(firstNameInput, 'John');
      await user.click(submitButton);

      await waitFor(() => {
        expect(screen.getByText(/registration failed: please ensure all details are correct/i)).toBeInTheDocument();
      });
    });

    it('should display error message for other server errors', async () => {
      const user = userEvent.setup();
      global.fetch = vi.fn(() =>
        Promise.resolve({
          ok: false,
          status: 500,
          json: async () => ({ errorMessage: 'Database connection failed' }),
        })
      );

      renderRegistration();

      const emailInput = document.querySelector('input[name="email"]');
      const passwordInput = document.querySelector('input[name="password"]');
      const firstNameInput = document.querySelector('input[name="firstName"]');
      const submitButton = screen.getByRole('button', { name: /register/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'password123');
      await user.type(firstNameInput, 'John');
      await user.click(submitButton);

      await waitFor(() => {
        expect(screen.getByText(/registration failed: database connection failed/i)).toBeInTheDocument();
      });
    });

    it('should display error message for network errors', async () => {
      const user = userEvent.setup();
      global.fetch = vi.fn(() =>
        Promise.reject(new Error('Network error'))
      );

      renderRegistration();

      const emailInput = document.querySelector('input[name="email"]');
      const passwordInput = document.querySelector('input[name="password"]');
      const firstNameInput = document.querySelector('input[name="firstName"]');
      const submitButton = screen.getByRole('button', { name: /register/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'password123');
      await user.type(firstNameInput, 'John');
      await user.click(submitButton);

      await waitFor(() => {
        expect(screen.getByText(/unable to register: network error/i)).toBeInTheDocument();
      });
    });

    it('should not navigate on registration failure', async () => {
      const user = userEvent.setup();
      global.fetch = vi.fn(() =>
        Promise.resolve({
          ok: false,
          status: 401,
        })
      );

      renderRegistration();

      const emailInput = document.querySelector('input[name="email"]');
      const passwordInput = document.querySelector('input[name="password"]');
      const submitButton = screen.getByRole('button', { name: /register/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'password123');
      await user.click(submitButton);

      await waitFor(() => {
        expect(screen.getByText(/registration failed/i)).toBeInTheDocument();
      });

      expect(mockNavigate).not.toHaveBeenCalled();
    });

    it('should clear error message when user types in email field', async () => {
      const user = userEvent.setup();
      global.fetch = vi.fn(() =>
        Promise.resolve({
          ok: false,
          status: 401,
        })
      );

      renderRegistration();

      const emailInput = document.querySelector('input[name="email"]');
      const passwordInput = document.querySelector('input[name="password"]');
      const submitButton = screen.getByRole('button', { name: /register/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'password123');
      await user.click(submitButton);

      await waitFor(() => {
        expect(screen.getByText(/registration failed/i)).toBeInTheDocument();
      });

      await user.type(emailInput, 'a');

      await waitFor(() => {
        expect(screen.queryByText(/registration failed/i)).not.toBeInTheDocument();
      });
    });

    it('should clear error message when user types in password field', async () => {
      const user = userEvent.setup();
      global.fetch = vi.fn(() =>
        Promise.resolve({
          ok: false,
          status: 401,
        })
      );

      renderRegistration();

      const emailInput = document.querySelector('input[name="email"]');
      const passwordInput = document.querySelector('input[name="password"]');
      const submitButton = screen.getByRole('button', { name: /register/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'password123');
      await user.click(submitButton);

      await waitFor(() => {
        expect(screen.getByText(/registration failed/i)).toBeInTheDocument();
      });

      await user.type(passwordInput, 'a');

      await waitFor(() => {
        expect(screen.queryByText(/registration failed/i)).not.toBeInTheDocument();
      });
    });

    it('should clear error message when user types in any form field', async () => {
      const user = userEvent.setup();
      global.fetch = vi.fn(() =>
        Promise.resolve({
          ok: false,
          status: 401,
        })
      );

      renderRegistration();

      const emailInput = document.querySelector('input[name="email"]');
      const passwordInput = document.querySelector('input[name="password"]');
      const firstNameInput = document.querySelector('input[name="firstName"]');
      const submitButton = screen.getByRole('button', { name: /register/i });

      await user.type(emailInput, 'test@example.com');
      await user.type(passwordInput, 'password123');
      await user.click(submitButton);

      await waitFor(() => {
        expect(screen.getByText(/registration failed/i)).toBeInTheDocument();
      });

      await user.type(firstNameInput, 'J');

      await waitFor(() => {
        expect(screen.queryByText(/registration failed/i)).not.toBeInTheDocument();
      });
    });
  });

  describe('Navigation', () => {
    it('should navigate to login page when login link is clicked', async () => {
      const user = userEvent.setup();
      renderRegistration();

      const loginLink = screen.getByText(/log in/i);
      await user.click(loginLink);

      expect(mockNavigate).toHaveBeenCalledWith('/login');
    });
  });

  describe('Dropdowns', () => {
    it('should render country dropdown with options', () => {
      renderRegistration();
      const countrySelect = document.querySelector('select[name="country"]');

      expect(countrySelect).toBeInTheDocument();
      expect(screen.getByText(/select country/i)).toBeInTheDocument();
    });

    it('should render language dropdown with options', () => {
      renderRegistration();
      const languageSelect = document.querySelector('select[name="language"]');

      expect(languageSelect).toBeInTheDocument();
      expect(screen.getByText(/select language/i)).toBeInTheDocument();
    });

    it('should have default empty values for dropdowns', () => {
      renderRegistration();

      const countrySelect = document.querySelector('select[name="country"]');
      const languageSelect = document.querySelector('select[name="language"]');

      expect(countrySelect).toHaveValue('');
      expect(languageSelect).toHaveValue('');
    });
  });
});

