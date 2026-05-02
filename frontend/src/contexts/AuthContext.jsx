import { createContext, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api/client'

export const AuthContext = createContext(null)

const STORAGE_KEY = 'smartcourier-auth'

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => {
    const saved = localStorage.getItem(STORAGE_KEY)
    return saved ? JSON.parse(saved) : { token: '', user: null }
  })
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  useEffect(() => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(auth))
  }, [auth])

  const login = async (values) => {
    setLoading(true)
    try {
      const { data } = await api.post('/auth/login', values)
      setAuth({ token: data.accessToken, user: data.user })
      return data
    } finally {
      setLoading(false)
    }
  }

  const signup = async (values) => {
    setLoading(true)
    try {
      const { data } = await api.post('/auth/signup', values)
      setAuth({ token: data.accessToken, user: data.user })
      return data
    } finally {
      setLoading(false)
    }
  }

  const logout = () => {
    setAuth({ token: '', user: null })
    navigate('/auth/login')
  }

  const value = {
    auth,
    user: auth.user,
    token: auth.token,
    isAuthenticated: Boolean(auth.token),
    loading,
    login,
    signup,
    logout,
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
