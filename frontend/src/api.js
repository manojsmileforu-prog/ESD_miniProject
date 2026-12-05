export async function api(url, opt) {
    let r;
    try {
        r = await fetch(url, opt);
    } catch (e) {
        throw new Error('Network error, please retry');
    }
    if (r.status === 401) {
        window.location.reload();
        return;
    }
    let d = null;
    try { d = await r.json(); } catch (e) { /* no body */ }
    if (!r.ok) throw new Error((d && d.error) || `Request failed (${r.status})`);
    return d;
}