export default function EmptyState({ title = 'Nothing here', children, action }) {
  return (
    <div className="empty paper">
      <div className="stamp stamp-red">EMPTY FILE</div>
      <h3>{title}</h3>
      {children && <p>{children}</p>}
      {action}
    </div>
  );
}
