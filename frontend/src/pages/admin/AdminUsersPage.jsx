import { useEffect, useState } from 'react'
import api from '../../api/client'
import { formatDate } from '../../utils/formatters'

export default function AdminUsersPage() {
  const [users, setUsers] = useState([])

  useEffect(() => {
    api.get('/admin/users').then(({ data }) => setUsers(data)).catch(() => setUsers([]))
  }, [])

  return (
    <section className="panel">
      <h2 className="font-display text-3xl text-ink dark:text-white">User management</h2>
      <div className="mt-6 overflow-x-auto">
        <table className="min-w-full text-left text-sm">
          <thead className="text-slate-500">
            <tr>
              <th className="pb-3">Name</th>
              <th className="pb-3">Email</th>
              <th className="pb-3">Role</th>
              <th className="pb-3">Created</th>
            </tr>
          </thead>
          <tbody>
            {users.map((user) => (
              <tr key={user.id} className="border-t border-slate-200 dark:border-slate-800">
                <td className="py-4 font-semibold text-ink dark:text-white">{user.fullName}</td>
                <td>{user.email}</td>
                <td>{user.role}</td>
                <td>{formatDate(user.createdAt)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  )
}
