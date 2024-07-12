import React from "react";

interface FullWidthLayoutProps {
  children: React.ReactNode;
}

export const FullWidthLayout = ({children}: FullWidthLayoutProps) => {
  return (
    <div className="grid grid-cols-12">
      <div className="xl:col-span-12 col-span-12">
        <div className="box overflow-hidden">
          {children}
        </div>
      </div>
    </div>
  )
}
