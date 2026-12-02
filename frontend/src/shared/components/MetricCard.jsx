function MetricCard({ label, value = '—', note, icon }) {
  return (
    <article className="metric-card">
      <div className="metric-card-top">
        <span>{label}</span>
        {icon && <span className="material-symbols-outlined" aria-hidden="true">{icon}</span>}
      </div>
      <strong className="metric-value">{value}</strong>
      {note && <p>{note}</p>}
    </article>
  );
}

export default MetricCard;
