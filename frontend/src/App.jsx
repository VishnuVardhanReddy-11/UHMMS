import { BrowserRouter, Routes, Route } from "react-router-dom";
import Login from "./pages/Login";
import StudentDashboard from "./pages/StudentDashboard";
import OAuthSuccess from "./pages/OAuthSuccess";
import Home from "./pages/Home";
import AdminDashboard from "./pages/AdminDashboard";
import StaffDashboard from "./pages/StaffDashboard";
import ProtectedRoute from "./utils/ProtectedRoute.jsx"
function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/login/student" element={<Login roleLabel="Student" />}/>
        <Route path="/login/admin" element={<Login roleLabel="Admin" />} />
        <Route path="/login/staff" element={<Login roleLabel="Staff" />}/>
        <Route path="/student" element={<ProtectedRoute>
      <StudentDashboard />
    </ProtectedRoute>} />
        <Route path="/admin" element={<ProtectedRoute>
      <AdminDashboard />
    </ProtectedRoute>} />
        <Route path="/staff" element={<ProtectedRoute>
      <StaffDashboard />
    </ProtectedRoute>} />
        <Route path="/oauth-success" element={<OAuthSuccess />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;