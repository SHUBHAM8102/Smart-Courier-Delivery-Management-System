import { useEffect, useState } from 'react'
import api from '../../api/client'
import { formatDate } from '../../utils/formatters'

export default function AdminReportsPage() {
  const [reports, setReports] = useState([])

  useEffect(() => {
    api.get('/admin/reports').then(({ data }) => setReports(data)).catch(() => setReports([]))
  }, [])

  return (
    <section className="panel">
      <h2 className="font-display text-3xl text-ink dark:text-white">Reports</h2>
      <div className="mt-6 space-y-4">
        {reports.map((report) => (
          <div key={report.id} className="rounded-3xl border border-slate-200 p-5 dark:border-slate-800">
            <p className="font-semibold text-ink dark:text-white">{report.title}</p>
            <p className="mt-2 text-sm text-slate-500">{report.summary}</p>
            <p className="mt-2 text-xs uppercase tracking-[0.2em] text-slate-400">{formatDate(report.generatedAt)}</p>
          </div>
        ))}
      </div>
    </section>
  )
}
