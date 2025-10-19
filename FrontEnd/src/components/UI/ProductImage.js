import React, { useState } from 'react';

const ProductImage = ({ 
  src, 
  alt, 
  className = '', 
  fallbackText = 'Product Image',
  width = 300,
  height = 300,
  ...props 
}) => {
  const [imageError, setImageError] = useState(false);
  
  const fallbackSrc = `https://via.placeholder.com/${width}x${height}/6366f1/ffffff?text=${encodeURIComponent(fallbackText)}`;
  
  const handleError = () => {
    setImageError(true);
  };

  return (
    <img
      src={imageError ? fallbackSrc : (src || fallbackSrc)}
      alt={alt || fallbackText}
      className={className}
      onError={handleError}
      {...props}
    />
  );
};

export default ProductImage;

