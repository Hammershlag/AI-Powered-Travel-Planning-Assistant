import '@testing-library/jest-dom';
import { cleanup } from '@testing-library/react';
import { afterEach, vi } from 'vitest';

afterEach(() => {
  cleanup();
});

vi.stubEnv('VITE_AUTH_BASE_URL', 'http://localhost:8080');
vi.stubEnv('VITE_BACKEND_BASE_URL', 'http://localhost:8081');

Element.prototype.scrollIntoView = vi.fn();
