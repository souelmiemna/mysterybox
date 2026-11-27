/**
 * Timeline puzzle: the player moves events up and down.
 * `order` is an array of event indexes (0-based). The answer sent to the backend is the 1-based
 * numbers of the events in the chosen order, e.g. "3,1,2".
 */
export default function OrderingInput({ events, order, setOrder, disabled }) {
  const move = (pos, dir) => {
    const target = pos + dir;
    if (target < 0 || target >= order.length) return;
    const next = [...order];
    [next[pos], next[target]] = [next[target], next[pos]];
    setOrder(next);
  };

  return (
    <ol className="order-list">
      {order.map((eventIndex, pos) => (
        <li className="order-item" key={eventIndex}>
          <span className="order-pos">{pos + 1}</span>
          <span className="order-text">{events[eventIndex]}</span>
          <span className="order-btns">
            <button type="button" className="icon-btn" disabled={disabled || pos === 0} onClick={() => move(pos, -1)} aria-label="Move up">▲</button>
            <button type="button" className="icon-btn" disabled={disabled || pos === order.length - 1} onClick={() => move(pos, 1)} aria-label="Move down">▼</button>
          </span>
        </li>
      ))}
    </ol>
  );
}
