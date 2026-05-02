import { useState } from 'react'
import api from '../../api/client'

export default function UploadDocumentsPage() {
  const [form, setForm] = useState({ deliveryId: '', documentType: 'GENERAL_DOCUMENT', file: null })
  const [message, setMessage] = useState('')

  const handleSubmit = async (event) => {
    event.preventDefault()
    const payload = new FormData()
    payload.append('deliveryId', form.deliveryId)
    payload.append('documentType', form.documentType)
    payload.append('file', form.file)

    try {
      const { data } = await api.post('/tracking/documents/upload', payload, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      setMessage(`Uploaded ${data.fileName} successfully.`)
    } catch (err) {
      setMessage(err.response?.data?.message || 'Upload failed.')
    }
  }

  return (
    <section className="panel">
      <h2 className="font-display text-3xl text-ink dark:text-white">Upload delivery documents</h2>
      <form className="mt-6 grid gap-4 md:grid-cols-2" onSubmit={handleSubmit}>
        <input className="input" placeholder="Delivery ID or tracking number" value={form.deliveryId} onChange={(event) => setForm({ ...form, deliveryId: event.target.value })} />
        <select className="input" value={form.documentType} onChange={(event) => setForm({ ...form, documentType: event.target.value })}>
          <option value="GENERAL_DOCUMENT">General document</option>
          <option value="DELIVERY_PROOF">Delivery proof</option>
        </select>
        <input className="input" type="file" onChange={(event) => setForm({ ...form, file: event.target.files?.[0] || null })} />
        <button className="btn-primary" type="submit">Upload</button>
      </form>
      {message ? <p className="mt-4 text-sm text-slate-500">{message}</p> : null}
    </section>
  )
}
