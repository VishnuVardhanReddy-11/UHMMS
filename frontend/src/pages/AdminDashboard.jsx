import { useEffect, useState } from "react";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
import { PieChart, Pie, Tooltip, Legend } from "recharts";

function AdminDashboard() {

  const [complaints, setComplaints] = useState([]);
  const [staffList, setStaffList] = useState([]);
  const [selectedStaff, setSelectedStaff] = useState({});
  const [message, setMessage] = useState("");

  const token = localStorage.getItem("token");

  const fetchComplaints = async () => {
    const response = await fetch(
      "http://localhost:8080/api/admin/complaints",
      { headers: { Authorization: `Bearer ${token}` } }
    );

    if (response.ok) {
      const data = await response.json();
      setComplaints(data);
    }
  };

  const fetchStaff = async () => {
    const response = await fetch(
      "http://localhost:8080/api/admin/staff",
      { headers: { Authorization: `Bearer ${token}` } }
    );

    if (response.ok) {
      const data = await response.json();
      setStaffList(data);
    }
  };

  const handleStaffChange = (complaintId, staffId) => {
    setSelectedStaff({
      ...selectedStaff,
      [complaintId]: staffId
    });
  };

  const assignStaff = async (complaintId) => {

    const staffId = selectedStaff[complaintId];

    if (!staffId) {
      alert("Please select staff");
      return;
    }

    const response = await fetch(
      `http://localhost:8080/api/admin/complaints/${complaintId}/assign/${staffId}`,
      {
        method: "PUT",
        headers: { Authorization: `Bearer ${token}` }
      }
    );

    if (response.ok) {
      setMessage("Staff assigned successfully");
      fetchComplaints();
    }
  };

  /* ---------- INITIAL DATA ---------- */

  useEffect(() => {
    fetchComplaints();
    fetchStaff();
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

  /* ---------- DASHBOARD STATS ---------- */

  const activeComplaints = complaints.filter(c => c.status !== "CLOSED");
  const complaintHistory = complaints.filter(c => c.status === "CLOSED");
  const completedComplaints = complaints.filter(c => c.status === "COMPLETED");

  const chartData = [
    { name: "Active", value: activeComplaints.length, fill: "#3b82f6" },
    { name: "Completed", value: completedComplaints.length, fill: "#22c55e" },
    { name: "Closed", value: complaintHistory.length, fill: "#6b7280" }
  ];

  const getFilteredStaff = (categoryName) => {

    if (!categoryName || categoryName === "Others") {
      return staffList;
    }

    return staffList.filter(
      staff =>
        staff.specialization &&
        staff.specialization.toLowerCase() === categoryName.toLowerCase()
    );
  };

  return (

    <div className="min-h-screen bg-gray-100 p-8">

      <div className="flex justify-between items-center mb-8">

        <h1 className="text-3xl font-bold text-gray-800">
          Admin Dashboard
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

      {/* CHART */}

      <div className="mb-10 flex justify-center">

        <PieChart width={320} height={300}>
          <Pie
            data={chartData}
            dataKey="value"
            nameKey="name"
            outerRadius={100}
            label
          />
          <Tooltip />
          <Legend />
        </PieChart>

      </div>

      {/* MESSAGE */}

      {message && (
        <div className="bg-green-100 text-green-700 p-3 rounded mb-6">
          {message}
        </div>
      )}

      {/* ACTIVE COMPLAINTS */}

      <div className="bg-white shadow-lg rounded-xl p-6 mb-10">

        <h3 className="text-xl font-semibold mb-6 text-gray-700">
          Active Complaints
        </h3>

        <table className="w-full">

          <thead>
            <tr className="bg-gray-200">
              <th className="p-3 text-left">ID</th>
              <th className="p-3 text-left">Description</th>
              <th className="p-3 text-left">Category</th>
              <th className="p-3 text-left">Status</th>
              <th className="p-3 text-left">Assign</th>
            </tr>
          </thead>

          <tbody>

            {activeComplaints.map((c) => {

              const filteredStaff = getFilteredStaff(c.category?.categoryName);

              return (

                <tr key={c.complaintId} className="border-b">

                  <td className="p-3">{c.complaintId}</td>
                  <td className="p-3">{c.description}</td>
                  <td className="p-3">{c.category?.categoryName}</td>
                  <td className="p-3">{c.status}</td>

                  <td className="p-3 flex gap-2">

                    <select
                      className="border p-2 rounded"
                      value={selectedStaff[c.complaintId] || ""}
                      onChange={(e) =>
                        handleStaffChange(c.complaintId, e.target.value)
                      }
                    >

                      <option value="">Select Staff</option>

                      {filteredStaff.map((staff) => (
                        <option key={staff.staffId} value={staff.staffId}>
                          {staff.name} - {staff.specialization}
                        </option>
                      ))}

                    </select>

                    <button
                      disabled={!selectedStaff[c.complaintId]}
                      onClick={() => assignStaff(c.complaintId)}
                      className="bg-indigo-600 text-white px-3 py-1 rounded"
                    >
                      Assign
                    </button>

                  </td>

                </tr>

              );

            })}

          </tbody>

        </table>

      </div>

      {/* HISTORY */}

      <div className="bg-white shadow-lg rounded-xl p-6">

        <h3 className="text-xl font-semibold mb-6 text-gray-700">
          Complaint History
        </h3>

        <table className="w-full">

          <thead>
            <tr className="bg-gray-200">
              <th className="p-3 text-left">ID</th>
              <th className="p-3 text-left">Description</th>
              <th className="p-3 text-left">Category</th>
              <th className="p-3 text-left">Status</th>
            </tr>
          </thead>

          <tbody>

            {complaintHistory.map((c) => (

              <tr key={c.complaintId} className="border-b">

                <td className="p-3">{c.complaintId}</td>
                <td className="p-3">{c.description}</td>
                <td className="p-3">{c.category?.categoryName}</td>
                <td className="p-3 text-gray-600">{c.status}</td>

              </tr>

            ))}

          </tbody>

        </table>

      </div>

    </div>
  );
}

export default AdminDashboard;