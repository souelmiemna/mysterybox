import { initials } from '../../utils/format';

/** Vintage photo frame: the suspect's picture, or a monogram when there is no image. */
export default function Mugshot({ name, imageUrl, size = 'md' }) {
  return (
    <div className={`mugshot mugshot-${size}`}>
      {imageUrl ? <img src={imageUrl} alt={name} /> : <span className="mugshot-initials">{initials(name)}</span>}
    </div>
  );
}
