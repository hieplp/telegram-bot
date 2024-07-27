import Proxy from "@/shared/types/proxy.t";
import Link from "next/link";
import React from "react";

interface ProxyCellProps {
  proxy?: Proxy
}

export default function ProxyCell({proxy}: ProxyCellProps) {
  if (!proxy) {
    return <span className="text-danger">No Proxy</span>
  }
  return (
    <Link
      aria-label="anchor"
      href={`/proxy/${proxy.proxyId}`}
      className="text-primary"
    >
      {proxy.host}:{proxy.port}
    </Link>
  )
}

