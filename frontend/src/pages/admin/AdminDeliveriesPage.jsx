import { useEffect, useMemo, useState } from 'react'
import api from '../../api/client'
import StatusBadge from '../../components/StatusBadge'
import { dateKey, dateValue, formatDate, formatShortDate } from '../../utils/formatters'

const statusActions = ['PICKED_UP', 'IN_TRANSIT', 'OUT_FOR_DELIVERY', 'DELAYED', 'FAILED', 'RETURNED', 'DELIVERED']

const labelForStatus = (status) => status.replaceAll('_', ' ')

const routeStates = (delivery) =>
  [delivery.pickupAddress?.state, delivery.dropAddress?.state]
    .filter(Boolean)
    .map((state) => state.trim())

const deliveryDateValue = (delivery, sortBy) => dateValue(delivery[sortBy] || delivery.createdAt)

const searchText = (delivery) =>
  [
    delivery.id,
    delivery.trackingNumber,
    delivery.pickupAddress?.phoneNumber,
    delivery.dropAddress?.phoneNumber,
    delivery.pickupAddress?.contactName,
    delivery.dropAddress?.contactName,
  ]
    .filter(Boolean)
    .join(' ')
    .toLowerCase()

export default function AdminDeliveriesPage() {
  const [deliveries, setDeliveries] = useState([])
  const [hubStates, setHubStates] = useState([])
  const [message, setMessage] = useState('')
  const [warehouseDrafts, setWarehouseDrafts] = useState({})
  const [uploadedDocuments, setUploadedDocuments] = useState({})
  const [documentMessages, setDocumentMessages] = useState({})
  const [stateFilter, setStateFilter] = useState('ALL')
  const [dateFilter, setDateFilter] = useState('ALL')
  const [searchTerm, setSearchTerm] = useState('')
  const [sortBy, setSortBy] = useState('createdAt')
  const [sortDirection, setSortDirection] = useState('DESC')
  const [users, setUsers] = useState([])
  const [selectedDelivery, setSelectedDelivery] = useState(null)
  const [selectedTracking, setSelectedTracking] = useState(null)
  const [detailError, setDetailError] = useState('')

  const loadDeliveries = () => {
    api
      .get('/admin/deliveries')
      .then(({ data }) => {
        setDeliveries(data)
        setWarehouseDrafts((current) => {
          const next = { ...current }
          data.forEach((delivery) => {
            if (next[delivery.id] === undefined) {
              next[delivery.id] = delivery.currentWarehouse || delivery.originWarehouse || ''
            }
          })
          return next
        })
      })
      .catch(() => setDeliveries([]))
  }

  const loadHubCoverage = () => {
    api
      .get('/admin/hubs/coverage')
      .then(({ data }) => setHubStates(data.states || []))
      .catch(() => setHubStates([]))
  }

  const loadUsers = () => {
    api.get('/admin/users').then(({ data }) => setUsers(data)).catch(() => setUsers([]))
  }

  const refreshMonitoring = () => {
    loadHubCoverage()
    loadDeliveries()
    loadUsers()
  }

  useEffect(() => {
    refreshMonitoring()
  }, [])

  const stateOptions = useMemo(
    () => Array.from(new Set([...hubStates, ...deliveries.flatMap(routeStates)])).sort((a, b) => a.localeCompare(b)),
    [deliveries, hubStates],
  )

  const dateOptions = useMemo(
    () =>
      Array.from(new Set(deliveries.map((delivery) => dateKey(delivery.createdAt)).filter(Boolean)))
        .sort((a, b) => dateValue(b) - dateValue(a)),
    [deliveries],
  )

  const stateSummary = useMemo(
    () =>
      stateOptions.map((state) => ({
        state,
        count: deliveries.filter((delivery) => routeStates(delivery).includes(state)).length,
      })),
    [deliveries, stateOptions],
  )

  const usersById = useMemo(() => Object.fromEntries(users.map((user) => [user.id, user])), [users])

  const visibleDeliveries = useMemo(() => {
    const normalizedSearch = searchTerm.trim().toLowerCase()
    return deliveries
      .filter((delivery) => !normalizedSearch || searchText(delivery).includes(normalizedSearch))
      .filter((delivery) => stateFilter === 'ALL' || routeStates(delivery).includes(stateFilter))
      .filter((delivery) => dateFilter === 'ALL' || dateKey(delivery.createdAt) === dateFilter)
      .sort((first, second) => {
        const diff = deliveryDateValue(first, sortBy) - deliveryDateValue(second, sortBy)
        return sortDirection === 'ASC' ? diff : -diff
      })
  }, [dateFilter, deliveries, searchTerm, sortBy, sortDirection, stateFilter])

  const resolveDelivery = async (delivery, status) => {
    const currentWarehouse = warehouseDrafts[delivery.id] || delivery.currentWarehouse || delivery.originWarehouse || ''
    await api.put(`/admin/deliveries/${delivery.id}/resolve`, {
      status,
      currentWarehouse,
      note: status === 'RETURNED'
        ? 'Returned to the original pickup hub'
        : `Updated by admin to ${labelForStatus(status)}`,
    })
    setMessage(`Delivery ${delivery.trackingNumber} updated to ${labelForStatus(status)}.`)
    refreshMonitoring()
  }

  const updateWarehouseDraft = (id, value) => {
    setWarehouseDrafts((current) => ({ ...current, [id]: value }))
  }

  const viewDocuments = async (delivery) => {
    try {
      const { data } = await api.get(`/tracking/${delivery.id}/documents`)
      setUploadedDocuments((current) => ({ ...current, [delivery.id]: data }))
      setDocumentMessages((current) => ({
        ...current,
        [delivery.id]: data.length ? '' : 'No documents uploaded yet.',
      }))
    } catch (err) {
      setUploadedDocuments((current) => {
        const next = { ...current }
        delete next[delivery.id]
        return next
      })
      setDocumentMessages((current) => ({
        ...current,
        [delivery.id]: err.response?.data?.message || 'Could not load uploaded documents.',
      }))
    }
  }

  const openDeliveryDetails = async (delivery) => {
    setSelectedDelivery(delivery)
    setSelectedTracking(null)
    setDetailError('')
    try {
      const { data } = await api.get(`/tracking/${delivery.trackingNumber}`)
      setSelectedTracking(data)
    } catch (err) {
      setDetailError(err.response?.data?.message || 'Could not load tracking details.')
    }
  }

  return (
    <section className="panel">
      <div className="flex items-center justify-between">
        <h2 className="font-display text-3xl text-ink dark:text-white">Delivery monitoring</h2>
        <div className="flex flex-wrap items-center gap-3">
          {message ? <p className="text-sm text-teal">{message}</p> : null}
          <button type="button" className="btn-secondary" onClick={refreshMonitoring}>
            Refresh states
          </button>
        </div>
      </div>

      <div className="mt-6 rounded-3xl bg-slate-100 p-4 dark:bg-slate-800/80">
        <label className="mb-4 block space-y-2">
          <span className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">Search delivery</span>
          <input
            className="input"
            placeholder="Search by tracking number, delivery id, customer name, or phone number"
            value={searchTerm}
            onChange={(event) => setSearchTerm(event.target.value)}
          />
        </label>
        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
          <label className="space-y-2">
            <span className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">State wise</span>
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
            <span className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">Delivery date</span>
            <select className="input" value={sortBy} onChange={(event) => setSortBy(event.target.value)}>
              <option value="createdAt">Booked date</option>
              <option value="updatedAt">Last updated date</option>
            </select>
          </label>
          <label className="space-y-2">
            <span className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">Sort order</span>
            <select className="input" value={sortDirection} onChange={(event) => setSortDirection(event.target.value)}>
              <option value="DESC">Newest first</option>
              <option value="ASC">Oldest first</option>
            </select>
          </label>
        </div>
        <div className="mt-4 flex flex-wrap gap-2">
          {stateSummary.map(({ state, count }) => (
            <button
              key={state}
              type="button"
              className={`rounded-full px-3 py-1 text-xs font-semibold ${stateFilter === state ? 'bg-ink text-white dark:bg-white dark:text-ink' : 'bg-white text-slate-600 dark:bg-slate-900 dark:text-slate-300'}`}
              onClick={() => setStateFilter(state)}
            >
              {state}: {count}
            </button>
          ))}
          {stateFilter !== 'ALL' ? (
            <button type="button" className="rounded-full bg-white px-3 py-1 text-xs font-semibold text-teal dark:bg-slate-900" onClick={() => setStateFilter('ALL')}>
              Clear state filter
            </button>
          ) : null}
          {dateFilter !== 'ALL' ? (
            <button type="button" className="rounded-full bg-white px-3 py-1 text-xs font-semibold text-teal dark:bg-slate-900" onClick={() => setDateFilter('ALL')}>
              Clear date filter
            </button>
          ) : null}
        </div>
        <p className="mt-3 text-sm text-slate-500">
          Showing {visibleDeliveries.length} of {deliveries.length} deliveries by selected state, booking date, and date order.
        </p>
      </div>

      <div className="mt-6 space-y-4">
        {visibleDeliveries.map((delivery) => {
          const isDelivered = delivery.status === 'DELIVERED'
          const documents = uploadedDocuments[delivery.id] || []
          return (
            <div key={delivery.id} className="rounded-3xl border border-slate-200 p-5 dark:border-slate-800">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <p className="font-semibold text-ink dark:text-white">{delivery.trackingNumber}</p>
                  <button
                    type="button"
                    className="mt-1 text-left text-xs font-semibold uppercase tracking-[0.18em] text-teal"
                    onClick={() => openDeliveryDetails(delivery)}
                  >
                    Delivery ID: {delivery.id}
                  </button>
                  <p className="text-sm text-slate-500">
                    {delivery.pickupAddress?.city || 'Pickup'} to {delivery.dropAddress?.city || 'Destination'}
                  </p>
                  <p className="mt-1 text-xs uppercase tracking-[0.18em] text-slate-400">
                    {delivery.pickupAddress?.state || 'Pickup state'} to {delivery.dropAddress?.state || 'Destination state'}
                  </p>
                </div>
                <StatusBadge status={delivery.status} />
              </div>

              <div className="mt-4 grid gap-3 lg:grid-cols-[minmax(0,1fr)_220px_220px]">
                <label className="space-y-2">
                  <span className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">Current warehouse</span>
                  <input
                    className="input"
                    disabled={isDelivered}
                    placeholder="Example: Delhi Central Hub"
                    value={warehouseDrafts[delivery.id] ?? delivery.currentWarehouse ?? ''}
                    onChange={(event) => updateWarehouseDraft(delivery.id, event.target.value)}
                  />
                </label>
                <div className="rounded-2xl bg-slate-100 p-4 text-sm dark:bg-slate-800/80">
                  <p className="text-xs uppercase tracking-[0.2em] text-slate-500">Route</p>
                  <p className="mt-2 text-slate-600 dark:text-slate-300">From {delivery.originWarehouse || 'origin hub'}</p>
                  <p className="text-slate-600 dark:text-slate-300">To {delivery.destinationWarehouse || 'destination hub'}</p>
                </div>
                <div className="rounded-2xl bg-slate-100 p-4 text-sm dark:bg-slate-800/80">
                  <p className="text-xs uppercase tracking-[0.2em] text-slate-500">Dates</p>
                  <p className="mt-2 text-slate-600 dark:text-slate-300">Booked {formatDate(delivery.createdAt)}</p>
                  <p className="text-slate-600 dark:text-slate-300">Updated {formatDate(delivery.updatedAt)}</p>
                </div>
              </div>

              {isDelivered ? (
                <p className="mt-4 rounded-2xl bg-emerald-50 px-4 py-3 text-sm text-emerald-700 dark:bg-emerald-950/40 dark:text-emerald-200">
                  Delivered orders are locked. No further status changes can be made.
                </p>
              ) : (
                <div className="mt-4 flex flex-wrap gap-3">
                  {statusActions.map((status) => (
                    <button
                      key={status}
                      type="button"
                      className="btn-secondary"
                      onClick={() => resolveDelivery(delivery, status)}
                    >
                      Mark {labelForStatus(status)}
                    </button>
                  ))}
                </div>
              )}

              <div className="mt-4 rounded-2xl border border-dashed border-slate-200 p-4 dark:border-slate-800">
                <div className="flex flex-wrap items-center justify-between gap-3">
                  <div>
                    <p className="font-semibold text-ink dark:text-white">Uploaded documents</p>
                    <p className="text-sm text-slate-500">Customer uploaded documents and delivery proof appear here for admin review.</p>
                  </div>
                  <button type="button" className="btn-secondary" onClick={() => viewDocuments(delivery)}>
                    View documents
                  </button>
                </div>
                {documents.length ? (
                  <div className="mt-3 space-y-2">
                    {documents.map((document) => (
                      <a
                        key={document.id}
                        className="block rounded-2xl bg-slate-100 px-4 py-3 text-sm font-semibold text-teal dark:bg-slate-800/80"
                        download={document.fileName}
                        href={`data:${document.contentType};base64,${document.base64Content}`}
                      >
                        {document.fileName} ({document.documentType?.replaceAll('_', ' ')}) uploaded {formatDate(document.uploadedAt)}
                      </a>
                    ))}
                  </div>
                ) : null}
                {documentMessages[delivery.id] ? (
                  <p className="mt-3 text-sm text-slate-500">{documentMessages[delivery.id]}</p>
                ) : null}
              </div>
            </div>
          )
        })}
        {!deliveries.length ? <p className="text-sm text-slate-500">No deliveries found yet.</p> : null}
        {deliveries.length && !visibleDeliveries.length ? <p className="text-sm text-slate-500">No deliveries match this state filter.</p> : null}
      </div>
      {selectedDelivery ? (
        <DeliveryDetailsPanel
          customer={usersById[selectedDelivery.customerId]}
          delivery={selectedDelivery}
          error={detailError}
          onClose={() => {
            setSelectedDelivery(null)
            setSelectedTracking(null)
            setDetailError('')
          }}
          tracking={selectedTracking}
        />
      ) : null}
    </section>
  )
}

