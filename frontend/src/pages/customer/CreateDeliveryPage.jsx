import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../../api/client'
import { currency } from '../../utils/formatters'

const serviceOptions = [
  { value: 'Standard', label: 'Standard', helper: 'Budget delivery, 3-5 days', base: 89, perKg: 18 },
  { value: 'Express', label: 'Express', helper: 'Priority delivery, 1-2 days', base: 149, perKg: 28 },
  { value: 'Same Day', label: 'Same day', helper: 'Fastest local delivery', base: 249, perKg: 45 },
]

const addressFields = [
  { name: 'contactName', label: 'Contact name' },
  { name: 'phoneNumber', label: 'Phone number', inputMode: 'numeric', maxLength: 10 },
  { name: 'line1', label: 'Address line 1' },
  { name: 'line2', label: 'Address line 2' },
  { name: 'city', label: 'City' },
  { name: 'state', label: 'State' },
  { name: 'postalCode', label: 'Postal code' },
  { name: 'country', label: 'Country' },
]

const packageFields = [
  { name: 'itemDescription', label: 'Item description' },
  { name: 'weightKg', label: 'Weight (kg)', type: 'number', min: 0.1, step: 0.1 },
  { name: 'lengthCm', label: 'Length (cm)', type: 'number', min: 1, step: 1 },
  { name: 'widthCm', label: 'Width (cm)', type: 'number', min: 1, step: 1 },
  { name: 'heightCm', label: 'Height (cm)', type: 'number', min: 1, step: 1 },
  { name: 'declaredValue', label: 'Declared value', type: 'number', min: 1, step: 1 },
]

const initialForm = {
  serviceType: 'Express',
  specialInstructions: '',
  pickupAddress: {
    contactName: '',
    phoneNumber: '',
    line1: '',
    line2: '',
    city: '',
    state: '',
    postalCode: '',
    country: 'India',
  },
  dropAddress: {
    contactName: '',
    phoneNumber: '',
    line1: '',
    line2: '',
    city: '',
    state: '',
    postalCode: '',
    country: 'India',
  },
  packageDetails: {
    itemDescription: '',
    weightKg: 1,
    lengthCm: 20,
    widthCm: 20,
    heightCm: 20,
    declaredValue: 1000,
  },
}

const pathFor = (section, field) => `${section}.${field}`

const calculatePrice = ({ serviceType, packageDetails }) => {
  const service = serviceOptions.find((option) => option.value === serviceType) || serviceOptions[0]
  const weight = Number(packageDetails.weightKg) || 0
  const length = Number(packageDetails.lengthCm) || 0
  const width = Number(packageDetails.widthCm) || 0
  const height = Number(packageDetails.heightCm) || 0
  const declaredValue = Number(packageDetails.declaredValue) || 0
  const volumetricWeight = (length * width * height) / 5000
  const chargeableWeight = Math.max(weight, volumetricWeight, 1)
  const protectionFee = Math.ceil(declaredValue * 0.01)

  return Math.round(service.base + chargeableWeight * service.perKg + protectionFee)
}

const trimObject = (value) =>
  Object.fromEntries(
    Object.entries(value).map(([key, item]) => [key, typeof item === 'string' ? item.trim() : item]),
  )

const errorText = (responseErrors) =>
  responseErrors
    ? Object.entries(responseErrors)
        .map(([field, message]) => `${field}: ${message}`)
        .join(', ')
    : ''

const normalizeState = (value) => String(value || '').trim().toLowerCase()

const comingSoonText = (state) => `We are coming soon to ${state}.`

