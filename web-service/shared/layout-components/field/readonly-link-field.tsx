import React from "react";
import Link from "next/link";

interface ReadonlyLinkInputProps {
  label: string;
  value: any;
  link: string;
  className?: string;
}

export default function ReadonlyLinkField({
                                            label,
                                            value,
                                            link,
                                            className
                                          }: ReadonlyLinkInputProps) {
  return (
    <div className={className}>
      <p className="font-semibold text-[#8c9097] dark:text-white/50 mb-1">
        {label}
      </p>
      <Link
        aria-label="anchor"
        href={link}
        className="text-primary text-[.9375rem] mb-1"
      >
        {value}
      </Link>
    </div>
  )
}
