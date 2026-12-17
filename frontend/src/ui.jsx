export const Msg = ({ m }) => (m ? <div className={`msg ${m.type}`}>{m.text}</div> : null);

export const Badge = ({ status }) => <span className={`badge ${status}`}>{status.replace('_', ' ').toLowerCase()}</span>;

export const fmt = (d) => (d ? new Date(d).toLocaleString() : '');

export const skillsToArray = (s) => s.split(',').map((x) => x.trim()).filter(Boolean);