export default function CreateDeliveryPage() {
  const navigate = useNavigate()
  const [step, setStep] = useState(1)
  const [error, setError] = useState('')
  const [fieldErrors, setFieldErrors] = useState({})
  const [form, setForm] = useState(initialForm)
  const [serviceableStates, setServiceableStates] = useState(null)
  const [serviceableStateLabels, setServiceableStateLabels] = useState([])
  const [comingSoonState, setComingSoonState] = useState('')

  const deliveryPrice = useMemo(() => calculatePrice(form), [form])
  const selectedService = serviceOptions.find((option) => option.value === form.serviceType)

  useEffect(() => {
    let active = true
    api
      .get('/admin/hubs/coverage')
      .then(({ data }) => {
        if (active) {
          const states = data.states || []
          setServiceableStateLabels(states)
          setServiceableStates(states.map(normalizeState))
        }
      })
      .catch(() => {
        if (active) {
          setServiceableStateLabels([])
          setServiceableStates(null)
        }
      })
    return () => {
      active = false
    }
  }, [])

  const updateSection = (section, field, value) => {
    const nextValue = field === 'phoneNumber' ? value.replace(/\D/g, '').slice(0, 10) : value
    setForm((current) => ({ ...current, [section]: { ...current[section], [field]: nextValue } }))
    setFieldErrors((current) => {
      const nextErrors = { ...current }
      delete nextErrors[pathFor(section, field)]
      if (field === 'phoneNumber' && nextValue && !/^\d{10}$/.test(nextValue)) {
        nextErrors[pathFor(section, field)] =
          `${section === 'pickupAddress' ? 'Pickup' : 'Destination'} phone number must be 10 digits`
      }
      return nextErrors
    })
  }

  const updateRoot = (field, value) => {
    setForm((current) => ({ ...current, [field]: value }))
    setFieldErrors((current) => {
      const nextErrors = { ...current }
      delete nextErrors[field]
      return nextErrors
    })
  }

  const validateAddress = (section, label) => {
    const errors = {}
    addressFields.forEach(({ label: fieldLabel, name }) => {
      const value = form[section][name]
      if (!String(value || '').trim()) {
        errors[pathFor(section, name)] = `${label} ${fieldLabel.toLowerCase()} is required`
      }
    })

    const phone = form[section].phoneNumber
    if (phone && !/^\d{10}$/.test(phone)) {
      errors[pathFor(section, 'phoneNumber')] = `${label} phone number must be 10 digits`
    }

    const state = form[section].state
    if (
      serviceableStates &&
      String(state || '').trim() &&
      !serviceableStates.includes(normalizeState(state))
    ) {
      errors[pathFor(section, 'state')] = `${comingSoonText(state.trim())} Please choose a registered hub state.`
    }

    return errors
  }

  const validatePackage = () => {
    const errors = {}
    if (!form.serviceType) {
      errors.serviceType = 'Delivery service is required'
    }
    if (!form.specialInstructions.trim()) {
      errors.specialInstructions = 'Special instructions are required'
    }

    packageFields.forEach(({ name, min, label }) => {
      const value = form.packageDetails[name]
      if (!String(value ?? '').trim()) {
        errors[pathFor('packageDetails', name)] = `${label} is required`
        return
      }

      if (min !== undefined && Number(value) < min) {
        errors[pathFor('packageDetails', name)] = `${label} must be at least ${min}`
      }
    })

    return errors
  }

  const errorsForStep = (stepNumber) => {
    if (stepNumber === 1) {
      return validateAddress('pickupAddress', 'Pickup')
    }
    if (stepNumber === 2) {
      return validateAddress('dropAddress', 'Destination')
    }
    return validatePackage()
  }

  const firstInvalidStep = (errors) => {
    const fields = Object.keys(errors)
    if (fields.some((field) => field.startsWith('pickupAddress.'))) {
      return 1
    }
    if (fields.some((field) => field.startsWith('dropAddress.'))) {
      return 2
    }
    return 3
  }

  const showComingSoonPopup = (errors) => {
    const stateField = Object.keys(errors).find(
      (field) => field.endsWith('.state') && errors[field].startsWith('We are coming soon'),
    )
    if (!stateField) {
      return
    }
    const [section] = stateField.split('.')
    setComingSoonState(form[section].state.trim())
  }

  const goToStep = (nextStep) => {
    if (nextStep <= step) {
      setStep(nextStep)
      return
    }

    const currentErrors = Array.from({ length: nextStep - step }, (_, index) => step + index)
      .map(errorsForStep)
      .reduce((combined, errors) => ({ ...combined, ...errors }), {})
    if (Object.keys(currentErrors).length) {
      setFieldErrors((existing) => ({ ...existing, ...currentErrors }))
      showComingSoonPopup(currentErrors)
      setError('Please complete all required fields before continuing.')
      return
    }

    setError('')
    setStep(nextStep)
  }

  const handleSubmit = async (event) => {
    event.preventDefault()

    const allErrors = {
      ...validateAddress('pickupAddress', 'Pickup'),
      ...validateAddress('dropAddress', 'Destination'),
      ...validatePackage(),
    }

    if (Object.keys(allErrors).length) {
      setFieldErrors(allErrors)
      setStep(firstInvalidStep(allErrors))
      showComingSoonPopup(allErrors)
      setError('Please complete all required fields before creating the delivery.')
      return
    }

    try {
      const payload = {
        serviceType: form.serviceType,
        specialInstructions: form.specialInstructions.trim(),
        pickupAddress: trimObject(form.pickupAddress),
        dropAddress: trimObject(form.dropAddress),
        packageDetails: {
          itemDescription: form.packageDetails.itemDescription.trim(),
          declaredValue: Number(form.packageDetails.declaredValue),
          weightKg: Number(form.packageDetails.weightKg),
          lengthCm: Number(form.packageDetails.lengthCm),
          widthCm: Number(form.packageDetails.widthCm),
          heightCm: Number(form.packageDetails.heightCm),
        },
      }
      const { data } = await api.post('/deliveries', payload)
      navigate(`/customer/track/${data.trackingNumber}`)
    } catch (err) {
      const validationDetails = errorText(err.response?.data?.errors)
      const message = validationDetails || err.response?.data?.message || 'Could not create delivery.'
      if (message.toLowerCase().includes('coming soon')) {
        setComingSoonState(message.match(/coming soon to ([^.]+)/i)?.[1] || 'your state')
      }
      setError(message)
    }
  }

  return (
    <form className="space-y-6" onSubmit={handleSubmit} noValidate>
      <section className="panel">
        <p className="text-xs font-semibold uppercase tracking-[0.3em] text-teal">Create delivery</p>
        <h2 className="mt-4 font-display text-4xl text-ink dark:text-white">Book a parcel in three steps</h2>
        <div className="mt-6 grid gap-3 md:grid-cols-3">
          {['Pickup', 'Destination', 'Package'].map((label, index) => (
            <button
              key={label}
              className={`rounded-2xl px-4 py-3 text-left text-sm font-semibold ${step === index + 1 ? 'bg-ink text-white' : 'bg-slate-100 text-slate-600 dark:bg-slate-800 dark:text-slate-200'}`}
              type="button"
              onClick={() => goToStep(index + 1)}
            >
              {index + 1}. {label}
            </button>
          ))}
        </div>
      </section>

      {step === 1 ? (
        <AddressStep
          errors={fieldErrors}
          onChange={updateSection}
          section="pickupAddress"
          serviceableStates={serviceableStateLabels}
          title="Pickup details"
          values={form.pickupAddress}
        />
      ) : null}

      {step === 2 ? (
        <AddressStep
          errors={fieldErrors}
          onChange={updateSection}
          section="dropAddress"
          serviceableStates={serviceableStateLabels}
          title="Destination details"
          values={form.dropAddress}
        />
      ) : null}

      {step === 3 ? (
        <section className="panel space-y-6">
          <div className="grid gap-4 lg:grid-cols-[minmax(0,1fr)_320px]">
            <div className="grid gap-4 md:grid-cols-2">
              <label className="space-y-2">
                <span className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">Delivery service *</span>
                <select
                  className={`input ${fieldErrors.serviceType ? 'border-rose-400 focus:border-rose-400 focus:ring-rose-200' : ''}`}
                  required
                  value={form.serviceType}
                  onChange={(event) => updateRoot('serviceType', event.target.value)}
                >
                  {serviceOptions.map((option) => (
                    <option key={option.value} value={option.value}>
                      {option.label}
                    </option>
                  ))}
                </select>
                {fieldErrors.serviceType ? <span className="text-xs text-rose-500">{fieldErrors.serviceType}</span> : null}
              </label>

              <ValidatedInput
                error={fieldErrors.specialInstructions}
                label="Special instructions"
                name="specialInstructions"
                onChange={(value) => updateRoot('specialInstructions', value)}
                value={form.specialInstructions}
              />

              {packageFields.map((field) => (
                <ValidatedInput
                  key={field.name}
                  {...field}
                  error={fieldErrors[pathFor('packageDetails', field.name)]}
                  onChange={(value) => updateSection('packageDetails', field.name, value)}
                  value={form.packageDetails[field.name]}
                />
              ))}
            </div>

            <aside className="rounded-2xl border border-teal/20 bg-teal/10 p-5 text-sm dark:border-teal/30 dark:bg-teal/15">
              <p className="text-xs font-semibold uppercase tracking-[0.25em] text-teal">Live price</p>
              <p className="mt-3 font-display text-4xl text-ink dark:text-white">{currency(deliveryPrice)}</p>
              <p className="mt-2 text-slate-600 dark:text-slate-300">{selectedService?.helper}</p>
              <div className="mt-5 space-y-2 text-slate-500 dark:text-slate-400">
                <p>Service changes update the estimate immediately.</p>
                <p>Weight, parcel size, and declared value are included.</p>
              </div>
            </aside>
          </div>
        </section>
      ) : null}

      {error ? <p className="rounded-2xl bg-rose-50 px-4 py-3 text-sm text-rose-600 dark:bg-rose-950/40 dark:text-rose-200">{error}</p> : null}
      {comingSoonState ? <ComingSoonDialog state={comingSoonState} onClose={() => setComingSoonState('')} /> : null}
      <div className="flex flex-wrap gap-3">
        {step > 1 ? (
          <button className="btn-secondary" type="button" onClick={() => setStep((current) => current - 1)}>
            Back
          </button>
        ) : null}
        {step < 3 ? (
          <button className="btn-primary" type="button" onClick={() => goToStep(step + 1)}>
            Continue
          </button>
        ) : (
          <button className="btn-primary" type="submit">
            Create delivery
          </button>
        )}
      </div>
    </form>
  )
}

