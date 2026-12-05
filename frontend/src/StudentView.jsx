import { useEffect, useState } from 'react';
import { api } from './api';

function ApplyModal({ offer, onClose, onDone, notify }) {
    const [about, setAbout] = useState('');
    const [file, setFile] = useState(null);
    const [busy, setBusy] = useState(false);

    const submit = async () => {
        if (!file) return notify('Please choose your CV (PDF)', 'error');
        if (file.type !== 'application/pdf') return notify('CV must be a PDF', 'error');
        if (file.size > 2 * 1024 * 1024) return notify('CV must be 2MB or smaller', 'error');
        const fd = new FormData();
        fd.append('cv', file);
        fd.append('about', about);
        setBusy(true);
        try {
            await api(`/api/student/apply/${offer.id}`, { method: 'POST', body: fd });
            notify('Application submitted! Your grade and profile were recorded automatically.');
            onDone();
        } catch (e) {
            notify(e.message, 'error');
            setBusy(false);
        }
    };

    return (
        <div className="overlay" onClick={onClose}>
            <div className="modal" onClick={(e) => e.stopPropagation()}>
                <h3>Apply to {offer.organisation}</h3>
                <p className="muted">{offer.profile}</p>
                <label>About you (optional)</label>
                <textarea rows={4} maxLength={2000} value={about} onChange={(e) => setAbout(e.target.value)} />
                <label>CV (PDF, max 2MB)</label>
                <input type="file" accept="application/pdf" onChange={(e) => setFile(e.target.files[0])} />
                <div className="row end">
                    <button className="btn ghost" onClick={onClose}>Cancel</button>
                    <button className="btn" disabled={busy} onClick={submit}>{busy ? 'Submitting…' : 'Submit application'}</button>
                </div>
            </div>
        </div>
    );
}

export default function StudentView({ page, notify }) {
    const [profile, setProfile] = useState(null);
    const [data, setData] = useState({ offers: [], grade: 0, totalCredits: 0 });
    const [apps, setApps] = useState([]);
    const [applying, setApplying] = useState(null);

    const load = async () => {
        try {
            const [p, o, a] = await Promise.all([
                api('/api/student/profile'), api('/api/student/offers'), api('/api/student/applications'),
            ]);
            setProfile(p); setData(o); setApps(a);
        } catch (e) { notify(e.message, 'error'); }
    };
    useEffect(() => { load(); }, []);

    if (!profile) return <div className="muted">Loading…</div>;

    return (
        <>
            <section className="card hero">
                <div>
                    <h2>{profile.name}</h2>
                    <p className="muted">{profile.rollNumber} · {profile.domain} · {profile.specialisation}</p>
                </div>
                <div className="stats">
                    <div className="stat"><b>{data.grade}</b><span>Grade (CGPA)</span></div>
                    <div className="stat"><b>{data.totalCredits}</b><span>Credits</span></div>
                    <div className="stat"><b>{data.offers.length}</b><span>Eligible offers</span></div>
                </div>
            </section>

            {page === 'offers' && (
                <>
                    <h3 className="section">Eligible offers</h3>
                    {data.offers.length === 0 && <div className="card muted">No eligible offers right now.</div>}
                    <div className="grid">
                        {data.offers.map((o) => (
                            <div className="card offer" key={o.id}>
                                <div className="org">{o.organisation}</div>
                                <div className="profile">{o.profile}</div>
                                <p className="muted small">{o.description}</p>
                                <div className="meta">
                                    <span className="chip">Intake: {o.intake ?? '-'}</span>
                                    <span className="chip">Min grade: {o.minimumGrade ?? '-'}</span>
                                </div>
                                {o.applied
                                    ? <span className="badge accepted">Applied ✓</span>
                                    : <button className="btn" onClick={() => setApplying(o)}>Apply</button>}
                            </div>
                        ))}
                    </div>
                </>
            )}

            {page === 'applications' && (
                <>
                    <h3 className="section">My applications</h3>
                    <div className="card table-wrap">
                        <table>
                            <thead><tr><th>Organisation</th><th>Profile</th><th>Status</th><th>Comments</th><th>Date</th></tr></thead>
                            <tbody>
                            {apps.length === 0 && <tr><td colSpan="5" className="muted">No applications yet.</td></tr>}
                            {apps.map((a) => (
                                <tr key={a.id}>
                                    <td>{a.organisation}</td><td>{a.profile}</td>
                                    <td><span className={`badge ${a.status.toLowerCase()}`}>{a.status}</span></td>
                                    <td>{a.comments}</td><td>{a.date.replace('T', ' ').slice(0, 16)}</td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>
                </>
            )}

            {applying && (
                <ApplyModal offer={applying} notify={notify}
                            onClose={() => setApplying(null)}
                            onDone={() => { setApplying(null); load(); }} />
            )}
        </>
    );
}