import React, {useMemo} from "react";
import ProxyStatus from "@/shared/constants/ProxyStatus";

interface ProxyStatusCellProps {
  status?: string
}

export default function ProxyStatusCell({
                                          status
                                        }: ProxyStatusCellProps) {
  const color = useMemo(() => {
    if (status === ProxyStatus.ACTIVE) {
      return "text-success bg-success/10"
    } else if (status === ProxyStatus.INACTIVE) {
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
