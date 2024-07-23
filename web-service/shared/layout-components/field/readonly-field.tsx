import React from "react";

interface ReadonlyInputProps {
  label: string;
  value: any;
  className?: string;
}

export default function ReadonlyField({
                                        label,
                                        value,
                                        className
                                      }: ReadonlyInputProps) {
  return (
    <div className={className}>
      <p className="font-semibold text-[#8c9097] dark:text-white/50 mb-1">
        {label}
      </p>
      <p className="text-[.9375rem] mb-1">
        {value}
      </p>
    </div>
  )
}
