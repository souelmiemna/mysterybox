export default function CaseFileTab({ info }) {
  const objectives = (info.objectives || '').split('\n').filter(Boolean);
  return (
    <div className="two-col">
      <div className="paper doc">
        <div className="stamp stamp-red doc-stamp">CONFIDENTIAL</div>
        <h2>{info.title}</h2>
        <p className="muted-dark small">{info.location} · {info.incidentDate}</p>
        {(info.story || '').split('\n\n').map((p, i) => <p key={i}>{p}</p>)}
      </div>
      <div>
        <div className="paper doc">
          <h2>Incident details and victim</h2>
          <p className="pre">{info.background}</p>
        </div>
        <div className="paper doc objectives-card">
          <h2>Objectives</h2>
          <ul className="objectives dark">
            {objectives.map((o, i) => <li key={i}>{o}</li>)}
          </ul>
        </div>
      </div>
    </div>
  );
}
