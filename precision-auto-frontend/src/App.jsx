import { BrowserRouter, Navigate, Route, Routes, useLocation } from "react-router-dom";
import "./App.css";
import Shell from "./components/Shell";
import { AuthProvider } from "./context/AuthContext";
import { useAuth } from "./context/useAuth";
import Billing from "./pages/Billing";
import Bookings from "./pages/Bookings";
import Dashboard from "./pages/Dashboard";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Reports from "./pages/Reports";
import ServiceCenters from "./pages/ServiceCenters";
import ServiceRecords from "./pages/ServiceRecords";
import Settings from "./pages/Settings";
import Technicians from "./pages/Technicians";

function ProtectedRoute({ children }) {
  const { user } = useAuth();
  const location = useLocation();
  return user ? children : <Navigate to="/login" replace state={{ from: location.pathname }} />;
}

function RoleRoute({ roles, children }) {
  const { user } = useAuth();
  return roles.includes(user?.role) ? children : <Navigate to="/" replace />;
}

function Page({ children }) {
  return <div className="page-content">{children}</div>;
}

function AppRoutes() {
  const { user } = useAuth();
  return (
    <Shell>
      <Routes>
        <Route path="/" element={<Dashboard />} />
        <Route
          path="/bookings"
          element={
            <RoleRoute roles={["ADMIN", "TECHNICIAN", "CUSTOMER"]}>
              <Page><Bookings /></Page>
            </RoleRoute>
          }
        />
        <Route
          path="/service-centers"
          element={
            <RoleRoute roles={["ADMIN", "TECHNICIAN", "CUSTOMER"]}>
              <Page><ServiceCenters canManage={user?.role === "ADMIN"} /></Page>
            </RoleRoute>
          }
        />
        <Route
          path="/technicians"
          element={
            <RoleRoute roles={["ADMIN", "TECHNICIAN"]}>
              <Page><Technicians /></Page>
            </RoleRoute>
          }
        />
        <Route
          path="/service-records"
          element={
            <RoleRoute roles={["ADMIN", "TECHNICIAN"]}>
              <Page><ServiceRecords /></Page>
            </RoleRoute>
          }
        />
        <Route
          path="/invoices"
          element={
            <RoleRoute roles={["ADMIN", "CUSTOMER"]}>
              <Page><Billing /></Page>
            </RoleRoute>
          }
        />
        <Route
          path="/reports"
          element={
            <RoleRoute roles={["ADMIN", "TECHNICIAN"]}>
              <Page><Reports /></Page>
            </RoleRoute>
          }
        />
        <Route path="/settings" element={<Page><Settings /></Page>} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </Shell>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/*" element={<ProtectedRoute><AppRoutes /></ProtectedRoute>} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}
