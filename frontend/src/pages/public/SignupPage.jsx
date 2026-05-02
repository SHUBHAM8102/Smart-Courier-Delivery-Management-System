import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import useAuth from '../../hooks/useAuth'

export default function SignupPage() {
  const navigate = useNavigate()
  const { signup, loading } = useAuth()
  const [error, setError] = useState('')
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
  })

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    try {
      await signup(form)
      navigate('/customer/dashboard')
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to create account.')
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center px-4 py-8">
      <form className="panel w-full max-w-lg space-y-5" onSubmit={handleSubmit}>
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.28em] text-teal">Create account</p>
          <h1 className="mt-3 font-display text-3xl text-ink dark:text-white">Join SmartCourier</h1>
        </div>
        <input
          className="input"
          placeholder="Full name"
          value={form.fullName}
          onChange={(event) => setForm({ ...form, fullName: event.target.value })}
        />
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
          {loading ? 'Creating account...' : 'Sign up'}
        </button>
        <p className="text-sm text-slate-500">
          Already registered?{' '}
          <Link className="font-semibold text-teal" to="/auth/login">
            Login
          </Link>
        </p>
      </form>
    </div>
  )
}
