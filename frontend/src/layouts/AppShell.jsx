import { NavLink, Outlet } from 'react-router-dom'
import ThemeToggle from '../components/ThemeToggle'
import useAuth from '../hooks/useAuth'

const customerLinks = [
  ['Dashboard', '/customer/dashboard'],
  ['Create Delivery', '/customer/create-delivery'],
  ['My Deliveries', '/customer/deliveries'],
  ['Upload Docs', '/customer/upload-documents'],
  ['Settings', '/settings'],
]

const adminLinks = [
  ['Dashboard', '/admin/dashboard'],
  ['Deliveries', '/admin/deliveries'],
  ['Reports', '/admin/reports'],
  ['Users', '/admin/users'],
  ['Hubs', '/admin/hubs'],
  ['Settings', '/settings'],
]

export default function AppShell() {
  const { user, logout } = useAuth()
  const links = user?.role === 'ADMIN' ? adminLinks : customerLinks

  return (
    <div className="min-h-screen">
      <div className="mx-auto grid min-h-screen max-w-7xl gap-6 px-4 py-4 lg:grid-cols-[280px_1fr]">
        <aside className="panel flex flex-col justify-between">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.3em] text-teal">SmartCourier</p>
            <h1 className="mt-4 font-display text-3xl text-ink dark:text-white">Dispatch with clarity</h1>
            <p className="mt-3 text-sm text-slate-500 dark:text-slate-400">
              Manage courier workflows, parcel visibility, and exception handling from one place.
            </p>

            <nav className="mt-8 space-y-2">
              {links.map(([label, path]) => (
                <NavLink
                  key={path}
                  to={path}
                  className={({ isActive }) =>
                    `block rounded-2xl px-4 py-3 text-sm font-semibold transition ${
                      isActive
                        ? 'bg-ink text-white'
                        : 'text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800'
                    }`
                  }
                >
                  {label}
                </NavLink>
              ))}
            </nav>
          </div>

          <div className="rounded-3xl bg-slate-100 p-4 dark:bg-slate-800/80">
            <p className="text-sm font-semibold text-ink dark:text-white">{user?.fullName}</p>
            <p className="text-xs uppercase tracking-[0.2em] text-slate-500">{user?.role}</p>
            <div className="mt-4 flex flex-wrap gap-3">
              <ThemeToggle />
              <button type="button" className="btn-secondary" onClick={logout}>
                Logout
              </button>
            </div>
          </div>
        </aside>

        <main className="space-y-6 py-2">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
