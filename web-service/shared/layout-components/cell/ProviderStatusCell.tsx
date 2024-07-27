import React, {useMemo} from "react";
import ProviderStatus from "@/shared/constants/ProviderStatus";

interface ProviderStatusCellProps {
  status?: string
}

export default function ProviderStatusCell({
                                             status
                                           }: ProviderStatusCellProps) {
  const color = useMemo(() => {
    if (status === ProviderStatus.ACTIVE) {
      return "text-success bg-success/10"
    } else if (status === ProviderStatus.INACTIVE) {
      return "text-danger bg-danger/10"
    } else {
      return "text-warning bg-warning/10"
    }
  }, [status])

  return (
    <span className={"badge text-md py-1 " + color}>
      {status}
    </span>
  )
}
