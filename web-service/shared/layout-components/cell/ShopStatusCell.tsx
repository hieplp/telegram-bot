import React, {useMemo} from "react";
import ShopStatus from "@/shared/constants/ShopStatus";

interface ShopStatusCellProps {
  status?: string
}

export default function ShopStatusCell({
                                         status
                                       }: ShopStatusCellProps) {
  const color = useMemo(() => {
    if (status === ShopStatus.ACTIVE) {
      return "text-success bg-success/10"
    } else if (status === ShopStatus.INACTIVE) {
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
