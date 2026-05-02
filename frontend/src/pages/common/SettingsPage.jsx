import ThemeToggle from '../../components/ThemeToggle'

export default function SettingsPage() {
  return (
    <section className="panel">
      <p className="text-xs font-semibold uppercase tracking-[0.28em] text-teal">Settings</p>
      <h2 className="mt-4 font-display text-3xl text-ink dark:text-white">Workspace preferences</h2>
      <div className="mt-6 rounded-3xl border border-slate-200 p-5 dark:border-slate-800">
        <p className="font-semibold text-ink dark:text-white">Dark and light mode</p>
        <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">
          Toggle the interface theme. Your choice is saved locally for the next session.
        </p>
        <div className="mt-4">
          <ThemeToggle />
        </div>
      </div>
    </section>
  )
}