function AddressStep({ errors, onChange, section, serviceableStates, title, values }) {
  return (
    <section className="panel space-y-5">
      <div>
        <h3 className="font-display text-2xl text-ink dark:text-white">{title}</h3>
        <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">All fields are required. Phone numbers must be exactly 10 digits.</p>
        {serviceableStates?.length ? (
          <p className="mt-2 text-xs font-semibold uppercase tracking-[0.2em] text-teal">
            Available states: {serviceableStates.join(', ')}
          </p>
        ) : null}
      </div>
      <div className="grid gap-4 md:grid-cols-2">
        {addressFields.map((field) => (
          <ValidatedInput
            key={field.name}
            {...field}
            error={errors[pathFor(section, field.name)]}
            onChange={(value) => onChange(section, field.name, value)}
            value={values[field.name]}
          />
        ))}
      </div>
    </section>
  )
}

function ComingSoonDialog({ onClose, state }) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-ink/40 px-4 backdrop-blur-sm">
      <div className="w-full max-w-md rounded-[2rem] bg-white p-6 shadow-2xl dark:bg-slate-900">
        <p className="text-xs font-semibold uppercase tracking-[0.25em] text-teal">New hub needed</p>
        <h3 className="mt-3 font-display text-3xl text-ink dark:text-white">We are coming soon to {state}</h3>
        <p className="mt-3 text-sm text-slate-600 dark:text-slate-300">
          SmartCourier only accepts orders where pickup and destination states have an active registered hub.
        </p>
        <button type="button" className="btn-primary mt-6" onClick={onClose}>
          Choose another state
        </button>
      </div>
    </div>
  )
}

function ValidatedInput({
  error,
  inputMode,
  label,
  maxLength,
  min,
  name,
  onChange,
  step,
  type = 'text',
  value,
}) {
  return (
    <label className="space-y-2">
      <span className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">{label} *</span>
      <input
        aria-invalid={error ? 'true' : 'false'}
        className={`input ${error ? 'border-rose-400 focus:border-rose-400 focus:ring-rose-200' : ''}`}
        inputMode={inputMode}
        maxLength={maxLength}
        min={min}
        name={name}
        placeholder={label}
        required
        step={step}
        type={type}
        value={value}
        onChange={(event) => onChange(event.target.value)}
      />
      {error ? <span className="text-xs text-rose-500">{error}</span> : null}
    </label>
  )
}
