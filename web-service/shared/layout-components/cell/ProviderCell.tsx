import Provider from "@/shared/types/provider.t";
import Link from "next/link";
import React from "react";

interface ProviderCellProps {
  provider?: Provider
}

export default function ProviderCell({provider}: ProviderCellProps) {
  if (!provider) {
    return <span className="text-danger">No Provider</span>
  }
  return (
    <Link
      aria-label="anchor"
      href={`/provider/${provider.providerId}`}
      className="text-primary"
    >
      {provider.name}
    </Link>
  )
}

