import Mugshot from '../common/Mugshot';

export default function SuspectsTab({ suspects }) {
  return (
    <div className="grid grid-2">
      {suspects.map((s) => (
        <article className="suspect-card paper" key={s.id}>
          <Mugshot name={s.name} imageUrl={s.imageUrl} size="lg" />
          <div className="suspect-info">
            <h3>{s.name}</h3>
            <p className="muted-dark small">
              {s.occupation}{s.age ? ` · ${s.age} years old` : ''}
            </p>
            <p>{s.description}</p>
            <dl className="suspect-facts">
              <dt>Relationship</dt><dd>{s.relationship || '-'}</dd>
              <dt>Motive</dt><dd>{s.motive || '-'}</dd>
              <dt>Alibi</dt><dd>{s.alibi || '-'}</dd>
            </dl>
          </div>
        </article>
      ))}
    </div>
  );
}
