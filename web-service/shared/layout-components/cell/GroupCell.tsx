import Group from "@/shared/types/group.t";
import Link from "next/link";
import React from "react";

interface GroupCellProps {
  group?: Group,
}

export default function GroupCell({group}: GroupCellProps) {
  if (!group) {
    return <span className="text-danger">No Group</span>
  }
  return (
    <Link
      aria-label="anchor"
      href={`/profile-group/${group.groupId}`}
      className="text-primary"
    >
      {group.name}
    </Link>
  )
}
