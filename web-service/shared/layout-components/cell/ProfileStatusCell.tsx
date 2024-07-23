import React, {useMemo} from "react";
import ProfileStatus from "@/shared/constants/ProfileStatus";

interface ProfileStatusCellProps {
  status?: string
}

export default function ProfileStatusCell({
                                            status
                                          }: ProfileStatusCellProps) {
  const color = useMemo(() => {
    if (status === ProfileStatus.ACTIVE) {
      return "text-success bg-success/10"
    } else if (status === ProfileStatus.INACTIVE) {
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
