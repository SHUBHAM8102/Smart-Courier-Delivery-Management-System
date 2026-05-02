import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../../api/client'
import StatCard from '../../components/StatCard'
import StatusBadge from '../../components/StatusBadge'

export default function CustomerDashboard() {
  const [deliveries, setDeliveries] = useState([])

  useEffect(() => {
    api.get('/deliveries/my').then(({ data }) => setDeliveries(data)).catch(() => setDeliveries([]))
  }, [])

  const latest = deliveries[0]

  return (
    <>
      <section className="panel">
        <p className="text-xs font-semibold uppercase tracking-[0.3em] text-teal">Customer dashboard</p>
        <h2 className="mt-4 font-display text-4xl text-ink dark:text-white">Your shipment cockpit</h2>
        <p className="mt-3 max-w-2xl text-slate-500 dark:text-slate-400">
          Keep bookings moving, hand over supporting documents quickly, and watch every parcel status from origin to proof of delivery.
        </p>
        <div className="mt-6 flex flex-wrap gap-4">
          <Link className="btn-primary" to="/customer/create-delivery">
            Create delivery
          </Link>
          <Link className="btn-secondary" to="/customer/upload-documents">
            Upload documents
          </Link>
        </div>
      </section>

      <section className="grid gap-6 md:grid-cols-3">
        <StatCard label="My deliveries" value={deliveries.length} helper="All deliveries linked to your account" />
        <StatCard
          label="Active parcels"
          value={deliveries.filter((item) => !['DELIVERED', 'FAILED', 'RETURNED'].includes(item.status)).length}
          helper="Still moving across the network"
        />
        <StatCard
          label="Latest tracking"
          value={latest?.trackingNumber || 'None yet'}
          helper={latest ? `Current status: ${latest.status.replaceAll('_', ' ')}` : 'Create your first delivery to begin'}
        />
      </section>

      <section className="panel">
        <div className="flex items-center justify-between">
          <h3 className="font-display text-2xl text-ink dark:text-white">Recent bookings</h3>
          <Link className="text-sm font-semibold text-teal" to="/customer/deliveries">
            View all
          </Link>
        </div>
        <div className="mt-6 space-y-4">
          {deliveries.slice(0, 4).map((delivery) => (
            <div key={delivery.id} className="rounded-3xl border border-slate-200 p-4 dark:border-slate-800">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <p className="font-semibold text-ink dark:text-white">{delivery.trackingNumber}</p>
                  <p className="text-sm text-slate-500">{delivery.dropAddress.contactName} · {delivery.dropAddress.city}</p>
                </div>
                <StatusBadge status={delivery.status} />
              </div>
            </div>
          ))}
          {!deliveries.length ? <p className="text-sm text-slate-500">No deliveries yet. Start by creating one.</p> : null}
        </div>
      </section>
    </>
  )
}
