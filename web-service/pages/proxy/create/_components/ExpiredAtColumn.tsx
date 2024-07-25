import React, {useMemo} from "react";
import DateUtil from "@/shared/utils/date.util";

interface ExpiredAtColumnProps {
  expiredAt?: Date;
  isBadge?: boolean;
}

export function ExpiredAtColumn({
                                  expiredAt,
                                  isBadge
                                }: ExpiredAtColumnProps) {

  if (!expiredAt) {
    return (
      <p className="text-center text-danger">
        Not set
      </p>
    )
  }

  const color = useMemo(() => {
    const currentDate = new Date();

    const expiredAtDate = new Date(expiredAt);

    // Show danger color if the expired date is less than the current date
    if (expiredAtDate < currentDate) {
      return "text-danger bg-danger/10"
    }

    // Show warning color if the expired date is less than 7 days
    const diff = Math.abs(expiredAtDate.getTime() - currentDate.getTime());
    const diffDays = Math.ceil(diff / (1000 * 3600 * 24));
    if (diffDays <= 7) {
      return "text-warning bg-warning/10";
    }

    return "text-success bg-success/10"
  }, [expiredAt])

  return (
    <span className={`py-1 ${color} ${isBadge ? "badge" : ""}`}>
      <i className="bi bi-clock me-1"></i>
      {DateUtil.toFormattedString(expiredAt)}
    </span>
  )
}
