import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import api from '../../api/client'
import StatusBadge from '../../components/StatusBadge'
import { currency, formatDate } from '../../utils/formatters'

export default function DeliveryDetailsPage() {
  const { id } = useParams()
  const [delivery, setDelivery] = useState(null)

  useEffect(() => {
    api.get(`/deliveries/${id}`).then(({ data }) => setDelivery(data)).catch(() => setDelivery(null))
  }, [id])

  if (!delivery) {
    return <section className="panel">Loading delivery details...</section>
  }

  return (
    <section className="panel space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.25em] text-teal">Delivery details</p>
          <h2 className="mt-3 font-display text-3xl text-ink dark:text-white">{delivery.trackingNumber}</h2>
        </div>
        <StatusBadge status={delivery.status} />
      </div>
      <div className="grid gap-6 md:grid-cols-2">
        <div className="rounded-3xl bg-slate-100 p-5 dark:bg-slate-800/80">
          <h3 className="font-semibold text-ink dark:text-white">Pickup address</h3>
          <p className="mt-2 text-sm">{delivery.pickupAddress.contactName}</p>
          <p className="text-sm">{delivery.pickupAddress.line1}, {delivery.pickupAddress.city}</p>
        </div>
        <div className="rounded-3xl bg-slate-100 p-5 dark:bg-slate-800/80">
          <h3 className="font-semibold text-ink dark:text-white">Drop address</h3>
          <p className="mt-2 text-sm">{delivery.dropAddress.contactName}</p>
          <p className="text-sm">{delivery.dropAddress.line1}, {delivery.dropAddress.city}</p>
        </div>
      </div>
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        <div className="rounded-3xl bg-slate-100 p-5 dark:bg-slate-800/80">
          <p className="text-xs uppercase tracking-[0.25em] text-slate-500">Current warehouse</p>
          <p className="mt-2 font-semibold">{delivery.currentWarehouse || 'Warehouse update pending'}</p>
        </div>
        <div className="rounded-3xl bg-slate-100 p-5 dark:bg-slate-800/80">
          <p className="text-xs uppercase tracking-[0.25em] text-slate-500">Service</p>
          <p className="mt-2 font-semibold">{delivery.serviceType}</p>
        </div>
        <div className="rounded-3xl bg-slate-100 p-5 dark:bg-slate-800/80">
          <p className="text-xs uppercase tracking-[0.25em] text-slate-500">Delivery price</p>
          <p className="mt-2 font-semibold">{currency(delivery.deliveryPrice)}</p>
        </div>
        <div className="rounded-3xl bg-slate-100 p-5 dark:bg-slate-800/80">
          <p className="text-xs uppercase tracking-[0.25em] text-slate-500">Declared value</p>
          <p className="mt-2 font-semibold">{currency(delivery.packageDetails.declaredValue)}</p>
        </div>
        <div className="rounded-3xl bg-slate-100 p-5 dark:bg-slate-800/80">
          <p className="text-xs uppercase tracking-[0.25em] text-slate-500">Booked at</p>
          <p className="mt-2 font-semibold">{formatDate(delivery.createdAt)}</p>
        </div>
      </div>
    </section>
  )
}
