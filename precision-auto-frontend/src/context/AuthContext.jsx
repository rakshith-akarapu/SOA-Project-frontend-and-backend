import { createContext, useEffect, useMemo, useState } from "react";
import { authStorage, login, tokenUser } from "../api/api";

export const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => tokenUser(authStorage.getToken()));

  useEffect(() => {
    const clearSession = () => setUser(null);
    window.addEventListener("precisionauto:unauthorized", clearSession);
    return () => window.removeEventListener("precisionauto:unauthorized", clearSession);
  }, []);

  const value = useMemo(() => ({
    user,
    async signIn(credentials) {
      const result = await login(credentials);
      const token = typeof result === "string" ? result : result?.token;
      const nextUser = tokenUser(token);
      if (!nextUser) {
        throw new Error("The sign-in response did not contain a valid token.");
      }
      authStorage.setToken(token);
      setUser(nextUser);
    },
    signOut() {
      authStorage.clear();
      setUser(null);
    },
  }), [user]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
