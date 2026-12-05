import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from './api';

const empty = { organisationId: '', newOrgName: '', newOrgAddress: '', profile: '', description: '', intake: '', minimumGrade: '', domainId: '', specialisationId: '' };
const NEW = '__new__';

export default function AdminView({ page, notify }) {
    const navigate = useNavigate();
    const [lookups, setLookups] = useState({ organisations: [], domains: [], specialisations: [] });
    const [apps, setApps] = useState([]);
    const [form, setForm] = useState(empty);
    const [edits, setEdits] = useState({});

    const load = async () => {
        try {
            const [l, a] = await Promise.all([api('/api/admin/lookups'), api('/api/admin/applications')]);
            setLookups(l); setApps(a);
        } catch (e) { notify(e.message, 'error'); }
    };
    useEffect(() => { load(); }, [page]);

    const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });
    const num = (v) => (v === '' ? null : Number(v));
    const json = (method, body) => ({ method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });

    const create = async () => {
        if (!form.organisationId) return notify('Select an organisation or add a new one', 'error');
        if (form.organisationId === NEW && !form.newOrgName.trim()) return notify('Enter the new organisation name', 'error');
        if (!form.profile.trim()) return notify('Profile is required', 'error');
        try {
            let orgId = form.organisationId;
            if (orgId === NEW) {
                const org = await api('/api/admin/organisations', json('POST', { name: form.newOrgName.trim(), address: form.newOrgAddress }));
                orgId = org.id;
            }
            await api('/api/admin/placements', json('POST', {
                organisationId: Number(orgId), profile: form.profile.trim(), description: form.description,
                intake: num(form.intake), minimumGrade: num(form.minimumGrade),
                filters: [{ domainId: num(form.domainId), specialisationId: num(form.specialisationId) }],
            }));
            notify('Offer created'); setForm(empty); await load();
            navigate('/admin/applications');
        } catch (e) { notify(e.message, 'error'); }
    };

    const save = async (a) => {
        const e = edits[a.id] || {};
        try {
            await api(`/api/admin/applications/${a.id}`, json('PUT', { acceptance: e.status ?? a.status, comments: e.comments ?? a.comments }));
            notify('Saved'); load();
        } catch (err) { notify(err.message, 'error'); }
    };
    const edit = (id, k, v) => setEdits({ ...edits, [id]: { ...edits[id], [k]: v } });

    if (page === 'create') {
        return (
            <div className="card form">
                <h3 style={{ marginTop: 0 }}>Create offer</h3>
                <label>Organisation *</label>
                <select value={form.organisationId} onChange={set('organisationId')}>
                    <option value="">Select…</option>
                    {lookups.organisations.map((o) => <option key={o.id} value={o.id}>{o.name}</option>)}
                    <option value={NEW}>+ Add new organisation…</option>
                </select>
                {form.organisationId === NEW && (
                    <div className="row">
                        <div><label>New organisation name *</label><input maxLength={150} value={form.newOrgName} onChange={set('newOrgName')} /></div>
                        <div><label>Address</label><input maxLength={255} value={form.newOrgAddress} onChange={set('newOrgAddress')} /></div>
                    </div>
                )}
                <label>Profile *</label>
                <input maxLength={200} value={form.profile} onChange={set('profile')} />
                <label>Description</label>
                <textarea rows={3} maxLength={2000} value={form.description} onChange={set('description')} />
                <div className="row">
                    <div><label>Intake</label><input type="number" min="1" value={form.intake} onChange={set('intake')} /></div>
                    <div><label>Minimum grade (0-10)</label><input type="number" step="0.01" min="0" max="10" value={form.minimumGrade} onChange={set('minimumGrade')} /></div>
                </div>
                <div className="row">
                    <div><label>Eligible domain</label>
                        <select value={form.domainId} onChange={set('domainId')}>
                            <option value="">Any</option>
                            {lookups.domains.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
                        </select></div>
                    <div><label>Eligible specialisation</label>
                        <select value={form.specialisationId} onChange={set('specialisationId')}>
                            <option value="">Any</option>
                            {lookups.specialisations.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
                        </select></div>
                </div>
                <button className="btn" onClick={create}>Create offer</button>
            </div>
        );
    }

    return (
        <>
            <h3 className="section" style={{ marginTop: 0 }}>Applications ({apps.length})</h3>
            <div className="card table-wrap">
                <table>
                    <thead><tr><th>Student</th><th>Offer</th><th>Grade</th><th>About</th><th>CV</th><th>Status</th><th>Comment</th><th></th></tr></thead>
                    <tbody>
                    {apps.length === 0 && <tr><td colSpan="8" className="muted">No applications yet.</td></tr>}
                    {apps.map((a) => (
                        <tr key={a.id}>
                            <td>{a.student}<br /><span className="muted small">{a.email}</span></td>
                            <td>{a.organisation}<br /><span className="muted small">{a.profile}</span></td>
                            <td>{a.grade}</td>
                            <td className="small">{a.about}</td>
                            <td><a href={`/api/admin/applications/${a.id}/cv`} target="_blank" rel="noreferrer">View</a></td>
                            <td>
                                <select value={edits[a.id]?.status ?? a.status} onChange={(e) => edit(a.id, 'status', e.target.value)}>
                                    <option>PENDING</option><option>ACCEPTED</option><option>REJECTED</option>
                                </select>
                            </td>
                            <td><input maxLength={500} value={edits[a.id]?.comments ?? a.comments} onChange={(e) => edit(a.id, 'comments', e.target.value)} /></td>
                            <td><button className="btn small-btn" onClick={() => save(a)}>Save</button></td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>
        </>
    );
}