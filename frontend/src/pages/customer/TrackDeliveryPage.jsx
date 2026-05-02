import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import api from '../../api/client'
import StatusBadge from '../../components/StatusBadge'
import { formatDate } from '../../utils/formatters'

export default function TrackDeliveryPage() {
  const { id } = useParams()
  const [tracking, setTracking] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    const loadTracking = () => {
      api
        .get(`/tracking/${id}`)
        .then(({ data }) => {
          if (active) {
            setTracking(data)
            setError('')
          }
        })
        .catch((err) => {
          if (active) {
            setError(err.response?.data?.message || 'Tracking lookup failed')
          }
        })
    }

    loadTracking()
    const timer = window.setInterval(loadTracking, 15000)
    return () => {
      active = false
      window.clearInterval(timer)
    }
  }, [id])

  if (error) {
    return <section className="panel text-rose-500">{error}</section>
  }

  if (!tracking) {
    return <section className="panel">Loading tracking timeline...</section>
  }

  return (
    <section className="space-y-6">
      <div className="panel">
        <p className="text-xs font-semibold uppercase tracking-[0.25em] text-teal">Live tracking</p>
        <div className="mt-4 flex flex-wrap items-center justify-between gap-4">
          <h2 className="font-display text-3xl text-ink dark:text-white">{tracking.trackingNumber}</h2>
          <StatusBadge status={tracking.currentStatus} />
        </div>
        <div className="mt-5 rounded-3xl bg-slate-100 p-5 dark:bg-slate-800/80">
          <p className="text-xs uppercase tracking-[0.25em] text-slate-500">Current warehouse</p>
          <p className="mt-2 font-semibold text-ink dark:text-white">{tracking.currentWarehouse || 'Warehouse update pending'}</p>
        </div>
      </div>
      <div className="panel space-y-4">
        {tracking.events.map((event) => (
          <div key={event.id} className="rounded-3xl border border-slate-200 p-5 dark:border-slate-800">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <p className="font-semibold text-ink dark:text-white">{event.description}</p>
              <StatusBadge status={event.status} />
            </div>
            <p className="mt-2 text-sm text-slate-500">{event.location}</p>
            <p className="mt-1 text-xs uppercase tracking-[0.2em] text-slate-400">{formatDate(event.eventTime)}</p>
          </div>
        ))}
      </div>
    </section>
  )
}
