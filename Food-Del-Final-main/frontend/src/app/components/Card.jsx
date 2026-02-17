export function Card({ children, className = '', hover = false, ...props }) {
  return (
    <div 
      className={`bg-white rounded-lg shadow-md overflow-hidden ${
        hover ? 'transition-all duration-300 hover:shadow-xl hover:scale-[1.02]' : ''
      } ${className}`}
      {...props}
    >
      {children}
    </div>
  );
}
