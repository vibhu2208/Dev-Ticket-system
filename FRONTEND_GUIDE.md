# Frontend Integration Guide - Next.js

## Table of Contents
1. [Project Setup](#project-setup)
2. [Project Structure](#project-structure)
3. [Authentication Implementation](#authentication-implementation)
4. [API Integration](#api-integration)
5. [Component Structure](#component-structure)
6. [State Management](#state-management)
7. [Form Handling](#form-handling)
8. [File Upload](#file-upload)
9. [Error Handling](#error-handling)
10. [TypeScript Interfaces](#typescript-interfaces)
11. [Role-Based Access Control](#role-based-access-control)
12. [Dashboard Implementation](#dashboard-implementation)
13. [Search and Filtering](#search-and-filtering)
14. [Notifications](#notifications)
15. [Testing Guide](#testing-guide)
16. [Security Considerations](#security-considerations)

## Project Setup

1. **Create Next.js Project**
```bash
npx create-next-app@latest ticketing-frontend --typescript --tailwind --app
cd ticketing-frontend
```

2. **Install Required Dependencies**
```bash
npm install @tanstack/react-query axios formik yup @headlessui/react @heroicons/react jwt-decode
npm install @tailwindcss/forms @tailwindcss/typography --save-dev
```

3. **Environment Setup**
Create `.env.local`:
```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api
```

## Project Structure

```
src/
├── app/
│   ├── (auth)/
│   │   ├── login/
│   │   └── register/
│   ├── dashboard/
│   │   ├── admin/
│   │   ├── agent/
│   │   └── user/
│   └── tickets/
│       ├── [id]/
│       └── new/
├── components/
│   ├── auth/
│   ├── common/
│   ├── dashboard/
│   └── tickets/
├── lib/
│   ├── api/
│   ├── auth/
│   └── types/
└── styles/
```

## TypeScript Interfaces

```typescript
// src/lib/types/auth.ts
export interface User {
  id: number;
  username: string;
  email: string;
  fullName: string;
  role: 'USER' | 'SUPPORT_AGENT' | 'ADMIN';
  isActive: boolean;
}

export interface AuthResponse {
  token: string;
  type: string;
  expiresIn: number;
}

// src/lib/types/ticket.ts
export interface Ticket {
  id: number;
  subject: string;
  description: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';
  status: 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED';
  createdBy: User;
  assignedTo: User | null;
  createdAt: string;
  updatedAt: string;
  resolvedAt: string | null;
  closedAt: string | null;
  comments: Comment[];
  commentsCount: number;
  attachmentsCount: number;
}

export interface Comment {
  id: number;
  content: string;
  createdBy: User;
  createdAt: string;
  updatedAt: string;
}

export interface Attachment {
  id: number;
  fileName: string;
  fileType: string;
  fileSize: number;
  uploadedBy: User;
  uploadedAt: string;
}
```

## API Integration

```typescript
// src/lib/api/axios.ts
import axios from 'axios';

const api = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default api;

// src/lib/api/tickets.ts
import api from './axios';
import { Ticket } from '../types/ticket';

export const ticketApi = {
  create: (data: any) => api.post<Ticket>('/tickets', data),
  getAll: (params: any) => api.get<Ticket[]>('/tickets', { params }),
  getById: (id: number) => api.get<Ticket>(\`/tickets/\${id}\`),
  update: (id: number, data: any) => api.put<Ticket>(\`/tickets/\${id}\`, data),
  assign: (id: number, assigneeId: number) => 
    api.put(\`/tickets/\${id}/assign\`, { assigneeId }),
  updateStatus: (id: number, status: string) => 
    api.put(\`/tickets/\${id}/status\`, { status }),
};
```

## Authentication Implementation

```typescript
// src/lib/auth/AuthContext.tsx
import { createContext, useContext, useEffect, useState } from 'react';
import { User } from '../types/auth';
import jwtDecode from 'jwt-decode';

interface AuthContextType {
  user: User | null;
  login: (token: string) => void;
  logout: () => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(null);

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (token) {
      const decoded = jwtDecode<User>(token);
      setUser(decoded);
    }
  }, []);

  const login = (token: string) => {
    localStorage.setItem('token', token);
    const decoded = jwtDecode<User>(token);
    setUser(decoded);
  };

  const logout = () => {
    localStorage.removeItem('token');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
```

## Component Examples

### Login Form
```typescript
// src/components/auth/LoginForm.tsx
import { useForm } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import * as yup from 'yup';
import { useAuth } from '@/lib/auth/AuthContext';
import api from '@/lib/api/axios';

const schema = yup.object({
  username: yup.string().required(),
  password: yup.string().required(),
});

export default function LoginForm() {
  const { login } = useAuth();
  const { register, handleSubmit, formState: { errors } } = useForm({
    resolver: yupResolver(schema),
  });

  const onSubmit = async (data: any) => {
    try {
      const response = await api.post('/auth/login', data);
      login(response.data.token);
    } catch (error) {
      console.error(error);
    }
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)}>
      {/* Form fields */}
    </form>
  );
}
```

### Ticket List
```typescript
// src/components/tickets/TicketList.tsx
import { useQuery } from '@tanstack/react-query';
import { ticketApi } from '@/lib/api/tickets';

export default function TicketList() {
  const { data: tickets, isLoading } = useQuery({
    queryKey: ['tickets'],
    queryFn: () => ticketApi.getAll({}),
  });

  if (isLoading) return <div>Loading...</div>;

  return (
    <div className="space-y-4">
      {tickets?.map((ticket) => (
        <TicketCard key={ticket.id} ticket={ticket} />
      ))}
    </div>
  );
}
```

### File Upload Component
```typescript
// src/components/tickets/FileUpload.tsx
import { useState } from 'react';
import api from '@/lib/api/axios';

export default function FileUpload({ ticketId }: { ticketId: number }) {
  const [uploading, setUploading] = useState(false);

  const handleUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    if (!e.target.files?.length) return;

    const formData = new FormData();
    formData.append('file', e.target.files[0]);

    setUploading(true);
    try {
      await api.post(\`/tickets/\${ticketId}/attachments\`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });
    } catch (error) {
      console.error(error);
    } finally {
      setUploading(false);
    }
  };

  return (
    <div>
      <input
        type="file"
        onChange={handleUpload}
        disabled={uploading}
      />
    </div>
  );
}
```

## State Management

Example using React Query for server state:

```typescript
// src/lib/queries/tickets.ts
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { ticketApi } from '@/lib/api/tickets';

export function useTickets(params?: any) {
  return useQuery({
    queryKey: ['tickets', params],
    queryFn: () => ticketApi.getAll(params),
  });
}

export function useTicket(id: number) {
  return useQuery({
    queryKey: ['ticket', id],
    queryFn: () => ticketApi.getById(id),
  });
}

export function useCreateTicket() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ticketApi.create,
    onSuccess: () => {
      queryClient.invalidateQueries(['tickets']);
    },
  });
}
```

## Form Handling with Formik

```typescript
// src/components/tickets/CreateTicketForm.tsx
import { Formik, Form, Field } from 'formik';
import * as Yup from 'yup';
import { useCreateTicket } from '@/lib/queries/tickets';

const validationSchema = Yup.object({
  subject: Yup.string().required('Required'),
  description: Yup.string().required('Required'),
  priority: Yup.string().oneOf(['LOW', 'MEDIUM', 'HIGH', 'URGENT']).required(),
});

export default function CreateTicketForm() {
  const createTicket = useCreateTicket();

  return (
    <Formik
      initialValues={{
        subject: '',
        description: '',
        priority: 'MEDIUM',
      }}
      validationSchema={validationSchema}
      onSubmit={async (values, { setSubmitting }) => {
        try {
          await createTicket.mutateAsync(values);
        } finally {
          setSubmitting(false);
        }
      }}
    >
      {({ isSubmitting }) => (
        <Form>
          {/* Form fields */}
        </Form>
      )}
    </Formik>
  );
}
```

## Error Handling

```typescript
// src/lib/api/error.ts
export class ApiError extends Error {
  constructor(
    public status: number,
    public data: any
  ) {
    super(data.message);
  }
}

// Error boundary component
import { Component, ErrorInfo, ReactNode } from 'react';

interface Props {
  children?: ReactNode;
}

interface State {
  hasError: boolean;
}

export class ErrorBoundary extends Component<Props, State> {
  public state: State = {
    hasError: false
  };

  public static getDerivedStateFromError(_: Error): State {
    return { hasError: true };
  }

  public componentDidCatch(error: Error, errorInfo: ErrorInfo) {
    console.error('Uncaught error:', error, errorInfo);
  }

  public render() {
    if (this.state.hasError) {
      return <h1>Sorry.. there was an error</h1>;
    }

    return this.props.children;
  }
}
```

## Protected Routes

```typescript
// src/components/auth/ProtectedRoute.tsx
import { useAuth } from '@/lib/auth/AuthContext';
import { useRouter } from 'next/router';
import { useEffect } from 'react';

export default function ProtectedRoute({
  children,
  roles = [],
}: {
  children: React.ReactNode;
  roles?: string[];
}) {
  const { user } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (!user) {
      router.push('/login');
    } else if (roles.length && !roles.includes(user.role)) {
      router.push('/unauthorized');
    }
  }, [user, roles, router]);

  if (!user || (roles.length && !roles.includes(user.role))) {
    return null;
  }

  return <>{children}</>;
}
```

## Tailwind CSS Configuration

```javascript
// tailwind.config.js
module.exports = {
  content: [
    './src/**/*.{js,ts,jsx,tsx}',
  ],
  theme: {
    extend: {
      colors: {
        primary: { /* custom colors */ },
        secondary: { /* custom colors */ },
      },
    },
  },
  plugins: [
    require('@tailwindcss/forms'),
    require('@tailwindcss/typography'),
  ],
};
```

## Page Examples

```typescript
// src/app/tickets/page.tsx
'use client';

import { TicketList } from '@/components/tickets/TicketList';
import { ProtectedRoute } from '@/components/auth/ProtectedRoute';

export default function TicketsPage() {
  return (
    <ProtectedRoute>
      <div className="container mx-auto py-8">
        <h1 className="text-2xl font-bold mb-6">Tickets</h1>
        <TicketList />
      </div>
    </ProtectedRoute>
  );
}
```

## Deployment Considerations

1. Update environment variables for production
2. Configure CORS in backend to allow frontend domain
3. Set up proper error tracking (e.g., Sentry)
4. Implement proper loading states
5. Add proper meta tags for SEO
6. Set up proper caching strategies
7. Implement proper logging
8. Set up monitoring

## Role-Based Access Control

```typescript
// src/lib/auth/roles.ts
export const ROLES = {
  ADMIN: 'ADMIN',
  SUPPORT_AGENT: 'SUPPORT_AGENT',
  USER: 'USER',
} as const;

export const ROLE_PERMISSIONS = {
  [ROLES.ADMIN]: ['manage_users', 'manage_agents', 'view_dashboard', 'manage_tickets'],
  [ROLES.SUPPORT_AGENT]: ['view_assigned_tickets', 'update_ticket_status', 'comment'],
  [ROLES.USER]: ['create_ticket', 'view_own_tickets', 'comment'],
};

// src/components/auth/RoleGuard.tsx
export function RoleGuard({ 
  children, 
  requiredPermissions 
}: { 
  children: React.ReactNode;
  requiredPermissions: string[];
}) {
  const { user } = useAuth();
  const userPermissions = ROLE_PERMISSIONS[user?.role || ''] || [];
  
  if (!userPermissions.some(p => requiredPermissions.includes(p))) {
    return <div>Access Denied</div>;
  }

  return <>{children}</>;
}
```

## Dashboard Implementation

```typescript
// src/lib/api/dashboard.ts
export const dashboardApi = {
  getStats: () => api.get('/dashboard/stats'),
  getTicketTrends: (period: string) => 
    api.get(\`/dashboard/trends?period=\${period}\`),
};

// src/components/dashboard/StatCards.tsx
export function StatCards() {
  const { data: stats } = useQuery({
    queryKey: ['dashboard-stats'],
    queryFn: dashboardApi.getStats,
  });

  return (
    <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
      <StatCard
        title="Open Tickets"
        value={stats?.totalTickets.OPEN}
        trend={stats?.trends.OPEN}
      />
      {/* More stat cards */}
    </div>
  );
}

// src/components/dashboard/TicketPriorityChart.tsx
import { Chart } from 'chart.js';

export function TicketPriorityChart({ data }) {
  return (
    <div className="bg-white p-6 rounded-lg shadow">
      <h3 className="text-lg font-medium mb-4">Tickets by Priority</h3>
      <Chart
        type="doughnut"
        data={{
          labels: ['Low', 'Medium', 'High', 'Urgent'],
          datasets: [{
            data: [
              data.LOW,
              data.MEDIUM,
              data.HIGH,
              data.URGENT
            ],
            backgroundColor: ['#10B981', '#FBBF24', '#F59E0B', '#EF4444']
          }]
        }}
      />
    </div>
  );
}
```

## Search and Filtering

```typescript
// src/lib/api/search.ts
export const searchApi = {
  searchTickets: (query: string, filters: TicketFilters) =>
    api.get('/search/tickets', { params: { query, ...filters } }),
};

// src/components/search/SearchBar.tsx
export function SearchBar() {
  const [query, setQuery] = useState('');
  const debouncedQuery = useDebounce(query, 300);

  const { data: results } = useQuery({
    queryKey: ['search', debouncedQuery],
    queryFn: () => searchApi.searchTickets(debouncedQuery, {}),
    enabled: debouncedQuery.length > 2,
  });

  return (
    <div className="relative">
      <input
        type="text"
        value={query}
        onChange={(e) => setQuery(e.target.value)}
        placeholder="Search tickets..."
        className="w-full px-4 py-2 border rounded-lg"
      />
      {results && (
        <div className="absolute top-full w-full bg-white shadow-lg rounded-lg mt-1">
          {results.map(ticket => (
            <SearchResult key={ticket.id} ticket={ticket} />
          ))}
        </div>
      )}
    </div>
  );
}
```

## Notifications

```typescript
// src/lib/api/notifications.ts
export const notificationApi = {
  getAll: () => api.get('/notifications'),
  markAsRead: (id: number) => api.put(\`/notifications/\${id}/read\`),
};

// src/components/notifications/NotificationCenter.tsx
export function NotificationCenter() {
  const { data: notifications } = useQuery({
    queryKey: ['notifications'],
    queryFn: notificationApi.getAll,
    refetchInterval: 30000, // Refresh every 30 seconds
  });

  return (
    <div className="relative">
      <button className="relative">
        <BellIcon className="w-6 h-6" />
        {notifications?.unreadCount > 0 && (
          <span className="absolute -top-1 -right-1 bg-red-500 text-white rounded-full w-5 h-5 text-xs flex items-center justify-center">
            {notifications.unreadCount}
          </span>
        )}
      </button>
      {/* Notification dropdown */}
    </div>
  );
}
```

## Testing Guide

1. **Unit Testing Setup**
```bash
npm install --save-dev @testing-library/react @testing-library/jest-dom jest
```

2. **Component Testing Example**
```typescript
// src/components/tickets/TicketCard.test.tsx
import { render, screen } from '@testing-library/react';
import { TicketCard } from './TicketCard';

describe('TicketCard', () => {
  it('renders ticket information correctly', () => {
    const ticket = {
      id: 1,
      subject: 'Test Ticket',
      status: 'OPEN',
      priority: 'HIGH',
    };

    render(<TicketCard ticket={ticket} />);
    
    expect(screen.getByText('Test Ticket')).toBeInTheDocument();
    expect(screen.getByText('HIGH')).toHaveClass('text-red-500');
  });
});
```

3. **API Integration Testing**
```typescript
// src/lib/api/__tests__/tickets.test.ts
import { ticketApi } from '../tickets';
import { rest } from 'msw';
import { setupServer } from 'msw/node';

const server = setupServer(
  rest.get('/api/tickets', (req, res, ctx) => {
    return res(ctx.json([
      { id: 1, subject: 'Test Ticket' }
    ]));
  })
);

beforeAll(() => server.listen());
afterEach(() => server.resetHandlers());
afterAll(() => server.close());

test('fetches tickets successfully', async () => {
  const tickets = await ticketApi.getAll({});
  expect(tickets[0].subject).toBe('Test Ticket');
});
```

## Security Considerations

1. **JWT Token Management**
```typescript
// src/lib/auth/tokenManager.ts
export const tokenManager = {
  getToken: () => localStorage.getItem('token'),
  setToken: (token: string) => {
    localStorage.setItem('token', token);
    // Set token expiry
    const decoded = jwtDecode(token);
    localStorage.setItem('tokenExpiry', decoded.exp);
  },
  isTokenValid: () => {
    const expiry = localStorage.getItem('tokenExpiry');
    return expiry && Date.now() < Number(expiry) * 1000;
  },
  refreshToken: async () => {
    try {
      const response = await api.post('/auth/refresh');
      tokenManager.setToken(response.data.token);
    } catch (error) {
      tokenManager.clearToken();
    }
  },
  clearToken: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('tokenExpiry');
  }
};
```

2. **XSS Prevention**
```typescript
// src/lib/security/sanitize.ts
import DOMPurify from 'dompurify';

export const sanitize = {
  html: (dirty: string) => DOMPurify.sanitize(dirty),
  scriptUrl: (url: string) => {
    const sanitized = DOMPurify.sanitize(url);
    if (sanitized.startsWith('javascript:')) {
      return '#';
    }
    return sanitized;
  }
};
```

3. **API Request Validation**
```typescript
// src/lib/api/validation.ts
export const validateTicketPayload = (data: any) => {
  const requiredFields = ['subject', 'description', 'priority'];
  const errors = [];

  for (const field of requiredFields) {
    if (!data[field]) {
      errors.push(\`\${field} is required\`);
    }
  }

  if (data.priority && !['LOW', 'MEDIUM', 'HIGH', 'URGENT'].includes(data.priority)) {
    errors.push('Invalid priority value');
  }

  return errors;
};
```

## Environment-Specific Configuration

```typescript
// src/lib/config/index.ts
export const config = {
  api: {
    baseUrl: process.env.NEXT_PUBLIC_API_URL,
    timeout: 30000,
    retryAttempts: 3,
  },
  auth: {
    tokenKey: 'token',
    refreshThreshold: 5 * 60 * 1000, // 5 minutes
  },
  features: {
    enableNotifications: process.env.NEXT_PUBLIC_ENABLE_NOTIFICATIONS === 'true',
    enableFileUpload: process.env.NEXT_PUBLIC_ENABLE_FILE_UPLOAD === 'true',
  },
};
```
