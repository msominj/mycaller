import React from 'react'

export default function Spinner({ size = 18 }) {
  const px = typeof size === 'number' ? size + 'px' : size
  return (
    <div className="spinner" style={{ width: px, height: px }} aria-hidden="true">
      <div className="spinner-inner" />
    </div>
  )
}
