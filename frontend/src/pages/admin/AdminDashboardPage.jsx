import { useEffect, useState } from 'react'
import api from '../../api/client'
import StatCard from '../../components/StatCard'
import StatusBadge from '../../components/StatusBadge'

export default function AdminDashboardPage() {
  const [dashboard, setDashboard] = useState(null)
  const [bookings, setBookings] = useState([])
  const [bookingsLoading, setBookingsLoading] = useState(true)
  const [bookingsError, setBookingsError] = useState('')

  useEffect(() => {
    api.get('/admin/dashboard').then(({ data }) => setDashboard(data)).catch(() => setDashboard(null))
    setBookingsLoading(true)
    api
      .get('/admin/bookings')
      .then(({ data }) => {
        console.log('Admin bookings response', data)
        setBookings(data)
        setBookingsError('')
      })
      .catch((error) => {
        console.error('Admin bookings API failed', error)
        setBookings([])
        setBookingsError(error.response?.data?.message || 'Could not load customer bookings.')
      })
      .finally(() => setBookingsLoading(false))
  }, [])

  return (
    <>
      <section className="panel">
        <p className="text-xs font-semibold uppercase tracking-[0.3em] text-teal">Admin control tower</p>
        <h2 className="mt-4 font-display text-4xl text-ink dark:text-white">Operational visibility across the network</h2>
      </section>
      <section className="grid gap-6 md:grid-cols-2 xl:grid-cols-5">
        <StatCard label="Total deliveries" value={dashboard?.totalDeliveries ?? 0} />
        <StatCard label="Delivered" value={dashboard?.deliveredCount ?? 0} />
        <StatCard label="Delayed" value={dashboard?.delayedCount ?? 0} />
        <StatCard label="Active users" value={dashboard?.activeUsers ?? 0} />
        <StatCard label="Hubs" value={dashboard?.hubs ?? 0} />
      </section>
      <section className="panel">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.3em] text-teal">Customer bookings</p>
            <h3 className="mt-3 font-display text-3xl text-ink dark:text-white">All courier bookings</h3>
          </div>
          <p className="rounded-full bg-slate-100 px-4 py-2 text-sm font-semibold text-slate-600 dark:bg-slate-800 dark:text-slate-300">
            {bookings.length} total
          </p>
        </div>

        {bookingsLoading ? (
          <p className="mt-6 rounded-3xl bg-slate-100 p-5 text-sm text-slate-500 dark:bg-slate-800/80">
            Loading customer bookings...
          </p>
        ) : null}

        {bookingsError ? (
          <p className="mt-6 rounded-3xl bg-rose-50 p-5 text-sm font-semibold text-rose-600 dark:bg-rose-950/40 dark:text-rose-200">
            {bookingsError}
          </p>
        ) : null}

        {!bookingsLoading && !bookingsError && !bookings.length ? (
          <p className="mt-6 rounded-3xl bg-slate-100 p-5 text-sm text-slate-500 dark:bg-slate-800/80">
            No customer courier bookings found yet.
          </p>
        ) : null}

        {!bookingsLoading && !bookingsError && bookings.length ? (
          <div className="mt-6 overflow-hidden rounded-3xl border border-slate-200 dark:border-slate-800">
            <div className="hidden grid-cols-[1.1fr_1.2fr_1.3fr_1.3fr_0.9fr_1fr] gap-4 bg-slate-100 px-5 py-4 text-xs font-semibold uppercase tracking-[0.18em] text-slate-500 dark:bg-slate-800/80 lg:grid">
              <span>Customer</span>
              <span>Tracking</span>
              <span>Pickup</span>
              <span>Delivery</span>
              <span>Status</span>
              <span>Booked at</span>
            </div>
            <div className="divide-y divide-slate-200 dark:divide-slate-800">
              {bookings.map((booking) => (
                <article
                  key={booking.bookingId}
                  className="grid gap-4 px-5 py-5 text-sm lg:grid-cols-[1.1fr_1.2fr_1.3fr_1.3fr_0.9fr_1fr]"
                >
                  <div>
                    <p className="font-semibold text-ink dark:text-white">{booking.customerName}</p>
                    <p className="text-slate-500">{booking.customerEmail}</p>
                  </div>
                  <div>
                    <p className="font-semibold text-ink dark:text-white">{booking.trackingNumber}</p>
                    <p className="text-xs text-slate-400">ID: {booking.bookingId}</p>
                  </div>
                  <p className="text-slate-600 dark:text-slate-300">{booking.pickupAddress}</p>
                  <p className="text-slate-600 dark:text-slate-300">{booking.deliveryAddress}</p>
                  <StatusBadge status={booking.status} />
                  <div>
                    <p className="font-semibold text-ink dark:text-white">{booking.bookingDateTime}</p>
                    <p className="text-xs text-slate-400">{booking.currentWarehouse || 'Warehouse pending'}</p>
                  </div>
                </article>
              ))}
            </div>
          </div>
        ) : null}
      </section>
    </>
  )
}
