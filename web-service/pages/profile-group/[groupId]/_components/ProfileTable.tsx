import React from "react";
import Profile from "@/shared/types/profile.t";
import Link from "next/link";
import CommonProfileTable, {ColumnConst} from "@/shared/layout-components/profile/CommonProfileTable";

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const ActionGroup = ({profileId}: { profileId?: string }) => {
  return (
    <>
      <Link
        aria-label="anchor"
        href={`/profile/${profileId}`}
        className="ti-btn ti-btn-icon ti-btn-sm ti-btn-primary me-2"
      >
        <i className="ri-eye-line"></i>
      </Link>
      <Link
        aria-label="anchor"
        href="#!"
        className="ti-btn ti-btn-icon ti-btn-sm ti-btn-danger"
      >
        <i className="ri-delete-bin-line"></i>
      </Link>
    </>
  )
}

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
      actionCell={<ActionGroup/>}
    />
  )
}
