export function Button({ 
  children, 
  variant = 'primary', 
  size = 'md', 
  className = '', 
  ...props 
}) {
  const baseStyles = 'inline-flex items-center justify-center rounded-lg transition-all duration-200 disabled:opacity-50 disabled:cursor-not-allowed';
  
  const variants = {
    primary: 'bg-[#FF6B35] text-white hover:bg-[#ff5722] active:bg-[#e64a19]',
    secondary: 'bg-[#004E89] text-white hover:bg-[#003d6b] active:bg-[#002d4f]',
    outline: 'border-2 border-[#FF6B35] text-[#FF6B35] hover:bg-[#FF6B35] hover:text-white',
    ghost: 'text-[#1F2937] hover:bg-gray-100',
    success: 'bg-[#10B981] text-white hover:bg-[#059669]',
    danger: 'bg-[#EF4444] text-white hover:bg-[#dc2626]'
  };
  
  const sizes = {
    sm: 'px-3 py-1.5 text-sm',
    md: 'px-4 py-2 text-base',
    lg: 'px-6 py-3 text-lg'
  };
  
  return (
    <button 
      className={`${baseStyles} ${variants[variant]} ${sizes[size]} ${className}`}
      {...props}
    >
      {children}
    </button>
  );
}
