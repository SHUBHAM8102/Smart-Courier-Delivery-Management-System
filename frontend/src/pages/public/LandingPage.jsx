import { Link } from 'react-router-dom'
import ThemeToggle from '../../components/ThemeToggle'

const deliverySteps = [
  ['01', 'Pickup booked', 'Schedule a doorstep pickup with contact, phone, address, package weight, and service type.'],
  ['02', 'Hub accepted', 'Orders move only through active registered state hubs, keeping coverage clean and reliable.'],
  ['03', 'Live tracking', 'Customers and admins see parcel status from booked to out for delivery and final proof.'],
]

const serviceCards = [
  ['Express', 'Priority routing for urgent parcels with faster hub processing.'],
  ['Standard', 'Reliable everyday delivery with transparent price estimates.'],
  ['Same day', 'Fast city movement for documents and lightweight packages.'],
]

export default function LandingPage() {
  return (
    <div className="min-h-screen overflow-hidden bg-hero-grid">
      <div className="mx-auto max-w-7xl px-4 py-6 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.3em] text-teal">SmartCourier</p>
            <h1 className="mt-3 font-display text-2xl text-ink dark:text-white">Parcel booking made simple</h1>
          </div>
          <ThemeToggle />
        </div>

        <section className="panel relative mt-8 overflow-hidden p-0">
          <div className="absolute -right-20 -top-20 h-72 w-72 rounded-full bg-coral/20 blur-3xl" />
          <div className="absolute -bottom-24 left-10 h-72 w-72 rounded-full bg-teal/20 blur-3xl" />
          <div className="relative px-6 py-10 sm:px-10 lg:px-14 lg:py-14">
            <div className="flex flex-wrap items-center gap-3">
              <p className="rounded-full bg-coral/10 px-4 py-2 text-xs font-semibold uppercase tracking-[0.25em] text-coral">
                Delivery management platform
              </p>
              <p className="rounded-full bg-teal/10 px-4 py-2 text-xs font-semibold uppercase tracking-[0.25em] text-teal">
                Pickup to doorstep
              </p>
            </div>

            <h2 className="mt-8 max-w-5xl font-display text-5xl leading-tight text-ink dark:text-white md:text-6xl">
              Book deliveries, follow every scan, and receive parcels with confidence.
            </h2>
            <p className="mt-6 max-w-3xl text-lg leading-8 text-slate-600 dark:text-slate-300">
              SmartCourier helps customers schedule pickups, choose delivery speed, upload documents, and track the
              package journey from the first hub scan to delivery proof.
            </p>

            <div className="mt-8 flex flex-wrap gap-4">
              <Link className="btn-primary" to="/auth/signup">
                Book a delivery
              </Link>
              <Link className="btn-secondary" to="/auth/login">
                Track your parcel
              </Link>
            </div>

            <div className="mt-10 grid gap-4 md:grid-cols-3">
              {deliverySteps.map(([step, title, copy]) => (
                <div key={step} className="rounded-3xl border border-white/70 bg-white/70 p-5 shadow-soft dark:border-slate-800 dark:bg-slate-950/60">
                  <p className="text-xs font-bold uppercase tracking-[0.25em] text-teal">{step}</p>
                  <h3 className="mt-4 font-display text-xl text-ink dark:text-white">{title}</h3>
                  <p className="mt-3 text-sm leading-6 text-slate-600 dark:text-slate-300">{copy}</p>
                </div>
              ))}
            </div>
          </div>
        </section>

        <section className="mt-6 grid gap-6 lg:grid-cols-[0.9fr_1.1fr]">
          <div className="panel">
            <p className="text-xs font-semibold uppercase tracking-[0.3em] text-teal">Delivery options</p>
            <h3 className="mt-4 font-display text-3xl text-ink dark:text-white">Choose the speed that fits the parcel.</h3>
            <div className="mt-6 space-y-4">
              {serviceCards.map(([title, copy]) => (
                <div key={title} className="rounded-3xl bg-slate-100 p-4 dark:bg-slate-800/80">
                  <p className="font-semibold text-ink dark:text-white">{title}</p>
                  <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">{copy}</p>
                </div>
              ))}
            </div>
          </div>

          <div className="panel">
            <div className="flex flex-wrap items-start justify-between gap-4">
              <div>
                <p className="text-xs font-semibold uppercase tracking-[0.3em] text-teal">Live parcel status</p>
                <h3 className="mt-4 font-display text-3xl text-ink dark:text-white">Every delivery tells a clear story.</h3>
              </div>
              <div className="rounded-2xl bg-emerald-100 px-4 py-2 text-sm font-semibold text-emerald-700 dark:bg-emerald-950/60 dark:text-emerald-300">
                On route
              </div>
            </div>

            <div className="mt-7 grid gap-4 sm:grid-cols-2">
              <div className="rounded-3xl border border-slate-200 p-5 dark:border-slate-800">
                <p className="text-xs uppercase tracking-[0.25em] text-slate-500">Tracking number</p>
                <p className="mt-3 font-display text-2xl text-ink dark:text-white">SC-DELIVERY</p>
                <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">Share one tracking ID with sender, customer, and admin.</p>
              </div>
              <div className="rounded-3xl border border-slate-200 p-5 dark:border-slate-800">
                <p className="text-xs uppercase tracking-[0.25em] text-slate-500">Current hub</p>
                <p className="mt-3 font-display text-2xl text-ink dark:text-white">City warehouse</p>
                <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">Know exactly where the parcel is before final delivery.</p>
              </div>
            </div>

            <div className="mt-6 rounded-3xl bg-ink p-5 text-white dark:bg-slate-950">
              <div className="grid gap-4 sm:grid-cols-3">
                {['Booked', 'In transit', 'Delivered'].map((status, index) => (
                  <div key={status} className="relative">
                    <p className="flex h-10 w-10 items-center justify-center rounded-full bg-white text-sm font-bold text-ink">
                      {index + 1}
                    </p>
                    <p className="mt-3 font-semibold">{status}</p>
                    <p className="mt-1 text-sm text-white/70">
                      {index === 0 && 'Pickup request received'}
                      {index === 1 && 'Parcel moving through hub'}
                      {index === 2 && 'Proof uploaded securely'}
                    </p>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </section>
      </div>
    </div>
  )
}
