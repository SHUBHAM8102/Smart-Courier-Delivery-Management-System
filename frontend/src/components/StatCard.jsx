export default function StatCard({ label, value, helper }) {
  return (
    <div className="panel">
      <p className="text-xs font-semibold uppercase tracking-[0.24em] text-slate-500">{label}</p>
      <p className="mt-4 font-display text-4xl text-ink dark:text-white">{value}</p>
      {helper ? <p className="mt-3 text-sm text-slate-500 dark:text-slate-400">{helper}</p> : null}
    </div>
  )
}
