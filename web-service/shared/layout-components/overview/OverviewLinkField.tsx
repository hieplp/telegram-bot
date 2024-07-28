import React from "react";
import OverviewField from "@/shared/layout-components/overview/OverviewField";
import Link from "next/link";

interface OverviewFieldLinkProps {
  label: string;
  link: string;
}

export default function OverviewLinkField({
                                            label,
                                            link
                                          }: OverviewFieldLinkProps) {
  return (
    <OverviewField label={label}>
      <Link
        href={link}
        className="text-primary text-[.9375rem] mb-1"
      >
        {link}
      </Link>
    </OverviewField>
  )
}
