/** Case cover picture. Files live in /public/covers/<name>.svg (falls back to default.svg). */
export default function Cover({ name, alt = '', className = '' }) {
  return (
    <img
      className={`cover ${className}`}
      src={`/covers/${name || 'default'}.svg`}
      alt={alt}
      loading="lazy"
      onError={(e) => {
        if (!e.currentTarget.src.endsWith('/covers/default.svg')) e.currentTarget.src = '/covers/default.svg';
      }}
    />
  );
}
