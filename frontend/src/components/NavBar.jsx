import { jwtDecode } from "jwt-decode";

function Navbar() {

  const token = localStorage.getItem("token");
  let role = "";

  if (token) {
    const decoded = jwtDecode(token);
    role = decoded.role;
  }

  const logout = () => {
    localStorage.removeItem("token");
    window.location.href = "/";
  };

  return (
    <div className="bg-indigo-600 text-white px-8 py-4 flex justify-between items-center shadow-md">

      <h1 className="text-lg font-semibold">
        University Hostel Maintenance System
      </h1>

      <div className="flex items-center gap-4">

        <span className="bg-indigo-500 px-3 py-1 rounded-full text-sm">
          {role}
        </span>

        <button
          onClick={logout}
          className="bg-red-500 px-4 py-1 rounded hover:bg-red-600 transition"
        >
          Logout
        </button>

      </div>

    </div>
  );
}

export default Navbar;