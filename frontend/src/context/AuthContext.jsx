import { createContext, useContext, useMemo, useState } from 'react'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [token, setToken] = useState(localStorage.getItem('token'))
  const [role, setRole] = useState(localStorage.getItem('role'))
  const [email, setEmail] = useState(localStorage.getItem('email'))
  const [userId, setUserId] = useState(localStorage.getItem('userId'))

  const login = (payload) => {
    localStorage.setItem('token', payload.token)
    localStorage.setItem('role', payload.role)
    localStorage.setItem('email', payload.email)
    localStorage.setItem('userId', payload.userId)
    setToken(payload.token)
    setRole(payload.role)
    setEmail(payload.email)
    setUserId(String(payload.userId))
  }

  const logout = () => {
    localStorage.clear()
    setToken(null)
    setRole(null)
    setEmail(null)
    setUserId(null)
  }

  const value = useMemo(
    () => ({ token, role, email, userId, login, logout }),
    [token, role, email, userId],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  return useContext(AuthContext)
}
