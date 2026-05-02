const IST_TIME_ZONE = 'Asia/Kolkata'

export const toIstDate = (value) => {
  if (!value) {
    return null
  }

  if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/.test(value)) {
    return new Date(`${value.replace(' ', 'T')}+05:30`)
  }

  if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(value)) {
    return new Date(`${value}T00:00:00+05:30`)
  }

  return new Date(value)
}

const istParts = (value) => {
  const date = toIstDate(value)
  if (!date || Number.isNaN(date.getTime())) {
    return null
  }

  return Object.fromEntries(
    new Intl.DateTimeFormat('en-IN', {
      timeZone: IST_TIME_ZONE,
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
      hourCycle: 'h23',
    })
      .formatToParts(date)
      .map((part) => [part.type, part.value]),
  )
}

export const formatDate = (value) => {
  const parts = istParts(value)
  return parts ? `${parts.year}-${parts.month}-${parts.day} ${parts.hour}:${parts.minute}:${parts.second}` : 'N/A'
}

export const dateKey = (value) => {
  const parts = istParts(value)
  return parts ? `${parts.year}-${parts.month}-${parts.day}` : ''
}

export const formatShortDate = (value) => {
  const date = toIstDate(value)
  return date && !Number.isNaN(date.getTime())
    ? new Intl.DateTimeFormat('en-IN', {
        timeZone: IST_TIME_ZONE,
        day: '2-digit',
        month: 'short',
        year: 'numeric',
      }).format(date)
    : 'Unknown date'
}

export const dateValue = (value) => {
  const date = toIstDate(value)
  return date && !Number.isNaN(date.getTime()) ? date.getTime() : 0
}

export const currency = (value) =>
  new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(
    Number(value || 0),
  )
