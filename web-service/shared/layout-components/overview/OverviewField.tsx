import React from "react";

interface OverviewFieldProps {
  label: string;
  children: React.ReactNode;
}

export default function OverviewField({
                                        label,
                                        children
                                      }: OverviewFieldProps) {
  return (
    <li className="list-group-item">
      <div className="flex flex-wrap items-center">
        <div className="me-4 font-semibold w-1/5 text-right">
          {label}
        </div>
        <div className="text-[0.75rem] text-[#8c9097] dark:text-white/50">
          {children}
        </div>
      </div>
    </li>
  )
}
