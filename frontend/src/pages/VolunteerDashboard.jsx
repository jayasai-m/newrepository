import React, { useEffect, useState } from 'react';
import client from '../api/client';

export default function VolunteerDashboard() {
  const [available, setAvailable] = useState([]);
  const [enrollments, setEnrollments] = useState([]);
  const [profile, setProfile] = useState({ name: '', location: '', profilePicUrl: '' });
  const [certs, setCerts] = useState([]);

  const load = async () => {
    const [a, e, p, c] = await Promise.all([
      client.get('/events/available'),
      client.get('/events/enrollments'),
      client.get('/users/me'),
      client.get('/users/me/certificates')
    ]);
    setAvailable(a.data);
    setEnrollments(e.data);
    setProfile({ name: p.data.name || '', location: p.data.location || '', profilePicUrl: p.data.profilePicUrl || '' });
    setCerts(c.data);
  };

  useEffect(() => { load(); }, []);

  const enroll = async (id) => {
    await client.post(`/events/${id}/enroll`);
    load();
  };

  const saveProfile = async () => {
    await client.patch('/users/me', profile);
    load();
  };

  return (
    <div className="grid">
      <section className="card"><h3>Available Events</h3>{available.map((e) => <p key={e.id}>{e.title} <button onClick={() => enroll(e.id)}>Enroll</button></p>)}</section>
      <section className="card"><h3>Enrolled / History</h3>{enrollments.map((e) => <p key={e.enrollmentId}>{e.title} - {e.status}</p>)}</section>
      <section className="card"><h3>Profile</h3>
        <input placeholder="Name" value={profile.name} onChange={(e) => setProfile({ ...profile, name: e.target.value })} />
        <input placeholder="Location" value={profile.location} onChange={(e) => setProfile({ ...profile, location: e.target.value })} />
        <input placeholder="Profile Pic URL" value={profile.profilePicUrl} onChange={(e) => setProfile({ ...profile, profilePicUrl: e.target.value })} />
        <button onClick={saveProfile}>Save</button>
      </section>
      <section className="card"><h3>Certificates</h3>{certs.map((c) => <p key={c.id}><a href={c.certificateUrl}>{c.eventTitle}</a></p>)}</section>
    </div>
  );
}
