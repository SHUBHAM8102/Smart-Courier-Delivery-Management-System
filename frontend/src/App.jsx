import { Navigate, Route, Routes } from 'react-router-dom'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import AppShell from './layouts/AppShell.jsx'
import AdminDashboardPage from './pages/admin/AdminDashboardPage.jsx'
import AdminDeliveriesPage from './pages/admin/AdminDeliveriesPage.jsx'
import AdminHubsPage from './pages/admin/AdminHubsPage.jsx'
import AdminReportsPage from './pages/admin/AdminReportsPage.jsx'
import AdminUsersPage from './pages/admin/AdminUsersPage.jsx'
import SettingsPage from './pages/common/SettingsPage.jsx'
import CreateDeliveryPage from './pages/customer/CreateDeliveryPage.jsx'
import CustomerDashboard from './pages/customer/CustomerDashboard.jsx'
import DeliveryDetailsPage from './pages/customer/DeliveryDetailsPage.jsx'
import MyDeliveriesPage from './pages/customer/MyDeliveriesPage.jsx'
import TrackDeliveryPage from './pages/customer/TrackDeliveryPage.jsx'
import UploadDocumentsPage from './pages/customer/UploadDocumentsPage.jsx'
import LandingPage from './pages/public/LandingPage.jsx'
import LoginPage from './pages/public/LoginPage.jsx'
import SignupPage from './pages/public/SignupPage.jsx'

function App() {
  return (
    <Routes>
      <Route path="/" element={<LandingPage />} />
      <Route path="/auth/login" element={<LoginPage />} />
      <Route path="/auth/signup" element={<SignupPage />} />

      <Route
        element={
          <ProtectedRoute>
            <AppShell />
          </ProtectedRoute>
        }
      >
        <Route path="/settings" element={<SettingsPage />} />
      </Route>

      <Route
        element={
          <ProtectedRoute role="CUSTOMER">
            <AppShell />
          </ProtectedRoute>
        }
      >
        <Route path="/customer/dashboard" element={<CustomerDashboard />} />
        <Route path="/customer/create-delivery" element={<CreateDeliveryPage />} />
        <Route path="/customer/deliveries" element={<MyDeliveriesPage />} />
        <Route path="/customer/deliveries/:id" element={<DeliveryDetailsPage />} />
        <Route path="/customer/track/:id" element={<TrackDeliveryPage />} />
        <Route path="/customer/upload-documents" element={<UploadDocumentsPage />} />
      </Route>

      <Route
        element={
          <ProtectedRoute role="ADMIN">
            <AppShell />
          </ProtectedRoute>
        }
      >
        <Route path="/admin/dashboard" element={<AdminDashboardPage />} />
        <Route path="/admin/deliveries" element={<AdminDeliveriesPage />} />
        <Route path="/admin/reports" element={<AdminReportsPage />} />
        <Route path="/admin/users" element={<AdminUsersPage />} />
        <Route path="/admin/hubs" element={<AdminHubsPage />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

export default App
