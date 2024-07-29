import React, {useMemo} from "react";
import GameStatus from "@/shared/constants/GameStatus";

interface GameStatusCellProps {
  status?: string
}

export default function GameStatusCell({
                                         status
                                       }: GameStatusCellProps) {
  const color = useMemo(() => {
    if (status === GameStatus.ACTIVE) {
      return "text-success bg-success/10"
    } else if (status === GameStatus.INACTIVE) {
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
