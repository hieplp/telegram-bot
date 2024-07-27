import React, {useMemo} from "react";
import ProfileGroupStatus from "@/shared/constants/ProfileGroupStatus";

interface ProfileGroupStatusCellProps {
  status?: string
}

export default function ProfileGroupStatusCell({
                                                 status
                                               }: ProfileGroupStatusCellProps) {
  const color = useMemo(() => {
    if (status === ProfileGroupStatus.ACTIVE) {
      return "text-success bg-success/10"
    } else if (status === ProfileGroupStatus.INACTIVE) {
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
