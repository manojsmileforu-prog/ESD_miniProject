import { useEffect, useState } from 'react';
import { Routes, Route, Navigate, NavLink } from 'react-router-dom';
import { api } from './api';
import StudentView from './StudentView.jsx';
import AdminView from './AdminView.jsx';

const HOME = { USER: '/student/offers', ADMIN: '/admin/applications' };

export default function App() {
    const [me, setMe] = useState(null);
    const [toast, setToast] = useState(null);

    const notify = (text, type = 'ok') => {
        setToast({ text, type });
        setTimeout(() => setToast(null), 4000);
    };

    useEffect(() => {
        api('/api/me').then(setMe).catch((e) => { setMe({ loggedIn: false }); notify(e.message, 'error'); });
    }, []);

    if (!me) return <div className="center muted">Loading…</div>;

    if (!me.loggedIn) {
        return (
            <div className="login-bg">
                <div className="login-card">
                    <div className="logo">🎓</div>
                    <h1>Placement Portal</h1>
                    <p className="muted">Check your eligible offers and apply with your CV.</p>
                    <a className="btn big" href="/oauth2/authorization/google">Sign in with Google</a>
                </div>
                {toast && <div className={`toast ${toast.type}`}>{toast.text}</div>}
            </div>
        );
    }

    const home = HOME[me.role];
    const link = ({ isActive }) => (isActive ? 'navlink active' : 'navlink');

    return (
        <>
            <nav className="nav">
                <div className="nav-left">
                    <div className="brand">🎓 Placement Portal</div>
                    {me.role === 'USER' && (
                        <>
                            <NavLink to="/student/offers" className={link}>Offers</NavLink>
                            <NavLink to="/student/applications" className={link}>My applications</NavLink>
                        </>
                    )}
                    {me.role === 'ADMIN' && (
                        <>
                            <NavLink to="/admin/applications" className={link}>Applications</NavLink>
                            <NavLink to="/admin/create-offer" className={link}>Create offer</NavLink>
                        </>
                    )}
                </div>
                <div className="nav-right">
                    <span className="chip">{me.email} · {me.role}</span>
                    <form method="post" action="/logout"><button className="btn ghost">Logout</button></form>
                </div>
            </nav>
            <main className="container">
                {home ? (
                    <Routes>
                        {me.role === 'USER' && (
                            <>
                                <Route path="/student/offers" element={<StudentView page="offers" notify={notify} />} />
                                <Route path="/student/applications" element={<StudentView page="applications" notify={notify} />} />
                            </>
                        )}
                        {me.role === 'ADMIN' && (
                            <>
                                <Route path="/admin/applications" element={<AdminView page="applications" notify={notify} />} />
                                <Route path="/admin/create-offer" element={<AdminView page="create" notify={notify} />} />
                            </>
                        )}
                        <Route path="*" element={<Navigate to={home} replace />} />
                    </Routes>
                ) : (
                    <div className="card error-card">
                        This Google account is not registered as a student or admin. Please contact the placement office.
                    </div>
                )}
            </main>
            {toast && <div className={`toast ${toast.type}`}>{toast.text}</div>}
        </>
    );
}