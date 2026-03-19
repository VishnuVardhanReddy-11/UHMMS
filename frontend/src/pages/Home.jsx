import { useNavigate } from "react-router-dom";

function Home() {
  const navigate = useNavigate();

  return (
    <div className="min-h-screen bg-gradient-to-r from-indigo-500 to-blue-600 flex flex-col items-center justify-center px-4">

      <h1 className="text-4xl md:text-5xl font-bold text-white mb-12 text-center">
        University Hostel Maintenance System
      </h1>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 w-full max-w-4xl">

        {/* Student Card */}
        <div
          onClick={() => navigate("/login/student")}
          className="cursor-pointer bg-white p-8 rounded-xl shadow-lg hover:shadow-2xl transition transform hover:-translate-y-1"
        >
          <h2 className="text-xl font-semibold text-gray-800 text-center">
            Student Login
          </h2>
          <p className="text-gray-500 text-center mt-2">
            Submit and track maintenance complaints
          </p>
        </div>

        {/* Admin Card */}
        <div
          onClick={() => navigate("/login/admin")}
          className="cursor-pointer bg-white p-8 rounded-xl shadow-lg hover:shadow-2xl transition transform hover:-translate-y-1"
        >
          <h2 className="text-xl font-semibold text-gray-800 text-center">
            Admin Login
          </h2>
          <p className="text-gray-500 text-center mt-2">
            Manage complaints and assign staff
          </p>
        </div>

        {/* Staff Card */}
        <div
          onClick={() => navigate("/login/staff")}
          className="cursor-pointer bg-white p-8 rounded-xl shadow-lg hover:shadow-2xl transition transform hover:-translate-y-1"
        >
          <h2 className="text-xl font-semibold text-gray-800 text-center">
            Staff Login
          </h2>
          <p className="text-gray-500 text-center mt-2">
            View assigned tasks and update status
          </p>
        </div>

      </div>

    </div>
  );
}

export default Home;