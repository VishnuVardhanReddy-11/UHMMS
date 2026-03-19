import { useEffect, useState } from "react";
import Navbar from "../components/Navbar";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";

function StudentDashboard() {

  const [student, setStudent] = useState(null);
  const [description, setDescription] = useState("");
  const [categoryId, setCategoryId] = useState("");
  const [complaints, setComplaints] = useState([]);
  const [search, setSearch] = useState("");

  const token = localStorage.getItem("token");

  const fetchComplaints = async () => {
    const response = await fetch(
      "http://localhost:8080/api/student/complaints",
      {
        headers: { Authorization: `Bearer ${token}` }
      }
    );

    if (response.ok) {
      const data = await response.json();
      setComplaints(data);
    }
  };

  const fetchProfile = async () => {
    const response = await fetch(
      "http://localhost:8080/api/students/profile",
      {
        headers: { Authorization: `Bearer ${token}` }
      }
    );

    if (response.ok) {
      const data = await response.json();
      setStudent(data);
    }
  };

  useEffect(() => {
    fetchComplaints();
    fetchProfile();
  }, []);

  const createComplaint = async (e) => {
    e.preventDefault();

    const response = await fetch(
      "http://localhost:8080/api/student/complaints",
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`
        },
        body: JSON.stringify({
          description,
          category: { categoryId }
        })
      }
    );

    if (response.ok) {
      setDescription("");
      setCategoryId("");
      fetchComplaints();
    }
  };

  const closeComplaint = async (id) => {
    await fetch(
      `http://localhost:8080/api/student/complaints/${id}/close`,
      {
        method: "PUT",
        headers: { Authorization: `Bearer ${token}` }
      }
    );
    fetchComplaints();
  };

  const reopenComplaint = async (id) => {
    await fetch(
      `http://localhost:8080/api/student/complaints/${id}/reopen`,
      {
        method: "PUT",
        headers: { Authorization: `Bearer ${token}` }
      }
    );
    fetchComplaints();
  };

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

  const activeComplaints = complaints.filter(c => c.status !== "CLOSED");
  const complaintHistory = complaints.filter(c => c.status === "CLOSED");

  const filteredComplaints = activeComplaints.filter(c =>
    c.description.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <>
      <Navbar />

      <div className="min-h-screen bg-gray-100 p-8">

        <h1 className="text-3xl font-bold text-gray-800 mb-8">
          Student Dashboard
        </h1>

        {student && (
          <div className="bg-white shadow-lg rounded-xl p-6 mb-10">

            <h3 className="text-xl font-semibold mb-6 text-gray-700">
              Student Information
            </h3>

            <div className="grid grid-cols-4 gap-6">

              <div>
                <p className="text-gray-500 text-sm">Name</p>
                <p className="font-semibold">{student.name}</p>
              </div>

              <div>
                <p className="text-gray-500 text-sm">Registration</p>
                <p className="font-semibold">{student.regNo}</p>
              </div>

              <div>
                <p className="text-gray-500 text-sm">Hostel</p>
                <p className="font-semibold">{student.hostelBlock}</p>
              </div>

              <div>
                <p className="text-gray-500 text-sm">Room</p>
                <p className="font-semibold">{student.roomNo}</p>
              </div>

            </div>

          </div>
        )}

        <div className="bg-white shadow-lg rounded-xl p-6 mb-10">

          <h3 className="text-xl font-semibold mb-6 text-gray-700">
            Raise Complaint
          </h3>

          <form onSubmit={createComplaint} className="space-y-4">

            <input
              type="text"
              placeholder="Complaint description"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              className="border p-3 w-full rounded-lg"
              required
            />

            <select
              value={categoryId}
              onChange={(e) => setCategoryId(e.target.value)}
              className="border p-3 w-full rounded-lg"
              required
            >
              <option value="">Select Category</option>
              <option value="1">Room Cleaning</option>
              <option value="2">Plumbing</option>
              <option value="3">Electricity</option>
              <option value="4">WiFi</option>
              <option value="5">Drinking Water</option>
              <option value="6">Others</option>
            </select>

            <button className="bg-indigo-600 text-white px-5 py-2 rounded-lg hover:bg-indigo-700">
              Submit
            </button>

          </form>

        </div>

        <input
          placeholder="Search complaint"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="border p-3 rounded-lg w-full mb-8"
        />

        <div className="bg-white shadow-lg rounded-xl p-6 mb-10">

          <h3 className="text-xl font-semibold mb-6 text-gray-700">
            Active Complaints
          </h3>

          <table className="w-full">

            <thead>
              <tr className="bg-gray-200">
                <th className="p-3 text-left">ID</th>
                <th className="p-3 text-left">Category</th>
                <th className="p-3 text-left">Description</th>
                <th className="p-3 text-left">Status</th>
                <th className="p-3 text-left">Action</th>
              </tr>
            </thead>

            <tbody>

              {filteredComplaints.map(c => (

                <tr key={c.complaintId} className="border-b">

                  <td className="p-3">{c.complaintId}</td>
                  <td className="p-3">{c.category?.categoryName}</td>
                  <td className="p-3">{c.description}</td>
                  <td className="p-3">{c.status}</td>

                  <td className="p-3">

                    {c.status === "COMPLETED" && (
                      <button
                        onClick={() => closeComplaint(c.complaintId)}
                        className="bg-green-500 text-white px-3 py-1 rounded hover:bg-green-600"
                      >
                        Close
                      </button>
                    )}

                  </td>

                </tr>

              ))}

            </tbody>

          </table>

        </div>

        <div className="bg-white shadow-lg rounded-xl p-6">

          <h3 className="text-xl font-semibold mb-6 text-gray-700">
            Complaint History
          </h3>

          <table className="w-full">

            <thead>
              <tr className="bg-gray-200">
                <th className="p-3 text-left">ID</th>
                <th className="p-3 text-left">Category</th>
                <th className="p-3 text-left">Description</th>
                <th className="p-3 text-left">Status</th>
                <th className="p-3 text-left">Action</th>
              </tr>
            </thead>

            <tbody>

              {complaintHistory.map(c => (

                <tr key={c.complaintId} className="border-b">

                  <td className="p-3">{c.complaintId}</td>
                  <td className="p-3">{c.category?.categoryName}</td>
                  <td className="p-3">{c.description}</td>
                  <td className="p-3 text-gray-600">CLOSED</td>

                  <td className="p-3">

                    <button
                      onClick={() => reopenComplaint(c.complaintId)}
                      className="bg-yellow-500 text-white px-3 py-1 rounded hover:bg-yellow-600"
                    >
                      Reopen
                    </button>

                  </td>

                </tr>

              ))}

            </tbody>

          </table>

        </div>

      </div>
    </>
  );
}

export default StudentDashboard;