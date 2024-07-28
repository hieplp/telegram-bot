import React from "react";
import Profile from "@/shared/types/profile.t";
import CommonProfileTable, {ColumnConst} from "@/shared/layout-components/profile/CommonProfileTable";

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface ProfileTableProps {
  profiles: Profile[],
  currentPage: number
}

export default function ProfileTable({
                                       profiles,
                                       currentPage
                                     }: ProfileTableProps) {

  const columns = [
    ColumnConst.PHONE,
    ColumnConst.PROXY,
    ColumnConst.SHOP,
    ColumnConst.STATUS,
    ColumnConst.CREATED_AT
  ]

  return (
    <CommonProfileTable
      columns={columns}
      profiles={profiles}
      currentPage={currentPage}
    />
  )
}
