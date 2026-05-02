const gatewayBase = 'http://localhost:8080/gateway'

const groups = [
  {
    title: 'Auth',
    endpoints: [
      ['POST', '/auth/signup', 'Create customer account'],
      ['POST', '/auth/login', 'Login and receive JWT'],
    ],
  },
  {
    title: 'Deliveries',
    endpoints: [
      ['GET', '/deliveries/my', 'Customer delivery list'],
      ['POST', '/deliveries', 'Create delivery booking'],
      ['GET', '/deliveries/{id}', 'Delivery details'],
    ],
  },
  {
    title: 'Tracking',
    endpoints: [
      ['GET', '/tracking/{trackingNumber}', 'Full tracking timeline'],
      ['POST', '/tracking/documents/upload', 'Upload documents or proof'],
      ['GET', '/tracking/{deliveryId}/proof', 'Download delivery proof'],
    ],
  },
  {
    title: 'Admin',
    endpoints: [
      ['GET', '/admin/dashboard', 'Dashboard metrics'],
      ['GET', '/admin/deliveries', 'All deliveries'],
      ['PUT', '/admin/deliveries/{id}/resolve', 'Update delivery status'],
      ['GET', '/admin/reports', 'Reports'],
      ['GET', '/admin/users', 'Users'],
      ['GET', '/admin/hubs', 'Hubs'],
      ['POST', '/admin/hubs', 'Register hub'],
      ['PUT', '/admin/hubs/{id}/status', 'Activate or deactivate hub'],
      ['GET', '/admin/hubs/coverage', 'Active serviceable states'],
    ],
  },
]

export default function EndpointDirectoryPage() {
  return (
    <section className="space-y-6">
      <div className="panel">
        <p className="text-xs font-semibold uppercase tracking-[0.3em] text-teal">One localhost API</p>
        <h2 className="mt-4 font-display text-4xl text-ink dark:text-white">Gateway endpoint directory</h2>
        <p className="mt-3 text-slate-500 dark:text-slate-400">
          Use one base URL for the full system: <span className="font-semibold text-ink dark:text-white">{gatewayBase}</span>
        </p>
      </div>

      <div className="grid gap-6 xl:grid-cols-2">
        {groups.map((group) => (
          <section key={group.title} className="panel">
            <h3 className="font-display text-2xl text-ink dark:text-white">{group.title}</h3>
            <div className="mt-5 space-y-3">
              {group.endpoints.map(([method, path, description]) => (
                <div key={`${method}-${path}`} className="rounded-3xl border border-slate-200 p-4 dark:border-slate-800">
                  <div className="flex flex-wrap items-center gap-3">
                    <span className="rounded-full bg-ink px-3 py-1 text-xs font-semibold text-white dark:bg-white dark:text-ink">
                      {method}
                    </span>
                    <code className="text-sm font-semibold text-teal">{gatewayBase}{path}</code>
                  </div>
                  <p className="mt-2 text-sm text-slate-500">{description}</p>
                </div>
              ))}
            </div>
          </section>
        ))}
      </div>
    </section>
  )
}
