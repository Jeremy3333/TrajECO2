import { create } from "zustand";
import Cookies from "js-cookie";
import { jwtDecode } from "jwt-decode";

interface UserState {
  token: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  username: string | null;
  login: (token: string, username: string) => void;
  logout: () => void;
  syncFromCookie: () => void;
}

export const useUserStore = create<UserState>((set) => ({
  token: null,
  isAuthenticated: false,
  isLoading: true,
  username: null,
  login: (token: string, username: string) => {
    Cookies.set("token", token, { expires: 7 });
    set({ token, isAuthenticated: true, username, isLoading: false });
  },
  logout: () => {
    Cookies.remove("token");
    set({ token: null, isAuthenticated: false, username: null, isLoading: false });
  },
  syncFromCookie: () => {
    set({ isLoading: true });
    const token = Cookies.get("token");
    console.log("syncFromCookie token", token);
    let username = null;
    if (token) {
      try {
        const decoded = jwtDecode<{ name: string; [key: string]: any }>(token);
        username = decoded.name || null;
      } catch (error) {
        console.error("Failed to decode token:", error);
      }
    }
    set({ username });
    if (token) {
      set({ token, isAuthenticated: true, isLoading: false });
    } else {
      set({ token: null, isAuthenticated: false, isLoading: false });
    }
  },
}));
