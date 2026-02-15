import React, { useState } from 'react';
import client from '../api/client';

export default function SignupPage() {
  const [form, setForm] = useState({ email: '', otp: '', password: '', role: 'VOLUNTEER', govtIdUrl: '' });
  const [message, setMessage] = useState('');

  const requestOtp = async () => {
    const { data } = await client.post('/auth/request-otp', { email: form.email });
    setMessage(`Demo OTP: ${data.otp}`);
  };

  const submit = async (e) => {
    e.preventDefault();
    try {
      await client.post('/auth/signup', form);
      setMessage('Signup successful. Please login.');
    } catch (err) {
      setMessage(err.response?.data?.error || 'Signup failed');
    }
  };

  return (
    <form className="card" onSubmit={submit}>
      <h2>Signup</h2>
      <input placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
      <button type="button" onClick={requestOtp}>Request OTP</button>
      <input placeholder="OTP" value={form.otp} onChange={(e) => setForm({ ...form, otp: e.target.value })} />
      <input type="password" placeholder="Create password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
      <select value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })}>
        <option value="VOLUNTEER">Volunteer</option>
        <option value="ORGANIZER">Organizer</option>
      </select>
      {form.role === 'ORGANIZER' && (
        <input placeholder="Government ID URL" value={form.govtIdUrl} onChange={(e) => setForm({ ...form, govtIdUrl: e.target.value })} />
      )}
      <button type="submit">Create account</button>
      {message && <p>{message}</p>}
    </form>
  );
}
