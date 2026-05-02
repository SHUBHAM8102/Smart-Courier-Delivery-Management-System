import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import useAuth from '../../hooks/useAuth'

export default function LoginPage() {
  const navigate = useNavigate()
  const { login, loading } = useAuth()
  const [error, setError] = useState('')
  const [form, setForm] = useState({ email: '', password: '' })

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    try {
      const data = await login(form)
      navigate(data.user.role === 'ADMIN' ? '/admin/dashboard' : '/customer/dashboard')
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to sign in.')
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center px-4 py-8">
      <form className="panel w-full max-w-md space-y-5" onSubmit={handleSubmit}>
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.28em] text-teal">Welcome back</p>
          <h1 className="mt-3 font-display text-3xl text-ink dark:text-white">Log in to SmartCourier</h1>
        </div>
        <input
          className="input"
          placeholder="Email"
          type="email"
          value={form.email}
          onChange={(event) => setForm({ ...form, email: event.target.value })}
        />
        <input
          className="input"
          placeholder="Password"
          type="password"
          value={form.password}
          onChange={(event) => setForm({ ...form, password: event.target.value })}
        />
        {error ? <p className="text-sm text-rose-500">{error}</p> : null}
        <button className="btn-primary w-full" disabled={loading} type="submit">
          {loading ? 'Signing in...' : 'Login'}
        </button>
        
        <p className="text-sm text-slate-500">
          Need an account?{' '}
          <Link className="font-semibold text-teal" to="/auth/signup">
            Create one
          </Link>
        </p>
      </form>
    </div>
  )
}
