import React from "react";
import Profile from "@/shared/types/profile.t";
import DateUtil from "@/shared/utils/date.util";
import GroupCell from "@/shared/layout-components/cell/GroupCell";
import ShopCell from "@/shared/layout-components/cell/ShopCell";
import ProfileStatusCell from "@/shared/layout-components/cell/ProfileStatusCell";
import Link from "next/link";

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
  return (
    <div className="table-responsive">
      <table className="table table-hover whitespace-nowrap min-w-full">

        <thead>
        <tr>
          <th scope="row" className="!ps-6">
            <input
              className="form-check-input"
              type="checkbox"
              defaultValue=""
              aria-label="..."
            />
          </th>
          <th scope="col" className="text-center">#</th>
          <th scope="col" className="text-center">Phone</th>
          <th scope="col" className="text-center">Group</th>
          <th scope="col" className="text-center">Shop</th>
          <th scope="col" className="text-center">Status</th>
          <th scope="col" className="text-center">Action</th>
        </tr>
        </thead>

        <tbody>
        {profiles?.map((profile, index) => (
          <tr
            className="border-t hover:bg-gray-200 dark:hover:bg-light"
            key={profile.profileId}
          >
            <td className="!ps-6">
              <input
                className="form-check-input"
                type="checkbox"
                aria-label="..."
                defaultValue=""
                defaultChecked
              />
            </td>
            <td className="">{index + 1 + ((currentPage - 1) * 10)}</td>
            <td className="text-center">{profile.phoneNumber}</td>
            <td className="text-center">
              <GroupCell group={profile.group}/>
            </td>
            <td className="text-center">
              <ShopCell shop={profile.shop}/>
            </td>
            <td className="text-center">
              <ProfileStatusCell status={profile.status}/>
            </td>
            <td className="text-center">{DateUtil.toFormattedString(profile.createdAt)}</td>
            <td className="text-center">
              <ActionGroup profileId={profile.profileId}/>
            </td>
          </tr>
        ))}
        </tbody>

      </table>
    </div>
  )
}
