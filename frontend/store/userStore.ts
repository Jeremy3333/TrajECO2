import { create } from 'zustand';
import Cookies from 'js-cookie';

interface UserState {
  token: string | null;
  isAuthenticated: boolean;
  login: (token: string) => void;
  logout: () => void;
  syncFromCookie: () => void;
}

export const useUserStore = create<UserState>((set) => ({
  token: null,
  isAuthenticated: false,
  login: (token: string) => {
    Cookies.set('token', token, { expires: 7 });
    set({ token, isAuthenticated: true });
  },
  logout: () => {
    Cookies.remove('token');
    set({ token: null, isAuthenticated: false });
  },
  syncFromCookie: () => {
    const token = Cookies.get('token');
    if (token) {
      set({ token, isAuthenticated: true });
    } else {
      set({ token: null, isAuthenticated: false });
    }
  },
}));