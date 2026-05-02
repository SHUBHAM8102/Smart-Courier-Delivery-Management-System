import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../../api/client'
import StatusBadge from '../../components/StatusBadge'
import { currency, dateKey, dateValue, formatDate, formatShortDate } from '../../utils/formatters'

const routeStates = (delivery) =>
  [delivery.pickupAddress?.state, delivery.dropAddress?.state]
    .filter(Boolean)
    .map((state) => state.trim())

const searchableText = (delivery) =>
  [
    delivery.trackingNumber,
    delivery.status,
    delivery.pickupAddress?.city,
    delivery.pickupAddress?.state,
    delivery.dropAddress?.city,
    delivery.dropAddress?.state,
    delivery.dropAddress?.phoneNumber,
  ]
    .filter(Boolean)
    .join(' ')
    .toLowerCase()

export default function MyDeliveriesPage() {
  const [deliveries, setDeliveries] = useState([])
  const [searchTerm, setSearchTerm] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [stateFilter, setStateFilter] = useState('ALL')
  const [dateFilter, setDateFilter] = useState('ALL')
  const [sortDirection, setSortDirection] = useState('DESC')

  useEffect(() => {
    api.get('/deliveries/my').then(({ data }) => setDeliveries(data)).catch(() => setDeliveries([]))
  }, [])

  const statusOptions = useMemo(
    () => Array.from(new Set(deliveries.map((delivery) => delivery.status))).sort(),
    [deliveries],
  )

  const stateOptions = useMemo(
    () => Array.from(new Set(deliveries.flatMap(routeStates))).sort((a, b) => a.localeCompare(b)),
    [deliveries],
  )

  const dateOptions = useMemo(
    () =>
      Array.from(new Set(deliveries.map((delivery) => dateKey(delivery.createdAt)).filter(Boolean)))
        .sort((a, b) => dateValue(b) - dateValue(a)),
    [deliveries],
  )

  const visibleDeliveries = useMemo(() => {
    const normalizedSearch = searchTerm.trim().toLowerCase()
    return deliveries
      .filter((delivery) => !normalizedSearch || searchableText(delivery).includes(normalizedSearch))
      .filter((delivery) => statusFilter === 'ALL' || delivery.status === statusFilter)
      .filter((delivery) => stateFilter === 'ALL' || routeStates(delivery).includes(stateFilter))
      .filter((delivery) => dateFilter === 'ALL' || dateKey(delivery.createdAt) === dateFilter)
      .sort((first, second) => {
        const diff = dateValue(first.createdAt) - dateValue(second.createdAt)
        return sortDirection === 'ASC' ? diff : -diff
      })
  }, [dateFilter, deliveries, searchTerm, sortDirection, stateFilter, statusFilter])

  return (
    <section className="panel">
      <h2 className="font-display text-3xl text-ink dark:text-white">My deliveries</h2>
      <div className="mt-6 rounded-3xl bg-slate-100 p-4 dark:bg-slate-800/80">
        <label className="mb-4 block space-y-2">
          <span className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">Search</span>
          <input
            className="input"
            placeholder="Search by tracking number, city, state, phone, or status"
            value={searchTerm}
            onChange={(event) => setSearchTerm(event.target.value)}
          />
        </label>
        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
          <label className="space-y-2">
            <span className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">Status</span>
            <select className="input" value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)}>
              <option value="ALL">All statuses</option>
              {statusOptions.map((status) => (
                <option key={status} value={status}>{status.replaceAll('_', ' ')}</option>
              ))}
            </select>
          </label>
          <label className="space-y-2">
            <span className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">State</span>
            <select className="input" value={stateFilter} onChange={(event) => setStateFilter(event.target.value)}>
              <option value="ALL">All states</option>
              {stateOptions.map((state) => (
                <option key={state} value={state}>{state}</option>
              ))}
            </select>
          </label>
          <label className="space-y-2">
            <span className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">Booking date</span>
            <select className="input" value={dateFilter} onChange={(event) => setDateFilter(event.target.value)}>
              <option value="ALL">All dates</option>
              {dateOptions.map((date) => (
                <option key={date} value={date}>{formatShortDate(date)}</option>
              ))}
            </select>
          </label>
          <label className="space-y-2">
            <span className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">Sort</span>
            <select className="input" value={sortDirection} onChange={(event) => setSortDirection(event.target.value)}>
              <option value="DESC">Newest first</option>
              <option value="ASC">Oldest first</option>
            </select>
          </label>
        </div>
        <p className="mt-3 text-sm text-slate-500">
          Showing {visibleDeliveries.length} of {deliveries.length} deliveries.
        </p>
      </div>
      <div className="mt-6 overflow-x-auto">
        <table className="min-w-full text-left text-sm">
          <thead className="text-slate-500">
            <tr>
              <th className="pb-3">Tracking</th>
              <th className="pb-3">Destination</th>
              <th className="pb-3">Price</th>
              <th className="pb-3">Booked</th>
              <th className="pb-3">Status</th>
              <th className="pb-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            {visibleDeliveries.map((delivery) => (
              <tr key={delivery.id} className="border-t border-slate-200 dark:border-slate-800">
                <td className="py-4 font-semibold text-ink dark:text-white">{delivery.trackingNumber}</td>
                <td>{delivery.dropAddress.city}, {delivery.dropAddress.state}</td>
                <td>{currency(delivery.deliveryPrice)}</td>
                <td>{formatDate(delivery.createdAt)}</td>
                <td><StatusBadge status={delivery.status} /></td>
                <td className="space-x-3">
                  <Link className="text-teal" to={`/customer/deliveries/${delivery.id}`}>Details</Link>
                  <Link className="text-teal" to={`/customer/track/${delivery.trackingNumber}`}>Track</Link>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {deliveries.length && !visibleDeliveries.length ? (
          <p className="mt-4 text-sm text-slate-500">No deliveries match these filters.</p>
        ) : null}
      </div>
    </section>
  )
}
