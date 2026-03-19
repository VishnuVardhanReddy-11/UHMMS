import { useEffect } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { jwtDecode } from "jwt-decode";

function OAuthSuccess() {

  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  useEffect(() => {

    const token = searchParams.get("token");

    if (token) {

      localStorage.setItem("token", token);

      const decoded = jwtDecode(token);

      if (decoded.role === "STUDENT") {
        navigate("/student");
      } 
      else if (decoded.role === "ADMIN") {
        navigate("/admin");
      }
      else if (decoded.role === "MAINTENANCE_STAFF") {
        navigate("/staff");
      }

    } else {
      navigate("/");
    }

  }, []);

  return (

    <div className="min-h-screen flex flex-col items-center justify-center bg-gradient-to-r from-indigo-500 to-blue-600">

      <div className="bg-white p-8 rounded-xl shadow-lg flex flex-col items-center">

        {/* Loading Spinner */}
        <div className="w-10 h-10 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin mb-4"></div>

        <h3 className="text-lg font-semibold text-gray-700">
          Logging you in...
        </h3>

        <p className="text-sm text-gray-500 mt-2">
          Please wait while we redirect you
        </p>

      </div>

    </div>

  );
}

export default OAuthSuccess;