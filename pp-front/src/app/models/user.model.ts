export interface User {
  id: number;
  name: string;
  email: string;
  role: 'CUSTOMER' | 'OFFICER' | 'ADMIN';
  address?: string;
  contact?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  address: string;
  contact: string;
}