function DeliveryDetailsPanel({ customer, delivery, error, onClose, tracking }) {
  return (
    <div className="fixed inset-0 z-50 overflow-y-auto bg-ink/40 px-4 py-8 backdrop-blur-sm">
      <section className="mx-auto max-w-5xl rounded-[2rem] bg-white p-6 shadow-2xl dark:bg-slate-900">
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.25em] text-teal">Delivery details</p>
            <h3 className="mt-3 font-display text-3xl text-ink dark:text-white">{delivery.trackingNumber}</h3>
            <p className="mt-2 text-sm text-slate-500">Delivery ID: {delivery.id}</p>
          </div>
          <button type="button" className="btn-secondary" onClick={onClose}>Close</button>
        </div>

        <div className="mt-6 grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          <DetailCard title="Customer">
            <p className="font-semibold text-ink dark:text-white">{customer?.fullName || 'Customer not found'}</p>
            <p>{customer?.email || 'No email available'}</p>
            <p>{customer?.role || 'CUSTOMER'} - {customer?.active === false ? 'Inactive' : 'Active'}</p>
          </DetailCard>
          <DetailCard title="Pickup contact">
            <p className="font-semibold text-ink dark:text-white">{delivery.pickupAddress?.contactName}</p>
            <p>{delivery.pickupAddress?.phoneNumber}</p>
            <p>{delivery.pickupAddress?.city}, {delivery.pickupAddress?.state}</p>
          </DetailCard>
          <DetailCard title="Destination contact">
            <p className="font-semibold text-ink dark:text-white">{delivery.dropAddress?.contactName}</p>
            <p>{delivery.dropAddress?.phoneNumber}</p>
            <p>{delivery.dropAddress?.city}, {delivery.dropAddress?.state}</p>
          </DetailCard>
          <DetailCard title="Warehouses">
            <p>Origin: {delivery.originWarehouse || 'N/A'}</p>
            <p>Current: {delivery.currentWarehouse || 'N/A'}</p>
            <p>Destination: {delivery.destinationWarehouse || 'N/A'}</p>
          </DetailCard>
          <DetailCard title="Dates">
            <p>Booked: {formatDate(delivery.createdAt)}</p>
            <p>Updated: {formatDate(delivery.updatedAt)}</p>
          </DetailCard>
          <DetailCard title="Package">
            <p>{delivery.packageDetails?.itemDescription || 'Package'}</p>
            <p>{delivery.packageDetails?.weightKg || 0} kg</p>
            <p>Service: {delivery.serviceType}</p>
          </DetailCard>
        </div>

        <div className="mt-6 rounded-3xl border border-slate-200 p-5 dark:border-slate-800">
          <h4 className="font-display text-2xl text-ink dark:text-white">Tracking timeline</h4>
          {error ? <p className="mt-3 text-sm text-rose-500">{error}</p> : null}
          {!tracking && !error ? <p className="mt-3 text-sm text-slate-500">Loading tracking timeline...</p> : null}
          {tracking ? (
            <div className="mt-4 space-y-3">
              {tracking.events.map((event) => (
                <div key={event.id} className="rounded-2xl bg-slate-100 p-4 dark:bg-slate-800/80">
                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <p className="font-semibold text-ink dark:text-white">{event.description}</p>
                    <StatusBadge status={event.status} />
                  </div>
                  <p className="mt-2 text-sm text-slate-500">{event.location}</p>
                  <p className="mt-1 text-xs uppercase tracking-[0.2em] text-slate-400">{formatDate(event.eventTime)}</p>
                </div>
              ))}
            </div>
          ) : null}
        </div>
      </section>
    </div>
  )
}

function DetailCard({ children, title }) {
  return (
    <div className="rounded-3xl bg-slate-100 p-5 text-sm text-slate-600 dark:bg-slate-800/80 dark:text-slate-300">
      <p className="mb-3 text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">{title}</p>
      <div className="space-y-1">{children}</div>
    </div>
  )
}
