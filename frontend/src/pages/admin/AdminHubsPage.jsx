import { useEffect, useState } from 'react'
import api from '../../api/client'

const initialHub = {
  name: '',
  city: '',
  state: '',
  managerName: '',
}

export default function AdminHubsPage() {
  const [hubs, setHubs] = useState([])
  const [form, setForm] = useState(initialHub)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const loadHubs = () => {
    api.get('/admin/hubs').then(({ data }) => setHubs(data)).catch(() => setHubs([]))
  }

  useEffect(() => {
    loadHubs()
  }, [])

  const updateField = (field, value) => {
    setForm((current) => ({ ...current, [field]: value }))
    setError('')
  }

  const createHub = async (event) => {
    event.preventDefault()
    const payload = Object.fromEntries(Object.entries(form).map(([key, value]) => [key, value.trim()]))
    if (Object.values(payload).some((value) => !value)) {
      setError('Please fill all hub registration fields.')
      return
    }

    try {
      const { data } = await api.post('/admin/hubs', payload)
      setMessage(`${data.name} registered successfully. Customers can now book ${data.state} orders.`)
      setForm(initialHub)
      loadHubs()
    } catch (err) {
      setError(err.response?.data?.message || 'Could not register hub.')
    }
  }

  const updateHubStatus = async (hub) => {
    try {
      const { data } = await api.put(`/admin/hubs/${hub.id}/status`, { active: !hub.active })
      setMessage(`${data.name} is now ${data.active ? 'active' : 'inactive'}.`)
      loadHubs()
    } catch (err) {
      setError(err.response?.data?.message || 'Could not update hub status.')
    }
  }

  return (
    <section className="space-y-6">
      <form className="panel space-y-5" onSubmit={createHub}>
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.25em] text-teal">New hub</p>
            <h2 className="mt-3 font-display text-3xl text-ink dark:text-white">Register a serviceable state hub</h2>
            <p className="mt-2 text-sm text-slate-500">Orders are accepted only when both states have active hubs.</p>
          </div>
          <button type="submit" className="btn-primary">Add new hub</button>
        </div>

        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
          {[
            ['name', 'Hub name'],
            ['city', 'City'],
            ['state', 'State'],
            ['managerName', 'Manager name'],
          ].map(([field, label]) => (
            <label key={field} className="space-y-2">
              <span className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">{label} *</span>
              <input
                className="input"
                placeholder={label}
                required
                value={form[field]}
                onChange={(event) => updateField(field, event.target.value)}
              />
            </label>
          ))}
        </div>
        {message ? <p className="rounded-2xl bg-emerald-50 px-4 py-3 text-sm text-emerald-700 dark:bg-emerald-950/40 dark:text-emerald-200">{message}</p> : null}
        {error ? <p className="rounded-2xl bg-rose-50 px-4 py-3 text-sm text-rose-600 dark:bg-rose-950/40 dark:text-rose-200">{error}</p> : null}
      </form>

      <section className="panel">
        <h2 className="font-display text-3xl text-ink dark:text-white">Hub management</h2>
        <div className="mt-6 grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {hubs.map((hub) => (
            <div key={hub.id} className="rounded-3xl border border-slate-200 p-5 dark:border-slate-800">
              <div className="flex items-start justify-between gap-3">
                <div>
                  <p className="font-semibold text-ink dark:text-white">{hub.name}</p>
                  <p className="mt-2 text-sm text-slate-500">{hub.city}, {hub.state}</p>
                </div>
                <span className={`rounded-full px-3 py-1 text-xs font-semibold ${hub.active ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-100 text-slate-600'}`}>
                  {hub.active ? 'Active' : 'Inactive'}
                </span>
              </div>
              <p className="mt-3 text-xs uppercase tracking-[0.2em] text-teal">Manager - {hub.managerName}</p>
              <button type="button" className="btn-secondary mt-4" onClick={() => updateHubStatus(hub)}>
                {hub.active ? 'Deactivate hub' : 'Activate hub'}
              </button>
            </div>
          ))}
        </div>
      </section>
    </section>
  )
}
