import React, { useEffect, useState } from 'react';
import client from '../api/client';

export default function OrganizerDashboard() {
  const [events, setEvents] = useState([]);
  const [allEnrollments, setAllEnrollments] = useState([]);
  const [form, setForm] = useState({ title: '', description: '', location: '', eventDate: '' });

  const load = async () => {
    const [ev, enr] = await Promise.all([client.get('/events/my'), client.get('/events/enrollments').catch(() => ({ data: [] }))]);
    setEvents(ev.data);
    setAllEnrollments(enr.data || []);
  };

  useEffect(() => { load(); }, []);

  const createEvent = async (e) => {
    e.preventDefault();
    await client.post('/events', form);
    setForm({ title: '', description: '', location: '', eventDate: '' });
    load();
  };

  const deleteEvent = async (id) => {
    await client.delete(`/events/${id}`);
    load();
  };

  const mark = async (id, status) => {
    await client.patch(`/events/attendance/${id}`, { status });
    load();
  };

  return (
    <div className="grid">
      <form className="card" onSubmit={createEvent}>
        <h3>Post Event</h3>
        <input placeholder="Title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} />
        <input placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
        <input placeholder="Location" value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} />
        <input type="date" value={form.eventDate} onChange={(e) => setForm({ ...form, eventDate: e.target.value })} />
        <button type="submit">Create</button>
      </form>
      <section className="card"><h3>My Events</h3>{events.map((e) => <p key={e.id}>{e.title} <button onClick={() => deleteEvent(e.id)}>Delete</button></p>)}</section>
      <section className="card"><h3>Mark Attendance</h3>{allEnrollments.map((en) => <p key={en.enrollmentId}>{en.title} <button onClick={() => mark(en.enrollmentId, 'ATTENDED')}>Attend</button><button onClick={() => mark(en.enrollmentId, 'MISSED')}>Missed</button></p>)}</section>
    </div>
  );
}
