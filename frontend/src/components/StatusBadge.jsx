const toneMap = {
  BOOKED: 'bg-sky-100 text-sky-700 dark:bg-sky-950/60 dark:text-sky-300',
  PICKED_UP: 'bg-cyan-100 text-cyan-700 dark:bg-cyan-950/60 dark:text-cyan-300',
  IN_TRANSIT: 'bg-indigo-100 text-indigo-700 dark:bg-indigo-950/60 dark:text-indigo-300',
  OUT_FOR_DELIVERY: 'bg-amber-100 text-amber-700 dark:bg-amber-950/60 dark:text-amber-300',
  DELIVERED: 'bg-emerald-100 text-emerald-700 dark:bg-emerald-950/60 dark:text-emerald-300',
  DELAYED: 'bg-orange-100 text-orange-700 dark:bg-orange-950/60 dark:text-orange-300',
  FAILED: 'bg-rose-100 text-rose-700 dark:bg-rose-950/60 dark:text-rose-300',
  RETURNED: 'bg-violet-100 text-violet-700 dark:bg-violet-950/60 dark:text-violet-300',
  DRAFT: 'bg-slate-200 text-slate-700 dark:bg-slate-800 dark:text-slate-300',
}

export default function StatusBadge({ status }) {
  return (
    <span className={`rounded-full px-3 py-1 text-xs font-semibold ${toneMap[status] || toneMap.DRAFT}`}>
      {status?.replaceAll('_', ' ')}
    </span>
  )
}
