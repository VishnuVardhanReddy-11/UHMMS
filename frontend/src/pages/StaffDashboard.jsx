import { useEffect, useState } from "react";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";

function StaffDashboard() {

  const [complaints, setComplaints] = useState([]);
  const token = localStorage.getItem("token");

  const fetchComplaints = async () => {

    const response = await fetch(
      "http://localhost:8080/api/staff/complaints",
      {
        headers: {
          Authorization: `Bearer ${token}`
        }
      }
    );

    if (response.ok) {
      const data = await response.json();
      setComplaints(data);
    }
  };

  const startWork = async (complaintId) => {

    await fetch(
      `http://localhost:8080/api/staff/complaints/${complaintId}/start`,
      {
        method: "PUT",
        headers: {
          Authorization: `Bearer ${token}`
        }
      }
    );

    fetchComplaints();
  };

  const completeWork = async (complaintId) => {

    await fetch(
      `http://localhost:8080/api/staff/complaints/${complaintId}/complete`,
      {
        method: "PUT",
        headers: {
          Authorization: `Bearer ${token}`
        }
      }
    );

    fetchComplaints();
  };

  /* ---------- INITIAL FETCH ---------- */

  useEffect(() => {
    fetchComplaints();
  }, []);

  /* ---------- WEBSOCKET ---------- */

  useEffect(() => {

    const client = new Client({
      webSocketFactory: () => new SockJS("http://localhost:8080/ws"),
      reconnectDelay: 5000,

      onConnect: () => {

        client.subscribe("/topic/complaints", (message) => {

          const updatedComplaint = JSON.parse(message.body);

          setComplaints(prev =>
            prev.map(c =>
              c.complaintId === updatedComplaint.complaintId
                ? updatedComplaint
                : c
            )
          );

        });

      }
    });

    client.activate();

    return () => client.deactivate();

  }, []);

  return (
    <div className="min-h-screen bg-gray-100 p-8">

      <div className="flex justify-between items-center mb-8">

        <h1 className="text-3xl font-bold text-gray-800">
          Maintenance Staff Dashboard
        </h1>

        <button
          onClick={() => {
            localStorage.removeItem("token");
            window.location.href = "/";
          }}
          className="bg-red-500 text-white px-4 py-2 rounded-lg hover:bg-red-600"
        >
          Logout
        </button>

      </div>

      <div className="bg-white shadow-lg rounded-xl p-6">

        <table className="w-full">

          <thead>
            <tr className="bg-gray-200 text-gray-700">
              <th className="p-3 text-left">ID</th>
              <th className="p-3 text-left">Description</th>
              <th className="p-3 text-left">Status</th>
              <th className="p-3 text-left">Actions</th>
            </tr>
          </thead>

          <tbody>

            {complaints.map((c) => (

              <tr key={c.complaintId} className="border-b hover:bg-gray-50">

                <td className="p-3">{c.complaintId}</td>
                <td className="p-3">{c.description}</td>

                <td className="p-3">
                  <span className="px-3 py-1 rounded-full text-sm bg-blue-100 text-blue-700">
                    {c.status}
                  </span>
                </td>

                <td className="p-3 space-x-2">

                  {c.status === "ASSIGNED" && (
                    <button
                      onClick={() => startWork(c.complaintId)}
                      className="bg-indigo-600 text-white px-3 py-1 rounded hover:bg-indigo-700"
                    >
                      Start Work
                    </button>
                  )}

                  {c.status === "IN_PROGRESS" && (
                    <button
                      onClick={() => completeWork(c.complaintId)}
                      className="bg-green-600 text-white px-3 py-1 rounded hover:bg-green-700"
                    >
                      Complete
                    </button>
                  )}

                </td>

              </tr>

            ))}

          </tbody>

        </table>

      </div>

    </div>
  );
}

export default StaffDashboard;